# NPC_PERSISTENCE_DESIGN.md — Thiết kế định danh NPC bền vững (P13)

> Mục tiêu: NPC identity STABLE, UNIQUE, PERSISTENT, RECOVERABLE qua mọi world lifecycle.
> basado trên root cause NPC_STABLE_ID_AUDIT.md.

## 1. Mô hình định danh mới

### 1.1 Tách TEMPLATE vs INSTANCE
- **NPCTemplate** (spec tĩnh trong code): `stableKey` (namespace-scoped), realmAnchorKey/hubOffset, type, name, profession. Đây là "công thức" NPC — không đổi.
- **NPCInstance** (entity runtime): UUID entity (đổi khi respawn), vị trí, dimension, world. Instance thuộc về một template qua stableKey.

### 1.2 StableKey có namespace + version
Format: `tntd:v1:<realm>:<role>` (vd `tntd:v1:thien_dinh:thien_quan`).
- Namespace `tntd` → tránh đụng key hệ khác.
- Version `v1` → cho phép migration schema sau.
- Realm/scope → phân biệt dimension/world, chống xung đột cùng role ở nơi khác.

### 1.3 Identity persistence
- Config lưu: `stableKey` (template), `instanceUuid` (entity hiện tại), `dimension`, `world`, `position`, `schemaVersion`.
- Khi restart: load config → map stableKey → instance. Nếu entity chết/respawn (UUID mới) → reconcile: entity mới nhận lại stableKey cũ (không spawn thêm).

## 2. Reconciliation idempotent

```
reconcile(server):
  for each template in TEMPLATES:
    existing = findByStableKey(template.key)
    if existing != null AND instanceAlive(existing): continue   # đã có, đúng
    if existing != null AND instanceDead(existing):
        # entity mất (chết/chunk unload) -> respawn tại position đã lưu, gán lại key
        respawn(existing) ; continue
    # chưa có instance -> spawn mới, gán key
    id = spawn(template) ; setStableKey(id, template.key) ; persist(id, template, pos, dim)
```
- Chạy 1 lần hay N lần đều cho cùng kết quả (idempotent): không tạo thêm NPC nếu đã có instance sống với key đó.
- Guard chống duplicate: kiểm tra BOTH stableKey AND (name-stripped + position proximity) — không chỉ tên §code.

## 3. Legacy migration (an toàn)
- NPC cũ stableKey rỗng: **backfill** bằng cách strip §code khỏi tên → map về template key nếu khớp.unique.
- KHÔNG xóa NPC có ownership chưa xác định (quy tắc §3). Nếu tên không map được template nào → giữ nguyên, đánh dấu `legacy:true`, không tự spawn đè.
- Migration chạy 1 lần, idempotent, có backup trước.

## 4. Dedup chuẩn mới (thay hasNpcNamed tên-§code)
- `findNpcByStableKey(key)` — primary.
- `findNpcNearby(pos, radius)` + `stripColor(name)` — secondary, chống trùng position.
- Không bao giờ dedup chỉ bằng tên hiển thị thô (dễ false-positive/negative vì §code).

## 5. Lifecycle coverage (test matrix §4)
| Sự kiện | Xử lý |
|---|---|
| Initial world load | reconcile spawn theo template, gán key |
| Restart | load config, instance còn sống → skip; chết → respawn giữ key |
| Chunk unload/reload | entity tạm biến mất → reconcile phát hiện instanceDead → respawn đúng pos |
| Dimension reload | key có scope dimension → không lẫn |
| Player reconnect | không ảnh hưởng NPC (NPC là world entity, không phải player-bound) |
| Partial persistence | config corrupt → không tự spawn đè; log + giữ nguyên |
| Interrupted reconciliation | atomic: spawn + setKey + save trong cùng đơn vị; fail → rollback spawn |
| Legacy data | backfill strip-color map; không xóa ownership不明 |

## 6. World safety (§5)
- Test trên bản sao QA riêng (TNTD_RADMIN_WORLD đã có, backup trước).
- Không chạy lại bake trên Original World.
- Không xóa 14 NPC hiện có; migration chỉ backfill key + dedup có kiểm chứng.

## 7. Trạng thái
- DESIGN hoàn chỉnh. IMPLEMENT trong source workspace (đang migrate). 
- Test suite 12 mục §4 sẽ viết kèm implementation.