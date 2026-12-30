# P23.3b — DI CHUYỂN WORKSPACE RA DESKTOP + DỌN TỆP THỪA

Ngày: 2026-12-23 · Người thực hiện: Cline (theo yêu cầu chủ server A_PhongVN)
Loại: vận hành (ops) — **không sửa gameplay, không reset dữ liệu người chơi**

## 1. Yêu cầu

"Đưa thư mục dự án ra màn hình chính, di chuyển qua, dọn dẹp tệp thừa không quan trọng đi."

Quyết định của chủ server (đã hỏi trước khi làm): **`C:\Users\ASUS\Desktop`** (Desktop LOCAL,
KHÔNG sync OneDrive).

## 2. Hiện trạng trước khi làm

| Hạng mục | Giá trị |
|---|---|
| Đường dẫn cũ | `C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE` |
| Kích thước | 64.301 tệp / 5.529.269.346 byte (5,15 GB) |
| Server | **đã tắt** (không có tiến trình java; port 25565/8100 không nghe) |
| Desktop thật của máy | `C:\Users\ASUS\OneDrive\Máy tính` (OneDrive Personal — redirect) |
| Desktop local | `C:\Users\ASUS\Desktop` (gần như trống) |
| Ổ C trống | 30,15 GB |
| Đường dẫn dài nhất | 363 ký tự (ARCHIVE_20261220 → loom-cache) |
| Reparse point trong workspace | 0 |

### Vì sao không đưa vào `OneDrive\Máy tính`

Desktop đang bị Windows redirect sang OneDrive (tài khoản `thanhphongdo08@gmail.com`).
Workspace 5,15 GB trong khi OneDrive đã dùng 1,51 GB → có nguy cơ vượt quota và làm
**ngưng sync toàn bộ Desktop**. Chủ server đã chọn Desktop local.

Bù lại: đã tạo shortcut `TNTD_WORKSPACE.lnk` trên Desktop hiển thị thật
(`C:\Users\ASUS\OneDrive\Máy tính\TNTD_WORKSPACE.lnk`, trỏ tới
`C:\Users\ASUS\Desktop\TNTD_WORKSPACE`) để vẫn thấy trên màn hình chính.

## 3. Việc đã làm

| # | Việc | Kết quả |
|---|---|---|
| 1 | Kiểm tra khóa file (rename test) | OK — không tiến trình nào giữ workspace |
| 2 | Move sang `C:\Users\ASUS\Desktop\TNTD_WORKSPACE` | **xong**, cùng ổ C: nên là rename tức thời |
| 3 | Đối chiếu toàn vẹn sau move | **64.301 tệp / 5.529.269.346 byte — khớp tuyệt đối trước/sau** |
| 4 | Tìm chỗ hard-code đường dẫn cũ | 102 tệp / 1.345 dòng |
| 5 | Sửa đường dẫn trong **script đang sống** | 7 tệp (`SCRIPTS\paper_console.ps1`, `SCRIPTS\lp_dump.ps1`, `SCRIPTS\probe_mod_command_overlap.ps1`, `SCRIPTS\cleanup_archive_20261220.ps1`, `SERVER_PAPER\phong\gen_skills.ps1`, `PROJECTS\ThieuNienTayDu\p3_count_tests.ps1`, `PROJECTS\ThieuNienTayDu\p4_audit_cmds.ps1`) |
| 6 | Sửa 2 script P23.3 tự tạo (`p23_3_inspect_dbs.py`, `p23_3_scan_player_data.py`) | xong |
| 7 | Sửa `paper_console.ps1` dùng **Java 21 → Java 25** | xong (bắt buộc: BetterModel class v69) |
| 8 | Sửa lỗi BOM UTF-8 ghi vào lệnh console ĐẦU TIÊN | xong (xem §5) |
| 9 | Tạo shortcut trên Desktop hiển thị thật | `TNTD_WORKSPACE.lnk` |
| 10 | Dọn tệp thừa (có manifest SHA-256) | **9.122 tệp / 824,23 MB** |
| 11 | Chuyển 220 log rời của project mod vào `LOGS\legacy_mod_root_logs` | xong (KHÔNG xóa) |
| 12 | Boot kiểm chứng sau khi move + dọn | 4 lần, tất cả `Done`, exit code 0 |

