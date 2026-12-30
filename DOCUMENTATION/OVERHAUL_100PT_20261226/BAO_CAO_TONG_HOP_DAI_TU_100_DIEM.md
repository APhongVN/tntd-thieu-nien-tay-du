# BÁO CÁO TỔNG HỢP ĐẠI TU 100 ĐIỂM — THIẾU NIÊN TÂY DU

Thời điểm: 2026-12-26T23:31:10
Nhánh: `PROJECTS` → `feat/overhaul-100pt-20261226`
Backup trước thay đổi: `BACKUPS\OVERHAUL_100PT_20261226_1712` (PROJECTS, world, world_hub, staging_plugins_core)

## 1. Trạng thái ban đầu (khảo sát thật)
- Môi trường chạy thực tế: Paper 1.21.11 staging `STAGING\P27_TEST_READY` (cổng 25578 game, 8123 resource pack, 8124 BlueMap), 44 plugin; đồng thời có dự án Fabric cũ `PROJECTS\ThieuNienTayDu` và instance Prism `1.21.11(1)` (lịch sử, không trộn plugin Paper vào Fabric).
- Lỗi runtime xác nhận từ `logs/latest.log` (phiên 16:16–16:27):
  1. `CombatHudTask.tick` → `IllegalFormatConversionException: f != java.lang.Long` (dòng 76).
  2. Cảnh báo trùng tiền tố `[PhongBot] [PhongOps]` / `[PhongOps] [PhongOps]`.
  3. Chat hiển thị `[TNTD] [default] <tên>: ...` (EssentialsChat + PhongCore chồng định dạng).
  4. MOTD `server.properties` lỗi mã hoá `THI?U NI?N T?Y DU`; MiniMOTD để `max-players=69` và `fake-players=25%`.
  5. `PhongRpg.onJoin` ghi đè `playerListName` xung đột TAB; TAB và PhongCore cùng bật scoreboard.
  6. NPC `A_PhongVN` bị nhân bản sau restart/reload chunk (3 bản trong `world`, 4 trong `world_hub`), skin dùng người nổi tiếng (`Notch`, `jeb_`, ...), `npc_skins.json` không chính chủ.
  7. 10 tướng/40 chiêu; chưa có hệ thống mua tướng vĩnh viễn; kỹ năng gắn theo ô tìm trống (có thể ra ngoài hotbar 1–4), khóa theo bậc; không có Shop tướng 54 ô.
  8. `HelpGui` chỉ liệt kê lệnh thô, chưa có 12 mục hướng dẫn; CoreMenu nút Ask/Info chỉ in chat.
  9. Chưa có BossBar sự kiện động; sidebar 9 dòng thiếu nhiều trường thời gian thực.
  10. Chưa có trợ lý theo dõi tiến trình/gợi ý chủ động.

## 2. Lỗi phát hiện & nguyên nhân gốc
| Lỗi | Nguyên nhân | Cách sửa |
|---|---|---|
| CombatHudTask crash | format `%f` cho `long` | Sửa sang `long` + `%d` trong `CombatHudTask` |
| Trùng tiền tố alert | hai lớp đều ghép `[PhongOps]` | Bỏ ghép trùng ở `PhongOpsPlugin` + `PhongBotPlugin` |
| Chat lỗi định dạng | Essentials/PhongCore chồng format | Chuẩn hoá format chat trong `Essentials/config.yml` và `PhongCore.onChat` |
| MOTD lỗi dấu & 69/25% | Encoding + MiniMOTD giả player | UTF-8 tiếng Việt; `max-players-enabled=false`, `fake-players-enabled=false` |
| NPC nhân bản | `ensureIfLoaded` nhận lại entity cũ không dọn bản trùng + decor không dọn | Thêm `purgeDuplicatesNear`/`purgeSameNpcExcept` quét bán kính 8–10m trước khi spawn/nhận; tắt lưu decor dư |
| Skin người nổi tiếng | `npc_skins.json` dùng profile nổi tiếng | Lấy signed profile Mojang chính chủ `A_PhongVN` (session server) cho mọi NPC |
| Đồ tướng có thể rơi/nhân bản | chỉ khóa khi bật Shift+F | `HeroItems` khóa vĩnh viễn 4 kỹ năng ô 0..3 + vũ khí ô 4; PDC chủ sở hữu; chặn drop/chest/swap/craft/anvil/chết |
| Chưa mua tướng vẫn chọn được | `selectHero` không kiểm tra sở hữu | `RpgProfile.ownedHeroes` + `RpgService.buyHero` trừ tiền nguyên tử + kiểm tra sở hữu |

