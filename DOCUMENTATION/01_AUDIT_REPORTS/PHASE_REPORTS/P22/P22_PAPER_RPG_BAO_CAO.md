# P22 — THIẾU NIÊN TÂY DU · A_PhongVN — PAPER RPG FULL PASS
Ngày: 23/12/2026 · Tác giả: đội kỹ thuật Cline · Trạng thái: **ĐANG TRIỂN KHAI (P0-P4 xong)**

## 0. BẰNG CHỨNG TỔNG HỢP (verified)
| Kiểm tra | Kết quả | Bằng chứng |
|---|---|---|
| Paper boot | `Done (34.626s)` | `run8.log` `[18:29:54]` |
| Plugin enabled | **23** (3 Paper + 20 Bukkit) | `run8.log`: `Server Plugins (23)`; `plugins` command qua RCON |
| ERROR trong boot | **0** | `run8.log` grep `ERROR` = 0 |
| MythicMobs skills | **43** (40 của TNTD + 3 Example) | `run8.log`: `Loaded 43 skills.`; `mm skills info TNTD_…` tìm thấy ID |
| PhongCore | enabled, Vault=true LuckPerms=true | `PhongCore enabled - tac gia A_PhongVN \| Vault=true LuckPerms=true` |
| TntdRpgBridge | v1.1.0, 10 tướng, 9 bậc | `run8.log`: `Bật — 10 tướng, 9 bậc tu vi.` |
| BlueMap | WebServer started port 8100 | `run8.log` `[18:34:26] WebServer bound … port 8100` |
| Region spawn | `tntd_spawn` x-40..40 y60..200 z-40..40, flags pvp deny, mob-spawning deny, invincible allow | `plugins\WorldGuard\worlds\world\regions.yml` |
| LuckPerms | 6 nhóm weight 0/10/20/30/40/50 + inheritance + permissions | `plugins\LuckPerms\p22_perms.json.json.gz` (export thật) |
| Player roles | truong12345=owner, Toji=admin, minhnhatdeptri=player | `p22_users.json.json.gz` |
| Spawn | `setworldspawn 0 142 0` | log RCON `Set the world spawn point to 0, 142, 0` |
| Chat format | `format` + `group-formats` cho 6 nhóm, tiền tố `[TNTD]` | `plugins\Essentials\config.yml` dòng 1004, 1018-1024 |

## 1. P0 — AUDIT BASELINE (chi tiết đầy đủ tại `P21_BASELINE_AUDIT.md`)
- 22 plugin baseline (toàn bộ verify `Enabling` từ `latest.log`), giờ **23** (thêm PhongCore).
- Mâu thuẫn báo cáo cũ đã giải quyết: **22 plugin** (không phải 20); **BetterModel đã cài+enable** (SHA-256 `1DB5BA4E…`, 3,271,998 B); server chạy **Java 25.0.4** (không phải 21) — BetterModel được biên dịch cho Java 25 (class v69) nên **BẮT BUỘC Java 25**.
- World chưa build hub/realm (world 68.9 MB là seed sinh tự nhiên). ops/whitelist rỗng. LuckPerms rỗng. Quests mặc định. WorldGuard 0 region. RESOURCEPACKS rỗng. Chưa có provider kinh tế ngoài Essentials.
- Backup pre-audit: `BACKUPS\P22_PAPER_AUDIT_20261223\PRE` (343 file + `MANIFEST_SHA256.csv`). Backup world trước build: `BACKUPS\WORLDS\P22_PRE_BUILD_20261223\world` (68.9 MB, 96 file).

