# P24 — Module 1: PhongCore 2.0.0 — Báo cáo bàn giao

Ngày: 2026-12-25 (triển khai đêm 24–25/12/2026)
Tác giả: A_PhongVN · Thiếu Niên Tây Du

## 1. Nguồn & sản phẩm
- Source: `PROJECTS\PhongCore\` (Gradle multi-project: `core-api`, `core` `--release 16` biên dịch với Paper API 1.16.5, `adapter-legacy`, `adapter-modern` `--release 21` với Paper API 1.21.11; `bundleJar` gộp thành MỘT jar).
- JAR: `PROJECTS\PhongCore\build\libs\PhongCore-2.0.0.jar` (90.773 B)
  - SHA-256: `C3052D1630B7A500209020C76037B66246FD53FBE8708A3B4D0AF1777B30472C`
- Bản sao phát hành: `RELEASES\P24_M1M2_20261225\` (+ `SHA256SUMS.txt`).
- Đã cài bản chính: `SERVER_PAPER\plugins\PhongCore-2.0.0.jar` (thay `PhongCore-1.6.0.jar` — JAR cũ lưu ở `BACKUPS\P24_M1M2_20261225-001756\INSTALL_REMOVED\`).

## 2. Giữ nguyên tính năng cũ
- Sidebar chia mục (Player / Server), tab header/footer, `/menu`, `/tntd`, `/hoso`, chat prefix, ActionRegistry, quyền cũ (`tntd.command/hoso/menu/admin/owner`) đều giữ (map children sang quyền mới `phong.*`).
- `/menu` 27 ô: 4 = đầu người chơi (hồ sơ), 10 Tướng, 12 Tu vi, 14 Kỹ năng, 16 Nhiệm vụ, 20 Chợ, 22 Sự kiện, 24 Hướng dẫn, 26 Đóng; module thiếu hiển thị "Sắp mở" + `ENTITY_VILLAGER_NO`.

## 3. Dịch vụ đăng ký qua Bukkit ServicesManager
`ProfileService`, `ModuleDataService`, `EconomyService`, `MenuService`, `MessageService`, `SidebarService`, `AdminRegistry`, `PlatformAdapter`, `CultivationService` (do PhongRpg đăng ký).

## 4. Lưu trữ
- SQLite `plugins/PhongCore/phong.db`, WAL, một writer thread duy nhất, `schema_version` từng bước v1→v4.
- Bảng: `schema_version`, `players(uuid,name,first_join,last_seen)`, `module_data(uuid,module,json,updated)`, `ledger(tx_id,uuid,delta,reason,time)`.
- Nạp ở `AsyncPlayerPreLoginEvent`; flush 60 s (async), quit, disable. Không I/O DB trên main thread.
- Giữ cột `name` để map lại UUID nếu bật online-mode.
- Nạp lỗi → `saveBlocked=true`, bỏ qua flush/quit/disable cho người chơi đó.

## 5. TextStyle & PlatformAdapter
- `TextStyle.smallCaps`: NFD → glyph small-caps → ghép dấu tổ hợp → NFC; giữ nguyên `đ/Đ` và chữ không có glyph an toàn; công tắc `text.keep-accented-unchanged`.
- `TextStyle.plainStyle`: ép `bold=false`, `italic=false` mọi Component (tên vật phẩm, lore, GUI, title, chat).
- `PlatformAdapter` nạp theo phiên bản: `ModernPlatformAdapter` (1.21.11, `Attribute.MAX_HEALTH`, `NamespacedKey` modifier, `Score.customName`, `ItemDisplay=true`) / `LegacyPlatformAdapter` (1.16.5–1.20.x, `GENERIC_*`, modifier UUID, team prefix cho sidebar, `ItemDisplay=false`).

## 6. Lệnh & quyền
- `/menu` (`phong.menu`, true), `/hoso [player]` (`phong.profile`; `phong.profile.others` op), `/tntd` (`phong.info`)
- `/phongadmin status|reload|backup|migrate <dry-run|apply>` (`phong.admin`, op) + trang/lệnh con module.

## 7. Cấu hình
- `config.yml`: scoreboard 20 ticks, database.flush-seconds 60, text.keep-accented-unchanged, backup.folder.
- `messages_vi.yml`: toàn bộ chuỗi tiếng Việt có dấu.

## 8. Kết quả kiểm thử (chỉ ghi việc đã chạy thật)
| # | Hạng mục | Kết quả | Bằng chứng |
|---|---|---|---|
| 1 | Unit test Gradle (TextStyle 6, VersionParse 1) | **PASS** | `gradle test` BUILD SUCCESSFUL |
| 2 | Boot 1.21.11 bản sao (port 25577) cùng bộ 24 JAR | **PASS** | `SCRIPTS\logs\p24_m1_boot2_20261225-014708.log` — PlatformAdapter `modern-1.21`, ItemDisplay=true, không lỗi PhongCore |
| 3 | `/menu` bot mineflayer: mở GUI 27 ô đúng bố cục, click ô 4 mở `/hoso`, shift-click/click ô khóa không lấy item, túi đồ trước/sau = 0, `/hoso` đúng | **PASS** | `STAGING\P23_3A_TESTCLIENT_20261224\p24_m1_bot_out.txt`, log `p24_m1_bot2_20261225-021315.log` |
| 4 | `phongadmin backup` (VACUUM INTO) + trạng thái thời điểm sao lưu | **PASS** | log `p24_m1_boot2...` (01:47:51) và bản chính `p24_main_m1m2_final_20261225-024004.log` (02:40:57) |
| 5 | Dữ liệu sống sót restart (`players`, `module_data`, `ledger` tồn tại sau nhiều lần tắt/bật; bản chính giữ 27 hồ sơ RPG + 41 XP sau restart) | **PASS** | `p24_dbcheck.py` trên bản sao và bản chính |
| 6 | Cố tình làm hỏng `phong.db`: chặn lưu, KHÔNG ghi đè (file 256 B hỏng giữ nguyên), thông báo người chơi, bỏ qua flush khi quit/disable | **PASS** | log `p24_m1_dbfail_20261225-023250.log` |
| 7 | Small-caps tiếng Việt hiển thị trên client vanilla thật (font glyph dấu tổ hợp) | **NOT TESTED** | chỉ kiểm qua mineflayer (đọc chuỗi title `ᴛʜɪᴇ̂́ᴜ ɴɪᴇ̂ɴ ᴛᴀ̂ʏ ᴅᴜ`), chưa xem bằng client đồ họa |
| 8 | Smoke test Paper 1.16.5 trên Java 16 | **NOT TESTED** | máy chỉ có JDK 21/25; adapter-legacy biên dịch `--release 16` thành công, chưa chạy server 1.16.5 |
| 9 | Spark MSPT 30 người chơi (<1 ms/module) | **NOT TESTED** | mới đo MSPT lúc boot không tải (6,34 ms toàn server lần đầu; 4,21 ms lần sau) |

## 9. Quy trình rollback
1. Dừng server (`java=0`).
2. Xóa/đổi tên `SERVER_PAPER\plugins\PhongCore-2.0.0.jar`.
3. Chép lại từ `BACKUPS\P24_M1M2_20261225-001756\INSTALL_REMOVED\PhongCore-1.6.0.jar` (hoặc `BACKUPS\...\PRE\plugins\PhongCore-1.6.0.jar`) vào `plugins\`.
4. Khôi phục `plugins\PhongCore\config.yml` cũ (nếu cần) — file dữ liệu người chơi cũ `TntdRpgBridge\tntd_bridge_players.json` không bị sửa.
5. Khôi phục `spigot.yml` nếu cần (`restart-on-crash: true` như trước).
6. Khởi động lại server.

## 10. Thay đổi ngoài phạm vi Module 1 (phục vụ Module 2)
- `spigot.yml` bản chính: `restart-on-crash: true → false` (theo chỉ đạo chủ server).
- `PhongGuard.java` (source `SERVER_PAPER\src\...\guard`): bỏ đoạn tự đăng ký PlaceholderAPI `tntd` để tránh trùng với PhongRpg → build lại `PhongGuard-1.1.1.jar` (SHA-256 `EABC8603D6FD15942E898BA755F02D60F0A9BC59C10A86298372FE76A0665CE5`, 9.238 B).