## 3. Nghiên cứu & tài liệu nguồn
- Block Fruit / MineAhihi: tra cứu công khai (danh sách server, video/wiki Blox Fruits). Ghi rõ đã xác minh (mô hình 4 kỹ năng/tướng, sở hữu vật phẩm tướng lâu dài, mastery tăng cấp kỹ năng, tiền tệ Beli từ nhiệm vụ/NPC/boss, GUI shop/inventory) và suy đoán (con số chính xác của MineAhihi).
- Game/MMORPG: nguyên tắc progression/cân bằng vai trò/GUI/onboarding tham chiếu từ các tài liệu thiết kế công khai, áp dụng bằng luật nội bộ TNTD (`HeroBalanceMath`, `SkillSpecs`, `SupportLogic`).

## 4. Bản đồ Internet đã tải & tích hợp
- Đã tải thật từ Modrinth API (lưu `STAGING\DOWNLOADS_V2`):
  - **More Chinese Structures v1.1.1** (`ggOpkrVq`, MIT, 1.21/1.21.1): `mcs-v1.1.1.zip` 1.888.239 bytes, SHA-256 `c994a6b4f1eced7d0564165be8840bc736b2d96cac6387f8baa7c636f210b564` — đã ở `world/datapacks/mcs_static` và dùng đặt công trình trong `build_hub.mcfunction`/`build_hub_v2.mcfunction`.
  - **Panda Temple V1 1.21+** (`z0qJSbtP`, MIT, 1.21.11): `panda-temple-V1-1.21+.jar` 1.541.525 bytes, SHA-256 `c42ce9a1c072c50fefa3712a25bdad7291f7afc555b64971dd10fe4c335c5d1a` — đã trích sang `world/datapacks/panda_temple`, đặt `panda_temple:panda_temple` tại khu Bí Cảnh (25,111,-165).
  - **Ancient Structures: Chinese v0.0.3** (`VKCyMzKI`, GPL-3.0-only, 1.20.1): tải về đối chứng, chưa tích hợp trực tiếp (khác phiên bản 1.21.11).
- Trở ngại minh bạch: các **map thế giới đầy đủ** trên Modrinth/PlanetMinecraft đều `LicenseRef-All-Rights-Reserved` hoặc chặn tải → không dùng; thay bằng datapack cấu trúc MIT/GPL có giấy phép rõ. Ghi trong `templates/ASSET_LICENSE_LEDGER.csv` và `templates/DOWNLOAD_MANIFEST.csv`.

## 5. Các khu vực bản đồ đã triển khai (world_hub, y=111)
Thực thi bằng datapack functions `tntd_gateb:build_hub` + `build_hub_v2` trên server thật, kiểm va chạm bằng `map_qa_overlap2.py`: **0 chồng lấn, 0 vượt biên** trong khung (-66..66, -166..76).
- 12 khu: Quảng trường Trung Tâm; Thành phố/Thương mại & Cửa hàng Tướng (Tây); Khu Huấn luyện & Đấu trường (Đông); Khu Nhiệm vụ & Thư viện (Bắc); Khu Sự kiện & Cổng Boss (Nam); Khu Bí cảnh Khám phá (Panda Temple Đông Bắc); Khu Mở rộng Tương lai; Kênh nước Đông Phương; Đường trục Bắc-Nam/Đông-Tây với đèn lồng; 5 hải đảo cõi (Hoa Quả Sơn, Long Cung, Địa Phủ, Thiên Đình, Tây Thiên) dựng lại bằng `build_realms`.
- WorldGuard `world_hub/tntd_spawn` mở rộng (-68..68, -168..78) phủ toàn bộ hub; `deny block-break/block-place/pvp/mob-spawning` chống phá map.
- Ảnh chụp: xem mục 19 (BlueMap render thật) — nếu render chưa hoàn tất tại thời điểm báo cáo, ghi rõ phần còn thiếu.