## 2. LỖI THẬT ĐÃ TÌM & SỬA
| # | Lỗi | Bằng chứng | Cách sửa | Kiểm chứng |
|---|---|---|---|---|
| 1 | `start.bat` gọi `java` theo PATH → bản 25/21 lẫn lộn | `run5.log`: `Running Java 25`; JAVA_HOME=21 | Ghim `C:\Program Files\Java\jdk-25.0.4\bin\java.exe` trong `start.bat` (kèm ghi chú vì sao không phải 21) | Test javac 21 → `UnsupportedClassVersionError … class file version 69.0`; Java 25 → `Plugin is loaded` |
| 2 | BlueMap chưa render (thiếu EULA) | `run5.log`: `missing important resources! accept-download: false` | `plugins\BlueMap\core.conf`: `accept-download: true` (backup `.p22bak`) | `run8.log`: `Resources loaded.` + `WebServer started` port 8100 |
| 3 | WorldGuard chưa bảo vệ spawn | `regions.yml` rỗng | Tạo region `tntd_spawn` (0,0, world) + 6 flag | `regions.yml` đã ghi flags; log RCON `Region flag pvp set on 'tntd_spawn' to 'DENY'` |
| 4 | LuckPerms chưa có nhóm & hierarchy | H2 rỗng | 6 nhóm + weight + inheritance + perms | export JSON `p22_perms.json.json.gz` |
| 5 | `PARTICLERAIN` không hợp lệ → Warning | `run7.log`: `Failed to load custom mechanic EFFECT:PARTICLERAIN` | Đổi sang `particles{…}` trong `skills_data_2.txt` | reload `mm reload`: `Loaded 43 skills` không còn Warning |
| 6 | Chưa có tiền ban đầu | `starting-balance: 0` | Đặt `starting-balance: 100` | `plugins\Essentials\config.yml` dòng 855 |
| 7 | Chat mặc định không có prefix/brand | `format: '<{DISPLAYNAME}> {MESSAGE}'` | `[TNTD]` format + 6 group-formats | `config.yml` dòng 1004/1018-1024 |
| 8 | Chưa có lệnh chiêu thức | chỉ có `/tuvi`, `/chontuong` | Thêm `/chieu [1-4]` + `HeroSkills` + `SkillCast` (mana+cooldown+castSkill) | jar v1.1.0 load: `Bật — 10 tướng, 9 bậc tu vi.`; MythicMobs nạp 40 skill |

