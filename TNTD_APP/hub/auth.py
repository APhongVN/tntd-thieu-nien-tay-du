# -*- coding: utf-8 -*-
"""
Inbound authentication for TNTD Control Hub.
- Local loopback (127.0.0.1 / ::1) is trusted by default so the desktop Hub stays frictionless.
- Any non-loopback request (LAN, Radmin VPN, reverse proxy) MUST provide a valid API key:
  X-API-Key / Authorization: Bearer <key> or X-TOTP-Code when TOTP is configured.
- TOTP (6 digits) can be required on every request when TNTD_REQUIRE_TOTP=1 or from the UI.
- Keys are stored in the encrypted Vault as API_ACCESS_KEY / TOTP_SECRET.
"""
from __future__ import annotations

import hashlib
import hmac
import ipaddress
import os
import secrets
import time
from typing import Any, Dict, Optional

import pyotp
from fastapi import HTTPException, Request, status

_WS_TICKETS: Dict[str, Dict[str, Any]] = {}


def require_auth_enabled() -> bool:
    """When TNTD_REQUIRE_AUTH=1 every request (even loopback/proxied) needs API key auth."""
    flag = (os.environ.get("TNTD_REQUIRE_AUTH") or "").strip().lower()
    return flag in ("1", "true", "yes", "on")


def is_loopback(host: Optional[str], allow_testclient: Optional[bool] = None) -> bool:
    if not host:
        return False
    h = host.strip().split("%", 1)[0]
    if h == "localhost":
        return True
    if h == "testclient":
        if allow_testclient is None:
            allow_testclient = (os.environ.get("TNTD_ALLOW_TESTCLIENT") or "").strip().lower() in ("1", "true", "yes", "on")
        return bool(allow_testclient)
    try:
        return ipaddress.ip_address(h).is_loopback
    except ValueError:
        return False


def _safe_eq(a: str, b: str) -> bool:
    return hmac.compare_digest(a.encode("utf-8"), b.encode("utf-8"))


def get_hub_api_key(vault) -> str:
    env = (os.environ.get("TNTD_HUB_API_KEY") or "").strip()
    if env:
        return env
    env_file = (os.environ.get("TNTD_HUB_API_KEY_FILE") or "").strip()
    if env_file:
        try:
            return open(env_file, "r", encoding="utf-8").read().strip()
        except OSError:
            pass
    try:
        return (vault.get_secret("HUB_API_KEY") or "").strip()
    except Exception:
        return ""


def ensure_hub_api_key(vault, rotate: bool = False) -> str:
    existing = get_hub_api_key(vault)
    if existing and not rotate:
        return existing
    new_key = "tntd_" + secrets.token_urlsafe(32)
    try:
        vault.set_secret("HUB_API_KEY", new_key)
    except Exception:
        pass
    return new_key


def require_totp_enabled() -> bool:
    flag = (os.environ.get("TNTD_REQUIRE_TOTP") or "").strip().lower()
    return flag in ("1", "true", "yes", "on")


def verify_totp(vault, code: str) -> bool:
    secret = ""
    try:
        secret = (vault.get_secret("TOTP_SECRET") or "").strip()
    except Exception:
        secret = ""
    if not secret or not code:
        return False
    code = "".join(ch for ch in str(code) if ch.isdigit())
    if len(code) != 6:
        return False
    try:
        return bool(pyotp.TOTP(secret).verify(code, valid_window=1))
    except Exception:
        return False


def extract_request_credentials(request: Request) -> Dict[str, str]:
    headers = request.headers
    api_key = (headers.get("x-api-key") or "").strip()
    auth = (headers.get("authorization") or "").strip()
    if not api_key and auth.lower().startswith("bearer "):
        api_key = auth[7:].strip()
    totp = (headers.get("x-totp-code") or headers.get("x-totp") or "").strip()
    return {"api_key": api_key, "totp": totp}


def get_node_token(vault) -> str:
    env = (os.environ.get("NODE_AGENT_TOKEN") or "").strip()
    if env:
        return env
    try:
        return (vault.get_secret("NODE_AGENT_TOKEN") or "").strip()
    except Exception:
        return ""