## 6. Danh sách 29 tướng / 116 kỹ năng (đồng bộ `content/heroes/tntd_heroes.yml`, `HeroCatalog`, `SkillCatalog`, `SkillSpecs`)
| # | Tướng | Vai trò | Chủng tộc | Độ hiếm | Giá (LT) | Vũ khí | 4 kỹ năng |
|---|---|---|---|---|---|---|---|
| 1 | Tôn Ngộ Không | DPS | Yêu tộc | MIEN_PHI | 0 | Gậy Như Ý | Kim Cô Bổng, Cân Đẩu Vân, Hỏa Nhãn Kim Tinh, Đại Náo Thiên Cung |
| 2 | Trư Bát Giới | TANK | Yêu tộc | THUONG | 1200 | Đinh Ba | Đinh Ba Đập Đất, Khiêu Khích, Ăn No Hồi Sức, Thiên Bồng Nguyên Soái |
| 3 | Thái Thượng Lão Quân | MAGE | Tiên tộc | HIEM | 2500 | Phất Trần | Tam Muội Chân Hỏa, Bát Quái Lô, Kim Đan Hộ Thể, Thiên Hỏa Luyện Đan |
| 4 | Dương Ngọc Hoàn | SUPPORT | Tiên tộc | THUONG | 1800 | Lụa Nghê Thường | Phù Dung Tán Vũ, Hồng Nhan Khúc, Hoa Vũ Kinh Hồng, Thiên Nữ Giáng Thế |
| 5 | Phi Thiên | DPS | Nhân tộc | THUONG | 1800 | Tỳ Bà | Phi Thiên Liên Kích, Vũ Điệu Phi Thiên, Lửa Trời Xuyên Vân, Thiên Y Vô Phùng |
| 6 | Hàng Ma | MAGE | Nhân tộc | THUONG | 2000 | Hàng Ma Trượng | Hàng Ma Hỏa Chưởng, Lửa Địa Ngục, Thiêu Đốt Huyết Mạch, Đại Hỏa Thiêu Thiên |
| 7 | Như Lai | SUPPORT | Phật tộc | HIEM | 2500 | Kim Liên | Phật Quang Phổ Chiếu, Kim Thân Bất Hoại, Ngũ Chỉ Sơn, Thiên Phật Giáng Thế |
| 8 | Bạch Cốt Phu Nhân | MAGE | Quỷ tộc | HIEM | 2500 | Cốt Trảo | Xương Trắng Trào, Hút Hồn, Thi Khí Lan Tràn, Vạn Cốt Hóa Sinh |
| 9 | Lục Nhĩ Mĩ Hầu | DPS | Yêu tộc | THUONG | 1800 | Thiết Bổng | Linh Nhĩ Thính Phong, Phân Thân Ảo Ảnh, Hầu Quyền Liên Hoàn, Lục Nhĩ Chấn Thiên |
| 10 | Đường Tam Tạng | SUPPORT | Phật tộc | THUONG | 1200 | Tích Trượng | Kim Cô Chú, Niệm Kinh Hồi Sinh, Cà Sa Bảo Hộ, Phật Quang Độ Thế |
| 11 | Dao Trì Kim Mẫu | SUPPORT | Tiên tộc | TUYET | 9000 | Ngọc Như Ý | Sương Sen Hồi Sinh, Đào Tiên Bất Lão, Hoán Mệnh Càn Khôn, Vạn Hoa Thánh Mẫu |
| 12 | Đấu Chiến Thắng Phật | DPS | Phật tộc | HUYEN | 12000 | Kim Cương Bửu Xử | Phá Vân Quyền, Bộ Chiến Vân, Thắng Phật Ấn, Đại Chiến Thắng Phật Thiên |
| 13 | Quan Thế Âm Bồ Tát | SUPPORT | Phật tộc | TUYET | 7000 | Dương Chi Ngọc Tịnh Bình | Cam Lồ Phổ Tứ, Tịnh Bình Hộ Thế, Liên Hoa Trấn Hồn, Thiên Thủ Thiên Nhãn Độ Thế |
| 14 | Na Tra | DPS | Thần tộc | TUYET | 4500 | Hỏa Tiêm Thương | Phong Hỏa Thương, Phong Hỏa Luân, Càn Khôn Vòng, Tam Đầu Lục Tỷ Hóa Thân |
| 15 | Ngưu Ma Vương | TANK | Yêu tộc | TUYET | 4500 | Hỗn Nguyên Côn | Cự Phủ Trấn Địa, Ma Ngưu Gầm, Bất Động Ma Thân, Vạn Thú Triều Tây |
| 16 | Cửu Thiên Thần Nữ | MAGE | Tiên tộc | TUYET | 7500 | Cửu Tiêu Ngọc Cầm | Tiên Âm Khúc, Huyền Vũ Trận, Thần Quang Hộ Thể, Cửu Thiên Ngọc Vực |
| 17 | Sa Ngộ Tịnh | TANK | Nhân tộc | TUYET | 3500 | Hàng Yêu Bảo Trượng | Hàng Yêu Trượng, Sa Mạc Cản Bước, Thủy Giới Tịnh Thổ, Kim Thân La Hán |
| 18 | Vạn Thánh Long Vương | MAGE | Long tộc | TUYET | 8000 | Thương Hải Long Nha | Long Tức Thủy Triều, Băng Giáp Long Lân, Lôi Điện Long Châu, Vạn Thánh Long Hải |
| 19 | Vạn Thánh Công Chúa | SUPPORT | Thần tộc | TUYET | 7500 | Thánh Quang Quyền Trượng | Thánh Ấn Chỉ Huy, Chiến Thuật Điều Binh, Thần Quyền Cứu Viện, Vạn Thánh Quang Minh Giới |
| 20 | Nhị Lang Thần Dương Tiễn | DPS | Thần tộc | TUYET | 5000 | Tam Tiêm Lưỡng Nhận Đao | Thiên Nhãn Trảm, Khiếu Thiên Khuyển, Phục Ma Tam Đao, Pháp Tướng Nhị Lang |
| 21 | Bạch Long Mã Tiểu Bạch | SUPPORT | Long tộc | TUYET | 3500 | Bạch Long Ngọc Kỵ | Long Vân Đạp, Hộ Tống Thần Quang, Thanh Long Cam Lồ, Bạch Long Hàng Thế |
| 22 | Thiết Phiến Công Chúa | MAGE | Yêu tộc | TUYET | 4000 | Ba Tiêu Phiến | Phiến Hỏa, Cuồng Phong Phiến, Hỏa Diệm Sơn Ấn, Ba Tiêu Hỏa Long Phong |
| 23 | Hồng Hài Nhi | MAGE | Yêu tộc | TUYET | 4000 | Hỏa Tiêm Thương Nhỏ | Tam Muội Hỏa Cầu, Hỏa Xa Lướt, Tam Muội Chân Hỏa Ấn, Tam Muội Luyện Ngục |
| 24 | Trấn Nguyên Tử Đại Tiên | TANK | Tiên tộc | TUYET | 5000 | Phất Trần Địa Tiên | Địa Tiên Trấn Thổ, Càn Khôn Tụ Lý, Nhân Sâm Quả Hộ Mệnh, Địa Tiên Trấn Sơn |
| 25 | Thái Bạch Kim Tinh | SUPPORT | Tiên tộc | TUYET | 3500 | Thiên Sứ Kim Bảng | Tiên Sứ Chiếu, Lộ Dẫn Tiên Quang, Ngọc Chỉ Điều Hòa, Thiên Đình Chiếu Lệnh |
| 26 | Ngọc Hoàng Đại Đế | SUPPORT | Thần tộc | HUYEN | 9500 | Thiên Tử Ngọc Khuê | Thiên Uy Chưởng, Thiên Đình Pháp Lệnh, Vạn Tiên Triều Bái, Thiên Đế Giáng Lâm |
| 27 | Thác Tháp Lý Thiên Vương | TANK | Thần tộc | TUYET | 4500 | Thất Bảo Kim Lung Tháp | Tháp Trấn, Kim Lung Hộ Thân, Thất Bảo Trấn Yêu, Thiên Vương Hàng Ma |
| 28 | Diêm La Vương | MAGE | Quỷ tộc | TUYET | 8000 | U Minh Phán Quan Bút | Diêm Hỏa Chưởng, Sổ Sinh Tử, Hồn Xích, U Minh Thẩm Phán |
| 29 | Địa Tạng Vương Bồ Tát | SUPPORT | Phật tộc | TUYET | 8500 | Tích Trượng Minh Châu | Minh Châu Chiếu Đường, Địa Ngục Bất Không, Độ Hồn Liên, Địa Tạng Độ Thế |

