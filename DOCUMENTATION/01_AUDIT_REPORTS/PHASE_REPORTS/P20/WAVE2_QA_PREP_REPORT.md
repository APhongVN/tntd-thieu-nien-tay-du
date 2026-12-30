# WAVE 2 QA PREP REPORT — Thiếu Niên Tây Du (`TNTD_MapMoi_20261217` + `TNTD_WORLD_V2_STAGING`)

- **Ngày thực hiện:** `2026-12-19`
- **Trạng thái tiến trình Minecraft/Java lúc chạy:** Không có `java`/`javaw` đang chạy.

## 1. Bảo toàn Baseline & Backup

| Hạng mục | Đường dẫn | Kích thước / Số file | SHA-256 | Trạng thái |
|---|---|---:|---|---|
| **Primary Baseline JAR (P13)** | `1.21.11(1)\minecraft\mods\ThieuNienTayDu-1.0.0.jar` | `797,597 B` | `38A6EAE4653030F82E4D3EB1B812A65CC1C16776EFAF739251DF60B06256A661` | **KHÔNG BỊ SỬA** |
| **World gốc (`TNTD_RADMIN_WORLD`)** | `1.21.11(1)\minecraft\saves\TNTD_RADMIN_WORLD` | `63` files / `30,884,245 B` (`level.dat`: `3,088 B`, `mtime: 2026-12-16T12:31:10.6139794+07:00`) | `level.dat`: `27D7D5FC88A32B4A95812BC858F7BAA84DC485D34B45523844E584B17C5F8959` | **KHÔNG BỊ SỬA** |
| **Backup JAR QA cũ (P4-rc1)** | `TNTD_WORKSPACE\BACKUPS\QA_PRE_WAVE2_20261219-175300\ThieuNienTayDu-1.0.0-p4-rc1.jar` | `848,915 B` | `683FFA22499FBE167B5C4AB44DA31E78C16C85E63D8EF1497D7146C527E99905` | Verified |

## 2. Môi trường QA đã sẵn sàng (`TC-018`, `TC-169`)

| Hạng mục | Đường dẫn | Kích thước / Số file | SHA-256 | Trạng thái |
|---|---|---:|---|---|
| **QA Profile JAR (`prompt7-rc2`)** | `TNTD_MapMoi_20261217\minecraft\mods\ThieuNienTayDu-1.0.0.jar` (`80` file trong `mods/`) | `860,938 B` | `DEA266CD9BD7EF85C8C2E3B8929C5F6E48A369F3BD9F2FA7812A6E223A6C88F8` | **INSTALLED (QA ONLY)** |
| **Master Staging World (bản sạch để dựng map/bake)** | `TNTD_WORKSPACE\WORLDS\TNTD_WORLD_V2_STAGING` | `62` files / `30,884,242 B` *(đã bỏ `session.lock` 3 B)* | `level.dat`: `27D7D5FC88A32B4A95812BC858F7BAA84DC485D34B45523844E584B17C5F8959` | **CLONED & VERIFIED** |
| **QA Active World (mở trực tiếp trong Prism)** | `TNTD_MapMoi_20261217\minecraft\saves\TNTD_WORLD_V2_STAGING` | `62` files / `30,884,242 B` *(đã bỏ `session.lock` 3 B)* | `level.dat`: `27D7D5FC88A32B4A95812BC858F7BAA84DC485D34B45523844E584B17C5F8959` | **READY TO LAUNCH** |
| **Manifest World Staging** | `TNTD_WORKSPACE\WORLDS\TNTD_WORLD_V2_STAGING_MANIFEST_SHA256.txt` | — | — | Created |

*Ghi chú: trước Wave 2, thư mục `TNTD_MapMoi_20261217\minecraft\saves\` chưa tồn tại; đã tạo mới và chép nguyên bản sao `TNTD_WORLD_V2_STAGING` để mở chơi/QA ngay trong Prism Launcher.*

## 3. Lệnh rollback nhanh (nếu QA có lỗi)
```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File "C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\SCRIPTS\rollback_to_p13.ps1" -Apply
```
*(Hoặc chép lại `QA_PRE_WAVE2_20261219-175300\ThieuNienTayDu-1.0.0-p4-rc1.jar` nếu muốn quay về đúng P4-rc1.)*

## 4. Trạng thái kiểm thử
- **Cài đặt & sao chép SHA-256:** **PASS**.
- **Khởi chạy game QA (`TNTD_MapMoi_20261217`):** **NOT TESTED** (mục tiêu của **Lần 3**).

## 5. Bước tiếp theo (**Lần 3 — Smoke Test Runtime lõi**)
1. Mở Prism Launcher → chọn instance **`TNTD_MapMoi_20261217`** (không mở `1.21.11(1)`).
2. Vào Singleplayer → chọn world **`TNTD_WORLD_V2_STAGING`**.
3. Kiểm tra nhanh: Spawn Hub, font tiếng Việt, `/kho`, `/ec`, chuột phải đủ 14 NPC (dialog, nghề, hướng mặt), tắt/mở lại world xem NPC giữ vị trí & không trùng.
4. Gửi/để mình đọc `latest.log` của QA sau khi test để rà lỗi/warning và đóng tiếp các tiêu chí `TC-024`, `TC-032..035`, `TC-038`, `TC-144..146`, `TC-175`, `TC-188..189`.