**KHÔNG sửa** 13 tài liệu lịch sử trong `DOCUMENTATION\01_AUDIT_REPORTS\PHASE_REPORTS\P20\`
và 78 log — đó là bằng chứng quá khứ, giữ nguyên đường dẫn cũ (đúng nguyên tắc audit trail).

## 4. Dọn tệp thừa

Chỉ xóa **artifact phái sinh, tái tạo được**. Không đụng world / plugin jar / config /
BACKUPS / DOCUMENTATION / TEST_RESULTS / RELEASES / STAGING / ARCHIVE.

| Loại | Tệp | Dung lượng |
|---|---|---|
| `PROJECTS\ThieuNienTayDu\build` (Gradle output mod-era) | 7.971 | 355,0 MB |
| `PROJECTS\ThieuNienTayDu\.gradle` (Gradle cache) | 170 | 160,7 MB |
| `PROJECTS\ThieuNienTayDu\wrapper\dists` (Gradle dist đã tải) | 958 | 233,7 MB |
| `SERVER_PAPER\plugins\.paper-remapped` (Paper tự remap lại) | 19 | 74,8 MB |
| `__pycache__` trong TEST_RESULTS | 4 | 0,0 MB |
| **TỔNG** | **9.122** | **824,23 MB** |

Đã kiểm chứng `.paper-remapped` **tự sinh lại 19 tệp** sau khi boot (không ảnh hưởng gì).

Manifest đầy đủ (đường dẫn + loại + byte + SHA-256 từng tệp):
`BACKUPS\P23_3B_WORKSPACE_MOVE_20261223\CLEANUP\MANIFEST_DELETED_20261223-232758.csv`
(9.122 dòng, 1.760.160 byte, SHA-256 `B9B05523483DFD83A217F991057BEC6C4CF0512AF60468C26F6799FE936B5CDA`)


## 5. Hai lỗi phát hiện & sửa trong lúc kiểm chứng

### 5.1 `paper_console.ps1` ghim Java 21

`$Java = 'C:\Program Files\Java\jdk-21.0.12\bin\java.exe'` — sai so với yêu cầu dự án
(BetterModel 3.9.0-SNAPSHOT-564 biên dịch class v69 → **bắt buộc Java 25**; `start.bat`
đã ghim Java 25 từ P22 nhưng `paper_console.ps1` thì chưa).
→ đã sửa thành `C:\Program Files\Java\jdk-25.0.4\bin\java.exe`.

### 5.2 BOM UTF-8 làm hỏng lệnh console ĐẦU TIÊN

`StandardInput` của .NET Framework ghi BOM UTF-8 vào lần ghi đầu tiên →
lệnh `tuvi top` thành `\uFEFFtuvi top` → `Unknown or incomplete command`.
Bằng chứng log: `[23:39:29 INFO]: Unknown or incomplete command` + `﻿tuvi top<--[HERE]`.
(Windows PowerShell 5.1 **không** có `ProcessStartInfo.StandardInputEncoding`, nên không
thể sửa bằng cách đó — đã thử và PS báo `The property 'StandardInputEncoding' cannot be found`.)
→ đã sửa: ghi 1 dòng trống trước khi gửi lệnh thật để "xả" BOM.
Sau khi sửa: `/tuvi top` **chạy đúng**, trả về bảng xếp hạng.

## 6. Kiểm chứng sau khi move + dọn

| Hạng mục | Kết quả | Bằng chứng |
|---|---|---|
| Boot | **PASS** — `Done (25.376s)`, exit code 0 | `SCRIPTS\logs\paper_console_p23_3_bootverify3_20261223-234320.log` |
| Boot (lần 1, sau khi xóa `.paper-remapped`) | PASS — `Done (31.098s)`, exit 0 | `SCRIPTS\logs\paper_console_p23_3b_bootverify2_20261223-233029.log` |
| Plugin load | **23 plugin** (3 Paper + 20 Bukkit) | cùng log |
| TntdRpgBridge | **1.2.0** enabled, `Bật — 10 tướng, 9 bậc tu vi.` | cùng log |
| XpEngine | đăng ký, hoạt động (xem §7) | `tntd_bridge_players.json` |
| `/tuvi top` | **PASS** — in bảng xếp hạng thật | `[23:43:48] #1 A_PhongVN — Phàm (9 XP)` … |
| GriefPrevention `LoginCooldownSeconds` | **3** (giữ nguyên) | `GriefPreventionData\config.yml` |
| World region | 16 tệp / 66,0 MB — còn nguyên | `SERVER_PAPER\world\region` |
| `world\playerdata` | 34 tệp — còn nguyên | |
| BlueMap | 1.417 tệp / 175,4 MB còn nguyên; web bind 8100 khi boot | log |
| Đường dẫn cũ còn tồn tại? | **Không** (`Test-Path` = False) | |
| Ổ C trống | 30,15 GB → sau dọn 30,94 GB (+0,79 GB) | `Get-PSDrive C` |