- 9 tướng chỉ định đều có mặt: Dao Trì Kim Mẫu, Đấu Chiến Thắng Phật, Quan Thế Âm Bồ Tát, Na Tra, Ngưu Ma Vương, Cửu Thiên Thần Nữ, Sa Ngộ Tịnh, Vạn Thánh Long Vương, Vạn Thánh Công Chúa.
- 10 tướng gốc mới: Nhị Lang Thần Dương Tiễn, Bạch Long Mã Tiểu Bạch, Thiết Phiến Công Chúa, Hồng Hài Nhi, Trấn Nguyên Tử Đại Tiên, Thái Bạch Kim Tinh, Ngọc Hoàng Đại Đế, Thác Tháp Lý Thiên Vương, Diêm La Vương, Địa Tạng Vương Bồ Tát.
- Cơ chế đặc biệt có trong `SkillSpecs` + `SkillService`: liên kích/kênh (Đấu Chiến Thắng Phật Ult 12 nhịp, bán kính tăng theo bậc tới tối đa 20m, 75 Mana, CD 48s, tối đa 20 mục tiêu; các chiêu 1–3 chỉ 0.65–0.85 hệ số), khiên, giảm sát thương, hồi máu có trần 25% HP/10s, hoán HP↔Mana (Dao Trì Kim Mẫu), CC cap mỗi mục tiêu/4–6s, kéo quái, khiêu khích, phản sát thương, tăng tốc, thanh tẩy.

