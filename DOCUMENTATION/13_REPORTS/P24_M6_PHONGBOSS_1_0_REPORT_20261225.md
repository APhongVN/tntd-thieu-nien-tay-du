# P24 — Module 6: PhongBoss 1.0.0 — Báo cáo bàn giao

Ngày: 2026-12-25
Tác giả: A_PhongVN · Thiếu Niên Tây Du

## 1. Nguồn & sản phẩm
- Source: `PROJECTS\PhongBoss\` (Gradle, `--release 16`, Paper API 1.16.5 + `PhongCore-2.0.0.jar`).
- JAR: `PROJECTS\PhongBoss\build\libs\PhongBoss-1.0.0.jar` — SHA-256 trong `RELEASES\P24_M6_PHONGBOSS_20261225\SHA256SUMS.txt`.
- Đã cài bản chính: `SERVER_PAPER\plugins\PhongBoss-1.0.0.jar` (kèm `PhongRpg-2.0.0.jar` có `awardExternalXp` và `PhongCraft-1.0.0.jar` có `makeMaterialItem`).

## 2. Nội dung đã hiện thực
- **5 boss theo lịch cố định 20:00** (config): Hỗn Thế Ma Vương (Hoa Quả Sơn, Thứ 2), Đà Long (Long Cung, Thứ 4), Hắc Bạch Vô Thường (Địa Phủ, Thứ 6), Cự Linh Thần (Thiên Đình, Thứ 7), Đại Bằng Kim Sí Điểu (Tây Thiên, Chủ Nhật); cảnh báo trước 10/5/1 phút; biến mất sau 20 phút.
- **HP = base × (1 + 0.6 × (players - 1))** chốt ở giây thứ 60 sau spawn; vì Minecraft giới hạn thuộc tính máu ≤ 1024, dùng lớp **HP ảo** (maxHp hiển thị; damage thuộc tính nhân `attrMax/scaledHp`, bar/tính pha theo HP ảo) — không spam potion, tính đúng pha và tổng damage.
- **Pha 70% và 35%**: broadcast + title + vòng cảnh báo mặt đất ≥1.5 s (hạt, không lửa, không đổi block).
- **Leash arena** (bán kính config 40) và **reset nếu trống 60 s**.
- **Thưởng theo đóng góp** (sát thương + chữa lành ≥5%): XP chia pool 100 qua `PhongRpg.awardExternalXp` (bắn `PhongXpGainEvent`), tiền chia pool 2000–5000 qua `EconomyService` (ledger), mỗi người cuộn loot riêng (Yêu Đan 1–2; Chân Kinh Tàn Phiến 5% với pity chắc chắn ở lần 20); **một thưởng/người/spawn** lưu trong `module_data["boss_rewards"]` (chống đúp); người offline nhận tiền qua EconomyService + vật phẩm qua hộp thư PhongEconomy.
- **UI**: BossBar, top-5 sát thương trong chat, title khi đổi pha.
- **Lệnh**: `/boss` (lịch tuần), `/phongadmin boss spawn <id>|stop`; quyền `phong.boss.join` (true), `phong.boss.admin` (op).
- Boss không chết vì rơi/ngạt/void; không rơi đồ vanilla; spawn an toàn nếu arena chưa được dựng (đặt lên mặt đất cao nhất).

## 3. Kết quả kiểm thử
| # | Hạng mục | Kết quả | Bằng chứng |
|---|---|---|---|
| 1 | Unit test `BossMathTest`: scaling HP (1/2/10 người), pha 70/35, lọc share ≥5% + chuẩn hóa, money/xp share, pity Chân Kinh lần 20 | **PASS** (5/5) | `gradle build` SUCCESSFUL |
| 2 | Boot bản sao + `/boss` in đủ lịch 5 boss (Thứ 2/4/6/7/CN, 20:00) | **PASS** | `SCRIPTS\logs\p24_m6_boss3_20261225-040120.log` |
| 3 | `/phongadmin boss spawn HonTheMaVuong` tạo boss HP 4000 không lỗi (sau khi thêm lớp HP ảo), `/phongadmin boss stop` dừng sạch | **PASS** (bản sao) | log `p24_m6_boss2` / `p24_m6_boss3` |
| 4 | Trận đánh đủ 20 phút, chuyển pha 70%/35%, cảnh báo đất 1.5 s, leash/reset, chia thưởng thật cho nhiều người, chống thưởng đúp khi restart giữa trận | **NOT TESTED** in-game (chưa có đấu trường/arena được dựng; boss test bản sao chết ngay do địa hình chưa build) | công thức đã unit test |
| 5 | Spark 30 bot | **NOT TESTED** | — |

## 4. Quy trình rollback
1. Dừng server (`java=0`).
2. Xóa `SERVER_PAPER\plugins\PhongBoss-1.0.0.jar`.
3. Khởi động lại server.
