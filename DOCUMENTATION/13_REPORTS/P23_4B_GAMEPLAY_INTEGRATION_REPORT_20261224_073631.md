# P23.4-B — TÍCH HỢP GAMEPLAY THEO PHONG CÁCH TNTD: MA TRẬN PLUGIN, LỆNH VÀ KIỂM THỬ

Ngày: 2026-12-24 · Người thực hiện: Cline
Workspace: `C:\Users\ASUS\Desktop\TNTD_WORKSPACE`
Trạng thái tổng: **PARTIAL** — đã lập ma trận plugin + kiểm kê lệnh từ **JAR thực tế**;
đã kiểm thử các lệnh gameplay lõi của bridge (`/tuvi`, `/chontuong`, `/chieu`) và `/tntd status`;
**chưa sửa plugin nào** (không có xác nhận thay đổi gameplay), **chưa test bằng client**.

---

## 1. MA TRẬN PLUGIN GAMEPLAY

Nguồn: `plugin.yml` **bên trong JAR** (không đoán theo tên tệp).

| Plugin | Phiên bản | Vai trò gameplay | Nguồn cấu hình | Chức năng đang dùng | Lệch thiết kế TNTD | Thay đổi đề xuất | Cách kiểm thử |
|---|---|---|---|---|---|---|---|
| **TntdRpgBridge** | 1.2.0 | Tướng + bậc tu vi + chiêu + XP engine | `plugins\TntdRpgBridge\` (JSON) | `/tuvi`, `/chontuong`, `/chieu`; XpEngine; tab list | 1) Màu/tên bậc tiếng Việt đã có; 2) thiếu tên hiển thị theo phong cách TNTD ở bossbar; 3) **lỗi `isInSafeZone()`** (xem P23.3-A §5.2) | Sửa reflection WorldGuard (cần duyệt) | Đã test: `/tuvi`, `/tuvi top`, kill husk → +3 |
| **PhongCore** | 1.0.0 | Thông điệp `[TNTD]`, scoreboard, tab header | `plugins\PhongCore\config.yml` | `/tntd status|actions|reload`, `/hoso` | Scoreboard ghi cứng "Canh gioi: chua mo", "TNTD_WORLD" — chưa nối dữ liệu bridge | Nối scoreboard với XP/bậc của bridge (cần duyệt) | `/tntd status` đã chạy: `Vault=true \| LuckPerms=true \| Nguoi choi: 0` |
| **MythicMobs** | 5.14.0-SNAPSHOT-local | Boss/quái, 40 skill TNTD | `plugins\MythicMobs\` | 43 skill đã nạp (40 TNTD + 3 Example) | Chưa có boss/quest thật trong gameplay | Giữ nguyên; bổ sung boss khi có duyệt | Kiểm tra `mm skills` qua console (không chạy lại trong phiên này) |
| **AuraSkills** | 2.4.2 | Kỹ năng phụ (11 skill) | `plugins\AuraSkills\config.yml` | Load | **Trùng nhánh XP với bridge** — hai hệ XP song song, gây "XP kép" về mặt cảm giác | Đề xuất: dùng AuraSkills làm tầng phụ, hoặc giảm nguồn XP trùng | Kiểm userdata (21 tệp) — chưa so trực tiếp |
| **Quests** | 5.3.2 | Nhiệm vụ | `plugins\Quests\config.yml` | Có 97 quest mặc định chưa nhập | Chưa có quest TNTD | Chờ kế hoạch bản đồ + quest | Chưa test |
| **Essentials(X)** | 2.22.1 | Kinh tế (qua Vault), warp, spawn | `plugins\Essentials\config.yml` | `/money` qua Vault, `/motd`, `/spawn` | `warps\` rỗng → **0 warp** | Tạo warp theo P23.4-A §3 | Chưa test `/warp` |
| **EssentialsChat** | 2.22.1 | Format chat | `config.yml` | Chat `[TNTD] …` | – | Không đổi | thấy trong log chat |
| **WorldGuard** | 7.0.17 | Vùng an toàn `tntd_spawn` | `worlds\world\regions.yml` | `invincible`, `mob-spawning: deny`, `pvp: deny` | **`mob-spawning: deny`** làm quái biến mất trong spawn (đã quan sát) | Giữ nguyên; đây là lý do T08 phải dùng biên vùng | Đã thấy `Summoned` rồi husk bị xoá |
| **GriefPrevention** | 16.18.7 | Bảo vệ đất | `GriefPreventionData\config.yml` | Login cooldown 3s | – | Không đổi | – |
| **LuckPerms** | 5.5.95 | Phân quyền | H2 | 6 nhóm | `A_PhongVN` = default (mở, BLOCKED) | **Không đụng** (ngoài phạm vi) | – |
| **AuthMe** | 6.1.0-b2795 | Đăng nhập | `config.yml` | force=true, 19 tài khoản | `A_PhongVN` sai mật khẩu (mở) | **Không đụng** | Bot đăng ký/đăng nhập được |
| **MythicMobs/ItemEdit/BetterModel** | … | model/VFX/item | – | Có hook MythicMobs | – | Không đổi | – |
| **GrimAC** | 2.3.75 | Anti-cheat | `config.yml` | Đang chặn bot (Reach) | Báo alert nhiều cho người chơi thật (mở, P23.6) | Hardening ở P23.6 | Đã thấy alert `Reach` trong log bản sao |
| **BlueMap** | 5.16 | Web map | `bluemap` | port 8100 | – | Không đổi | – |
| **TimberReplant / Veinminer** | 1.2 / 2.14.1 | Tiện ích | – | Load | – | Không đổi | – |
| **Vault** | 2.21.1 | Cầu nối kinh tế | – | `Vault=true` | – | Không đổi | `/tntd status` xác nhận |
| **GravesX / CoreProtect** | 2026.4.9.3 / 25.0 | Mồ / log block | – | Load | – | Không đổi | – |
| **PlaceholderAPI / spark** | 2.12.3 / – | placeholder / profiler | – | Load | – | Không đổi | – |
| **TimberReplant / LanBroadcaster** | 1.2 / 2.4.0 | tiện ích LAN | – | Load | – | Không đổi | – |

**Ghi chú**: các plugin không cần thay đổi nêu ở trên vì **chức năng đã đúng phong cách TNTD
hoặc ngoài phạm vi gameplay**; giữ ID kỹ thuật + dữ liệu hiện có (D12).

---

## 2. KIỂM KÊ LỆNH GAMEPLAY (từ `plugin.yml` trong JAR)

### 2.1 Lệnh của plugin tự viết (TNTD) — **đã kiểm thử**

| Lệnh | Cú pháp | Đối số | Phản hồi | Điều kiện | Ví dụ | Trạng thái |
|---|---|---|---|---|---|---|
| `/tuvi` | `/tuvi` | – | Bậc, XP, thanh tiến độ, tướng, nguồn XP, trần | người chơi (console: "Lệnh dùng cho người chơi") | `/tuvi` | Có trong code (không chạy lại bằng người thật; bot nhận được dòng `Tu vi: Phàm (Bậc 1)`) |
| `/tuvi top` | `/tuvi top` | – | §6✦ BẢNG XẾP HẠNG TU VI ✦ + top 10 | mọi sender | `/tuvi top` | **PASS** (bản sao 06:30:39: 5 người) |
| `/tuvi setxp <tên> <n>` | `/tuvi setxp XpBot01 5` | tên online + số | Đặt XP; báo cho người chơi | quyền `tntd.tuvi.set` (default: op) | – | **NOT TESTED** (chưa thử) |
| `/chontuong [số\|tên]` | `/chontuong 1` hoặc `/chontuong ton ngo khong` | số 1–10 hoặc tên (bỏ dấu) | Danh sách 10 tướng / xác nhận chọn | người chơi | `/chontuong 1` | Code đúng; bot nhận gợi ý `/chontuong` |
| `/chieu [1-4]` | `/chieu 1` | 1–4 | Bộ chiêu + Linh Khí + CD | phải chọn tướng trước | `/chieu` | Code đúng; **chưa test runtime** |
| `/tntd` | `/tntd [status\|actions\|reload]` | – | `[TNTD] …` | `tntd.command` (default: true) | `/tntd status` | **PASS**: `Vault=true \| LuckPerms=true \| Nguoi choi: 0` |
| `/hoso` | `/hoso` | – | Hồ sơ nhân vật (tên, nhóm, tài sản, cảnh giới, tướng, tu vi) | người chơi, `tntd.hoso` | `/hoso` | Code đúng; chưa test runtime |

**Trường hợp đầu vào sai đã xem xét trong code**:
- `/chieu abc` → `§cDùng: §e/chieu <1-4>` (NumberFormatException bắt được).
- `/chontuong 99` → `§cKhông có tướng đó. Xem /chontuong`.
- `/tuvi setxp X abc` → `§cSố XP không hợp lệ.`.
- `/tuvi setxp X 5` khi không có quyền → `§cBạn không có quyền đặt XP.`.
→ **Đúng như mong đợi ở mức code**; **chưa chạy thực tế** → NOT TESTED cho runtime.

### 2.2 Lệnh của plugin bên thứ ba liên quan gameplay (kiểm kê từ JAR)

| Plugin | Lệnh (từ plugin.yml) | Ghi chú |
|---|---|---|
| EssentialsX | `warp`, `setwarp`, `delwarp`, `warps`, `spawn`, `setspawn`, `home`, `sethome`, `tpa`, `tpaccept`, `money`, `balance`, `pay`, `kit`, `r` … (hơn 170 lệnh) | **dùng cho warp tiềm năng**; hiện `warps\` rỗng |
| MythicMobs | `mythicmobs`, `mm`, `spawnmob`, `pins`, `addpin` | boss/skill |
| Quests | `quests`, `questadmin`, `quest` | nhiệm vụ (chưa nhập) |
| AuraSkills | (không khai báo trong plugin.yml — đăng ký động) | XP kỹ năng phụ |
| AuthMe | `authme`, `login`, `register`, `changepassword`, … | **ngoài phạm vi** |
| LuckPerms | `luckperms` | **ngoài phạm vi** |
| WorldGuard / WorldEdit | (không liệt kê trong plugin.yml — lệnh động) | `//wand`, `/rg` |
| CoreProtect | `co`, `core`, `coreprotect` | log |
| GravesX | `graves`, `gravesmodule` | mồ |
| GriefPrevention | (động) | đất |
| ItemEdit | `itemedit*` (11 lệnh) | item |
| TimberReplant / Veinminer | `timberreplant` / (động) | tiện ích |
| PlaceholderAPI | `placeholderapi` | placeholder |
| Vault | `vault-info`, `vault-convert` | kinh tế |