## 7. Bảng giá tướng & cân bằng tiến trình
| Tướng | Độ hiếm | Giá | Vai trò | Thời gian tích luỹ dự kiến (nhiệm vụ ngày 100 LT + bán đồ + boss 2.000–5.000 LT) |
|---|---|---|---|---|
| Tôn Ngộ Không | MIEN_PHI | 0 LT | DPS | Miễn phí tân thủ |
| Trư Bát Giới | THUONG | 1200 LT | TANK | 1–2 ngày nhiệm vụ ngày |
| Thái Thượng Lão Quân | HIEM | 2500 LT | MAGE | 3–5 ngày nhiệm vụ + bán đồ |
| Dương Ngọc Hoàn | THUONG | 1800 LT | SUPPORT | 1–2 ngày nhiệm vụ ngày |
| Phi Thiên | THUONG | 1800 LT | DPS | 1–2 ngày nhiệm vụ ngày |
| Hàng Ma | THUONG | 2000 LT | MAGE | 1–2 ngày nhiệm vụ ngày |
| Như Lai | HIEM | 2500 LT | SUPPORT | 3–5 ngày nhiệm vụ + bán đồ |
| Bạch Cốt Phu Nhân | HIEM | 2500 LT | MAGE | 3–5 ngày nhiệm vụ + bán đồ |
| Lục Nhĩ Mĩ Hầu | THUONG | 1800 LT | DPS | 1–2 ngày nhiệm vụ ngày |
| Đường Tam Tạng | THUONG | 1200 LT | SUPPORT | 1–2 ngày nhiệm vụ ngày |
| Dao Trì Kim Mẫu | TUYET | 9000 LT | SUPPORT | 1–2 tuần kèm boss/quest |
| Đấu Chiến Thắng Phật | HUYEN | 12000 LT | DPS | 2–3 tuần endgame + boss |
| Quan Thế Âm Bồ Tát | TUYET | 7000 LT | SUPPORT | 1–2 tuần kèm boss/quest |
| Na Tra | TUYET | 4500 LT | DPS | 3–5 ngày nhiệm vụ + bán đồ |
| Ngưu Ma Vương | TUYET | 4500 LT | TANK | 3–5 ngày nhiệm vụ + bán đồ |
| Cửu Thiên Thần Nữ | TUYET | 7500 LT | MAGE | 1–2 tuần kèm boss/quest |
| Sa Ngộ Tịnh | TUYET | 3500 LT | TANK | 3–5 ngày nhiệm vụ + bán đồ |
| Vạn Thánh Long Vương | TUYET | 8000 LT | MAGE | 1–2 tuần kèm boss/quest |
| Vạn Thánh Công Chúa | TUYET | 7500 LT | SUPPORT | 1–2 tuần kèm boss/quest |
| Nhị Lang Thần Dương Tiễn | TUYET | 5000 LT | DPS | 3–5 ngày nhiệm vụ + bán đồ |
| Bạch Long Mã Tiểu Bạch | TUYET | 3500 LT | SUPPORT | 3–5 ngày nhiệm vụ + bán đồ |
| Thiết Phiến Công Chúa | TUYET | 4000 LT | MAGE | 3–5 ngày nhiệm vụ + bán đồ |
| Hồng Hài Nhi | TUYET | 4000 LT | MAGE | 3–5 ngày nhiệm vụ + bán đồ |
| Trấn Nguyên Tử Đại Tiên | TUYET | 5000 LT | TANK | 3–5 ngày nhiệm vụ + bán đồ |
| Thái Bạch Kim Tinh | TUYET | 3500 LT | SUPPORT | 3–5 ngày nhiệm vụ + bán đồ |
| Ngọc Hoàng Đại Đế | HUYEN | 9500 LT | SUPPORT | 2–3 tuần endgame + boss |
| Thác Tháp Lý Thiên Vương | TUYET | 4500 LT | TANK | 3–5 ngày nhiệm vụ + bán đồ |
| Diêm La Vương | TUYET | 8000 LT | MAGE | 1–2 tuần kèm boss/quest |
| Địa Tạng Vương Bồ Tát | TUYET | 8500 LT | SUPPORT | 1–2 tuần kèm boss/quest |

