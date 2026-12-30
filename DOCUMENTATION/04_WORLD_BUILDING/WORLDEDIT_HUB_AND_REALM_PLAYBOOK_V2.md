# WORLDEDIT PLAYBOOK V2 — Sửa Lỗi Hub & Dựng Bộ Kit Tây Du (`worldedit-mod-7.4.2.jar`)

> **Áp dụng CHỈ trên bản sao:** `TNTD_MapMoi_20261217\minecraft\saves\TNTD_WORLD_V2_STAGING` *(KHÔNG chạy trên `TNTD_RADMIN_WORLD`)*.
> **Mod đã cài sẵn:** `worldedit-mod-7.4.2.jar` (kết hợp `ledger-1.3.19.jar` để rollback nếu sửa nhầm).
> **Nguyên tắc:** Mọi lệnh dùng `//undo` được ngay; làm theo đúng thứ tự từ **1 → 6**.

---

## 1. Sửa 4 lỗi thị giác gấp (từ ảnh chụp QA `005`, `010`, `012`, `014`)

### 1.1. Lỗi `012` — Lỗ thủng 3×2 trên quảng trường Hub
1. Đứng ngay góc tây-bắc lỗ, cầm `//wand` chọn 2 góc đối diện của vùng lỗ.
2. Chạy:
```mcfunction
//replace air stone_bricks,cracked_stone_bricks,polished_andesite
```
*(Nếu dưới lỗ còn hang rỗng thì lấp tầng dưới trước bằng `//set cobblestone` rồi lát nền tầng trên bằng lệnh trên.)*

### 1.2. Lỗi `010` — Nước tràn sàn Hub & kệ sách chắn NPC `Tử Vi`
1. Chọn vùng sàn có nước tràn quanh Hub:
```mcfunction
//replace water air
//replace flowing_water air
```
2. Chọn 2–3 kệ sách sát mặt `Tử Vi Tiên Tử` để mở tầm nhìn 3+ block quanh NPC:
```mcfunction
//replace bookshelf air
```
*(Sau đó đặt lại kệ sách lùi sát tường sau lưng NPC 4 block để giữ vẻ thư phòng mà không chắn mặt.)*

### 1.3. Lỗi `014` — Hầm đất tối 2 block nối sang Võ Đài (Arena)
1. Chọn dọc trục hầm nối Hub `(0,141,0)` → Arena `(+80,141,0)` (rộng 5 block, cao 5 block):
```mcfunction
//set air
//hollow
//replace stone,dirt,granite,diorite,andesite stone_bricks,chiseled_stone_bricks,cracked_stone_bricks
```
2. Đặt sàn đá phối màu + rải đèn lồng dẫn đường mỗi 6 block:
```mcfunction
//replace stone_bricks polished_andesite
```
*(Cắm thêm `spruce_fence` + `lantern` treo hai bên vách và dựng cổng chào `red_nether_bricks` + `gold_block` trước cửa Arena.)*

### 1.4. Lỗi `005` — Cổng Linh Sơn gắn vào vách đất thô
1. Chọn vùng vách đất xung quanh cổng Linh Sơn (mở rộng `6` block mỗi bên):
```mcfunction
//replace dirt,coarse_dirt,grass_block stone,andesite,mossy_cobblestone,mossy_stone_bricks
```
2. Dọn không gian trước cổng thành bậc thềm rộng `9×6`, lót `smooth_stone_slab` + `mossy_stone_bricks` và đặt 2 cột đèn đá hai bên cửa cổng.

---

## 2. Bộ bảng vật liệu (Palette) chuẩn copy-paste cho 6 khu vực

| Khu vực | Tường / Cột | Mái / Vòm | Nền / Bậc | Ánh sáng điểm nhấn |
|---|---|---|---|---|
| **Hub** | `mangrove_planks`, `stripped_mangrove_log`, `quartz_block` | `deepslate_tiles`, `gold_block` (viền) | `60%stone_bricks,25%polished_andesite,15%cracked_stone_bricks` | `lantern`, `froglight` (giấu) |
| **Thiên Đình** | `quartz_block`, `calcite`, `mangrove_log` (cột son) | `deepslate_tiles`, `gold_block`, `yellow_concrete` | `smooth_quartz`, `diorite` | `sea_lantern`, `ochre_froglight`, `end_rod` |
| **Linh Sơn** | `calcite`, `stripped_spruce_log`, `white_terracotta` | `deepslate_tile_stairs`, `dark_oak_stairs` | `mossy_stone_bricks`, `andesite`, `gravel` | `lantern`, `candle`, `shroomlight` |
| **Long Cung** | `prismarine_bricks`, `quartz_block`, `cyan_stained_glass` | `dark_prismarine`, `oxidized_copper` | `prismarine`, `sea_lantern` (dưới kính) | `sea_lantern`, `conduit` |
| **Địa Phủ** | `polished_blackstone_bricks`, `deepslate_bricks`, `basalt` | `polished_blackstone_stairs`, `crying_obsidian` | `deepslate_tiles`, `basalt` | `soul_lantern`, `soul_fire`, `amethyst_cluster` |
| **Yêu Vực** | `blackstone`, `nether_bricks`, `red_nether_bricks` | `blackstone_stairs`, `magma_block` (nhấn) | `basalt`, `coarse_dirt`, `gravel` | `magma_block`, `soul_lantern`, `shroomlight` |

---

## 3. Lệnh WorldEdit tạo Đảo Mây (Thiên Đình) & Rặng Núi (Linh Sơn / Yêu Vực)

```mcfunction
# Đảo mây nổi dưới Thiên Đình (đứng tại tâm đáy)
//sphere 55%white_wool,30%white_concrete_powder,15%white_stained_glass 10,4,10
//smooth 2

# Ao sen Thiên Đình
//cyl water 7,1
//replace water[level=0] lily_pad 0.08

# Bo vách đá tự nhiên cho Linh Sơn (cọ brush cầm tay)
/brush sphere 45%stone,30%andesite,15%mossy_cobblestone,10%calcite 3
/brush smooth 3
```

---

## 4. Tận dụng `image2map-0.12.1+1.21.11.jar` cho tranh thủy mặc & biển hiệu
- Đã cài sẵn trong `mods/` → xuất tranh/biển hiệu PNG (kích thước `128×128` hoặc `256×128`) gắn lên `ItemFrame` ngay trên cổng Thương Hội, Võ Đài, Bảng Thông Báo Hub.
- **100% khách Vanilla thấy sắc nét không cần cài mod!**

---

## 5. Checklist chụp ảnh nghiệm thu (tắt Shader trước khi chụp!)
- **Hub (`6` góc):** Spawn POV, Aerial tổng thể, Chợ Tây, Võ Đài Đông, Cụm 5 Cổng, Ban đêm.
- **5 Realm (`≥ 4` góc/realm):** Cổng vào, Toàn cảnh, Nội thất đại điện, Góc điểm nhấn.
