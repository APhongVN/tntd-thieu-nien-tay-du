# P35 — GATE E BENCHMARK RUNBOOK, BETA 30 NGÀY & CHECKLIST BẰNG CHỨNG (CHỜ CHỦ DUYỆT)

> **Chưa chạy** — chỉ dùng khi chủ đã (1) xác nhận Gate A–D bằng ảnh/clip client `1.21.11`, (2) trả lời D1–D12/D7, (3) cho phép mở server/cửa sổ console trực tiếp và benchmark. Không tự bật server ẩn. Không đụng `SERVER_PAPER\`, `SECRETS\`, `15_COMPREHENSIVE_AUDIT_READONLY\`.

## 1. Điều kiện tài nguyên trước benchmark 20–30 bot
- Ổ `C:` ≥ 10 GB trống (hiện 41.24 GB — đạt), `E:` ≥ 10 GB (hiện 22.39 GB — đạt).
- RAM trống ≥ 4 GB: hiện **~2.05 GB** vì còn 2 client `javaw.exe` PrismLauncher (PID 20848, 22616) của chủ — **không kill**; chờ chủ đóng hoặc chủ duyệt chạy mức thấp hơn.
- `spark` đã tích hợp sẵn trong Paper (`[spark] This server bundles the spark profiler`); không cần tải jar ngoài.
- Cần harness mineflayer 20–30 bot (hiện chỉ có script 1 bot cũ trong `STAGING\P23_3A_TESTCLIENT_20261224`). Khi chủ duyệt, tạo mới trong thư mục tạm `STAGING\P35_BOT_HARNESS\` (không commit `node_modules`, không đụng production), dùng tài khoản offline `BenchBot01..30` trên staging.

## 2. Chạy benchmark (chỉ sau khi chủ duyệt)
```powershell
# 1) Boot staging headless có ghi log, chạy các lệnh spark (console trực tiếp/ghi log, không ẩn)
python -u "C:\Users\ASUS\Desktop\TNTD_WORKSPACE\SCRIPTS\p24_server_runner.py" `
  --srv "C:\Users\ASUS\Desktop\TNTD_WORKSPACE\STAGING\P27_TEST_READY" `
  --tag gateE_spark_idle --cmds "spark health||spark tickmonitor --threshold 100%||spark heapsummary||phongadmin ops health||stop" `
  --boot-timeout 300 --delay 5 --xmx 1500m --xms 768m

# 2) Sau khi harness 20–30 bot sẵn sàng: boot server, cho bot kết nối, chạy spark tối thiểu 4–8h
#    (dùng cửa sổ console trực tiếp khi chủ ngồi máy; lưu log vào SCRIPTS\logs\p24_gateE_<tag>_<stamp>.log)
#    Lệnh console:
#      spark health
#      spark profiler start --timeout 300 --thread *
#      spark tickmonitor --threshold 100%
#      spark heapsummary
#      phongadmin status
#      ecoadmin reconcile
```
- Ghi số liệu thật vào `DOCUMENTATION\QA\perf_baseline.json`:
  - `tps_30_bots` (yêu cầu ≥ 19.5), `mspt_p95_30_bots` (yêu cầu ≤ 35ms), `heap_summary_4h/8h`, `status`, `date`, `free_ram_gb`, `c_free_gb`, `notes`.
- Điều kiện dừng an toàn: nếu TPS < 15 hoặc MSPT p95 > 65ms trong 2 phút liên tiếp hoặc RAM hệ thống còn < 0.5 GB → dừng bot, `stop` server, ghi `FAIL_PERF_GATE`.

## 3. Test 2 client thật (trade / market / friendly-fire)
1. Bật staging, 2 client MC `1.21.11` vào `127.0.0.1:25578` (tài khoản test riêng).
2. `/trade <player>`: đổi tiền LT + vật phẩm thường/custom không khóa; thử hủy, thoát giữa chừng, đổi giá; xác nhận `refundOnce` 1 lần, 0 mất/0 nhân đôi vật phẩm.
3. `/shop` (EconomyShopGUI): mua/bán khối, thử đặt đồ `tntd:*` vào ô bán → bị chặn.
4. `/ah sell` + `/ah` mua: kiểm thuế 5% + phí đăng 1%, hết hạn trả `/mail`, chặn đồ `/lock` và Công Đức.
5. Friendly-fire: 2 tướng đứng cạnh nhau, 1 người cast 4 chiêu (kể cả Ult) → đồng đội nhận **0 sát thương**; quái trong vùng nhận sát thương + VFX 5 tầng.
6. Sau test: `/ecoadmin reconcile` (và `reconcile sync` nếu lệch), chụp ảnh `/ecoadmin report` + `ledger`/`balances`, chạy lại `EconomyFuzzer10kTest`.