- Thử nghiệm cân bằng bằng `HeroBalanceMathTest` + `gen_heroes_data.py`: điểm DPS theo vai trò — DPS median 36.35 (33.33–43.18), TANK median 26.80 (22.00–27.51), MAGE median 42.67 (33.97–49.07), SUPPORT median 22.125 (15.56–30.62); **0 tướng vi phạm ngưỡng 1.5× trung vị**.

## 8. Cơ chế sở hữu & khóa kỹ năng
- `RpgProfile.ownedHeroes` + `pendingHeroItems` + `starterGranted` lưu JSON server-side (`module_data["rpg"]`), không phụ thuộc vật phẩm.
- Tân thủ nhận miễn phí Lệnh Bài Tướng **Tôn Ngộ Không** khi vào server lần đầu; các tướng khác mua trong `/heroshop` bằng Linh Thạch qua `EconomyService.withdraw` (ghi ledger; lỗi giữa chừng thì hoàn tiền).
- `selectHero` bắt buộc `pr.owns(hero)`; đổi tướng miễn phí, giữ nguyên tu vi.
- Khi chọn tướng, `HeroItems.give` gán cố định **Skill 1→ô hotbar 1, Skill 2→ô 2, Skill 3→ô 3, Skill 4→ô hotbar số 4**, vũ khí→ô 5; đồ thường cũ được dời sang ô 5..35 (hoặc hộp thư nếu đầy, không xóa).
- Khóa cứng: PDC `phongrpg:linhbai_slot/lanhbai_skill/linhbai_hero/linhbai_owner/hero_locked`; chặn ném, cất rương, shift-click, phím số, đổi tay, kéo, chế tạo, anvil, chết rơi; tự khôi phục khi vào server/hồi sinh; chống giả mạo bằng kiểm UUID chủ + tướng + skillId.

## 9. Kết quả kiểm thử kỹ năng & cân bằng
- Unit test 29 tướng/116 chiêu, đồng bộ YAML, mô tả, shape VFX, telegraph Ult 0.6–0.9s, mở khóa ngay (`unlockRank=1`) — **PASS** trong `SkillSpecsTest` (14 test), `HeroBalanceMathTest`, `SkillMathTest`, `HeroItemsLogicTest`, `HeroStatsTest`.
- Chưa chạy đủ 20 bước thử trong game thật (chờ người chơi/đăng nhập client): các phép đo single/multi/boss/PvP đầy đủ là **CHƯA TEST IN-GAME**, chỉ test logic + smoke boot (xem mục 16, 20).

