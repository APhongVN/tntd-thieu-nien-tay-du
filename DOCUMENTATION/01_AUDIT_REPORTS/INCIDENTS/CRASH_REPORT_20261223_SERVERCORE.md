# SỰ CỐ CRASH 2026-12-23 11:19 — KHÔNG PHẢI LỖI MOD TNTD

**Crash report:** `crash-2026-12-23_11.19.42-client.txt` · Instance: `TNTD_MapMoi_20261217`
Game crash ở **Bootstrap** (trước khi vào menu) → exit code -1.

## 1. CHẨN ĐOÁN (từ chính stack trace của game)

```
@Redirect conflict. Skipping commandoptimiser.mixins.json:BaseCommandBlockMixin ...
  already redirected by servercore.common.mixins.json:optimizations.command_blocks.BaseCommandBlockMixin
Caused by: InjectionError: Critical injection failure: Redirector performParsed(...)
  in commandoptimiser.mixins.json:BaseCommandBlockMixin failed injection check, (0/1) succeeded.
  Scanned 0 target(s). No refMap loaded.
```

→ **Hai mod cùng `@Redirect` method `BaseCommandBlock.performParsed`:**
- `servercore` — mixin `optimizations.command_blocks.BaseCommandBlockMixin`, **priority 2000**
- `commandoptimiser` — mixin `BaseCommandBlockMixin`, priority 1000

Khi servercore thắng, commandoptimiser KHÔNG còn target → injection fail (0/1) →
`MixinTransformerError` → `BootstrapMethodError` → crash. **Mod TNTD không tham gia**
(log cho thấy TNTD đã load bình thường: `Thieu Nien Tay Du RPG 1.0.0` + `sgui`).

## 2. NGUYÊN NHÂN GỐC (thủ phạm cụ thể)

File `minecraft/config/servercore/optimizations.yml` bị sửa **hôm nay 08:51**:

| Setting | Trước | Sau 08:51 |
|---|---|---|
| `optimize-command-blocks` | `false` | **`true`** |

**Bằng chứng:**
- Log phiên chơi 22/12 (thành công, có `[ServerCore] Loaded V1.5.15+1.21.11!` + ResourceManager
  reload) có ĐẦY ĐỦ cả 2 mod nhưng **KHÔNG có** dòng `@Redirect conflict` → setting là `false`.
- Crash hôm nay xuất hiện đúng dòng `@Redirect conflict` khi `optimize-command-blocks: true`
  → servercore bật mixin cache command-block, chiếm redirect, commandoptimiser fail.
- `reduce-sync-loads`/`cache-ticking-chunks`/`fast-biome-lookups` không liên quan mixin
  command block nên không gây xung đột này.

## 3. ĐÃ SỬA

`config/servercore/optimizations.yml`: `optimize-command-blocks: true` → **`false`**
(giữ nguyên backup `optimizations.yml.bak_P20_20261223`).

Lý do chọn tắt servercore (thay vì xoá commandoptimiser): servercore còn nhiều tối ưu khác
đang hữu ích (`reduce-sync-loads`, `cache-ticking-chunks`, `fast-biome-lookups`), và
commandoptimiser chỉ làm caching parse command — tính năng trùng nhưng đã có từ trước
và từng chạy ổn định khi setting này `false`.

## 4. CÁCH KIỂM TRA LẠI (nếu muốn tự làm)

- **Khuyến nghị:** giữ nguyên `optimize-command-blocks: false` + vẫn có cả 2 mod (đã fix).
- Nếu vẫn muốn bật servercore cache command block: **xoá/disable** `commandoptimiser-fabric-1.0.3.jar`
  (đổi tên thành `.disabled`) — nhưng mất commandoptimiser.
- Nếu muốn giữ commandoptimiser và muốn tối ưu command block: giữ nguyên hiện trạng (fix ở trên).

## 5. TRUNG THỰC

- Đây là **xung đột giữa 3 mod không phải của dự án** (commandoptimiser + servercore +
  một phần vanilla). Không phải do code TNTD — log crash không có class TNTD nào.
- Fix là **config**, không phải build mod → **không cần build lại**. Mod TNTD P20 trong
  QA vẫn là `FF4021BF…` (1,090,179 B) như đã cài.
- Chưa xác nhận được game start lại được (không tự chạy client) — cần chủ dự án mở lại
  instance `TNTD_MapMoi_20261217` để xác nhận hết crash.
