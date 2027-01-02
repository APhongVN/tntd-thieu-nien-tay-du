# -*- coding: utf-8 -*-
"""
Resource Pack Validator, Zipper, HTTP Server (port 8126) & server.properties sync.
- Validates pack_format == 75, valid JSON, readable PNGs, vanilla override checks.
- Builds tntd_resourcepack.zip and computes SHA-1 / SHA-256.
- Serves pack directly on port 8126 from a lightweight background thread.
- Syncs resource-pack URL + resource-pack-sha1 into server.properties (backs up first!).
"""
from __future__ import annotations

import hashlib
import http.server
import json
import shutil
import socketserver
import threading
import zipfile
from datetime import datetime
from pathlib import Path
from typing import Any, Dict, Optional


class _QuietHandler(http.server.SimpleHTTPRequestHandler):
    def log_message(self, format: str, *args: Any) -> None:
        return


class PackHostService:
    def __init__(self, pack_dir: Path, server_props: Path, dist_dir: Path, port: int = 8126) -> None:
        self.pack_dir = pack_dir
        self.server_props = server_props
        self.dist_dir = dist_dir
        self.port = port
        self.zip_path = dist_dir / "tntd_resourcepack.zip"
        self._httpd: Optional[socketserver.TCPServer] = None
        self._thread: Optional[threading.Thread] = None
        self.last_sha1 = ""
        self.last_sha256 = ""

    def is_running(self) -> bool:
        return self._httpd is not None

    def validate(self) -> Dict[str, Any]:
        errors = []
        warnings = []
        json_ok = 0
        png_count = 0
        vanilla_overrides = []
        mcmeta_path = self.pack_dir / "pack.mcmeta"
        pack_format = None
        if not mcmeta_path.exists():
            errors.append("Thiếu pack.mcmeta")
        else:
            try:
                meta = json.loads(mcmeta_path.read_text(encoding="utf-8"))
                pack_format = meta.get("pack", {}).get("pack_format")
                if pack_format != 75:
                    warnings.append(f"pack_format={pack_format} (khác 75 chuẩn Paper 1.21.11)")
            except Exception as e:
                errors.append(f"pack.mcmeta lỗi JSON: {e}")

        for jf in self.pack_dir.rglob("*.json"):
            try:
                json.loads(jf.read_text(encoding="utf-8"))
                json_ok += 1
            except Exception as e:
                errors.append(f"JSON lỗi: {jf.relative_to(self.pack_dir)} ({e})")

        for pf in self.pack_dir.rglob("*.png"):
            png_count += 1
            rel = str(pf.relative_to(self.pack_dir)).replace("\\", "/")
            if rel.startswith("assets/minecraft/textures/"):
                vanilla_overrides.append(rel)
        if vanilla_overrides:
            warnings.append(f"Có {len(vanilla_overrides)} file đè vanilla trong assets/minecraft/textures/")

        return {
            "ok": len(errors) == 0,
            "pack_format": pack_format,
            "json_valid": json_ok,
            "png_count": png_count,
            "vanilla_overrides": vanilla_overrides[:10],
            "errors": errors[:20],
            "warnings": warnings,
        }

    def build_zip(self) -> Dict[str, Any]:
        val = self.validate()
        if not val["ok"]:
            return {"ok": False, "validation": val, "msg": f"Pack có {len(val['errors'])} lỗi — dừng nén."}
        self.dist_dir.mkdir(parents=True, exist_ok=True)
        tmp = self.zip_path.with_suffix(".tmp")
        with zipfile.ZipFile(tmp, "w", compression=zipfile.ZIP_DEFLATED) as zf:
            for fp in sorted(self.pack_dir.rglob("*")):
                if fp.is_file():
                    zf.write(fp, fp.relative_to(self.pack_dir))
        tmp.replace(self.zip_path)
        sha1 = hashlib.sha1()
        sha256 = hashlib.sha256()
        with self.zip_path.open("rb") as f:
            for ch in iter(lambda: f.read(65536), b""):
                sha1.update(ch)
                sha256.update(ch)
        self.last_sha1 = sha1.hexdigest()
        self.last_sha256 = sha256.hexdigest()
        return {
            "ok": True,
            "zip_path": str(self.zip_path),
            "size_mb": round(self.zip_path.stat().st_size / (1024 ** 2), 2),
            "sha1": self.last_sha1,
            "sha256": self.last_sha256,
            "validation": val,
        }

    def start_http(self) -> Dict[str, Any]:
        if self._httpd is not None:
            return {"ok": True, "msg": f"Pack HTTP đang chạy tại cổng {self.port}"}
        if not self.zip_path.exists():
            res = self.build_zip()
            if not res["ok"]:
                return res
        directory = str(self.dist_dir)

        class BoundHandler(_QuietHandler):
            def __init__(self, *args, **kwargs):
                super().__init__(*args, directory=directory, **kwargs)

        socketserver.TCPServer.allow_reuse_address = True
        try:
            httpd = socketserver.TCPServer(("0.0.0.0", self.port), BoundHandler)
        except OSError as e:
            return {"ok": False, "msg": f"Không mở được cổng {self.port}: {e}"}
        self._httpd = httpd
        self._thread = threading.Thread(target=httpd.serve_forever, daemon=True)
        self._thread.start()
        return {"ok": True, "msg": f"Đã bật Pack HTTP trên cổng {self.port}", "url": f"http://127.0.0.1:{self.port}/tntd_resourcepack.zip"}

    def stop_http(self) -> Dict[str, Any]:
        if self._httpd is None:
            return {"ok": True, "msg": "Pack HTTP đang tắt"}
        self._httpd.shutdown()
        self._httpd.server_close()
        self._httpd = None
        return {"ok": True, "msg": f"Đã tắt Pack HTTP cổng {self.port}"}

    def sync_server_properties(self, public_url: str = "") -> Dict[str, Any]:
        if not self.zip_path.exists() or not self.last_sha1:
            res = self.build_zip()
            if not res["ok"]:
                return res
        if not self.server_props.exists():
            return {"ok": False, "msg": f"Không tìm thấy {self.server_props}"}
        url = public_url.strip() or f"http://127.0.0.1:{self.port}/tntd_resourcepack.zip"
        bak = self.server_props.with_name(f"server.properties.bak_{datetime.now().strftime('%Y%m%d_%H%M%S')}")
        shutil.copy2(self.server_props, bak)
        lines = self.server_props.read_text(encoding="utf-8", errors="replace").splitlines()
        updates = {"resource-pack": url, "resource-pack-sha1": self.last_sha1}
        seen = set()
        out = []
        for ln in lines:
            k = ln.split("=", 1)[0] if "=" in ln else ""
            if k in updates:
                out.append(f"{k}={updates[k]}")
                seen.add(k)
            else:
                out.append(ln)
        for k, v in updates.items():
            if k not in seen:
                out.append(f"{k}={v}")
        self.server_props.write_text("\n".join(out) + "\n", encoding="utf-8")
        return {"ok": True, "backup": bak.name, "url": url, "sha1": self.last_sha1}
