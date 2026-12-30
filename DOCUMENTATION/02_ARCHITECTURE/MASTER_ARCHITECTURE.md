# MASTER_ARCHITECTURE — Thiếu Niên Tây Du (P23)
Chi tiết bổ sung đặt tại `02_ARCHITECTURE\`. Đây là bản tổng quan.

## 1. Sơ đồ tổng thể
```
[Client Minecraft 1.21.11 — KHONG can mod]
        | (LAN / Internet)
        v
+---------------------------------------------+
|            PAPER 1.21.11 (Java 25.0.4)       |
|  25565 game  |  8100 BlueMap  |  (RCON OFF)  |
+---------------------------------------------+
| PLUGINS (23) — 3 Paper + 20 Bukkit          |
|  Nen: Vault · LuckPerms · PAPI · Essentials  |
|  RPG: AuraSkills · MythicMobs(43 skill)      |
|       TntdRpgBridge(10 tuong x 4 chieu)      |
|  The gioi: WorldEdit · WorldGuard · GriefP.  |
|  Model: BetterModel (ItemDisplay)            |
|  Bao ve: GrimAC · CoreProtect · AuthMe        |
|  Ban do: BlueMap                              |
|  Thuong hieu: PhongCore (self, A_PhongVN)     |
+---------------------------------------------+
| DATA: world/ · plugins/*/ · H2 (LuckPerms)   |
+---------------------------------------------+
```

## 2. Phân lớp
| Lớp | Thành phần | Ghi chú |
|---|---|---|
| L0 Nền tảng | Paper 1.21.11 b133, JDK 25 | đã ghim |
| L1 Dữ liệu | world/, plugin data, LuckPerms H2 | chưa có DB RPG riêng |
| L2 Nền plugin | Vault, LuckPerms, PlaceholderAPI, EssentialsX | đã kết nối |
| L3 Nghiệp vụ | AuraSkills, MythicMobs, TntdRpgBridge, Quests, GriefPrevention | PARTIAL |
| L4 Thương hiệu | PhongCore (message/scoreboard/tab/actions) | IMPLEMENTED |
| L5 Trình chiếu | BlueMap, BetterModel, Resource Pack (chưa có) | PARTIAL |
| L6 Bảo vệ | GrimAC, CoreProtect, AuthMe, WorldGuard | PARTIAL |
| L7 AI & Web | BotHelper/BotAdmin/Website/Discord | PROPOSED |

## 3. Hệ sinh thái module Phong (định hướng)
| Module | Trách nhiệm | Trạng thái |
|---|---|---|
| PhongCore | Khởi tạo, config, MessageService, ActionRegistry, `/phongadmin` | IMPLEMENTED (1.0.0) |
| PhongRPG | Hồ sơ, tu luyện, tướng, chiêu | PARTIAL (qua TntdRpgBridge) |
| PhongEconomy | Tiền tệ, giao dịch, log | PROPOSED (hiện dùng Essentials) |
| PhongCraft | Chế tạo nhiều nguyên liệu | PROPOSED |
| PhongEnchant | Enchant tiếng Việt | PROPOSED |
| PhongNPC | NPC A_PhongVN, hội thoại | PROPOSED |
| PhongQuest | Nhiệm vụ | PROPOSED (Quests có sẵn) |
| PhongGUI | Design system GUI | PROPOSED |
| PhongChat | Prefix, kênh chat | PARTIAL |
| PhongRTP | Teleport ngẫu nhiên an toàn | PROPOSED |
| PhongAntiCheat | Bọc GrimAC + severity | PROPOSED |
| PhongAntiLog | Chống thoát trận | PROPOSED |
| PhongAntiCrash | Giám sát tài nguyên | PROPOSED |
| PhongClearLag | Dọn dẹp an toàn | PROPOSED |
| PhongAuth | Lớp xác thực | PARTIAL (AuthMe) |
| PhongBackup | Sao lưu/khôi phục | PROPOSED |
| PhongEvent | Sự kiện realtime | PROPOSED |
| PhongPlayerProgress | Theo dõi tiến trình cho AI | PROPOSED |
| PhongDiscordBridge | Cầu Discord | PROPOSED |
| PhongAdminAI | BotAdmin | PROPOSED |

## 4. Ràng buộc kỹ thuật (LOCKED)
- Java 25 (không Java 21) — BetterModel class v69.
- Không BlockDisplay — ItemDisplay/BetterModel.
- Không client mod. Không plugin trả phí.
- RCON tắt khi không tự động hoá.
- online-mode=false → chỉ LAN.
- Message qua 1 MessageService (`[TNTD]`); AI qua Action Registry.