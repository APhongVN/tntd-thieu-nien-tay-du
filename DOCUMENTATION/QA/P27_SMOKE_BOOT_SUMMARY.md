# P27_SMOKE_BOOT_SUMMARY.md — Tóm tắt Smoke Boot staging `STAGING\P27_TEST_READY` (đã redact)

> Nguồn log gốc: `SCRIPTS\logs\p24_p27_staging_20261225-141122.log`, `p24_p27_pack2_20261225-141935.log`. Không chứa IP thật/secret (đã redact).

| Lần boot | Thời điểm (UTC+7) | Kết quả `Done` | Modules Phong* active | Ghi chú |
|---|---|---|---|---|
| #1 | 2026-12-25 14:11:53 | `Done (27.889s)` | 10 module: PhongCore, PhongRpg, PhongSkills, PhongEconomy, PhongCraft, PhongBoss, PhongWorld, PhongGuard, PhongBot, PhongOps (+ PhongNpc 13 NPC) | `phongadmin ops health`: TPS 19.57 / MSPT 13.06ms; `tntdguard status`: lockdown tắt; `stop` sạch EXIT 0 |
| #2 | 2026-12-25 14:17:23 | `Done` | 10 module | Lỗi cấu hình `PhongOps assets-dir` backslash → đã sửa forward-slash |
| #3 | 2026-12-25 14:20:03 | `Done (27.382s)` | 10 module active list đủ | ResourcePack `http://127.0.0.1:8123/tntd_resourcepack.zip` SHA-1 `8527fd61…`; `stop` sạch EXIT 0 |

## Kiểm tra bất biến sau boot
- `PRAGMA integrity_check` = `ok`; `schema_version` = 6.
- `level.dat` difficulty_byte = 2 (Normal) ở cả main & staging.
- Lỗi log boot còn lại: datapack `mcs` cũ trong world staging (advancement/function) + AuthMe thiếu GeoLite2-Country.mmdb — **không thuộc plugin Phong\***; ghi nhận để dọn world staging sau.

## Trạng thái test client/bot/30-bot/API thật
- **NOT TESTED** — chờ chủ dự án bật staging theo `RUN_TEST_INSTRUCTIONS.md` (cổng 25578) và cung cấp key AI thật.