## 3. ĐÃ TRIỂN KHAI THẬT (code + cấu hình)
### 3.1 PhongCore 1.0.0 (self-written, author A_PhongVN)
- Nguồn: `SERVER_PAPER\phong\plugin\PhongCore\` -> jar `plugins\PhongCore-1.0.0.jar` (15,065 B, SHA-256 `8728D2D3EF70B0D1...`).
- Chức năng: MessageService ([TNTD]), scoreboard bên phải (brand, tên, nhóm LuckPerms, số dư Vault), tab header/footer, chat format, `/tntd` (status/actions/reload), `/hoso`, `ActionRegistry` (2 action: `server.status`, `world.list`) - nền cho BotAdmin AI.
- Verify: `tntd status` -> `Vault=true | LuckPerms=true | Nguoi choi: N` (RCON).

### 3.2 TntdRpgBridge 1.1.0 (nâng cấp từ 1.0.0)
- File mới: `HeroSkills.java` (bảng 10 tướng x 4 chiêu), `SkillCast.java` (cooldown + Linh Khí + gọi MythicMobs).
- Lệnh mới: `/chieu` (xem bộ chiêu + Linh Khí), `/chieu 1..4` (thi triển).
- API dùng: `MythicBukkit.inst().getAPIHelper().castSkill(Entity, String)` (javap verify), gọi qua reflection.
- Backup: `TntdRpgBridge-1.0.0.jar.retired_v100`, `TntdRpgBridgePlugin.java.bak_v100`.

### 3.3 40 skill MythicMobs (10 tướng x 4)
- Nguồn: `SERVER_PAPER\phong\content\skills_data_1.txt`, `skills_data_2.txt` (40 dòng, 6 cột).
- Generator: `SERVER_PAPER\phong\gen_skills.ps1` -> `plugins\MythicMobs\skills\tntd_skills.yml` (320 dòng).
- Chỉ dùng: effect:particles/particlesphere/particletornado, effect:sound, potion, ignite, heal, throw -> KHÔNG BlockDisplay (grep chỉ thấy trong comment).
- Verify: `mm skills info TNTD_TonNgoKhong_KimCoBong` -> `Skill ID: 79235213`; `TNTD_HangMa_DaiHoaThieuThien` -> `7964721`; `TNTD_TamTang_PhatQuangDoThe` -> `71904629058`.

### 3.4 LuckPerms (6 nhóm)
| Nhóm | weight | Cha | Quyền chính |
|---|---|---|---|
| default | 0 | - | (nền) |
| player | 10 | default | - |
| helper | 20 | player | essentials.mute/vanish/socialspy/kick |
| moderator | 30 | helper | grim.alerts, grim.verbose, coreprotect.inspect, essentials.tempban/jail |
| admin | 40 | moderator | essentials.*, worldedit.*, worldguard.*, coreprotect.*, mythicmobs.admin, bettermodel.* |
| owner | 50 | admin | `*`, luckperms.* |

### 3.5 WorldGuard + spawn
- `tntd_spawn`: cuboid (-40,60,-40)->(40,200,40), flags: pvp deny, mob-spawning deny, item-drop deny, invincible allow, deny-message, greeting, farewell (thương hiệu TNTD + A_PhongVN).
- `setworldspawn 0 142 0` (verify trong log RCON).

### 3.6 Chat / MOTD / Tab
- Essentials chat: `&6[&eTNTD&6] &7[{GROUP}] &f{NICKNAME}&7: &f{MESSAGE}`, group-formats riêng cho default/player/helper/moderator/admin/owner.
- `plugins\Essentials\motd.txt`: 4 dòng tiếng Việt có thương hiệu. `server.properties motd` đã đổi.
- Tab: PhongCore cập nhật header/footer mỗi 2s; TntdRpgBridge đặt tên tab theo bậc tu vi.

## 4. VIỆC CHƯA XONG - TRUNG THỰC (ghi rõ, không tô hồng)
| Hạng mục | Trạng thái | Ghi chú |
|---|---|---|
| Click-test in-game (client thật) | **NOT TESTED** | Không chạy được Minecraft client trong phiên; cần owner vào thử `/tntd`, `/hoso`, `/tuvi`, `/chontuong`, `/chieu 1` |
| `/chieu` end-to-end với player | CHƯA | chỉ test được đường console (bị chặn "Lệnh dùng cho người chơi" - đúng thiết kế); cần player thật |
| Build world hub/5 realm/arena | CHƯA | world hiện là seed tự nhiên; đã backup trước khi build |
| NPC A_PhongVN | CHƯA | chưa spawn; cần BetterModel model + MythicMobs NPC |
| Resource pack | CHƯA | `RESOURCEPACKS\` rỗng |
| Quests (nhập quest mod) | CHƯA | 97 file vẫn mặc định plugin |
| Boss | CHƯA | chưa có mob/boss MythicMobs |
| Economy phiên bản đầy đủ | MỘT PHẦN | dùng EssentialsX qua Vault (verify class `VaultEconomyProvider` + log `Vault Compatibility Layer`); chưa có tiền tệ cao cấp, chưa bật economy-log |
| Crafting nhiều nguyên liệu (PhongCraft) | CHƯA | chưa code |
| PhongEnchant | CHƯA | chưa code |
| RTP chunk-safe | CHƯA | chưa code |
| BotHelper / BotAdmin AI | CHƯA | ActionRegistry nền đã có; chưa Gemini provider |
| Website + dashboard | CHƯA | mới có BlueMap web 8100 |
| Plugin catalog 100 / AI backlog 100 / Idea bank 1000 | CHƯA | chưa viết (quá lớn cho phiên này) |
| Anti-crash / ClearLag / AntiLog | CHƯA | chưa code module |
| RCON bảo mật | **ĐANG MỞ 0.0.0.0:25575** | bật tạm để tự động hoá; PHẢI TẮT trước khi mở Internet |
| online-mode=false | GIỮ NGUYÊN | LAN-only; chưa mở Internet |

## 5. BẢNG TICK PLUGIN - CÓ NÊN THÊM KHÔNG
| Plugin | Trạng thái | Vì sao | Đề xuất |
|---|---|---|---|
| **PhongCore** (self) | đã cài | lõi thương hiệu, message/scoreboard/action | GIỮ |
| **TntdRpgBridge** (self) | nâng 1.1.0 | 10 tướng x 4 chiêu + tu vi | GIỮ |
| **BetterModel** | enable | model 3D, KHÔNG BlockDisplay | GIỮ (dev build, đổi release khi có) |
| **MythicMobs** | 43 skill | 40 chiêu tướng + mob sau này | GIỮ |
| **LuckPerms** | 6 nhóm | phân quyền chuẩn | GIỮ |
| **Vault** | có | cầu nối kinh tế/quyền | GIỮ |
| **EssentialsX + Chat** | có | kinh tế duy nhất + chat | GIỮ |
| **WorldEdit/WorldGuard** | 1 region | build + bảo vệ spawn | GIỮ |
| **CoreProtect** | có | audit block | GIỮ |
| **GriefPrevention** | có | claim sinh tồn | GIỮ |
| **AuraSkills** | có | 6 skill RPG, tương thích mod | GIỮ |
| **GrimAC** | có | anti-cheat chính | GIỮ |
| **Quests** | mặc định | sẽ nhập quest mod | GIỮ |
| **PlaceholderAPI** | có | scoreboard/tab/rank | GIỮ |
| **Veinminer / TimberReplant** | có | sinh tồn | GIỮ |
| **GravesX** | có | giữ đồ khi chết | GIỮ |
| **BlueMap** | đã bật EULA | bản đồ web 8100 | GIỮ |
| **AuthMe** | có | xác thực offline-mode | GIỮ |
| **ItemEdit** | có | sửa item admin | GIỮ |
| **LANBroadcaster** | có | LAN auto-broadcast | GIỮ |
| ItemsAdder/Nexo | KHÔNG cài | trả phí | KHÔNG |
| Citizens | đề xuất | NPC đẹp hơn Villager; miễn phí | CÂN NHẮC |
| DiscordSRV | đề xuất | cầu chat Discord; miễn phí | CÂN NHẮC |
| Simple Voice Chat | KHÔNG | cần client mod | KHÔNG |
| mcMMO | KHÔNG | trùng AuraSkills | KHÔNG |
| Dynmap | KHÔNG | chưa có bản 1.21.11; BlueMap thay | KHÔNG |

## 6. BẢO MẬT - CẦN LÀM TRƯỚC KHI MỞ INTERNET
1. RCON tạm mở 0.0.0.0:25575: TẮT khi không cần bằng `enable-rcon=false` + khởi động lại.
2. `online-mode=false` + whitelist tắt + `prevent-proxy-connections=false` -> CHỈ LAN. Muốn mở Internet: bật whitelist hoặc `online-mode=true`.
3. `spawn-protection=0` -> đã bù bằng WorldGuard region; vẫn nên đặt 16.
4. Cấm cấp `*` cho ai ngoài owner; owner = `truong12345` (xác minh trong `p22_users.json.json.gz`).

## 7. FILE ĐÃ TẠO/SỬA TRONG P22
- `SERVER_PAPER\phong\plugin\PhongCore\` (4 file src + plugin.yml + config.yml + build jar)
- `SERVER_PAPER\phong\content\skills_data_1.txt`, `skills_data_2.txt`, `gen_skills.ps1`
- `SERVER_PAPER\src\main\java\vn\tntd\bridge\HeroSkills.java`, `SkillCast.java`, `TntdRpgBridgePlugin.java` (sửa)
- `SERVER_PAPER\build\server_plugin.yml` (thêm lệnh `chieu`)
- `SCRIPTS\paper_console.ps1`, `SCRIPTS\rcon.ps1`, `SCRIPTS\lp_dump.ps1`
- `SERVER_PAPER\plugins\MythicMobs\skills\tntd_skills.yml` (40 skill)
- `SERVER_PAPER\plugins\Essentials\config.yml` (+`.p22bak`), `motd.txt`
- `SERVER_PAPER\plugins\BlueMap\core.conf` (+`.p22bak`)
- `SERVER_PAPER\server.properties` (+`.p22bak`, `.p22bak2`)
- `SERVER_PAPER\start.bat`
- `plugins\PhongCore-1.0.0.jar`, `plugins\TntdRpgBridge-1.1.0.jar`
- `plugins\WorldGuard\worlds\world\regions.yml` (tntd_spawn)

## 8. BƯỚC TIẾP THEO (P23) - đã chốt thứ tự
1. Tắt RCON sau khi xong tự động hoá; `spawn-protection=16`.
2. Build hub/A_PhongVN NPC statue + model BetterModel; WorldGuard regions cho từng khu.
3. Nhập quest mod -> Quests; tạo 4 daily/weekly.
4. PhongCraft (bàn chế tạo 27+ nguyên liệu, chống dup), PhongEnchant, PhongRTP (chunk-safe).
5. Resource pack (blockbench model + GUI) + kiểm tra client thật.
6. BotHelper/BotAdmin + Gemini provider (key do owner cấp; chưa có key).
7. Plugin catalog 100, AI backlog 100, Idea bank 1000 (viết tài liệu).
8. Client test + load test 10-30 người (staging).

## 9. TRẠNG THÁI CUỐI (run9.log — sau khi áp dụng cấu hình bảo mật)
| Kiểm tra | Kết quả | Bằng chứng |
|---|---|---|
| Boot | `Done (83.225s)` | `run9.log` `[18:43:17]` |
| ERROR | 0 | grep `ERROR` = 0 |
| MythicMobs | `Loaded 43 skills` | `run9.log` `[18:42:40]` |
| PhongCore | `enabled - tac gia A_PhongVN \| Vault=true LuckPerms=true` | `run9.log` `[18:42:43]` |
| BlueMap | `Loaded!` + WebServer port 8100 | `run9.log` `[18:43:54]` |
| **RCON** | **ĐÃ TẮT** (`enable-rcon=false`) | port listen chỉ còn `25565` + `8100`; KHÔNG còn 25575 |
| spawn-protection | 16 | `server.properties` |

**Chú ý:** RCON tắt → các script `SCRIPTS\rcon.ps1` sẽ không dùng được nữa cho tới khi bật lại
(`enable-rcon=true` + restart) hoặc dùng console trực tiếp (chạy `start.bat` rồi gõ lệnh).

**Trạng thái server hiện tại:** đang chạy (java PID 23036), chờ người chơi vào.
