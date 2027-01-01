# COMMAND_REFERENCE — THIẾU NIÊN TÂY DU · A_PhongVN
Phiên bản: P22 (23/12/2026). Trạng thái: **P21_BASELINE_AUDIT** — plugin bên thứ ba chỉ liệt kê khi đã có bằng chứng (`plugin.yml`/log). Lệnh của module Phong (PhongCore/PhongRPG…) sẽ cập nhật khi code xong — hiện chỉ có TntdRpgBridge.

## 1. LỆNH TỰ VIẾT — TntdRpgBridge 1.0.0 (đã enable, `run5.log`)
| Lệnh | Ý nghĩa | Quyền | Ghi chú |
|---|---|---|---|
| `/tuvi` | Xem bảng tu vi (9 bậc Phàm→Tiên) + tiến độ XP | `tntd.tuvi` (mặc định: tất cả) | 10 tướng theo ModData.HEROES của mod |
| `/tuvi setxp <tên> <số>` | Đặt XP cho người chơi | `tntd.tuvi.set` (mặc định: **OP**) | Admin |
| `/chontuong [số|tên]` | Chọn 1 trong 10 tướng | `tntd.chontuong` (mặc định: tất cả) | Lưu vào `tntd_bridge_players.json` |

## 2. LỆND NGƯỜI CHƠI CƠ BẢN (plugin có sẵn, đã verify enable)
| Lệnh | Nguồn | Ghi chú |
|---|---|---|
| `/spawn`, `/home`, `/sethome`, `/tpa`, `/tpahere`, `/warp`, `/back` | EssentialsX | Cần group LuckPerms để giới hạn |
| `/sell`, `/worth` | EssentialsX | Giá từ `worth.yml` — chỉnh khi làm kinh tế |
| `/kit`, `/kits` | EssentialsX | |
| `/claim`, `/trust`, `/abandonclaim` | GriefPrevention | Sinh tồn claim |
| `/rg ?` (cần region) | WorldGuard | Chưa có region nào |
| `/co i`, `/co r` | CoreProtect | Audit block — admin |
| `/graves`, `/graves list` | GravesX | Xem mộ |
| `/veinminer <tool>` | Veinminer | |
| `/map`, `/vmap` | BlueMap | **Chưa hoạt động** (EULA chưa accept) |
| `/login`, `/register`, `/l` | AuthMe | Bắt buộc khi online-mode=false |
| `/warp <npc>` (sau này) | MythicMobs | Chưa dựng mob |
| `/quest`, `/quests` | Quests | Hiện mặc định plugin |

## 3. LỆNH QUẢN TRỊ (chỉ admin/owner — CẤM gán cho player)
| Lệnh | Nguồn | Quyền chuẩn |
|---|---|---|
| `/op`, `/deop`, `/whitelist` | Vanilla | OP |
| `/lp user <n> parent add/set`, `/lp group <g>` | LuckPerms | `luckperms.*` — owner |
| `/wg region claim/define`, `/wg redefine` | WorldGuard | OP |
| `/co inspect`, `/co rollback` | CoreProtect | OP |
| `/mythicc <mob/skill reload>` | MythicMobs | OP |
| `/bm model ...` | BetterModel | OP |
| `/es <essentials admin>` | EssentialsX | OP |

## 4. QUY ĐỊNH TIỀN TỆ (chốt cho P22)
- **Nguồn tiền DUY NHẤT**: EssentialsX qua Vault (`VaultEconomyProvider`, đã verify trong jar + log `Vault Compatibility Layer (v2.21.1)`). PlaceholderAPI `%essentials_bal%`, `%essentials_money_formatted%`.
- Ký hiệu: `$` (đổi sau trong `config.yml` Essentials, dòng `currency-symbol`).
- **Chưa** có đơn vị tài nguyên cao cấp → thêm khi làm PhongEconomy.
- Log giao dịch kinh tế chưa bật (`economy-log-enabled: false`) — bật khi có giao dịch thật.

## 5. QUY ĐỊNH RỦI RO
- Không chạy lệnh xóa/đặt lại (`/co rollback`, `/rg remove`, `deop`) mà chưa backup.
- Không cấp `luckperms.*` cho helper; helper chỉ `/help`, `/rules`, `/kit`.
- Module Phong sau này: mọi lệnh đều đăng ký Action Registry (§15.3), không cho AI chạy lệnh tự do.

## 6. LỆNH P48 BỔ SUNG (PhongCore/PhongRpg/PhongWorld/PhongNpc/PhongBot)
| Lệnh | Nguồn | Mô tả |
|---|---|---|
| `/tongmon` (alias `/giatoc`) | PhongCore | Tông môn: create/join/leave/info/list, `/tongmon linhmach` (GUI Linh Mạch), `/tongmon congnap [all]`, `/tongmon top`, `/tongmon taodao`, `/tongmon daolanh`, `/tongmon nangcapdao` |
| `/tyvo <người chơi>\|accept\|deny` | PhongCore | Lôi Đài Tỷ Võ 1v1 an toàn |
| `/donate <mã>` | PhongCore | Nạp mã donate 1đ = 2 Linh Thạch Thượng Cổ (LTTC) |
| `/donateshop` | PhongCore | Cửa hàng LTTC (túi linh thạch, đan, thú cưỡi) |
| `/tntd admin` | PhongCore | Bảng quản trị GUI (cấp tu vi/linh thạch, spawn boss, PvP, VFX, đóng băng kinh tế) |
| `/tntd whitelistip add\|remove\|list` | PhongCore | Whitelist IP giới hạn kết nối |
| `/hoantien <tướng>` (alias `/refund`) | PhongRpg | Hoàn tiền Đầu Tướng chưa kích hoạt trong túi |
| `/code <mã>` | PhongWorld | Giftcode (`WELCOME2027`, `NEWBIETAYDU` mẫu trong config) |
| `/lichsu` | PhongWorld | Biên niên sử server |
| `/dogiam` | PhongWorld | Thiên Địa Đồ Giám |
| `/bp` | PhongWorld | Battle Pass tuần |
| `/bounty <người chơi> <linh thạch>` | PhongWorld | Sổ Thù Hận treo thưởng |
| `/phongthuy` | PhongWorld | Phong Thuỷ +2% EXP vĩnh viễn |
| `/baoquan` | PhongWorld | Bật/tắt Bế Quan offline |
| `/npc tp\|rename\|skin ...` | PhongNpc | Admin quản lý NPC (cần `phong.npc.admin`) |
| `/bot` hoặc `/bot keys health` | PhongBot | Mở GUI xem trạng thái key Gemini |
| `/baisu [nhan <sư phụ>|huy]` | PhongWorld | Bái Sư Thu Đồ |
| `/daolu [moi <tên>|dongy|tp|huy]` | PhongWorld | Kết Nghĩa / Đạo Lữ (dịch chuyển tới nhau) |
| `/tieco` | PhongWorld | Tiệc Linh Tửu Tông Môn (+30% EXP 30 phút, 5.000 Linh Thạch) |
| `/thiendao` | PhongWorld | Thiên Đạo Bảng — danh hiệu độc nhất (tự gán Top Tông Môn) |
| `/daugia [dat <số tiền>]` | PhongWorld | Vạn Bảo Lâu — đấu giá trực tiếp |
| `/tongmon chucvu <người chơi> <truonglao|noimon|ngoaimon>` | PhongCore | Tông Chủ phân chức vụ thành viên (quyền xây đảo) |