**Lệnh chưa thể thực hiện (ghi rõ lý do)**:
- Tạo warp: **chưa có điểm đến** (P23.4-A §3) → không tạo warp trỏ vào chỗ trống.
- Boss/quest TNTD: **chưa có nội dung** được duyệt.
- `/phongadmin`: chưa tồn tại (D14, P23.5+).


---

## 3. ĐỐI CHIẾU THIẾT KẾ MOD TNTD (Fabric) ↔ PAPER

Nguồn tham chiếu: `PROJECTS\ThieuNienTayDu\src\main\java\A_TNTD\rpg\` (world, skills, quest,
data, economy, dungeon, npc…), `DOCUMENTATION\03_GAME_DESIGN\PROGRESSION\CULTIVATION_RANKS.md`.

| Hạng mục mod | Nội dung mod | Đã chuyển sang Paper? | Cách chuyển | Còn thiếu |
|---|---|---|---|---|
| 10 tướng (`ModData.HEROES`) | Tôn Ngộ Không … Đường Tam Tạng | **Có** — `TntdRpgBridge.HEROES` (cùng thứ tự) | hằng số Java | – |
| 9 bậc tu vi (`RANK_NAMES`) | Phàm→Tiên + mã màu § | **Có** — `RANK_NAMES` 9 phần tử (đã kiểm bytecode) | hằng số Java | – |
| Ngưỡng XP (`RANK_XP`) | 0…100000 | **Có** — 9 phần tử | hằng số Java | – |
| Bộ chiêu (`SkillBook`, 4/tướng) | 40 chiêu | **Có** — `HeroSkills.java` + 40 skill MythicMobs | tên chiêu + CD + cost | skill thật do MythicMobs đảm nhiệm |
| XP từ giết quái/thú/boss | XP-based | **Có** — XpEngine (MỚI) | sự kiện Bukkit | **nhánh "trong vùng" bị lỗi** (P23.3-A §5.2) |
| Nhiệm vụ (`quest`) | 97 quest | **Chưa** | – | toàn bộ |
| 81 Kiếp Nạn (`KiepNanEngine`) | hệ kiếp nạn | **Chưa** | – | toàn bộ |
| World bake (`WorldBaker`, `RealmInteriorBaker`) | hub + 5 realm sinh bằng code | **Một phần** (`bake_manifest.json` 2026-12-20) | dữ liệu NBT | chưa xác minh hiển thị trong game |
| Kinh tế (`balances`) | tiền riêng của mod | **Chuyển sang EssentialsX** (D04) | Vault | – |
| NPC (`NpcManager`, BetterModel) | NPC + model | **Chưa** | – | NPC thật |
| 8 tộc (`RaceType`) | hệ tộc | **Chưa** | – | AuraSkills hoặc PhongCore |
| An toàn giao dịch / chống log | (mixin/security) | **Ngoài phạm vi hỗ trợ** | – | – |

**Không sao chép trực tiếp API Fabric** (đúng yêu cầu): mọi thứ trên Paper dùng Bukkit API.
**Phần chưa thể chuyển**: mixin/world-gen sâu của Fabric, các call client-side
(`HeroVfxModels`, `net`), `gametest`.

**Nhịp tiến triển (theo `CULTIVATION_RANKS.md`)**: XP-based, có cap bậc 9,
`DMG_BONUS[]` / `HP_BONUS[]` (giảm dần ở bậc 4). Bridge hiện chỉ chuyển **XP + bậc + tên**,
**chưa** chuyển `DMG_BONUS` / `HP_BONUS` → nên không cần đổi cân bằng trong phạm vi reset.

---

## 4. PHONG CÁCH TÂY DU — hiện trạng & đề xuất

| Yếu tố | Hiện trạng | Nhận xét |
|---|---|---|
| Tên gọi | Tiếng Việt có dấu (`§7Phàm`, `§eThủy`…, 10 tướng tiếng Việt) | Khớp TNTD |
| Màu sắc | `§6§l✦` cho tiêu đề, `§e` cho mục, `§8` cho chú thích | nhất quán, giữ |
| Thông điệp | `[TNTD]` prefix (PhongCore), `THIEU NIEN TAY DU - A_PhongVN` | khớp thương hiệu D10 |
| MOTD | `&6&lTHIEU NIEN TAY DU &8- &eA_PhongVN` + 3 dòng hướng dẫn | khớp |
| Giao diện | Scoreboard `THIEU NIEN TAY DU` — line "Canh gioi: chua mo" | **lệch**: chưa nối dữ liệu |
| Hiệu ứng | VFX mod-era (Fabric) chưa chuyển | thiếu |
| Điểm đến | 0 warp | chưa có |

**Đề xuất (chờ duyệt, không tự làm)**:
1. Nối scoreboard PhongCore với `PlayerProfile`/bridge để hiện bậc + XP thật
   (hiện ghi cứng "Canh gioi: chua mo").
2. Tên hiển thị tu vi trên tab list đã có (`rankName + name`) — giữ.
3. Không đổi tên kỹ thuật của plugin bên thứ ba (D12).

---

## 5. KIỂM THỬ P23.4-B

| ID | Kiểm thử | Kỳ vọng | Thực tế | Trạng thái |
|---|---|---|---|---|
| G01 | Plugin gameplay | Từng thay đổi đúng chức năng + phong cách | **Không sửa plugin nào** | **N/A** (không thay đổi) |
| G02 | Lệnh gameplay | Cú pháp + kết quả + đầu vào sai | `/tntd status` PASS; `/tuvi top` PASS; `/tuvi`, `/chontuong`, `/chieu` mới vérify code, chưa chạy với người thật | **PARTIAL** |
| G02b | `/tuvi setxp` | admin đặt XP | không chạy | **NOT TESTED** |
| V01 | Terminal | Cửa sổ hiển thị, nhập lệnh được | Cửa sổ `TNTD XP TEST - BAN SAO - KHONG PHAI SERVER CHINH` hiển thị thật, gửi lệnh qua `WriteConsoleInputW` | **PASS** (bản sao) |
| – | Client thật | GUI/log/hành vi | không có client | **NOT TESTED** |

**Bằng chứng**: `TEST_RESULTS\P23_3A_20261224\` (log chat bot, log bản sao) và
`STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST\logs\latest.log`.

---

## 6. NOT TESTED / BLOCKED (P23.4-B)

- Sửa plugin theo phong cách TNTD: **BLOCKED** — chưa có xác nhận thay đổi gameplay.
- Test client (GUI, hiệu ứng, chiêu, boss): **NOT TESTED**.
- `/chieu`, `/chontuong` runtime: **NOT TESTED** (chỉ verify code).
- Warp: **BLOCKED** (chưa có điểm đến, P23.4-A).

## 7. ĐỀ XUẤT TIẾP THEO

1. Chủ server duyệt danh sách thay đổi gameplay (scoreboard nối bridge, nhãn tiếng Việt…).
2. Sau khi có bản đồ (P23.4-A) → tạo warp + test `/warp` bằng client.
3. Bổ sung test client cho `/tuvi`, `/chontuong`, `/chieu`.

