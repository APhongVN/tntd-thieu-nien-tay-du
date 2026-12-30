# KIỂM TOÁN & KẾ HOẠCH DỌN MODPACK PRIMARY + BẢO MẬT MẠNG (`TC-161` → `TC-166`)

- **Ngày kiểm toán (read-only):** `2026-12-19`
- **Thư mục được kiểm toán:** `C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\mods`
- **Hành động đã thực hiện:** **CHỈ ĐỌC (0 file bị xóa/sửa/tắt)**. Mọi thay đổi trên Primary `mods/` và Windows Firewall đều chờ **Chủ dự án (Owner)** duyệt.

---

## 1. Danh sách mod rủi ro / trùng lặp đã xác minh SHA-256

| Nhóm ưu tiên | Tên file | Kích thước | SHA-256 | Vấn đề & Khuyến nghị |
|---|---|---:|---|---|
| **P0 — CÁCH LY NGAY** | `loader-0.19.2 (1).jar` | `3,533 B` | `87967D42ECA4CBD7A8FDE64A8BD01FE494A7896E96E10F62C178B4BE18A88D37` | File giả/lạ trùng `fabricloader` (`mmc-pack.json` đã chạy Fabric `0.19.5`). **Khuyến nghị: Cách ly (quarantine).** |
| **P0 — CÁCH LY NGAY** | `Meteor-Client-Mod-Fabric-1.21.11.jar` | `4,794,545 B` | `D4F711420ED6A096041EB8E1F012DDD59FA376B7424F4C39B45ECA41429DC74F` | Cheat/utility client không phù hợp môi trường Host/RPG công bằng. **Khuyến nghị: Cách ly (quarantine).** |
| **P0 — CÁCH LY NGAY** | `panda-anti-exploit-2.1.1_1.21.11.jar` | `306,136 B` | `86B97B34A91885CEE11D66313773C335DA56AD3764192D884CC2819A44374298` | Đã ghi nhận crash lịch sử ở đợt kiểm thử A4. **Khuyến nghị: Cách ly (quarantine).** |
| **P1 — TRÙNG CHỨC NĂNG** | `noobtrade-1.0.0.jar` | `37,964 B` | `21F979608DE2AFD24EA04763A3F036CB0AC3092B240359601960D25E16F053A1` | Chồng lấn với `trade-1.4.2+1.21.11.jar` (`738255BB...`) và hệ thống trade nội bộ TNTD. **Khuyến nghị: Giữ tối đa 1 hoặc dùng hẳn trade TNTD.** |
| **P1 — ĐÁNH GIÁ CÔ LẬP** | `trade-1.4.2+1.21.11.jar` | `3,816,194 B` | `738255BB73523F705290E98A682EE3F0403777D9E21C90A73C41EBA3422E8E68` | Chồng lấn `noobtrade` & NPC trade TNTD. **Khuyến nghị: Test cô lập trên QA trước khi chốt.** |
| **P1 — ĐÁNH GIÁ CÔ LẬP** | `tt20-0.8.3+mc1.21.11-fabric.jar` | `51,670 B` | `A70939C56FC8561B093E33A6511C93B0D09BCBB6702CAB51AAE9137E17842224` | Mod thao túng tick (`tt20`) dễ làm lệch timing skill/cooldown/boss. **Khuyến nghị: Test tắt trên QA.** |
| **P2 — KIỂM TRA NGUỒN** | `tl_skin_cape_fabric_1.21.11-1.38.jar` | `2,840,456 B` | `D4A6730F6C800E4BDC26AEC735423ADD6797D5F9B0CB4682664F8CD260464776` | Trùng/nhiễu với `skinshuffle` + `cape-provider`. **Khuyến nghị: Giữ nếu bắt buộc cần skin TLauncher; nếu không thì tắt.** |
| **P2 — KIỂM TRA NGUỒN** | `PhongAntiLog-1.0.0.jar` | `327,721 B` | `7A42A62CEE1AC69578DA99CE320CEF1B17F1A70C8AFB59A95E408449E20176D4` | Mod chống thoát combat custom; cần test tương tác với relog/cooldown TNTD trước khi giữ lâu dài. |
| **INFO — ĐÃ TẮT (`.disabled`)** | `notenoughcrashes-fabric-4.4.9+1.21.11.jar.disabled` | `604,756 B` | `59465E1B...10DAFB` | Đã tắt sẵn. |
| **INFO — ĐÃ TẮT (`.disabled`)** | `noob-guard-1.0.0 (1).jar.disabled` | `24,593 B` | `63C8C22A...DF356B8` | Đã tắt sẵn. |
| **INFO — ĐÃ TẮT (`.disabled`)** | `Noob-NBTAC-FABRIC-1.21.11-1.3.14 (4).jar.disabled` | `393,044 B` | `F3D6BD69...8C7CE` | Đã tắt sẵn. |

*(Lưu ý: `LuckPerms-Fabric-5.5.21.jar` giữ nguyên vì lệnh `/kho` của TNTD đã tránh xung đột `/lp`.)*

---

## 2. Trạng thái Windows Firewall (read-only)

| Profile | Trạng thái hiện tại | Rủi ro | Khuyến nghị cho Chủ máy |
|---|---|---|---|
| **Domain** | **`False` (OFF)** | Cao | **Tự bật lại ON** |
| **Private** | **`False` (OFF)** | Cao | **Tự bật lại ON** (chỉ mở rule Inbound cho `javaw.exe` + cổng pack Radmin) |
| **Public** | **`False` (OFF)** | Rất cao | **Tự bật lại ON** ngay cả khi không chơi game |

Lệnh PowerShell (chạy bằng **Run as Administrator** khi Owner sẵn sàng):
```powershell
Set-NetFirewallProfile -Profile Domain,Private,Public -Enabled True
New-NetFirewallRule -DisplayName "TNTD HeartPack Radmin (25599)" -Direction Inbound -Protocol TCP -LocalPort 25599 -RemoteAddress 26.0.0.0/8 -Action Allow
```

---

## 3. Cách chạy script cách ly mod (AN TOÀN — mặc định DRY-RUN)

File script: `TNTD_WORKSPACE\SCRIPTS\quarantine_risky_mods.ps1`

1. **Xem trước (không đổi file nào):**
   ```powershell
   powershell -NoProfile -ExecutionPolicy Bypass -File "C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\SCRIPTS\quarantine_risky_mods.ps1"
   ```
2. **Chỉ cách ly nhóm P0 trên QA profile trước (`TNTD_MapMoi_20261217`):**
   ```powershell
   powershell -NoProfile -ExecutionPolicy Bypass -File "C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\SCRIPTS\quarantine_risky_mods.ps1" -Apply
   ```
3. **Sau khi QA ổn và Owner duyệt mới chạy cho Primary (`1.21.11(1)`):**
   - Truyền `-TargetModsDir "C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\mods" -Apply` (script **chuyển** file sang thư mục backup kèm `MANIFEST_SHA256.txt`, **không xóa vĩnh viễn**).
