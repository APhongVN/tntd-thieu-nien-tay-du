# -*- coding: utf-8 -*-
"""
TNTD Encrypted Secrets Vault — AES-256-GCM.
- Stores encrypted payload at .vault/secrets.gcm (outside git workspace).
- Local Windows key is protected with Windows DPAPI (CryptProtectData, Current User) and
  stored as .vault/vault.key.dpapi. Legacy plain vault.key files are automatically migrated.
- Linux/macOS fallback uses 0600 file permissions; production can set TNTD_VAULT_KEY env var.
- Never logs or returns raw secret values through API routes.
"""
from __future__ import annotations

import base64
import ctypes
import hashlib
import json
import os
import secrets
from ctypes import wintypes
from datetime import datetime, timezone
from pathlib import Path
from typing import Any, Dict, List, Optional

from cryptography.hazmat.primitives.ciphers.aead import AESGCM

DEFAULT_VAULT_DIR = Path(os.environ.get("TNTD_VAULT_DIR", Path(__file__).resolve().parent.parent / ".vault"))

SECRET_KEYS = [
    ("DISCORD_BOT_TOKEN", "Discord Bot Token", "Kết nối Discord Bot Gateway 2 chiều"),
    ("DISCORD_WEBHOOK_URL", "Discord Webhook URL", "Gửi cảnh báo Boss / TPS / Đầy ổ / Build"),
    ("GITHUB_TOKEN", "GitHub Personal Access Token", "Đồng bộ release / commit repo"),
    ("AI_API_KEY", "AI Provider API Key", "Gemini / OpenAI / Anthropic / OpenRouter"),
    ("RCON_PASSWORD", "Minecraft RCON Password", "Điều khiển server từ xa dự phòng"),
    ("CLOUD_R2_ACCESS_KEY", "Cloudflare R2 / S3 Access Key", "Đồng bộ bản sao lưu lên đám mây"),
    ("CLOUD_R2_SECRET_KEY", "Cloudflare R2 / S3 Secret Key", "Khóa bí mật lưu trữ S3 / R2"),
    ("NODE_AGENT_TOKEN", "Node Agent Shared Token", "Xác thực WSS/REST giữa Hub và VPS"),
    ("TOTP_SECRET", "Owner 2FA/TOTP Secret", "Bảo vệ đăng nhập quản trị công khai"),
    ("HUB_API_KEY", "Hub Inbound API Key", "X-API-Key / Bearer cho request vào Hub"),
]


class _DataBlob(ctypes.Structure):
    _fields_ = [("cbData", wintypes.DWORD), ("pbData", ctypes.POINTER(ctypes.c_char))]


def _dpapi_available() -> bool:
    return os.name == "nt" and hasattr(ctypes.windll, "crypt32")


def _dpapi_protect(raw: bytes) -> bytes:
    if not _dpapi_available():
        raise RuntimeError("DPAPI chỉ có trên Windows")
    crypt32 = ctypes.windll.crypt32
    k32 = ctypes.windll.kernel32
    blob_in = _DataBlob(len(raw), ctypes.create_string_buffer(raw, len(raw)))
    blob_out = _DataBlob()
    # CRYPTPROTECT_UI_FORBIDDEN = 0x1, LOCAL_MACHINE scope optional (default Current User).
    flags = 0x1
    if not crypt32.CryptProtectData(ctypes.byref(blob_in), None, None, None, None, flags, ctypes.byref(blob_out)):
        raise OSError(f"CryptProtectData thất bại (mã {k32.GetLastError()})")
    try:
        return ctypes.string_at(blob_out.pbData, blob_out.cbData)
    finally:
        if blob_out.pbData:
            k32.LocalFree(blob_out.pbData)


def _dpapi_unprotect(blob: bytes) -> bytes:
    if not _dpapi_available():
        raise RuntimeError("DPAPI chỉ có trên Windows")
    crypt32 = ctypes.windll.crypt32
    k32 = ctypes.windll.kernel32
    blob_in = _DataBlob(len(blob), ctypes.create_string_buffer(blob, len(blob)))
    blob_out = _DataBlob()
    flags = 0x1
    if not crypt32.CryptUnprotectData(ctypes.byref(blob_in), None, None, None, None, flags, ctypes.byref(blob_out)):
        raise OSError(f"CryptUnprotectData thất bại (mã {k32.GetLastError()})")
    try:
        return ctypes.string_at(blob_out.pbData, blob_out.cbData)
    finally:
        if blob_out.pbData:
            k32.LocalFree(blob_out.pbData)