### Cảnh báo ghi nhận (không do việc này gây ra)

Ổ C trống đo lại lúc 23:55 là **18,66 GB** (giảm ~12 GB so với 30,94 GB lúc 23:28).
Nguyên nhân **không phải** do move/dọn (move cùng ổ = rename, dọn chỉ giải phóng thêm).
Cần chủ server kiểm tra tiến trình khác đang ghi đĩa.

## 7. Phát hiện trong lúc kiểm chứng — có người chơi thật đã vào và XP > 0

Trong lúc tôi làm việc (20:32 → 21:35), chủ server đã bật server lại và có người chơi thật
vào (`run12.log`): `zuong13`, `casaungusi`, `Phonghehe1234`, `Hirokata_`, `hehehe`, `A_PhongVN`.

`plugins\TntdRpgBridge\tntd_bridge_players.json` **hiện có XP > 0** — lần đầu tiên từ trước tới nay:

| Người chơi | XP |
|---|---|
| A_PhongVN | 9 |
| hehehe | 8 |
| zuong13 | 3 |
| Phonghehe1234 | 2 |
| Hirokata_ | 1 |

`/tuvi top` đọc đúng các số này. **Nhưng chưa đủ để gọi XP runtime = PASS** (xem §8).

`usercache.json` giờ có **22 tên** (thêm 4 người mới: `zuong13`, `casaungusi`, `Phonghehe1234`, `hehehe`).
`AuthMe\authme.db` có **19 tài khoản** (thêm `zuong13`, `hirokata_`, `hehehe`).

## 8. Trạng thái XP runtime — trung thực

**PARTIAL — có bằng chứng XP tăng, nhưng KHÔNG đủ tiêu chuẩn "TESTED" của P23.3.**

Cái đã có:
- Người chơi thật vào server ngoài vùng an toàn (toạ độ `-7.5,142,-7.5` … `-63,…`).
- `tntd_bridge_players.json` có XP > 0 (nhiều người, nhiều mức khác nhau → không phải 1 lần cộng lỗi).
- `/tuvi top` hiển thị đúng các giá trị đó.

Cái chưa có (vì vậy chưa gọi TESTED):
- **Không có dòng log nào chứng minh nguồn XP** (XpEngine không log). XP 9 / 8 / 3 / 2 / 1
  khớp với nguồn "vận động" (`+1` mỗi 30s, trần 40/giờ) nhưng **cũng có thể** là giết thú `+1`.
  → chưa phân biệt được.
- `world\stats\<uuid>.json` của các người chơi có XP đều **`minecraft:killed` = rỗng / 0**
  → **không có bằng chứng giết quái**. `7ed53dd4` (hehehe) chết 1 lần (`deaths: 1`, `damage_taken: 1940`).
- Vậy **chưa xác nhận được nhánh "giết quái → cộng XP"** của XpEngine.

Đề nghị để đóng dứt điểm: thêm 1 dòng log vào `XpEngine.addXp` (nguồn + số XP + tổng),
rồi cho 1 người giết 1 con zombie ngoài `tntd_spawn` và đối chiếu log.

## 9. Phát hiện khác — QUYỀN OWNER (cần chủ server quyết định)

Kiểm tra trực tiếp qua LuckPerms (không đoán):

```
[LP] > User Info: a_phongvn
[LP] - UUID: 8c43efd2-3a09-39bc-877e-2293485f9c3f
[LP] - Parent Groups:
[LP]     > default
[LP]     Primary Group: default
```

→ **`A_PhongVN` hiện là nhóm `default`, KHÔNG phải OWNER.**

Nhóm `owner` (weight 50, kế thừa `admin`) tồn tại nhưng **không có A_PhongVN**.
Bản export P22 (`p22_users.json.json.gz`) ghi `e1cc315e…` (= `truong12345`) = owner,
`aac75684…` (= `Toji`) = admin, `631791fd…` (= `minhnhatdeptri`) = player.
`ops.json` = `[]` (trống).

**Việc này tôi KHÔNG tự sửa** — P23.3 yêu cầu xác minh, không suy đoán UUID owner.
Nếu `A_PhongVN` phải là OWNER thì cần 1 lệnh trong console server:
`lp user A_PhongVN parent add owner` — chờ chủ server xác nhận.

### Ghi nhận thêm: `A_PhongVN` từng bị AuthMe chặn đăng nhập

