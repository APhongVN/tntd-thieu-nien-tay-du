# DATAPACK_DESIGN.md — Đánh giá + Design datapack TNTD (T-021)

> Ngày 17/12/2026. Trạng thái world TNTD_RADMIN_WORLD: `datapacks/` rỗng (0 file) → có chỗ thêm giá trị.
> Nguyên tắc §15: không tạo datapack rỗng; mỗi datapack phải validate; core gameplay không phụ thuộc resource pack.

## 1. Khả năng Minecraft 1.21.11 (datapack vs mod vs resource pack)

| Khả năng | Datapack thuần? | Cần mod server? | Cần resource pack? | Cần client mod? |
|---|---|---|---|---|
| Functions (/function, macro) | CÓ | không | không | không |
| Loot tables (sửa drop vanilla) | CÓ | không | không | không |
| Recipes (crafting/smithing) | CÓ | không | không | không |
| Advancements + predicate | CÓ | không | không | không |
| Structures (placement template) | CÓ | không | không | không |
| Worldgen (feature/placement) | CÓ (phức tạp) | không | không | không |
| Item components (1.20.5+) / custom model data | CÓ (metadata) | không | CÓ (model/texture) | không |
| Display entities (text/item display) | CÓ (spawn qua function/summon) | không | không (model mặc định) | không |
| Custom item/block/entity registry | KHÔNG | CÓ | khuyến nghị | CÓ (render) |
| Custom ScreenHandler/GUI | KHÔNG | CÓ | không | CÓ |
| Custom packet/payload | KHÔNG | CÓ | không | CÓ (nếu client cần nhận) |

**Kết luận:** thứ gì vanilla-client phải thấy mà không mod → làm bằng datapack (function/loot/advancement/structure/display entity) hoặc mod server-side push qua vanilla protocol (scoreboard/bossbar/actionbar/tellraw/book). Custom registry/screen/packet = bắt buộc client mod → tránh cho core gameplay.

## 2. Datapack đề xuất (có giá trị thực, vanilla-compat, KHÔNG rỗng)

### DPD-1: TNTD World Functions
- `/function tntd:realm/<name>` — teleport nhanh tới 5 realm (bổ sung portal, dự phòng khi portal lỗi).
- `/function tntd:hub/return` — về Hub an toàn.
- `/function tntd:trial/reset <wing>` — reset trạng thái Kiếp Nạn (admin).
- Giá trị: navigation + admin tool, chạy thuần function, vanilla thấy.

### DPD-2: TNTD Trial Content (loot + advancement)
- Loot table cho 81 Kiếp Nạn chamber (sửa drop barrel/boss theo wing) — thuần loot_table JSON.
- Advancement theo tiến trình (khám phá realm, hoàn thành wing, đột phá rank) — thuần advancement JSON + predicate.
- Giá trị: chiều sâu progression, reward hấp dẫn, không cần mod.

### DPD-3: TNTD Realm Mechanics (structure/function)
- Structure NBT template cho công trình nhỏ còn thiếu (đài ký hiệu, bảng chỉ dẫn realm) — đặt bằng `/place` hoặc structure.
- Function đặt biển báo/lighting ở realm anchor.
- Giá trị: hoàn thiện map, đồng bộ phong cách Tây Du.

### DPD-4: TNTD Quality of Life
- Recipe sửa đổi (vd công thức quy đổi nguyên liệu Kiếp Nạn) — thuần recipe JSON.
- Function QoL (vd `/function tntd:qol/restock` refill barrel trial).
- Giá trị: giảm ma sát gameplay.

## 3. Resource pack (optional, KHÔNG bắt buộc)
- Chỉ dùng cho: item model/texture đẹp hơn (custom model data), sound, language.
- **Fallback bắt buộc:** nếu player từ chối resource pack, mọi thứ vẫn chơi được vì gameplay cốt lõi = datapack + vanilla protocol (không phụ thuộc RP).
- RP đặt trong `TNTD_WORKSPACE/RESOURCEPACKS/`, phát hành tùy chọn (server có thể force-pack nhưng TNTD KHÔNG force cho core).

## 4. Trạng thái + gate
- Trạng thái: **DESIGNED** (chưa build datapack thật).
- Gate còn lại: build từng datapack (JSON/function) → validate (`/datapack` load + `/function` chạy thử) → cần owner launch để verify trong game (§2 RUNTIME_VERIFIED).
- KHÔNG tuyên bố datapack hoạt động khi chưa load thử trong game.
- Ghi vào ledger: Phase 6, có thể build độc lập (JSON) nhưng validate runtime cần owner.

## 5. Đề xuất thứ tự implement (khi được duyệt)
1. DPD-1 (World Functions) — đơn giản nhất, giá trị navigation cao.
2. DPD-2 (Trial loot/advancement) — giá trị progression.
3. DPD-3/4 — hoàn thiện sau.
Mỗi datapack: build JSON → place vào `TNTD_WORKSPACE/DATAPACKS/` → owner copy vào world `datapacks/` → `/reload` → test.