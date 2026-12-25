# NPC_STABLE_ID_AUDIT.md — Root Cause Investigation (P13 / BLK-03)

> Ngày 17/12/2026. Điều tra toàn bộ NPC lifecycle qua source thực tế (read-only trên source gốc).

## 1. Bằng chứng thực tế (world TNTD_RADMIN_WORLD)
- 14 NPC sau dedup. Phân tích `tntd_npcconfig.json`:
  - **4 NPC CÓ stableKey**: `market_thuong_nhan`, `arena_trong_tai`, `market_auction`, `market_banker` (expansion NPCs — Võ Đài/Thương Hội).
  - **10 NPC stableKey RỖNG**: Thiên Quan, Thiền Sư, Hải Vương, Quan Âm, Quân Sư Yêu Tộc (interior realm NPCs) + Hoa Quả Sơn Thủ Vệ, Võ Sư Luyện Chiến, Tử Vi Tiên Tử, Thương Nhân Tam Giới, Chưởng Sự Bang Hội.

## 2. Root cause THẬT (không phải triệu chứng)

### 2.1 Hai hệ spawn khác nhau, chỉ MỘT gán stableKey đúng
- `spawnExpansionNpcs` (NpcManager.java:206): gán `setStableKey(id, key)` với key từ `EXPANSION_NPC_SPECS` (arena_trong_tai, v.v.) → **4 NPC có key**.
- `spawnInteriorNpcs` (NpcManager.java:139): CÓ gọi `setStableKey(id, key)` với key từ `INTERIOR_NPC_SPECS` (thien_dinh_thien_quan, v.v.).

### 2.2 Nguyên nhân interior NPC mất stableKey
Interior NPC (Thiên Quan...) được spawn lần đầu ở **P10 bake** TRƯỚC khi hệ stableKey P10.7/P11.5 hoàn thiện. Khi đó:
- Spawn không gán stableKey (code cũ) → stableKey = "" trong config.
- Sau này `spawnInteriorNpcs` chạy lại: `findByStableKey(key)` trả null (vì key rỗng, không match) → KHÔNG skip.
- FALLBACK `hasNpcNamed(overworld, name)`: so sánh **tên hiển thị CÓ §code màu** (vd `§6§lThương Nhân`). Nếu tên trong config khác biệt ký tự màu/format so với `INTERIOR_NPC_SPECS` name → so sánh literal FAIL → spawn trùng.
- Kết quả: NPC cũ (stableKey rỗng) vẫn còn + NPC mới (có key) được spawn → duplicate. Đây chính là 29 NPC ban đầu (10 tên trùng x2-3).

### 2.3 Lỗ hổng thiết kế身份 (identity)
1. **stableKey không được backfill** cho NPC legacy (stableKey rỗng) → `findByStableKey` mù với NPC cũ.
2. **hasNpcNamed dùng tên hiển thị có §code** → so sánh mong manh, đổi màu là duplicate.
3. **Không phân biệt NPC template (spec) vs NPC instance (entity)** → không reconcile được instance cũ về template.
4. **Identity gắn với runtime UUID** (config map key = UUID entity) → UUID đổi khi respawn/restart làm orphan config.
5. **Không có dimension/world scope** trong key → NPC cùng key ở dimension khác nhau xung đột.

## 3. Các file liên quan (cần sửa)
| File | Vai trò | Vấn đề |
|---|---|---|
| `systems/NpcManager.java` | spawnInteriorNpcs/spawnExpansionNpcs/hasNpcNamed | dedup bằng tên §code; không backfill key |
| `config/NPCConfigManager.java` | lưu/tải stableKey, findByStableKey | findByStableKey không xử lý key rỗng đúng; không có namespace/version |
| `ModEvents.java:354-357` | gọi spawn khi bake + mỗi tick | spawnExpansionNpcs chạy "cheaply when stable keys exist" — nhưng key rỗng làm nó chạy lại spawn |
| `world/RealmInteriorBaker.java` | readManifestAnchors | nguồn anchor |

## 4. Hướng sửa (P13) — xem NPC_PERSISTENCE_DESIGN.md
- Backfill stableKey cho NPC legacy bằng cách map tên-sạch (strip §code) → spec key.
- Đổi dedup từ tên-§code sang **stableKey + position proximity** (chống duplicate thật sự).
- Thêm namespace + version vào identity; phân biệt template vs instance.
- Migration an toàn: không xóa NPC có ownership chưa rõ; idempotent reconciliation.