# TNTD Control Hub — Kiến Trúc Public & Hướng Dẫn Triển Khai

## 1. Sơ Đồ Kiến Trúc Tổng Thể

```mermaid
flowchart TB
    subgraph Client["Thiết bị quản trị (1 App duy nhất)"]
        WEB["Web/PWA (HTTPS — PC / Mobile)"]
        TAURI["Desktop App (Tauri v2 / Edge App Mode)"]
    end

    subgraph Edge["Bảo mật biên"]
        CF["Cloudflare Tunnel (cloudflared)"]
        AUTH["JWT + 2FA/TOTP + RBAC (Owner/Dev/Mod/Viewer)"]
        VAULT["Vault AES-256-GCM (.vault/secrets.gcm)"]
    end

    subgraph Hub["TNTD Control Hub (FastAPI + WSS)"]
        API["REST API + Audit Log"]
        WS["WebSocket /ws/live"]
        NET["Network Hub (PaperMC v3 / Modrinth / GitHub)"]
        AI["AI Admin (Multi-provider + Model Discovery)"]
        PACK["Pack Host (HTTP 8126 / pack_format 75)"]
    end

    subgraph Nodes["Node Agents"]
        WIN["Local PC Windows 11\nBuild Gradle 9.4 · Java 25 · Storage Guard"]
        VPS["VPS Linux / Windows\nPublic Paper 1.21.11 (25565)"]
    end

    subgraph External["Hệ sinh thái ngoài"]
        GH["GitHub: APhongVN/tntd-thieu-nien-tay-du"]
        DC["Discord Bot Gateway & Webhook"]
        R2["Cloudflare R2 / S3 / Google Drive"]
    end

    WEB --> CF
    TAURI --> CF
    CF --> AUTH --> API
    CF --> WS
    API --> VAULT
    API <--> WIN
    API <--> VPS
    WS <--> WIN
    WS <--> VPS
    NET <--> GH
    API <--> DC
    WIN --> R2
    VPS --> R2
    PACK --> R2
```

## 2. Triển Khai Trên Windows 11 Local

```powershell
cd C:\Users\ASUS\Desktop\TNTD_APP
python -m pip install -r requirements.txt
# Chạy Hub nền (hoặc bấm đúp shortcut ngoài OneDrive\Máy tính\TNTD Control Hub.lnk)
C:\Python315\python.exe -m uvicorn hub.app:app --host 127.0.0.1 --port 8180
```

Đóng gói Desktop bằng Tauri v2 (khi máy cài Rust/Cargo):
```powershell
npm i -g @tauri-apps/cli
cd C:\Users\ASUS\Desktop\TNTD_APP
tauri build
```

## 3. Triển Khai Trên VPS Linux + Cloudflare Tunnel (Public An Toàn)

1. Cài Python 3.11+ & Java 25 trên VPS.
2. Cài `Node Agent` chạy nền bằng `systemd`:
   ```ini
   [Unit]
   Description=TNTD Node Agent
   After=network.target
   [Service]
   WorkingDirectory=/opt/tntd-app
   Environment="TNTD_WORKSPACE=/opt/tntd-workspace"
   ExecStart=/usr/bin/python3 agent/node_agent.py --node-id vps-public --interval 3
   Restart=always
   [Install]
   WantedBy=multi-user.target
   ```
3. Mở Cloudflare Tunnel (không mở trần cổng `8180` ra Internet):
   ```yaml
   # /etc/cloudflared/config.yml
   tunnel: <TUNNEL_ID>
   ingress:
     - hostname: hub.thieunientaydu.vn
       service: http://127.0.0.1:8180
     - hostname: pack.thieunientaydu.vn
       service: http://127.0.0.1:8126
     - service: http_status:404
   ```
4. Bật **Cloudflare Access** (Email OTP / Zero Trust) ở lớp biên kết hợp **2FA/TOTP** + **RBAC** của Hub.
5. Vào `Settings → Secrets` dán `DISCORD_BOT_TOKEN`, `DISCORD_WEBHOOK_URL`, `GITHUB_TOKEN`, `AI_API_KEY`, `NODE_AGENT_TOKEN` — mã hóa bằng AES-256-GCM, không lưu plaintext trong code/repo.
