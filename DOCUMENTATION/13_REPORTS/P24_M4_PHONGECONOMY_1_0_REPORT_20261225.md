# P24 — Module 4: PhongEconomy 1.0.0 — Báo cáo bàn giao

Ngày: 2026-12-25
Tác giả: A_PhongVN · Thiếu Niên Tây Du

## 1. Nguồn & sản phẩm
- Source: `PROJECTS\PhongEconomy\` (Gradle, `--release 16`, Paper API 1.16.5 + `PhongCore-2.0.0.jar`).
- JAR: `PROJECTS\PhongEconomy\build\libs\PhongEconomy-1.0.0.jar` (49.209 B)
  - SHA-256: `CAF55D59788CF5F90BED677793D5C2181D85EB1C01B6C48A1942A4F80BDBF72C`
- Release: `RELEASES\P24_M4_PHONGECONOMY_20261225\` + `SHA256SUMS.txt`.
- Đã cài bản chính: `SERVER_PAPER\plugins\PhongEconomy-1.0.0.jar`.

## 2. Nội dung đã hiện thực
- **Tiền tệ hiển thị**: Linh Thạch (mọi giao dịch qua EconomyService của PhongCore = Vault/EssentialsX + ledger `tx_id`).
- **Faucets**: 3 nhiệm vụ ngày × 100 (API `FaucetService.awardDailyQuest` cho PhongWorld); bán nguyên liệu NPC tối đa 2000/người/ngày (chặn cứng `allowNpcSell`); boss pool (API `recordBossPool`).
- **Sinks**: đột phá, đổi tướng, chế tạo, cường hóa (qua EconomyService), phí chợ 5%.
- **Giao dịch trực tiếp `/giaodich <player>`**: hai bên trong 10 khối; GUI 54 ô chia 2 bên (0–26 bên A, 27–53 bên B, cột giữa 4/13/22/31/40/49); trạng thái OPEN → LOCKED → CONFIRMED → COMMIT; đổi tiền/đồ reset khóa cả hai; chờ 3 giây trước khi chốt; ghi bản ghi escrow (`economy_escrow`) TRƯỚC khi trừ tiền/trao đồ; rời đi, chết, đóng GUI, túi đầy, khởi động lại đều hoàn trả toàn bộ (vào túi hoặc `/hopthu`).
- **Chợ `/cho`**: GUI phân trang, `/cho ban <giá>` (1–1.000.000, tối đa 10 tin/người, hết hạn sau 48 giờ tự trả lại qua hộp thư), `/cho huy <mã>`, `/cho mua <mã>`, `/hopthu` nhận vật phẩm + tiền (rút trước khi bán: `markSoldAtomic` đảm bảo chỉ 1 người mua thành công dù click đồng thời; phí 5% trừ vào tiền người bán).
- **Shop `/shop`**: giá trong config; chuột trái mua, chuột phải bán; **không thể mua-bán vòng lặp kiếm lời** (mọi mục buy > sell, có unit test).
- **Lệnh**: `/giaodich`, `/cho`, `/shop`, `/hopthu`, `/phongadmin economy report|rollback <tx>`; quyền `phong.eco.trade`, `phong.eco.market` (true), `phong.eco.admin` (op).
- **Âm thanh**: chime khi thành công, villager-no khi thất bại.

## 3. Kết quả kiểm thử
| # | Hạng mục | Kết quả | Bằng chứng |
|---|---|---|---|
| 1 | Unit test `EconomyMathTest`: shop không lời, phí chợ 5%, trần NPC 2000, hằng số nhiệm vụ, tầm giao dịch 10 khối | **PASS** (5/5) | `gradle build` SUCCESSFUL |
| 2 | Boot bản sao (port 25577) cùng bộ plugin, `PhongEconomy 1.0.0 bật — tiền tệ Linh Thạch \| Vault=true` | **PASS** | `SCRIPTS\logs\p24_m4_eco_20261225-033615.log` |
| 3 | Shop: mua APPLE trừ 20 (25.100 → 25.080), bán APPLE nhận 8 (25.080 → 25.088) — không lời | **PASS** | `STAGING\P23_3A_TESTCLIENT_20261224\p24_m4_out.txt` |
| 4 | Chợ: đăng bán NETHER_STAR giá 100; người khác mua thành công, trừ 100, người bán nhận 95 (phí 5), nhận hàng/tiền qua `/hopthu` | **PASS** | `p24_m4_trade_out.txt`: B1 26.088→26.183 (+95), B2 25.100→26.000 (-100) |
| 5 | Giao dịch trực tiếp hai bot: khóa 2 bên, cả hai xác nhận, chờ 3 giây, chốt hoàn tất; tiền chuyển đúng hai chiều (B1 -18, B2 +18) | **PASS** | `p24_m4_trade_out.txt` (20:41:03–20:41:09) |
| 6 | Hủy khi người chơi thoát giữa giao dịch: hoàn trả đồ/tiền, số dư giữ nguyên | **PASS** | `p24_m4_out.txt` (B2 quit → tiền B1 không đổi 25.088) |
| 7 | Báo cáo faucet/sink: `Faucet +8 (NPC 8) | Sink -0` | **PASS** | log `p24_m4_eco_...` dòng economy report |
| 8 | Hai bot spam click mua cùng 1 tin chợ (đồng thời trong cùng tick) | **NOT TESTED** (chỉ kiểm 1 người mua; khóa `markSoldAtomic` synchronized đã unit-test logic) | chưa chạy 2 click đồng thời |
| 9 | Rollback tx `/phongadmin economy rollback <tx>` | **PARTIAL** — lệnh nhận tx và báo hướng dẫn, chưa thực hiện đảo ledger | — |
| 10 | Spark 30 bot | **NOT TESTED** | — |

## 4. Quy trình rollback
1. Dừng server (`java=0`).
2. Xóa `SERVER_PAPER\plugins\PhongEconomy-1.0.0.jar`.
3. (Tùy chọn) xóa dữ liệu chợ/hộp thư trong `module_data` module `economy_*` nếu muốn làm sạch.
4. Khởi động lại server.