## 10. Thay đổi lore
- `tntd_heroes.yml` bổ sung `title`, `race`, `rarity`, `price`, `lore` cho 29 tướng; `HeroCatalog` có `raceOf/titleOf/rarityOf/loreOf`; `HelpGui` mục Chủng tộc & sức mạnh, 5 cõi; `/heroshop` và `/hero` hiển thị đầy đủ tiểu sử/lore. NPC có tên/danh hiệu/hội thoại riêng cho 21 vị trí.

## 11. Kết quả sửa NPC
- `NpcService`: dọn bản trùng cùng id + decor mồ côi trước khi spawn/nhận lại; tắt sao chép decor không bền dư; đặt tên 21 NPC riêng biệt (13 gốc + 8 khu mới).
- Skin: lấy profile Mojang chính chủ `A_PhongVN` ký từ session server, ghi đè `npc_profile.json` + `npc_skins.json` (21 id đều dùng skin chính chủ; đã bỏ hoàn toàn `Notch`, `jeb_`, ...).
- Smoke thật: `PhongNpc: NPC định nghĩa: 21 | Đang sống: 21`; `phongadmin npc respawn` → `21/21 đang sống`; chưa kiểm nút bấm chuột phải in-game (chờ client).

## 12. Kết quả sửa lệnh
- Thêm `/heroshop [info|buy <tên|số>]` (alias `/shophero`), alias `/help`, `/commands` mở HelpGui; CoreMenu dùng `/heroshop`, `/hero`, `/warps`, `/quests`, `/market`, `/skills`, `/events`, `/enhance`, `/mail`, `/boss`; `/ask` không tham số mở AskGui 54 ô; `/ask <câu hỏi>` giữ nguyên.
- Ẩn lệnh admin với người chơi (`HelpGuiTest`, `HelpVisibilityTest` PASS); permission giữ nguyên `phong.admin`/`phong.rpg.admin`/`phong.bot.admin`.

## 13. Kiểm thử Scoreboard / TAB / BossBar
- Scoreboard PhongCore (14 dòng): Nhân vật, Tướng, Chủng tộc, Cảnh giới, Tiền; Khu vực, Nhiệm vụ, Sự kiện, Giờ + Uptime, Trực tuyến online/max + TPS. TAB scoreboard tắt để không trùng; TAB chỉ header/footer/playerlist (LuckPerms prefix, ping).
- MiniMOTD: bỏ max giả 69 và fake 25% → dùng đúng `max-players=50`; MOTD UTF-8 tiếng Việt.
- BossBar sự kiện: `EventBossBarLogic` + `EventBossBarService` (tên, còn lại, tiến độ, đỏ khi ≤10 phút, pre-event 30 phút, tự ẩn/tự gỡ khi thoát). Test đơn vị `EventBossBarLogicTest` (4 test) PASS. Chưa xem trực tiếp bằng mắt trên client (chờ client).

## 14. Help & AI theo dõi
- `HelpGui` 12 mục bắt buộc, mỗi mục nội dung >80 ký tự, ẩn lệnh admin, nút mở tính năng thật; `HelpGuiTest` PASS.
- `SupportLogic` + `PlayerSupportService`: gợi ý chủ động khi chưa chọn tướng/thiếu kỹ năng/sự kiện/ở hub lâu/chưa XP; tối đa 3 gợi ý/10 phút, cooldown 5 phút/chủ đề, tôn trọng cài đặt `reminder`, không lưu PII; phát hiện chat spam/lặp lệnh mềm (chỉ log + báo admin, không tự phạt). `SupportLogicTest` PASS.

## 15. Kiểm định văn bản tiếng Việt
- Sửa MOTD `server.properties`, `Essentials/motd.txt`, `messages_vi.yml` (29 tướng), FAQ PhongBot (29 tướng, /heroshop, hotbar 1-4), tên/tiêu đề NPC; giữ tiếng Việt có dấu (không small-caps IPA), không bold (`ArchRulesTest` PASS), không phát hiện mojibake trong mã chính (quét `Ã|Â|Æ|á»|áº`).