def authorize_request(request: Request, vault) -> Dict[str, Any]:
    """Validate inbound request. Raises HTTPException(401/403) when denied."""
    client_host = request.client.host if request.client else ""
    loopback = is_loopback(client_host)
    creds = extract_request_credentials(request)
    expected_key = get_hub_api_key(vault)
    path = request.url.path or "/"
    method = (request.method or "GET").upper()
    require_auth = require_auth_enabled()

    node_ok = False
    # Node agent token is scoped to a single telemetry-ingest endpoint and method.
    if path == "/api/agent/telemetry" and method == "POST":
        node_token = (request.headers.get("x-node-token") or "").strip()
        expected_node = get_node_token(vault)
        node_ok = bool(expected_node and node_token and _safe_eq(node_token, expected_node))

    if node_ok:
        return {"client_host": client_host, "loopback": loopback, "api_key_present": False, "totp_used": False, "node_agent": True}

    # Behind a same-host reverse proxy, client.host is 127.0.0.1; TNTD_REQUIRE_AUTH=1 forces key/TOTP anyway.
    if (not loopback) or require_auth:
        if not expected_key:
            raise HTTPException(
                status_code=status.HTTP_401_UNAUTHORIZED,
                detail="Hub đang yêu cầu xác thực nhưng chưa tạo HUB_API_KEY. Hãy tạo khóa trong Vault/Settings trước khi mở LAN/proxy.",
            )
        if not creds["api_key"] or not _safe_eq(creds["api_key"], expected_key):
            raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Thiếu hoặc sai X-API-Key / Bearer token.")

    # TOTP: required for remote requests, when TOTP is enforced, or when TNTD_REQUIRE_AUTH=1 (proxy-safe).
    enforce_totp = require_totp_enabled() or require_auth
    totp_secret_exists = bool((vault.get_secret("TOTP_SECRET") or "").strip())
    if totp_secret_exists and (not loopback or enforce_totp):
        if not verify_totp(vault, creds["totp"]):
            raise HTTPException(status_code=status.HTTP_403_FORBIDDEN, detail="Thiếu hoặc sai mã 2FA (X-TOTP-Code).")

    return {"client_host": client_host, "loopback": loopback, "api_key_present": bool(creds["api_key"]), "totp_used": bool(creds["totp"]), "node_agent": False}


def _is_public_path(path: str, method: str) -> bool:
    # Minimal surface that never mutates state and is safe to expose as health/liveness.
    if method.upper() == "GET" and path in ("/api/boot-checks",):
        return True
    return False


def install_auth_middleware(app, vault) -> None:
    """Register HTTP middleware on the FastAPI app."""
    from fastapi.responses import JSONResponse

    @app.middleware("http")
    async def _hub_auth_middleware(request: Request, call_next):
        path = request.url.path or "/"
        method = request.method or "GET"
        # Static UI shell must be reachable to render the login/API key prompt.
        if path in ("/", "/favicon.ico") or path.startswith("/static/"):
            return await call_next(request)
        if _is_public_path(path, method):
            return await call_next(request)
        try:
            info = authorize_request(request, vault)
            request.state.auth = info
        except HTTPException as ex:
            return JSONResponse(status_code=ex.status_code, content={"detail": ex.detail})
        return await call_next(request)


async def authorize_websocket(ws, vault) -> Dict[str, Any]:
    """Authenticate a WebSocket handshake using a short-lived ticket or headers (query key kept as fallback)."""
    host = ws.client.host if ws.client else ""
    loopback = is_loopback(host)
    q = ws.query_params
    ticket = (q.get("ticket") or "").strip()
    now = time.time()
    # Purge expired tickets opportunistically.
    for k in list(_WS_TICKETS.keys()):
        if now - float(_WS_TICKETS[k].get("issued") or 0) > 30:
            _WS_TICKETS.pop(k, None)
    if ticket:
        rec = _WS_TICKETS.pop(ticket, None)
        if not rec or (now - float(rec.get("issued") or 0)) > 20:
            raise HTTPException(status_code=401, detail="WebSocket ticket không hợp lệ hoặc đã hết hạn.")
        if rec.get("host") and rec.get("host") != host:
            # Proxied handshake may change host between ticket issue and WS connect; ticket single-use + short TTL remains authoritative.
            pass
        return {"client_host": host, "loopback": loopback, "ticket": True}

    api_key = (q.get("api_key") or ws.headers.get("x-api-key") or "").strip()
    auth = (ws.headers.get("authorization") or "").strip()
    if not api_key and auth.lower().startswith("bearer "):
        api_key = auth[7:].strip()
    totp = (q.get("totp") or ws.headers.get("x-totp-code") or "").strip()
    expected_key = get_hub_api_key(vault)
    require_auth = require_auth_enabled()
    if (not loopback) or require_auth:
        if not expected_key or not api_key or not _safe_eq(api_key, expected_key):
            raise HTTPException(status_code=401, detail="WebSocket yêu cầu API key hợp lệ.")
    totp_secret_exists = bool((vault.get_secret("TOTP_SECRET") or "").strip())
    if totp_secret_exists and (not loopback or require_totp_enabled() or require_auth):
        if not verify_totp(vault, totp):
            raise HTTPException(status_code=403, detail="WebSocket yêu cầu mã TOTP hợp lệ.")
    return {"client_host": host, "loopback": loopback, "ticket": False}


def issue_ws_ticket() -> str:
    ticket = secrets.token_urlsafe(24)
    _WS_TICKETS[ticket] = {"issued": time.time()}
    # Cap memory usage.
    if len(_WS_TICKETS) > 200:
        oldest = sorted(_WS_TICKETS.items(), key=lambda kv: kv[1].get("issued", 0))[:50]
        for k, _ in oldest:
            _WS_TICKETS.pop(k, None)
    return ticket
