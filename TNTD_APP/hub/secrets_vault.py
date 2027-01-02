# -*- coding: utf-8 -*-
"""
TNTD Encrypted Secrets Vault — AES-256-GCM.
- Stores encrypted payload at .vault/secrets.gcm (outside git workspace).
- Derives 256-bit key from TNTD_VAULT_KEY env var or local .vault/vault.key (chmod 600 where supported).
- Never logs or returns raw secret values through API routes.
"""
from __future__ import annotations

import base64
import hashlib
import json
import os
import secrets
from datetime import datetime, timezone
from pathlib import Path
from typing import Any, Dict, List, Optional

from cryptography.hazmat.primitives.ciphers.aead import AESGCM

DEFAULT_VAULT_DIR = Path(os.environ.get("TNTD_VAULT_DIR", Path(__file__).resolve().parent.parent / ".vault"))

SECRET_KEYS = [
    ("DISCORD_BOT_TOKEN", "Discord Bot Token", "Kết nối Discord Bot Gateway 2 chiều"),
    ("DISCORD_WEBHOOK_URL", "Discord Webhook URL", "Gửi cảnh báo Boss / TPS / Đầy ổ / Build"),
    ("GITHUB_TOKEN", "GitHub Personal Access Token", "Đồng bộ release / commit repo private"),
    ("AI_API_KEY", "AI Provider API Key", "Gemini / OpenAI / Anthropic / OpenRouter"),
    ("RCON_PASSWORD", "Minecraft RCON Password", "Điều khiển server từ xa dự phòng"),
    ("CLOUD_R2_ACCESS_KEY", "Cloudflare R2 / S3 Access Key", "Đồng bộ bản sao lưu lên đám mây"),
    ("CLOUD_R2_SECRET_KEY", "Cloudflare R2 / S3 Secret Key", "Khóa bí mật lưu trữ S3 / R2"),
    ("NODE_AGENT_TOKEN", "Node Agent Shared Token", "Xác thực WSS/REST giữa Hub và VPS"),
    ("TOTP_SECRET", "Owner 2FA/TOTP Secret", "Bảo vệ đăng nhập quản trị công khai"),
]


class SecretsVault:
    def __init__(self, vault_dir: Path = DEFAULT_VAULT_DIR) -> None:
        self.vault_dir = vault_dir
        self.vault_file = vault_dir / "secrets.gcm"
        self.key_file = vault_dir / "vault.key"
        self.vault_dir.mkdir(parents=True, exist_ok=True)

    def _get_key(self) -> bytes:
        env_key = os.environ.get("TNTD_VAULT_KEY")
        if env_key:
            return hashlib.sha256(env_key.encode("utf-8")).digest()
        if not self.key_file.exists():
            raw = secrets.token_bytes(32)
            self.key_file.write_bytes(base64.b64encode(raw))
            try:
                os.chmod(self.key_file, 0o600)
            except OSError:
                pass
            return raw
        data = base64.b64decode(self.key_file.read_bytes().strip())
        if len(data) != 32:
            return hashlib.sha256(data).digest()
        return data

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