## 4. Beta 30 ngày whitelist (mẫu theo dõi)
- Bật whitelist khi chủ duyệt: `white-list=true`, `enforce-whitelist=true`; thêm player qua `/whitelist add`.
- File theo dõi đề xuất (tạo khi bắt đầu Beta): `DOCUMENTATION\QA\P35_BETA_30D_LOG.csv`
```csv
date,day,online_peak,severe_count,error_count,tickets_open,tickets_closed,ledger_sum_total,balances_lt_sum,gini_top10_share,island_hoaquason_complete,island_longcung_complete,island_diaphu_complete,island_thiendinh_complete,island_taythien_complete,notes
```
- Nguồn số liệu: `SCRIPTS\logs\p24_*.log` (lỗi `ERROR`/`SEVERE`), `/phongadmin status`, `/phongadmin ops health`, `/ecoadmin report`, ticket trong game `/report` (SQL `reports`) và Discord/log thủ công.
- Điều kiện PASS Beta: 0 lỗi nghiêm trọng kéo dài, TPS ≥ 19.5 / MSPT p95 ≤ 35ms ổn định, kinh tế không lạm phát mất kiểm soát (theo dõi Gini/top10 share), có tỷ lệ hoàn thành đảo + sửa lỗi phát sinh.

## 5. Security Gate cần chủ quyết trước Public 1.0
| Mục | Hiện trạng staging | Cần chủ quyết/duyệt |
|---|---|---|
| D1 Owner UUID duy nhất (`A_PhongVN` hay `truong12345`) | chưa chốt | D1(A/B/C) |
| 2FA/AuthMe/BCrypt + Zero-OP + `/elevate` | AuthMe có sẵn, chưa bật 2FA/BCrypt | D1 + duyệt cấu hình |
| `online-mode=false` | đang false (staging offline) | chủ chốt online-mode/AuthMe khi mở public |
| `enable-rcon=false` | đã tắt (`rcon.password` còn chuỗi cũ — không in ra) | xoá/để trống `rcon.password` khi deploy |
| `enable-command-block=false` | đã tắt | giữ nguyên |
| Secrets ACL | chưa có ACL offsite | D2/D3 |
| BlueMap HTTPS/WAF | `webserver.conf` chỉ HTTP port 8124, không SSL | chủ chọn hosting/domain + HTTPS/WAF (D3/D12) |
| Backup offsite 3-2-1 | chưa có offsite | chủ duyệt đích offsite + lịch |
| D8 JAR PhongGuard production | chưa rebuild/deploy (hash `9FB00051…9881`) | D8(A/B) |
| D9 API key AI thật | chưa có | D9(A/B) |
| D12 Tên miền + rank | chưa có tên miền thật | D12(A/B) |

## 6. Checklist bằng chứng Gate E (điểm mặc định 0 nếu thiếu)
- [ ] Ảnh/clip T1–T8 theo `23_` §Gate E (chat/tab/tooltip/GUI Việt, 13 NPC, `/help` `/tntd`, 4 ảnh map, bảng lệnh + `/shop` `/ah` `/skills` `/auraskills`, ≥5 GUI 54 ô, chuỗi 3 màn `/craft` + trade 2 client, 10 tướng × combo + model 3D).
- [ ] Ảnh 12–24 phù chú tiếng Việt + `/auraskills` Việt hóa + `/quests` Hồi 1 + 5 boss 3D BetterModel/telegraph.
- [ ] `spark` 20–30 bot: TPS ≥ 19.5, MSPT p95 ≤ 35ms, heap 4–8h ổn định (ghi vào `perf_baseline.json`).
- [ ] 2-client trade/market/friendly-fire: 0 dupe, reconcile khớp.
- [ ] Restore Drill đã PASS trên bản sao staging (`P35_RESTORE_DRILL_RESULT.json`); cần thêm drill/offsite theo duyệt của chủ.
- [ ] Beta 30 ngày whitelist: log lỗi/ticket + kinh tế (Gini/lạm phát) + tỷ lệ hoàn thành đảo.
- [ ] Security Gate 12/12 PASS sau khi chủ quyết D1–D12.
- [ ] Chủ trực tiếp kiểm định hoặc re-audit độc lập xác nhận ≥ 95/100 — **chỉ khi đó mới công bố điểm mới**.