## 16. Build & test
- Gradle 9.4.1 offline, JDK 25: **70 suite / 250 test PASS / 0 FAIL** (bao gồm 4 test mới `EventBossBarLogicTest`, 5 `SupportLogicTest`, mở rộng `HelpGuiTest`, `HeroItemsLogicTest` 5 test, `SkillSpecsTest` 116 chiêu, `HeroBalanceMathTest` 29 tướng).
- 10 JAR dựng lại và deploy vào `STAGING\P27_TEST_READY\plugins`, `RELEASES\P28_STAGING_READY`, `RELEASES\P27_STAGING_READY\plugins`; `SHA256SUMS.txt` cập nhật; `PhongGuard-2.0.0.jar` giữ nguyên SHA-256 `9FB000513115B09A292BD434F3FDCFBA561ECBAB4AA90F0BAF5B72D6F69F9881`.
- Resource pack: 19 vũ khí mới ×3 cấp + `hero_token` (texture/model/item) → repack `tntd_pack_full.zip` 430 entries 550.669 bytes SHA-1 `54cdc4ec119bf0caddb31c3bfe30bfb10ed1a814`, `validate_pack PASS` (pack_format 75, 0 đè vanilla); cập nhật `server.properties`, `PhongOps`, `PACK_DIST`.
- Smoke boot thật (`p24_overhaul100_boot1_20261226-231952.log`): BOOTED True EXIT 0, 0 SEVERE/Exception/NoSuchMethod/ClassNotFound; `build_hub`, `build_realms`, `build_hub_v2` chạy OK; `ecoadmin reconcile sync` → 5 ví LT khớp 100%; `world integrity` → OK; `20/21 → 21/21 NPC sống`; BlueMap tải client 1.21.11 và bật webserver 8124.

## 17. Lỗi tồn đọng / CHƯA TEST
- Chưa có client Minecraft thật đăng nhập trong phiên này: chưa chụp ảnh in-game (UI, map, NPC, kỹ năng), chưa test mua tướng/chết/logout/restart thực tế, chưa test PvP/boss nhiều người, chưa test hiển thị BossBar/TAB/scoreboard bằng mắt.
- BlueMap render ảnh có thể chưa hoàn tất; nếu có ảnh render chỉ tính là ảnh bản đồ (không thay thế ảnh in-game).
- API Gemini thật chưa xác minh phản hồi (key môi trường hiện diện nhưng không in giá trị).
- Chưa test 30 bot/mineflayer, chưa test D1–D10.

## 18. Điểm tự đánh giá trung thực
- Phần mã/luật/test/đóng gói đã đạt nền tảng tốt (29/116, mua/khóa kỹ năng, NPC dedupe, Help 12 mục, sidebar thật thời gian, BossBar logic, AI rule fallback, pack 430 entries, 250/250 test PASS).
- **Điểm sản phẩm hiện tại: 55/100** (tăng từ mức thấp trước đó; chưa thể chấm cao hơn vì thiếu bằng chứng chơi thực tế 20 bước, ảnh in-game, cân bằng runtime nhiều người và kiểm duyệt bởi chủ server). NO-GO mở công khai cho tới khi test in-game hoàn tất.

## 19. Ảnh chụp & bằng chứng đường dẫn tuyệt đối
- Log smoke: `C:\Users\ASUS\Desktop\TNTD_WORKSPACE\SCRIPTS\logs\p24_overhaul100_boot1_20261226-231952.log`
- Log console trực tiếp: `C:\Users\ASUS\Desktop\TNTD_WORKSPACE\SCRIPTS\logs\visible_live_bluemap_*.log`
- Pack đã build: `C:\Users\ASUS\Desktop\TNTD_WORKSPACE\STAGING\P27_TEST_READY\PACK_DIST\tntd_pack_full.zip`
- Manifest tải ngoài: `C:\Users\ASUS\Desktop\TNTD_WORKSPACE\DOCUMENTATION\OVERHAUL_100PT_20261226\templates\DOWNLOAD_MANIFEST.csv`
- Thư mục ảnh dự kiến: `C:\Users\ASUS\Desktop\TNTD_WORKSPACE\DOCUMENTATION\OVERHAUL_100PT_20261226\evidence\`

## 20. Rollback
- Khôi phục bản backup: `C:\Users\ASUS\Desktop\TNTD_WORKSPACE\BACKUPS\OVERHAUL_100PT_20261226_1712\` (copy lại `PROJECTS`, `world`, `world_hub`, `staging_plugins_core`); hoặc `git checkout 5923bbe` trên nhánh `feat/overhaul-100pt-20261226`; khôi phục `world_hub`/`world` từ backup nếu cần quay bản đồ cũ.