`run12.log` 21:13–21:35: `A_PhongVN` bị **`Wrong password!`** 4 lần; trước đó 20:33:41
`A_PhongVN registered 26.246.145.51` (AuthMe có tài khoản `a_phongvn`, regdate 1798032821396).
→ Mật khẩu đăng nhập nhập không khớp lần đăng ký 20:33.
**Không tự reset** (đây là dữ liệu tài khoản, không thuộc phạm vi "tệp thừa").

## 10. Tệp đã tạo / sửa

Tạo mới:
- `SCRIPTS\p23_3_scan_player_data.py` (quét UUID người chơi — P23.3)
- `SCRIPTS\p23_3_inspect_dbs.py` (đọc SQLite AuthMe/WorldGuard/GrimAC — read-only)
- `SCRIPTS\p23_3_find_old_paths.py` (tìm đường dẫn cũ)
- `SCRIPTS\p23_3b_fix_old_paths.py` (sửa đường dẫn cũ)
- `SCRIPTS\p23_3b_cleanup.py` (dọn tệp thừa, có manifest SHA-256)
- `SCRIPTS\p23_3_boot_verify.ps1`, `SCRIPTS\p23_3b_lp_verify.ps1` (kiểm chứng boot + LuckPerms)
- `BACKUPS\P23_3B_WORKSPACE_MOVE_20261223\PRE\*` (7 script gốc trước khi sửa)
- `BACKUPS\P23_3B_WORKSPACE_MOVE_20261223\CLEANUP\MANIFEST_DELETED_20261223-232758.csv`
- `BACKUPS\P23_3B_WORKSPACE_MOVE_20261223\CLEANUP\CLEANUP_SUMMARY_20261223-232758.txt`
- `LOGS\legacy_mod_root_logs\` (220 log chuyển từ root project mod)
- Báo cáo này + `DOCUMENTATION\00_PROJECT_CONTROL\P23_3B_HANDOVER_STATUS.md`

Sửa:
- 7 script (đường dẫn) + 2 script P23.3 (đường dẫn)
- `SCRIPTS\paper_console.ps1`: Java 21→25, xả BOM trước lệnh console đầu

## 11. SHA-256 artifact quan trọng

| Tệp | SHA-256 |
|---|---|
| `...\CLEANUP\MANIFEST_DELETED_20261223-232758.csv` | `B9B05523483DFD83A217F991057BEC6C4CF0512AF60468C26F6799FE936B5CDA` |
| `...\CLEANUP\CLEANUP_SUMMARY_20261223-232758.txt` | `043A3FB99DF89493D0A43E7661B98C5DEC768A26BF87DDF62EDEF7157AF8A6D6` |
| `SCRIPTS\paper_console.ps1` | `CD15AF0AF735C1A1B0BFECCEC89DC001FEA818210988712E837038B1D00FF393` |
| `SCRIPTS\p23_3b_cleanup.py` | `09AFDF21A9082160456C5FC34AFFAADA3481B7A1EACA079F8493C06F22E7574B` |
| `SCRIPTS\p23_3b_fix_old_paths.py` | `ADB1C957D4B1FF01C1149E5726DBCDE30CA4223AE8D56BE0F7FDE56C428F4D98` |
| `SCRIPTS\p23_3_scan_player_data.py` | `2347B44B96B1B8FD3613436B98EE2CD7560746B84704DE1ABBBA149DAE6889B2` |
| `SCRIPTS\p23_3_inspect_dbs.py` | `4E2D278BAAEDDB91A2D1497727DBA10E0D67760AB4531D23E372CA4B5BAC3969` |
| `...\OneDrive\Máy tính\TNTD_WORKSPACE.lnk` | `89D7394E86B77D6A3DE46EEB5BDBD6AD1FDF46EE98A54462C5AA4917CC3191B6` |

## 12. Rollback

Move là `rename` cùng ổ → đảo lại được bất cứ lúc nào (server đang tắt):

```powershell
Move-Item -LiteralPath 'C:\Users\ASUS\Desktop\TNTD_WORKSPACE' `
          -Destination 'C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE'
```

Nếu rollback về đường dẫn cũ thì phải sửa lại đường dẫn trong 7 script + 2 script P23.3
(chạy `p23_3b_fix_old_paths.py` theo chiều ngược lại: NEW → OLD).

Phần đã xóa (824 MB) **không rollback được** — nhưng toàn bộ là artifact tái tạo được:
gradle tự build lại, Paper tự remap lại (đã kiểm chứng 19 tệp sinh lại sau boot).

## 13. Bàn giao

Trạng thái IMPLEMENTED / VERIFIED / TESTED / NOT TESTED / BLOCKED:
`DOCUMENTATION\00_PROJECT_CONTROL\P23_3B_HANDOVER_STATUS.md`.

