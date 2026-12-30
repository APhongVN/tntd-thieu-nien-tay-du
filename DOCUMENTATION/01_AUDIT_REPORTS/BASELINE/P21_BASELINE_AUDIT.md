# P21_BASELINE_AUDIT — THIẾU NIÊN TÂY DU · A_PhongVN
Ngày audit: 23/12/2026 · Người audit: đội kỹ thuật Cline
Mọi kết luận dưới đây có bằng chứng file/log/SHA-256 thu trực tiếp lúc audit (không tin báo cáo cũ).
Backup pre-audit: `BACKUPS\P22_PAPER_AUDIT_20261223\PRE` (343 file + `MANIFEST_SHA256.csv`).

## 1. KẾT LUẬN TỔNG QUAN
- Server Paper 1.21.11 build 133 **chạy được**: `run5.log` → `Done (31.965s)`.
- **22/22 plugin enabled** (bằng chứng: 22 dòng `Enabling` trong `logs/latest.log`).
- **0 ERROR** trong log chạy cuối; còn WARN (liệt kê §4).
- Mod/Fabric cũ **không bị đụng**: instance `1.21.11(1)`, jar P20, backup, world gốc còn nguyên.

## 2. GIẢI QUYẾT MÂU THUẪN BÁO CÁO P21/P21b (§2.2)
| Mâu thuẫn báo cáo cũ | Sự thật (bằng chứng) |
|---|---|
| Chỗ ghi "20 plugin", chỗ "22 plugin" | **22**: `[PluginInitializerManager] Initialized 22 plugins` (Paper 3 + Bukkit 19); con số 20 là lần chạy P21 đầu, chưa có BetterModel+LANBroadcaster. |
| BetterModel "đã cài/enable" ≠ chỗ khác "chưa cài" | **Đã cài + enable**: `bettermodel-3.9.0-SNAPSHOT-564-paper.jar` (SHA-256 `1DB5BA4E…`, 3,271,998 B); log `16:17:04 Enabling BetterModel v3.9.0-SNAPSHOT-564`; `plugins\BetterModel\models\` có 2 `.bbmodel`. |
| "Java mục tiêu 21" vs thực tế | **Server chạy Java 25**: `run5.log` → `Running Java 25 (25.0.4+7-LTS-189)`. `java` trên PATH = 25.0.4; JAVA_HOME = jdk-21.0.12. Java 21 vẫn có sẵn (`C:\Program Files\Java\jdk-21.0.12`). → cần GHIM path (R1). |

## 3. KIỂM KÊ 22 PLUGIN (version đọc từ plugin.yml trong jar; SHA-256 đủ trong MANIFEST)
| # | Jar | Version | api-version | Enabled | Data |
|---|---|---|---|---|---|
| 1 | AuraSkills-2.4.2.jar | 2.4.2 | 1.13 | ✅ 16:17:04 | 61 file |
| 2 | AuthMe-6.1.0-Spigot-1.21.jar | 6.1.0-b2795 | 1.21.11 | ✅ | 13 file |
| 3 | bettermodel-3.9.0-SNAPSHOT-564-paper.jar | 3.9.0-SNAPSHOT-564 | 1.21.4 | ✅ | 29 file (2 model mẫu) |
| 4 | bluemap-5.16-spigot.jar | 5.16 | 1.16 | ✅ (chưa render) | 9 file |
| 5 | CoreProtect-CE-25.0.jar | 25.0 | 1.16 | ✅ | 5 file |
| 6 | EssentialsX-2.22.1.jar | 2.22.1 | 1.13 | ✅ | 12 file |
| 7 | EssentialsXChat-2.22.1.jar | 2.22.1 | 1.13 | ✅ | — |
| 8 | GravesX-2026.4.9.3.jar | 2026.4.9.3 | 1.13 | ✅ | 163 file |
| 9 | GriefPrevention.jar | 16.18.7 | 1.21.10 | ✅ | 5 file |
| 10 | grimac-bukkit-2.3.75-71a1e59.jar | 2.3.75-71a1e59 | 1.13 | ✅ | 15 file |
| 11 | ItemEdit-4.0.2.jar | 4.0.2 | 1.21.4 | ✅ | 8 file |
| 12 | LanBroadcasterPaper-2.4.0.jar | 2.4.0 | 1.19 | ✅ (Paper plugin) | — |
| 13 | LuckPerms-Bukkit-5.5.95.jar | 5.5.95 | 1.13 | ✅ | H2 DB |
| 14 | MythicMobs-5.14.0.jar | 5.14.0-SNAPSHOT-local | 1.13 | ✅ | 19 file + tntd_skills.yml |
| 15 | PlaceholderAPI-2.12.3.jar | 2.12.3 | 1.13 | ✅ | — |
| 16 | Quests-5.3.2.jar | 5.3.2-b570 | 1.13 | ✅ | 97 file (mặc định) |
| 17 | TimberReplant-1.2.jar | 1.2 | 1.20.5 | ✅ | — |
| 18 | TntdRpgBridge-1.0.0.jar (**tự viết**) | 1.0.0 | 1.21 | ✅ | tntd_bridge_players.json |
| 19 | VaultUnlocked-2.21.1.jar | 2.21.1 | 1.13 | ✅ | — |
| 20 | veinminer-paper-2.14.1+1.21.11.jar | 2.14.1 | 1.21 | ✅ (Paper plugin) | 6 file |
| 21 | worldedit-bukkit-7.4.7-beta-01.jar | 7.4.7-beta-01 | 1.21.4 | ✅ | 149 file |
| 22 | worldguard-bukkit-7.0.17.jar | 7.0.17 | 1.21.11 | ✅ | 8 file |

## 4. WARN CÒN TỒN (run5.log + latest.log) — không phải ERROR nhưng phải biết
1. `SERVER IS RUNNING IN OFFLINE/INSECURE MODE` — `online-mode=false` (§6, rủi ro R2).
2. AuthMe: `protectInventory requires PacketEvents! Disabling` — thiếu PacketEvents bản Bukkit/Paper.
3. AuthMe: `GeoLite2-Country.mmdb` không tải được (cần MaxMind key — **không tự đăng ký** theo luật dự án). GeoIP tắt.
4. **BlueMap**: `missing important resources! accept-download: false` → **chưa render được map** (chờ chủ server đồng ý EULA trong `plugins/BlueMap/core.conf`).
5. Paper: build 133 là build mới nhất cho 1.21.11 (6 release sau stable 26.3 — 26.3 chưa hỗ trợ MC 1.21.11 → giữ nguyên).
6. Quests: Legacy Material Support warning (bình thường).
7. GravesX: cần `armor-stands.tick` cho hologram grave (xử lý khi setup).
8. Essentials: `Permissions lag notice with (LuckPermsHandler) 27.65ms` — bình thường lần đầu.

## 5. TRẠNG THÁI NỘI DUNG (cái gì CHƯA có — quan trọng)
| Hạng mục | Trạng thái thật |
|---|---|
| World | `world` 68.9 MB/96 file (seed random, sinh structure tự nhiên), nether/end chưa dùng. **Chưa build hub/5 realm/arena** — báo cáo P21 nói "có hub, 5 realm…" là **KHÔNG ĐÚNG** với server Paper (đó là map mod Fabric cũ). |
| Ops/Whitelist | `ops.json=[]`, `whitelist.json=[]` — **chưa ai là OP**. usercache: `truong12345`, `Toji` đã vào. |
| LuckPerms | H2 rỗng — **chưa tạo nhóm** default/player/helper/mod/admin/owner. |
| Quests | 97 file = **mặc định plugin, chưa nhập quest mod**. |
| MythicMobs | Chỉ `tntd_skills.yml` (3 skill cơ bản) + Example*. **Chưa 10 tướng × 4 chiêu**. |
| BetterModel | Chỉ 2 model demo (blue_wizard, demon_knight). **Chưa model tướng/NPC**. |
| TntdRpgBridge | 307 dòng, chỉ `/tuvi` + `/chontuong`; JSON 2 player `hero:""` — **nền**, chưa phải RPG hoàn chỉnh. |
| WorldGuard | **0 region** (regions.yml rỗng) — chưa bảo vệ spawn. |
| Resource pack | `RESOURCEPACKS\` **rỗng**; `require-resource-pack=false`. |
| Economy | Vault enabled nhưng **chưa có plugin kinh tế** (VaultUnlocked chỉ là bridge). |

## 6. BẢO MẬT (audit nhanh §13)
- `online-mode=false` + AuthMe + whitelist OFF + `prevent-proxy-connections=false` → **KHÔNG được mở Internet** tới khi: `online-mode=true` HOẶC whitelist+proxy protection. LAN-only thì chấp nhận được.
- `enable-rcon=false`, `management-server-enabled=false` → OK.
- `spawn-protection=0` → cần region WorldGuard (chưa có).
- Chưa có API key/AI → chưa có secret trong log.

## 7. RISK REGISTER
| # | Rủi ro | Mức | Giảm thiểu |
|---|---|---|---|
| R1 | `start.bat` gọi `java` theo PATH → đổi bản 25↔21 | Cao | Ghim absolute JDK path |
| R2 | `online-mode=false` mở Internet → ăn cắp tài khoản | Cao | LAN-only tới khi quyết định xác thực |
| R3 | Chưa backup world trước build map | Trung | Backup `BACKUPS\WORLDS` mỗi lần build |
| R4 | BetterModel SNAPSHOT dev (log tự cảnh báo) | Trung | Giữ SHA-256, đổi bản release khi có |
| R5 | RAM 16GB, tự do ~2GB lúc audit; Xmx4G + client 6G | Trung | Không nâng Xmx; theo dõi khi load test |
| R6 | WorldGuard + GriefPrevention trùng chức năng | Thấp | WG=region sự kiện, GP=claim sinh tồn |

## 8. DEPENDENCY GRAPH (rút gọn)
```
Paper 1.21.11
 ├─ VaultUnlocked ──→ (CHƯA có provider tiền!) ← cần Economy provider
 ├─ LuckPerms ──→ EssentialsChat, PlaceholderAPI, TntdRpgBridge (tương lai)
 ├─ PlaceholderAPI ← scoreboard/tab/rank sau này
 ├─ MythicMobs ⋯⋯→ (sẽ cần) BetterModel cho model 3D
 ├─ BetterModel ──→ (cần) resource pack tự sinh
 ├─ BlueMap ──→ (CHẶN) accept-download EULA
 ├─ GrimAC (độc lập)
 └─ TntdRpgBridge ──→ (sẽ cần) Vault/LuckPerms/PAPI/Quests
```

## 9. KẾ HOẠCH TIẾP THEO
1. **P22-Stabilization**: ghim Java 21 trong `start.bat`; backup world; region WorldGuard spawn; `armor-stands.tick` cho GravesX.
2. **P22-Security**: quyết định online-mode (LAN → whitelist+proxy protection); tắt GeoIP (không key).
3. **P22-Content**: nhóm LuckPerms; OP chủ server sau khi chốt online-mode; build hub/spawn bằng WorldEdit; Economy provider (tự viết module Phong, free).
4. **P22-RPG**: nhập quest mod → Quests; 10 tướng × 4 chiêu → MythicMobs + BetterModel (không BlockDisplay).
5. Client test: **NOT TESTED** (cần owner thao tác).

## 10. CAM KẾT BẢO TOÀN (§2.3)
- Không xoá: Fabric instance, mod TNTD, jar P20, world gốc, backup, source cũ.
- Đã backup cấu hình+plugin+data trước audit (343 file, SHA-256 manifest).
- Không chạy 2 Paper cùng lúc (đã kiểm `Get-Process java` = 0 tiến trình server lúc audit).
