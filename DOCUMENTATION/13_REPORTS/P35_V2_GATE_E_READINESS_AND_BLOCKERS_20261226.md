# P35 — GATE E: KIỂM ĐỊNH THỰC CHIẾN & ĐIỂM 95–100/100 (TRẠNG THÁI TRUNG THỰC 2026-12-26)

> **TRẠNG THÁI GATE E:** **`BLOCKED_OWNER_PREREQUISITES`** — **KHÔNG ĐỦ ĐIỀU KIỆN MỞ GATE E** vì chưa có ảnh/clip client `1.21.11` + xác nhận của chủ dự án cho Gate A–D; chưa có phê duyệt chạy benchmark 20–30 bot/người, chưa có 30 ngày Beta whitelist, và D1–D12 chưa được chủ quyết.
> **ĐIỂM SẢN PHẨM THỰC TẾ:** **`1 / 100` — KHÔNG CÔNG BỐ 95–100/100.** Mọi mục thiếu bằng chứng client ghi **`NOT TESTED`**; không tự chấm khống.
> **Ngày kiểm tra:** `2026-12-26 ~15:30 UTC+7`. Không bật server nền/ẩn, không kill tiến trình chủ (`javaw.exe` PrismLauncher PID `20848`, `22616`), không đụng `SERVER_PAPER\`, `SECRETS\`, `15_COMPREHENSIVE_AUDIT_READONLY\`.

---

## 1. ĐIỀU KIỆN TIÊN QUYẾT GATE E (theo `23_` §Gate E & yêu cầu bàn giao)

| Điều kiện tiên quyết | Trạng thái thực tế | Bằng chứng |
|---|---|---|
| Gate A–D có ảnh/video + xác nhận của chủ | **CHƯA CÓ** | Quét media 2 ngày gần nhất trong workspace: có 0 ảnh/clip playtest client 1.21.11 (ngoài asset Resource Pack/build). Tracker §11 vẫn `GATE_A/B/C/D_..._PENDING_OWNER_PLAYTEST`. |
| Chủ cho phép chạy benchmark 20–30 bot/người (cửa sổ console trực tiếp, không ẩn) | **CHƯA CÓ** | `DECISIONS_NEEDED_FROM_OWNER.md`: D7/D10 chưa được trả lời; yêu cầu Gate E ghi rõ "chỉ chạy khi chủ cho phép". |
| Đủ tài nguyên chạy 20–30 bot | **CHƯA ĐỦ AN TOÀN** | RAM trống thời điểm kiểm tra: **~2.05 GB / 15.99 GB** (2 tiến trình `javaw.exe` PrismLauncher của chủ: PID 20848 ~1.45 GB, PID 22616 ~1.79 GB). Ổ `C:` trống **41.24 GB**, `E:` trống **22.39 GB** (đủ đĩa). 12 logical CPU. |
| Có harness 20–30 bot | **CHƯA CÓ** | `STAGING\P23_3A_TESTCLIENT_20261224` chỉ có script mineflayer đơn lẻ cũ (1 bot); không có script 20–30 bot/người hay `node_modules` mới cho benchmark; `node v26.12.1` có sẵn. |
| 30 ngày Beta whitelist | **0 NGÀY — NOT TESTED** | `STAGING\P27_TEST_READY\server.properties`: `white-list=false`, `enforce-whitelist=false`; chưa mở đợt Beta. |
| Chủ quyết D1–D12 (Security Gate) | **CHƯA CÓ** | `DECISIONS_NEEDED_FROM_OWNER.md` không có dấu xác nhận D1/D8/D9/D11/D12; D1 owner UUID, 2FA/BCrypt, rcon/secrets ACL, BlueMap HTTPS/WAF, offsite 3-2-1 còn **BLOCKED_OWNER**. |

---

## 2. KẾT QUẢ PHẦN KIỂM ĐỊNH AN TOÀN ĐÃ CHẠY ĐƯỢC TRONG PHIÊN

### 2.1. Restore Drill thật trên bản sao cô lập staging — **PASS**
Script mới: `SCRIPTS\p34_restore_drill.py`; kết quả JSON: `DOCUMENTATION\QA\P35_RESTORE_DRILL_RESULT.json`.
- Phạm vi: sao lưu thật `STAGING\P27_TEST_READY\plugins\PhongCore\phong.db` (SQLite Online Backup API) + `world_hub` + `world` sang thư mục tạm, **không chạm** staging/production.
- Kết quả: **PASS** — `backup 0.66s`, `restore 0.69s`, tổng **15.71s** (< 30 phút), **547 file / 110.51 MB**.
- Giả lập sự cố trên bản copy: sửa 1 byte giữa `phong.db`, sửa `world/level.dat`, xoá `world/region/r.-1.-1.mca` → phát hiện đủ **3 file lệch**.
- Khôi phục: **0 file lệch** so với manifest; `db_sha256_match=true`, `world_hub_sha256_match=true`, `world_sha256_match=true`.
- DB sau khôi phục: `PRAGMA integrity_check = ok`, `schema_version = 10`, số dòng khớp trước/sau (`players=19, module_data=52, ledger=18, balances=5, mailbox=0, market_listings=0, player_settings=0, boss_first_kill=0, boss_top_dps=0, reports=0`).
- **Lưu ý trung thực:** đây là drill trên **bản sao dữ liệu staging hiện có**, chưa phải drill trên server production đang chạy; vẫn cần chủ duyệt quy trình backup offsite 3-2-1 và chạy thử trên bản deploy thật.

### 2.2. Bộ kiểm định an toàn (offline/unit, không cần server) — **PASS toàn bộ**
| Bộ kiểm | Kết quả thật |
|---|---|
| `validate_pack.py` | **PASS** — 265 entries, `pack_format 75`, namespace `tntd`, 0 đè vanilla |
| `lint_lang.py` | **PASS** — 0 bold mặc định `§l`/`&l` trong `src/main` |
| `p27_fault_injection.py` | **PASS** — VACUUM INTO + sửa 1 byte phát hiện hỏng; trade_escrow kẹt OPEN hoàn đúng 100 (chỉ bên đã trừ); rollback → `integrity_check=ok` |
| `p27_migrate_dryrun.py` | **PASS** — `market_listings=2 (src=2) mail_entries=1 (src=1) match=True` |
| `p29_web_validator.py` | **PASS** — 9 trang, headers đủ, 0 link gãy, 0 cookie, 0 secret |
| `ai_redteam.py` | **PASS offline** — `kb_rows=77 golden=10 attacks=50 missed=0` *(chưa gọi API key thật — D9)* |
| `p27_rollback_rehearsal.ps1` | **PASS** — backup mẫu tạm SHA-256 khớp, giải nén khớp 100%, `p27_backup_verify` PASS 1/0 |
| `EconomyFuzzer10kTest` (Gradle `--rerun-tasks`) | **PASS** — 1 test / 0 failure / 0 error (0.093s) |
| `p27_preflight.py` | Chạy được; ghi nhận `C:` đủ đĩa, `javaw.exe` PrismLauncher 2 tiến trình của chủ (không kill), audit dir intact |

### 2.3. Kiểm kê kinh tế staging (chỉ đọc)
- DB staging `integrity_check=ok`, `schema_version=10`, 18 bảng (gồm 2 bảng boss mới).
- `ledger`: **18 dòng**; tổng delta ledger **-917.0**; `balances` LT: **5 ví, tổng 300**. Có 4 ví ledger âm (từ test cũ `dotpha_rank_1`, `shop_buy_*`, `trade_*`) đang được kẹp 0 trong `balances`, riêng 1 ví khớp 300 → lệch đối soát thô `-1217.0`. Đây là **dữ liệu test lịch sử staging**, không phải kết luận lỗi dupe; cần chạy `/ecoadmin reconcile sync` khi chủ mở server và kiểm kê lại sau 2-client trade/market thật.
- Không có bảng `trade_escrow` trong DB staging (escrow lưu ở `module_data`, không phải bảng SQL).
- Chưa chạy 2-client trade/market/friendly-fire thật: **NOT TESTED**.

---

## 3. ĐỐI CHIẾU 5 NHIỆM VỤ GATE E — TRẠNG THÁI THẬT

| # | Nhiệm vụ Gate E | Trạng thái | Chi tiết / lý do |
|---|---|---|---|
| 1 | Benchmark thật 20–30 bot/người: `spark` TPS ≥ 19.5, MSPT p95 ≤ 35ms, heap ổn định 4–8h; test 2 client trade/market/friendly-fire, 0 dupe (fuzzer 10k + kiểm kê balances/ledger) | **BLOCKED / NOT TESTED** (riêng fuzzer 10k PASS) | Chưa có phép chủ; RAM trống 2.05 GB; 2 client PrismLauncher chủ đang chạy; chưa có harness 20–30 bot; `spark` có sẵn trong Paper (log `[spark] This server bundles the spark profiler`). Chưa có số TPS/MSPT/heap 4–8h; 2-client `NOT TESTED`. |
| 2 | Restore Drill thật backup `phong.db` + world → giả lập lỗi → khôi phục < 30 phút → `integrity_check=ok` + dữ liệu khớp | **PASS trên bản sao staging cô lập** | `P35_RESTORE_DRILL_RESULT.json`: 15.71s, 547 file 110.51 MB, 0 mismatch, `integrity_check=ok`, schema 10. Còn thiếu drill trên production/offsite do chủ duyệt. |
| 3 | 30 ngày Beta whitelist: thu log lỗi, ticket, chỉ số kinh tế (lạm phát/Gini), tỷ lệ hoàn thành đảo, sửa lỗi phát sinh | **NOT TESTED (0/30 ngày)** | Chưa bật `white-list=true`, chưa có người chơi Beta, chưa có log 30 ngày; mẫu theo dõi đã tạo trong `P35_GATE_E_BENCHMARK_RUNBOOK.md`. |
| 4 | Mở khóa Security Gate khi chủ quyết D1–D12: owner UUID, 2FA/BCrypt, rcon off, secrets ACL, BlueMap HTTPS/WAF, offsite 3-2-1 | **BLOCKED_OWNER** | Kiểm tra chỉ đọc staging: `enable-rcon=false`, `enable-command-block=false`, `online-mode=false`, `white-list=false`, `enforce-whitelist=false`; BlueMap `enabled: true`, `port: 8124`, không thấy cấu hình SSL/HTTPS/WAF (`webserver.conf` không có dòng ssl/key). D1 owner UUID/2FA/BCrypt, D8 JAR guard deploy, D9 key AI, D12 domain/rank chưa được chủ quyết. **KHÔNG tự đổi** theo yêu cầu. |
| 5 | Tổng hợp bằng chứng cuối cùng + mời chủ kiểm định trực tiếp/re-audit độc lập để chốt 95–100/100 | **PENDING_OWNER** | Chưa đủ bằng chứng; **không công bố 95–100/100**; giữ `1/100` và trạng thái `BLOCKED_OWNER_PREREQUISITES`. |

---

## 4. GÓI BÀN GIAO CHO CHỦ KHI SẴN SÀNG MỞ GATE E
- **Runbook benchmark + Beta 30 ngày + checklist bằng chứng:** `DOCUMENTATION\QA\P35_GATE_E_BENCHMARK_RUNBOOK.md` (kèm mẫu CSV log lỗi/kinh tế, lệnh `spark` chính xác, quy trình whitelist và điều kiện dừng an toàn).
- **JSON dữ liệu kiểm định:** `DOCUMENTATION\QA\P35_RESTORE_DRILL_RESULT.json`, đề xuất cập nhật `perf_baseline.json` sau khi có số `spark` thật.
- **Việc chủ cần làm theo thứ tự:**
  1. Playtest client `1.21.11` trên staging `127.0.0.1:25578` và gửi ảnh/clip Gate A–D (40/40 chiêu, 5 boss 3D, GUI 54 ô, `/shop` `/ah` `/craft` `/quests`, 24 phù chú, AuraSkills tiếng Việt).
  2. Chốt D1–D12 (tối thiểu D1 owner UUID + 2FA/BCrypt, D7 cho phép benchmark, D8 nguồn PhongGuard, D12 domain/rank).
  3. Đóng 2 client PrismLauncher để RAM trống ≥ 4 GB (hoặc duyệt mức RAM hiện có) và duyệt mở cửa sổ console trực tiếp để chạy benchmark 20–30 bot + `spark` 4–8h, rồi 2-client trade/market/friendly-fire.
  4. Duyệt kế hoạch whitelist Beta 30 ngày + backup offsite 3-2-1 + BlueMap HTTPS/WAF; sau 30 ngày thu log, ticket, chỉ số kinh tế/hoàn thành đảo, sửa lỗi.
  5. Chủ trực tiếp xem trong game hoặc re-audit độc lập và tự chốt điểm 95–100/100 nếu mọi bằng chứng đạt — hệ thống không tự nhập điểm.
