# ADR-0001 — SQLite WAL single-writer cho PhongCore

## Bối cảnh
Nhiều module (Economy, Rpg, World, Bot, Ops) cùng đọc/ghi `phong.db` trên main thread và async. Báo cáo kiểm định xác nhận `Database.java` là single-writer: `HashMap` cache trước đây gây `ConcurrentModificationException`, dirty xóa trước commit gây mất dữ liệu.

## Quyết định
- Dùng SQLite (`sqlite-jdbc 3.49.1.0`) chế độ `PRAGMA journal_mode=WAL`, `synchronous=NORMAL`, `busy_timeout=5000`.
- Chỉ **một** writer thread (`PhongCore-DB-Writer`) được dùng `writeConn`; mọi ghi/đọc bất đồng bộ đi qua `BlockingQueue<Task>`.
- Cache `profiles/moduleCache` là `ConcurrentHashMap`; `dirtyModules` lưu generation để chỉ xóa cờ sau `COMMIT` (chống mất cập nhật mới hơn).
- `shutdown()` drain queue trên writer thread rồi mới đóng kết nối (Zero-Data-Loss).
- Sổ cái `ledger` và `ai_audit_log` là append-only bằng trigger SQLite chặn `UPDATE`/`DELETE`.
- Backup bằng `VACUUM INTO` qua writer thread (không copy file WAL nóng).

## Hệ quả
- Test `DatabaseConcurrencyTest` (16 thread, 5000+ ops), `LedgerAppendOnlyTest`, `AiAuditLogImmutableTest` PASS.
- Đánh đổi: mọi query phải qua queue (độ trễ nhỏ), không dùng connection thứ hai ngoài `rawConnection()` dành cho test/migration.