class SecretsVault:
    def __init__(self, vault_dir: Path | str = DEFAULT_VAULT_DIR) -> None:
        vault_dir = Path(vault_dir)
        self.vault_dir = vault_dir
        self.vault_file = vault_dir / "secrets.gcm"
        self.key_file = vault_dir / "vault.key"              # legacy plaintext-permission file
        self.dpapi_key_file = vault_dir / "vault.key.dpapi"  # Windows DPAPI protected
        self.vault_dir.mkdir(parents=True, exist_ok=True)
        self._key_cache: Optional[bytes] = None
        self.key_protection: str = "unknown"

    # ---------------- key handling ----------------
    def _get_key(self) -> bytes:
        if self._key_cache is not None:
            return self._key_cache
        env_key = os.environ.get("TNTD_VAULT_KEY")
        if env_key:
            self.key_protection = "env"
            self._key_cache = hashlib.sha256(env_key.encode("utf-8")).digest()
            return self._key_cache

        if _dpapi_available():
            if self.dpapi_key_file.exists():
                # NEVER silently overwrite a protected key on decrypt failure: it is the only key to secrets.gcm.
                try:
                    raw = _dpapi_unprotect(self.dpapi_key_file.read_bytes())
                    if len(raw) == 32:
                        self.key_protection = "windows-dpapi"
                        self._key_cache = raw
                        return raw
                    data = base64.b64decode(raw)
                    if len(data) == 32:
                        self.key_protection = "windows-dpapi"
                        self._key_cache = data
                        return data
                    raise ValueError("Khóa giải mã DPAPI sai độ dài (cần 32 byte).")
                except Exception as ex:
                    raise RuntimeError(
                        "Không giải mã được vault.key.dpapi bằng Windows DPAPI của tài khoản hiện tại. "
                        "Không ghi đè khóa cũ để tránh mất secrets.gcm. Hãy chạy Hub dưới đúng tài khoản Windows đã tạo khóa, "
                        "hoặc khôi phục bản sao vault.key.dpapi/vault.key tương ứng."
                    ) from ex
            if self.key_file.exists():
                # Legacy vault.key: decode, migrate into DPAPI, then remove legacy key.
                raw = self._decode_file_key(self.key_file.read_bytes())
                try:
                    self._write_dpapi_key(raw)
                    self.key_file.unlink(missing_ok=True)
                    self.key_protection = "windows-dpapi-migrated"
                except Exception:
                    self.key_protection = "legacy-file"
                self._key_cache = raw
                return raw
            raw = secrets.token_bytes(32)
            self._write_dpapi_key(raw)
            self.key_protection = "windows-dpapi"
            self._key_cache = raw
            return raw

        if self.key_file.exists():
            self.key_protection = "file-0600"
            self._key_cache = self._decode_file_key(self.key_file.read_bytes())
            return self._key_cache
        raw = secrets.token_bytes(32)
        self.key_file.write_bytes(base64.b64encode(raw))
        try:
            os.chmod(self.key_file, 0o600)
        except OSError:
            pass
        self.key_protection = "file-0600"
        self._key_cache = raw
        return raw

    def _decode_file_key(self, blob: bytes) -> bytes:
        data = base64.b64decode(blob.strip())
        if len(data) == 32:
            return data
        return hashlib.sha256(data).digest()

    def _write_dpapi_key(self, raw: bytes) -> None:
        protected = _dpapi_protect(raw)
        tmp = self.dpapi_key_file.with_suffix(".tmp")
        tmp.write_bytes(protected)
        tmp.replace(self.dpapi_key_file)

    def key_status(self) -> Dict[str, Any]:
        self._get_key()
        return {
            "protection": self.key_protection,
            "dpapi_available": _dpapi_available(),
            "dpapi_file": self.dpapi_key_file.exists(),
            "legacy_key_file": self.key_file.exists(),
        }

    # ---------------- payload handling ----------------
    def _load_raw(self) -> Dict[str, Any]:
        if not self.vault_file.exists():
            return {}
        blob = self.vault_file.read_bytes()
        if len(blob) < 13:
            return {}
        nonce, ct = blob[:12], blob[12:]
        aes = AESGCM(self._get_key())
        pt = aes.decrypt(nonce, ct, b"tntd-vault-v3")
        return json.loads(pt.decode("utf-8"))

    def _save_raw(self, payload: Dict[str, Any]) -> None:
        nonce = os.urandom(12)
        aes = AESGCM(self._get_key())
        ct = aes.encrypt(nonce, json.dumps(payload, ensure_ascii=False).encode("utf-8"), b"tntd-vault-v3")
        tmp = self.vault_file.with_suffix(".tmp")
        tmp.write_bytes(nonce + ct)
        tmp.replace(self.vault_file)

    def get_secret(self, key: str) -> Optional[str]:
        """Internal backend-only accessor. Never expose result directly in HTTP responses."""
        env_val = os.environ.get(key)
        if env_val:
            return env_val.strip()
        try:
            data = self._load_raw()
            entry = data.get(key)
            if isinstance(entry, dict) and entry.get("value"):
                return str(entry["value"]).strip()
        except Exception:
            return None
        return None

    def list_metadata(self) -> List[Dict[str, Any]]:
        vault_data: Dict[str, Any] = {}
        try:
            vault_data = self._load_raw()
        except Exception:
            vault_data = {}
        out = []
        for k, label, desc in SECRET_KEYS:
            in_env = bool(os.environ.get(k))
            entry = vault_data.get(k)
            out.append({
                "key": k,
                "label": label,
                "desc": desc,
                "configured": in_env or bool(entry),
                "source": "env" if in_env else ("vault" if entry else "missing"),
                "updated_at": entry.get("updated_at") if isinstance(entry, dict) else None,
            })
        return out

    def set_secret(self, key: str, value: str) -> None:
        valid = {k for k, _, _ in SECRET_KEYS}
        if key not in valid:
            raise ValueError(f"Secret key không hợp lệ: {key}")
        if not value or not value.strip():
            raise ValueError("Giá trị không được để trống.")
        data = {}
        try:
            data = self._load_raw()
        except Exception:
            data = {}
        data[key] = {
            "value": value.strip(),
            "updated_at": datetime.now(timezone.utc).isoformat(),
        }
        self._save_raw(data)

    def delete_secret(self, key: str) -> None:
        try:
            data = self._load_raw()
        except Exception:
            return
        if key in data:
            del data[key]
            self._save_raw(data)
