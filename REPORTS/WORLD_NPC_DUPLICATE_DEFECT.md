# WORLD_NPC_DUPLICATE_DEFECT.md — Defect: NPC trùng trong TNTD_RADMIN_WORLD

> Phát hiện 17/12/2026 khi verify world `TNTD_RADMIN_WORLD` (copy từ TNTD_QA_P12).
> severity: MAJOR (ảnh hưởng gameplay NPC + có thể gây duplicate reward qua NPC).

## Mô tả
World có **29 NPC** trong `tntd_data/tntd_npcconfig.json`, nhưng nhiều tên trùng:

| Tên | Số lượng |
|---|---|
| Thương Nhân Thương Hội | 3 |
| Trọng Tài Võ Đài | 3 |
| Chủ Đấu Giá | 3 |
| Võ Sư Luyện Chiến | 3 |
| Chưởng Khố Ngân Hàng | 3 |
| Thiên Quan / Thiền Sư / Hải Vương / Quan Âm / Quân Sư Yêu Tộc | 2 mỗi tên |

## Nguyên nhân (từ dữ liệu thực tế)
- Một số NPC có `stableKey` đầy đủ (vd `market_thuong_nhan`), một số `stableKey: ""` (NPC nội thất realm: Thiên Quan, Thiền Sư...).
- Named-dup guard (P11 fix, `hasNpcNamed()`) chỉ chặn trùng khi stableKey/name khớp; NPC nội thất có stableKey trống nên guard không phân biệt → khi world được bake/re-run nhiều lần (P10 + P11 NPC expansion + QA server run), các NPC này tích lũy trùng.
- Đây là defect CÓ SẲN trong world QA nguồn, không phải do lệnh copy của tôi tạo ra (copy 0 diff vs source).

## Bằng chứng
- `tntd_npcconfig.json` trong `saves/TNTD_RADMIN_WORLD/tntd_data/`.
- 29 entry, group-by-name cho thấy trùng như bảng trên.
- Các entry trùng có `uuid` khác nhau (mỗi lần bake sinh uuid mới) nhưng cùng name + stableKey trống.

## Đề xuất khắc phục (CHƯA tự sửa — cần owner duyệt vì đụng world + source)
1. **Dedup world**: viết script/server-command xoá các NPC trùng, giữ 1 NPC mỗi stableKey/name hợp lệ. Cần chạy trong server context (Fabric) hoặc edit JSON khi world đóng.
2. **Fix source**:确保 NPC nội thất realm cũng có stableKey ổn định (vd `thien_dinh_thien_quan`) để named-dup guard hoạt động. Đây là lỗi source NpcManager/NPCConfigManager — đối chiếu PHASE_11 report đã nói "stableKey persisted + named-dup guard" nhưng rõ ràng chưa覆盖 NPC nội thất.
3. **Regression test**: thêm test kiểm tra 0 NPC trùng name trong config sau bake.

## Trạng thái — ĐÃ SỬA ở tầng world data (an toàn, 17/12/2026)
- **Đã dedup** `tntd_npcconfig.json` trong `TNTD_RADMIN_WORLD`: 29 → **14 NPC**, 0 trùng tên.
- Backup trước khi sửa: `tntd_npcconfig.json.bak_dedup_20261217-013501`.
- World đang đóng (0 Minecraft process) khi chạy → an toàn.
- 14 NPC sau dedup gồm đủ 10 NPC chuẩn + 4 NPC bổ sung hợp lệ (Hoa Quả Sơn Thủ Vệ, Tử Vi Tiên Tử, Thương Nhân Tam Giới, Chưởng Sự Bang Hội). Không xoá nhầm NPC hợp lệ.
- **Source Java KHÔNG sửa** (vẫn cần fix gốc để prevent tái phát khi bake lại — xem đề xuất §khắc phục số 2). Defect source-level vẫn OPEN cho các world bake mới.
- Rollback: xoá `tntd_npcconfig.json` hiện tại, khôi phục từ `.bak_dedup_...` nếu cần.