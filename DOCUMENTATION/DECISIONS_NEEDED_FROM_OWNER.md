# QUYẾT ĐỊNH CẦN CHỦ DỰ ÁN PHÊ DUYỆT (DECISIONS_NEEDED_FROM_OWNER) — D1..D12

> Cập nhật V2: 2026-12-26 00:36 UTC+7 (sau phiên test thực tế 22:36–22:57 ngày 2026-12-25 → điểm sản phẩm thật **`1/100` REJECTED**).
> Dung lượng thật sau dọn dẹp PC: **C: ~27.80 GB trống** / 274.46 GB; **E: ~23.23 GB trống** / 200.88 GB.
> Staging cô lập: `STAGING\P27_TEST_READY\` — cổng **25578** (query 25578), BlueMap **8124**, rcon off, command-block off, difficulty normal.
> Hồ sơ Overhaul V2 liên quan: `19_MASTER_OVERHAUL_SPEC_V2.md` → `23_OVERHAUL_V2_EXECUTION_ROADMAP.md`.

## D1 — Chốt UUID Owner chính thức (`truong12345` vs `A_PhongVN`) — ISSUE-011 [A/B]
- (A) **A_PhongVN** duy nhất (khuyến nghị: Zero-OP + `/elevate` + 2FA).
- (B) `truong12345` duy nhất; hoặc (C) gộp 2 UUID về `A_PhongVN` (giữ `truong12345` làm backup).
- Rủi ro: sai owner → mất quyền admin hoặc lộ quyền cho tài khoản cũ. (IDEA-0121, 0122, 0137, 0972)

## D2 — Giải phóng/migrate ổ C: (16.98 GB trống) — ISSUE-013 [A/B]
- (A) Chuyển `BACKUPS` + `ARCHIVE_20261220` + `STAGING` (~6 GB) sang E: (khuyến nghị) — hoặc chuyển tối thiểu `BACKUPS`+`ARCHIVE`.
- (B) Giữ nguyên, chỉ xóa bản cũ. (IDEA-0003, 0202, 0208, 0991)

## D3 — Hosting đích [A/B/C]
- (A) Local LAN + Radmin/WireGuard; (B) Oracle Cloud Always Free (SG); (C) VPS trả phí.

## D4 — Thay map cũ + gỡ datapack `mcs` lỗi bằng Map Đông Phương miễn phí có license [A/B/C]
- (A) **Khuyến nghị V2:** Gỡ datapack `mcs` vỡ trên 1.21.11, tải & import map Đông Phương miễn phí (Pohorek *Fantasy Chinese Lobby*, Modrinth *Chinese Flying Island Tower* / *Blue Orchid*, SasakaBone *Chinese Pagoda 1.21+*, *Asian Sanctum*) vào `world_hub` + 5 world/đảo riêng qua `Multiverse-Core` (ghi tác giả + license vào `ASSET_LICENSE_LEDGER.csv`).
- (B) Chỉ tải tạm 1 map lobby `world_hub` trước, các đảo giữ world tạm.
- (C) Tự xây mới hoàn toàn (tốn thời gian, rủi ro vẫn thẩm mỹ kém).

## D5 — Thay thế plugin nền tảng bằng bộ plugin chuẩn MIỄN PHÍ (không crack) [A/B]
- (A) **Khuyến nghị V2:** Gỡ `PhongNpc` lỗi (`NpcGui.java:47` crash + 13 Alex slim) → **`FancyNpcs` + `SkinsRestorer` + `FancyHolograms`**; cài đủ bộ miễn phí: **`TAB`** (NEZNAMY), **`EconomyShopGUI`** (shop/sell/worth, chặn `tntd:*`), **`Auction House`** (ElaineQheart, GPL-3.0), **`SuperEnchants`** hoặc **`Custom Enchants`** (TimCA MIT), **`PacketEvents`** (sửa cảnh báo AuthMe), **`BetonQuest`** (thay `Quests 5.3.2`), **`Multiverse-Core`**, **`DeluxeMenus`** + **`NegativeSpaceFont`**, **`MiniMOTD`**, **`Chunky`**, **`DiscordSRV`**; giữ & Việt hóa **`AuraSkills 2.4.2`** đã cài.
- (B) Chỉ cài nhóm tối thiểu trước (`TAB`, `FancyNpcs`, `SkinsRestorer`, `EconomyShopGUI`, `Auction House`, `PacketEvents`).
- (C) Giữ tự chế hiện tại (không khuyến nghị — đã bị chủ chấm `1/100`).

## D6 — Xử lý tiến trình `javaw.exe` PID 27248 (treo từ 23/12, CommandLine trống, không LISTEN port) [A/B]
- (A) Cho phép kiểm tra/đóng nếu xác định là tiến trình cũ của TNTD; (B) Để nguyên. **Chưa đụng tới.**

## D7 — Cho phép bật staging 25578 chạy 20 bước test trong game [A/B]
- (A) YES ngay khi chủ về (theo `STAGING\P27_TEST_READY\RUN_TEST_INSTRUCTIONS.md`); (B) Chưa bật.

## D8 — Xác nhận sửa file nguồn `SERVER_PAPER\src\main\java\vn\tntd\guard\*.java` + `SERVER_PAPER\build\guard_res\plugin.yml` (S15: lockdown PreLogin, bỏ BOM, api 1.21) [A/B]
- (A) Giữ thay đổi (rebuild JAR PhongGuard khi deploy); (B) Hoàn tác từ `BACKUPS\P24_M1M2_20261225-001756\PRE\src\main\java\vn\tntd\guard\`.
- Ghi chú: chưa đụng JAR production (`PhongGuard-2.0.0.jar` SHA-256 `9FB00051…9881` khớp `PLUGIN_LOCKFILE.csv`), chưa đụng DB/world.

## D9 — Cung cấp API key Gemini thật để chạy golden 50 câu + red-team online [A/B]
- (A) Đặt biến môi trường `GEMINI_API_KEY` trên máy (KHÔNG dán trong chat) rồi báo đã xong; (B) Chưa có key — giữ FAQ fallback + offline `ai_redteam.py`.

## D10 — Thứ tự ưu tiên kế tiếp sau Chặng 4 [A/B]
- (A) Test 20 bước staging + ảnh client 1.21.11 + benchmark 30 bot `spark` (khuyến nghị — đây là điều kiện mở khóa điểm).
- (B) Tiếp tục viết thêm tính năng P1 (CraftStationGui runtime, SettingsService, AI runtime…).

## D11 — Phê duyệt triển khai Overhaul V2 & Gate A ngay trong staging [A/B/C] *(ƯU TIÊN CAO NHẤT)*
- (A) **Duyệt toàn bộ (khuyến nghị):** Cho phép sửa code Gate A (`NpcGui.java:47,49`, `TextStyle.keepAccentedUnchanged=true`, `NpcService` màu legacy / gỡ `PhongNpc`→`FancyNpcs`), sửa `server.properties` (`resource-pack` nạp thật `tntd_pack_full.zip`) + `PhongOps/config.yml`, gỡ datapack `mcs`, viết `ComboCastListener` + `VfxService` 5 tầng, đổi lệnh người chơi sang tiếng Anh (giữ `/tntd`) + GUI 54 ô + Craft 3 tầng, cài bộ plugin miễn phí chuẩn và tải map Đông Phương miễn phí vào staging.
- (B) Chỉ làm Gate A (sửa lỗi crash/NPC/chữ/Pack + cài `TAB`/`FancyNpcs`/`SkinsRestorer`/`PacketEvents`) trước, chờ chủ kiểm tra rồi mới sang map/GUI/Skills.
- (C) Chỉ sửa ngay 3 lỗi crash: `NpcGui.java:47,49` + `TextStyle.keepAccentedUnchanged=true` + bật `resource-pack` trong `server.properties`.

## D12 — Tên miền website thật & bộ Rank chuẩn [A/B]
- (A) **Khuyến nghị V2:** Bỏ hoàn toàn URL giả `Www.ThieuNienTayDu.vn` khỏi TAB/scoreboard tới khi có tên miền thật; chốt 6 rank `owner / admin / mod / builder / vip / default` (nhãn `[ᴏᴡɴᴇʀ]`... hoặc bitmap badge `[CHỦ]`, `[QUẢN TRỊ]`... khi có Resource Pack).
- (B) Chủ cung cấp tên miền/Discord thật để điền Footer & MOTD.

## Các mục đã ghi nhận nhưng không cần chủ quyết (đã xử lý)
- Lỗi `EnemiesInRadius` MythicMobs 5.14 → đã hoàn tác `@PlayersInRadius`; Chặng 4 xác nhận targeter hợp lệ `@EntitiesNearby{r=N;target=monsters}`.
- Sửa `FIXED_TESTED_UNIT = 10` trong `17_REAUDIT_PROGRESS_REPORT.md`.
- 2026-12-26: `TAB/config.yml` staging đã thay bản nháp cũ (có `&6&l`, `───────`, URL giả) bằng mẫu V2 sạch (vẫn chờ tải `TAB.jar`).
- 2026-12-26: Điểm sản phẩm thực tế bị hạ từ `72.0/100` (backend) về **`1/100` REJECTED** sau phiên playtest `22:36–22:57`.
- 2026-12-26 Gate B: `DiscordSRV 1.30.6` đã tải (Modrinth, GPL-3.0-or-later) nhưng **tắt tạm** `.disabled_no_token` vì thiếu `Discord bot token` (chờ chủ cung cấp qua biến môi trường/secret — không ghi vào file). Chủ cần quyết định giữ `PhongNpc` (đã vá 13 skin classic nhưng chưa xác nhận client) hay chuyển sang `FancyNpcs` 13 NPC (D11). Map Đông Phương dùng datapack structure MIT `mcs` + `panda_temple` + nền tự dựng (CC0) do không map nguyên khối nào có license mở rõ ràng; nếu chủ muốn tải `Pohorek Fantasy Chinese Lobby` cần chủ tự tải/duyệt giấy phép tại trang PlanetMinecraft (máy bị HTTP 403) rồi đặt file vào `STAGING\P27_TEST_READY\_downloads_v2\` để import Multiverse.
- 2026-12-26 Gate C/D (code/config/asset xong, **chờ chủ playtest trực tiếp**): (1) 40 kỹ năng đã có click-combo `R-R-R`/`R-L-R`/`R-L-L`/`R-R-L` + `Shift+F`/phím 1-4 (bật trong `/settings`), Mana 80(+8/bậc) + hồi 4(+0.5/bậc)/s + đánh thường +4 Mana, `ComboHudTask`, `SkillSpecs` 40/40, VFX 5 tầng (`VfxService` mới, ≤120 hạt/cast, ≤2 display/cast, 1 ticker 2 tick), telegraph Ult 0.6–0.9s, chống friendly-fire (chỉ đánh `Monster`/boss, 0 sát thương lên người chơi). (2) 10 vũ khí 3D `.bbmodel` (`tntd_wpn_*`) + 5 boss `.bbmodel` (`tntd_boss_*`) + 6 âm thanh CC0 `.ogg` (`assets/tntd/sounds/skill/*.ogg`), Resource Pack 265 entries SHA-1 `a44f99d2347a619eb09d10c91d5c02ab40167f74`, ledger ghi CC0/original. (3) Boss: spawn qua MythicMobs (`HonTheMaVuong_Boss`...) + BetterModel gắn tracker, telegraph mặt đất gây damage thật, First-Kill + Top DPS SQLite schema v10, `/boss` GUI 54 ô. (4) BetonQuest gói `tntd_hoi1` (10 chính nối tiếp + 10 hằng ngày + hội thoại `hub_huongdan_hoi1`, 28 Actions/36 Conditions/25 Objectives/53 Journal)` + nút bắt đầu/reset trong `/quests`; **lưu ý:** 10 nhiệm vụ ngày cần chủ bấm nút "Làm mới" hoặc qua lối vào cõi để reset (chưa có cron tự động); chạy thật *trong client* + ảnh/clip 40/40 chiêu + 5 boss 3D + 24 phù chú vẫn chờ chủ nghiệm thu. (5) `/ah sell` đã thu thêm phí đăng 1% qua Vault (AuctionHouse giữ thuế bán 5%); **cần chủ xác nhận** có muốn giữ `PhongNpc` hay chuyển hẳn `FancyNpcs`, và có cấp `Discord bot token` qua biến môi trường để bật DiscordSRV.

- 2026-12-26 Gate E (**BLOCKED_OWNER_PREREQUISITES**, điểm vẫn `1/100`, không công bố 95–100/100): chưa có ảnh/clip client `1.21.11` + xác nhận Gate A–D; chưa có phép chạy benchmark 20–30 bot (`D7`/`D10` chưa trả lời); RAM trống ~2.05 GB trong khi 2 client PrismLauncher của chủ đang chạy (PID 20848, 22616 — không kill) nên cần đóng bớt để ≥ 4 GB hoặc chủ duyệt mức RAM hiện có; chưa có harness 20–30 bot; `white-list=false` (0/30 ngày Beta). **Đã PASS:** Restore Drill trên bản sao staging cô lập (15.71s, 547 file, 0 mismatch, `integrity_check=ok`) và `EconomyFuzzer10kTest` + 7 bộ kiểm an toàn offline. **Chưa làm do thiếu quyết định chủ:** Security Gate `D1` (owner UUID, 2FA/BCrypt, rcon off/secrets ACL), `D8`, `D9` (AI key thật), `D12` (domain/rank), BlueMap HTTPS/WAF, backup offsite 3-2-1. Chủ cần: (1) playtest + gửi ảnh/clip Gate A–D; (2) quyết D1–D12; (3) cho phép mở cửa sổ console trực tiếp chạy benchmark 20–30 bot + `spark` 4–8h + test 2 client trade/market/friendly-fire; (4) duyệt whitelist Beta 30 ngày + offsite 3-2-1 + HTTPS/WAF; (5) chủ kiểm định/re-audit độc lập để tự chốt điểm. Chi tiết: `13_REPORTS\P35_V2_GATE_E_READINESS_AND_BLOCKERS_20261226.md`, `QA\P35_GATE_E_BENCHMARK_RUNBOOK.md`, `QA\P35_GATE_E_READINESS.json`, `QA\P35_RESTORE_DRILL_RESULT.json`.
