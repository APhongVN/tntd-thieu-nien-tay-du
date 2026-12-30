# P24 — Module 10: PhongOps 1.0.0 — Báo cáo bàn giao

Ngày: 2026-12-25
Tác giả: A_PhongVN · Thiếu Niên Tây Du

## 1. Nguồn & sản phẩm
- Source: `PROJECTS\PhongOps\` (Gradle, `--release 16`, Paper API 1.16.5 + `PhongCore-2.0.0.jar`).
- JAR: `PROJECTS\PhongOps\build\libs\PhongOps-1.0.0.jar` (17.596 B) — SHA-256 `D253810B6406746570AD09F24367AF79DC46E1FFDB04E5AF92173B6906318118`.
- Release: `RELEASES\P24_M10_PHONGOPS_20261225\` + `SHA256SUMS.txt`.
- Đã cài bản chính: `SERVER_PAPER\plugins\PhongOps-1.0.0.jar`.

## 2. Nội dung đã hiện thực
- **BACKUP định kỳ 6 giờ** (`schedule` tick 6h + lệnh admin `/phongadmin ops backup`):
  1. `save-off` tất cả world (`setAutoSave(false)`).
  2. `save-all flush`.
  3. Copy world (`world`, `world_nether`, `world_the_end`), `plugins/`, `config/`, các file cấu hình gốc (`server.properties`, `spigot.yml`, `bukkit.yml`, `paper-*.yml`).
  4. **SQLite backup API** cho `plugins/PhongCore/phong.db` qua `PhongCore.database().backupTo()` (VACUUM INTO, có fallback copy).
  5. **Luôn bật lại `save-on`** trong `finally` dù thành công hay lỗi.
  6. **Zip bất đồng bộ** trên luồng async → ghi **manifest SHA-256** `backup-<stamp>.sha256.txt`.
  7. **Chính sách giữ bản**: 4 bản gần nhất, 7 bản ngày (1/ngày), 4 bản tuần (1/tuần) — `OpsMath.selectDeletions`.
  8. **Kiểm ổ đĩa**: còn dưới **5 GB** (`backup.min-free-gb`) thì **bỏ qua và cảnh báo** (game + log + PhongBot).
  9. Khi đang sao lưu mà tắt plugin: `onDisable` chờ tối đa 20 giây cho xong để không ghi zip hỏng.
- **RESTORE**: script offline `SCRIPTS\p24_restore.ps1`:
  - `-DryRun`: xác minh SHA-256 theo manifest, từ chối nếu Paper đang chạy, liệt kê entry trong zip, không ghi gì.
  - `-Apply`: sao lưu trạng thái hiện tại vào `PRE_RESTORE_<stamp>\` trước khi giải nén đè lên thư mục server.
- **HEALTH**: `/phongadmin ops health` + kiểm định kỳ 20 giây (`checkHealth`): TPS, MSPT, heap %, dung lượng đĩa trống, backup gần nhất; vượt ngưỡng (TPS < 18, MSPT > 40 ms, heap ≥ 85%, đĩa < 5 GB) thì cảnh báo trong game, log và gọi `PhongBot.notifyOpsAlert` (nếu có).
- **RESOURCE PACK tùy chọn**: `resourcepack.enabled=false` mặc định, `lan-only: true`; game chơi bình thường không cần resource pack.
- **Lệnh**: `/phongadmin ops backup|list|health` (quyền `phong.ops.admin`, op).

## 3. Kết quả kiểm thử
| # | Hạng mục | Kết quả | Bằng chứng |
|---|---|---|---|
| 1 | Unit test `OpsMathTest`: ngưỡng đĩa 5 GB, chính sách giữ bản (recent/daily/weekly), ngưỡng cảnh báo health | **PASS** (3/3) | `gradle build` SUCCESSFUL |
| 2 | Backup thật trên bản sao: tạo `backup-20261225-043651.zip` (288.868.407 B) + `.sha256.txt`, `ops list` thấy 1 bản, `ops health` hiện TPS/MSPT/heap/đĩa/backup gần nhất | **PASS** (bản sao) | log `SCRIPTS\logs\p24_m10_ops2_20261225-043610.log` |
| 3 | Restore script `-DryRun` trên zip bản sao: SHA-256 OK (`43CA6E34…E646B`), 1.522 entry liệt kê, không ghi | **PASS** | lệnh `SCRIPTS\p24_restore.ps1 -DryRun` (output phiên chạy) |
| 4 | Backup thật trên bản chính: `backup-20261225-043835.zip` (287.372.593 B, 274 MB) + `.sha256.txt`, `ops list` hiển thị | **PASS** (bản chính) | log `SCRIPTS\logs\p24_main_m10_final_20261225-043757.log`; file trong `SERVER_PAPER\PHONGOPS_BACKUPS\` |
| 5 | Restore thật (`-Apply`) trên bản sao (diễn tập khôi phục) | **NOT TESTED** (mới chạy dry-run; thao tác Apply sẽ ghi đè world bản sao) — script sẵn sàng | `SCRIPTS\p24_restore.ps1` |
| 6 | Load test 10/20/30 bot và so sánh spark trước/sau | **NOT TESTED** | — |
| 7 | Build resource pack gốc (icons, weapon models, small-caps font) + SHA-1 | **NOT STARTED** (cấu hình sẵn, `RESOURCEPACKS\` rỗng) | — |
| 8 | Kiểm ổ đĩa < 5 GB bỏ qua + cảnh báo | **NOT TESTED** runtime (logic đã unit test `hasEnoughDisk`) | `OpsMathTest` |

## 4. Quy trình rollback
1. Dừng server (`java=0`).
2. Xóa `SERVER_PAPER\plugins\PhongOps-1.0.0.jar` (và thư mục `SERVER_PAPER\PHONGOPS_BACKUPS\` nếu muốn).
3. Muốn khôi phục dữ liệu từ bản sao mới: `powershell -File SCRIPTS\p24_restore.ps1 -Backup SERVER_PAPER\PHONGOPS_BACKUPS\backup-<stamp>.zip -ServerDir SERVER_PAPER -DryRun` rồi đổi `-Apply`.
4. Khởi động lại server.
