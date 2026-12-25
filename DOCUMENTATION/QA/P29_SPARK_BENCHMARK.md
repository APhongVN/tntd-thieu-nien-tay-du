# P29_SPARK_BENCHMARK.md — Benchmark & Stress Test (Chặng 6)

> Ngày: 2026-12-25 ~17:00 UTC+7. Nguồn: `SCRIPTS\preflight.py` + lệnh hệ thống thực tế.

## 1. Kiểm tra tài nguyên trước benchmark (`SCRIPTS\preflight.py`)
| Mục | Giá trị thực | Ngưỡng an toàn | Kết luận |
|---|---:|---:|---|
| RAM trống | **1.23 GB** / 15.61 GB | ≥ 2.5 GB | **KHÔNG ĐỦ** |
| Ổ C: trống | **7.64 GB** | ≥ 10 GB | **KHÔNG ĐỦ** |
| Ổ E: trống | 18.84 GB | — | đủ nhưng không tự di chuyển (D2) |
| Tiến trình java | `javaw.exe PID 27248` (cũ, không đụng) | không kill | giữ nguyên |
| Server production | không chạy | — | an toàn |

## 2. Quyết định
**SKIPPED_RESOURCE_GUARD** — Không chạy `spark` 30 bot / bot stress trên staging vì RAM trống 1.23 GB < 2.5 GB và C: 7.64 GB < 10 GB, có nguy cơ làm treo hệ điều hành laptop 16 GB.

**Do đó mọi số liệu TPS/MSPT 30-bot/spark heapsummary: `NOT TESTED`** (chỉ có số liệu boot staging rỗng từ Chặng 4: Done 27.5s, TPS 19.57, MSPT 13.06ms, heap 1443/2048 MB).

## 3. Điều kiện chạy lại benchmark (khi chủ duyệt D2/D7)
1. Giải phóng C: (chuyển `BACKUPS`+`ARCHIVE`+`STAGING` ~6 GB sang E: hoặc ngoài) để C: ≥ 15 GB.
2. Đóng ứng dụng nền để RAM trống ≥ 4 GB.
3. Chạy:
```powershell
python SCRIPTS\p24_server_runner.py --srv STAGING\P27_TEST_READY --tag p29_spark --cmds "spark profiler start --timeout 30||spark heapsummary||spark tickmonitor --threshold 100%||stop" --xmx 2G --xms 1G
```
4. Chạy bot mineflayer tăng dần 5 → 10 → 20 → 30 (RAM đủ) để ghi `perf_baseline.json` cho Perf Diff Gate `IDEA-0964`.

## 4. Baseline tạm (để trống cho perf_baseline.json khi có số thật)
```json
{
  "status": "SKIPPED_RESOURCE_GUARD",
  "date": "2026-12-25",
  "free_ram_gb": 1.23,
  "c_free_gb": 7.64,
  "boot_done_seconds_last_measured": 27.533,
  "tps_empty_server": 19.57,
  "mspt_p50_empty_server": 13.06,
  "tps_30_bots": null,
  "mspt_p95_30_bots": null,
  "notes": "Không chạy spark/30-bot vì RAM trống 1.23 GB < 2.5 GB"
}
```
