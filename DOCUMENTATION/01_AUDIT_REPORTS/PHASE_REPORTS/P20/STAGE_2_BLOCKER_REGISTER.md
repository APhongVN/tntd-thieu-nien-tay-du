# STAGE_2_BLOCKER_REGISTER.md — Blocker & backlog cho Stage 2

| ID | Mục | Loại | Root cause / Lý do Stage 1 chưa làm | Phương án Stage 2 | Ưu tiên |
|---|---|---|---|---|---|
| S2-01 | Admin GUI vanilla (ItemEdit/NpcTradeAdmin/TradeEditor) | NEEDS CAREFUL REIMPLEMENT | Công cụ admin phức tạp (NBT/enchant/lore/trade offers); reimplement vội dễ tạo exploit; đã có permission check server-side nên an toàn ở mức hiện tại | Vanilla chest menu read-only + command-driven mutation; permission re-check MỖI thao tác (open + action); audit log; confirmation cho thao tác destructive | HIGH |
| S2-02 | NpcTradeGui sell-flow + pagination sâu | ENHANCEMENT | Stage 1 migrate buy-only qua ShopManager; sell + multi-page NPC-specific offers chưa | Thêm sell tab (validate item ownership + price server-side), pagination theo NPC | MEDIUM |
| S2-03 | Clan role/transfer/leaderboard/chat | FEATURE GAP | ClanManager hiện chỉ CRUD cơ bản + read-only GUI | Thêm role (LEADER/ELDER/MEMBER), leadership transfer an toàn, leaderboard scoreboard vanilla, team chat channel server-side | MEDIUM |
| S2-04 | Tutorial completion-gate | ENHANCEMENT | Tutorial có navigation + progress + persistence; chưa gate gameplay theo completion | Tùy chọn: hint/reward khi hoàn thành; KHÔNG khóa gameplay (theo §5 Tutorial) | LOW |
| S2-05 | Remove SGui dependency | BLOCKED bởi S2-01 | Còn admin GUIs + legacy private methods dùng SGui | Chỉ remove sau khi S2-01 xong + không còn module tham chiếu; kiểm tra gradle + fabric.mod.json + runtime class loading | MEDIUM (sau S2-01) |
| S2-06 | Vanilla runtime verify (peer thật) | EXTERNAL | Cần vanilla peer kết nối thật (§7/§12); không mở thêm client trên máy owner | Owner host LAN + vanilla peer join; test C-J trong VANILLA_GUI_TEST_REPORT | EXTERNAL (owner) |
| S2-07 | Vanilla GUI unit tests (logic tests) | TEST GAP | GUI logic hiện chủ yếu trong anonymous subclass + static menu; chưa có unit test riêng cho click routing/pagination/anti-spam | Tách logic testable (pure Java) + viết unit test; GameTest cho menu open/close | MEDIUM |

## Ghi chú an toàn
- Mọi GUI admin phải mặc định DENY, permission check tại CẢ open lẫn action (§6).
- Không lấy việc ẩn nút làm cơ chế bảo mật.
- Không tạo duplication exploit qua GUI (click consume + view inventory riêng + anti-spam đã có trong VanillaMenu).