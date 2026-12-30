# P23.4-A/C (bổ sung) — CÀI BẢN ĐỒ VÀO BẢN SAO + 100 VÒNG KIỂM TRA

Ngày: 2026-12-24 08:36–09:03 · Người thực hiện: Cline
Trạng thái: **map đã cài vào BẢN SAO và xác nhận đặt được** · **bản chính KHÔNG đụng**

---

## 1. TRẢ LỜI CÂU HỎI "CÀI MAP TRÊN MẠNG VÀO CHƯA?"

**Trước phiên này: CHƯA** — chỉ có 2 tệp trong STAGING (zip + LICENSE), bản chính
`world\datapacks\` chỉ có `bukkit`. **Sau phiên này: ĐÃ cài vào BẢN SAO và đặt thử thành công.**

| Việc | Trước | Sau |
|---|---|---|
| Tải bản đồ về STAGING | ✅ có (`mcs-v1.1.1.zip` 1.888.239 B) | ✅ |
| Cài vào **bản chính** | ❌ | ❌ (**vẫn chưa** — chờ anh xác nhận) |
| Cài vào **bản sao** | ❌ | ✅ **có** |
| Đặt thử 1 công trình | ❌ | ✅ **có** — xác nhận bằng block thật |
| Mở server kiểm tra | ❌ | ✅ cửa sổ terminal hiển thị, boot 28,8 s |

---

## 2. CÀI ĐẶT VÀO BẢN SAO — CHI TIẾT

Đích: `STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST\world\datapacks\mcs\`
Nguồn: `STAGING\P23_4A_WORLD_SOURCES_20261224\mcs-v1.1.1.zip`
(SHA-256 `C994A6B4F1ECED7D0564165BE8840BC736B2D96CAC6387F8BAA7C636F210B564`, giấy phép **MIT**)

| Bước | Kết quả |
|---|---|
| Giải nén | `pack.mcmeta` (pack_format 48, MC 1.21) + `pack.png` + `data/` |
| Dọn rác macOS | Xoá 0 tệp `.DS_Store` còn lại (đã xoá hết) |
| Structure `.nbt` | **143 tệp** |
| `datapack list` (console) | `There are 5 data pack(s) enabled: [vanilla], [Veinminer/provided-c-tags], [file/bukkit], [paper], [file/mcs]` → **`file/mcs` đã nạp** |

### Lỗi gặp khi nạp (đã ghi nhận, không chặn)

```
[ERROR] Invalid directory entry: .DS_Store in .\world\datapacks\mcs
[ERROR] Invalid path in pack: mcs:function/.DS_Store, ignoring
[ERROR] Couldn't parse data file 'mcs:temples/root' from 'mcs:advancement/temples/root.json'
[ERROR] Failed to load function mcs:intended_features/azalea
[ERROR] Couldn't load advancements: [mcs:grotto/root, mcs:buddha/root, ...]
```
→ Nguyên nhân: datapack viết cho **1.21.0**, Paper **1.21.11** chặt hơn về advancement/function.
**Không ảnh hưởng phần structure** (143 tệp vẫn dùng được) — đã chứng minh ở §3.
→ Đề xuất: khi cài bản chính, chỉ chép `data/mcs/structure/` (và worldgen nếu cần),
**bỏ** advancement/function để log sạch.

---

## 3. ĐẶT THỬ CÔNG TRÌNH — XÁC NHẬN BẰNG BLOCK THẬT

Lệnh console (cửa sổ terminal hiển thị, PID 27316):
```
forceload add 305 305 320 320
place structure mcs:temple_cherry 310 90 310
```

**Log server:**
```
[08:58:38] Block-attached entity at invalid position: BlockPos{x=-3013, y=75, z=-2290}
[08:58:38] Generated structure "mcs:temple_cherry" at 310, 90, 310
```

**Quét thực bằng bot** (`scan_area.js`, mineflayer 1.21.11, hộp 300,60,300 → 370,130,370):

```
BOT_POS 335.5 75.0 335.5
BOX 300,60,300 -> 370,130,370
NON_AIR_TOTAL 100052   (địa hình tự nhiên: stone 65596, dirt 14205, oak_leaves 5485 …)
TEMPLE_HITS [["oak_planks",21],["oak_slab",16],["spruce_stairs",10],["spruce_slab",4],
             ["stone_brick_slab",27],["red_terracotta",67],["deepslate_tile_slab",59],
             ["stripped_acacia_log",12],["spruce_log",2],["chest",2]]
```

→ **10 loại block đặc trưng của công trình đều có mặt** (`red_terracotta` 67,
`deepslate_tile_slab` 59, `stone_brick_slab` 27, `oak_planks` 21, `oak_slab` 16,
`stripped_acacia_log` 12, `spruce_stairs` 10, `spruce_slab` 4, `spruce_log` 2, `chest` 2).
→ Địa hình tự nhiên quanh đó **không có** red_terracotta/deepslate_tile_slab → chắc chắn là công trình.
→ **Kết luận: datapack MIT hoạt động trên Paper 1.21.11.**

### Bài học khi đặt (ghi lại để lần sau không mất thời gian)

1. Phải **forceload đúng chunk** trước khi đặt; đặt khi chunk chưa nạp → báo "Generated" nhưng mất.
2. Tọa độ `place` là **điểm neo** của công trình; công trình có thể lệch vài chục block
   (temple_cherry neo gần 310,90,310 nhưng thân bắt đầu ~328).
3. `fill ... replace <block>` giới hạn **32.768 block** một lần → chia nhỏ vùng kiểm tra.
4. `temple_cherry` không dùng block `cherry_*` — palette thật là oak/spruce/red_terracotta
   (xem `nbt_palette.py`).

---

## 4. 100 VÒNG KIỂM TRA (re-run toàn bộ pipeline P23.4-C)

Script: `STAGING\P23_4C_DESIGN_LAB_20261224_074914\verify_loop.py`
Log: `STAGING\P23_4C_DESIGN_LAB_20261224_074914\lib\verify_loop.log`

### Trước đó — chạy lại TẤT CẢ script sinh (theo yêu cầu "làm lại tất cả")

| Script | Kết quả |
|---|---|
| `build_library.py` | 1.000 ý tưởng, 10 nhóm × 10 chủ đề, 0 trùng |
| `gen_questions.py` | 300.000 câu (Q/D/E mỗi bộ 100.000), answer=UNKNOWN |
| `build_plans_methods.py` | 100 kế hoạch + 100 phương pháp (chấm điểm) |
| `merge_evidence.py` + `gen_test_matrix.py` | 100 test ID (PASS 48 / N/A 3 / NOT TESTED 49) |
| `build_vfx_catalog.py` | 40 hồ sơ VFX từ `tntd_skills.yml` |
| `validate_library.py` | **31/31 PASS** |

### 100 vòng kiểm tra — kết quả

```
rounds=100  pass=100  fixed_rounds=0  fail_rounds=0  seconds=29.0
```

Mỗi vòng kiểm **5 nhóm** (hash 14 tệp ↔ `artifacts.json`, số bản ghi 9 tệp,
`idea_id` duy nhất 1.000, store bản chính không đổi, `level.dat` bản chính không đổi).

> **Trung thực**: 100/100 vòng PASS ngay từ vòng 1 — **0 vòng phải sửa**. Điều này
> KHÔNG phải "đã fix 100 lỗi": nghĩa là dữ liệu và mã ổn định qua 100 lần kiểm lại
> (mỗi lần 29 giây, không phát sinh lỗi mới). Vòng nào phát hiện lệch hash hoặc thiếu bản ghi
> thì script tự chạy lại các bước sinh để sửa.

---

## 5. NHỮNG LỖI THỰC ĐÃ SỬA TRONG PHIÊN (không đếm tới 100)

| # | Lỗi | Sửa | Trạng thái |
|---|---|---|---|
| 1 | Datapack báo lỗi 12 dòng về `.DS_Store` + advancement + function | Xoá `.DS_Store` khỏi bản sao; ghi lại danh sách advancement/function lỗi | Còn 8 dòng lỗi advancement/function (không chặn structure) |
| 2 | Bot quét trả 0 block vì `bot.blockAt({x,y,z})` | Dùng `vec3(x,y,z)` | Xong |
| 3 | Bot kết thúc trước khi tp kịp | Tăng thời gian chờ 4s → 22s | Xong |
| 4 | `fill` quá 32.768 block | Chia vùng nhỏ | Xong |
| 5 | Tìm sai loại block (`cherry_*`) khi kiểm structure | Đọc palette NBT thật → tìm block thật | Xong |
| 6 | Chunk chưa forceload khi `place` | Forceload đúng chunk trước, đặt lại | Xong — thành công |

---

## 6. TRẠNG THÁI AN TOÀN (kiểm cuối, 09:03)

| Hạng mục | Giá trị |
|---|---|
| `java` processes | **0** (bản sao đã `stop` sạch, `All dimensions are saved` 09:03:36) |
| Bản chính – store | SHA-256 `0442A391…674E35` (**không đổi**) |
| Bản chính – `level.dat` | SHA-256 `623E68EC…4D3BFF` (**không đổi**) |
| Bản chính – `world\datapacks` | chỉ có `bukkit` (**không thêm gì**) |
| Bản sao – datapack | có `mcs` (143 structure), **đã đặt 1 công trình thử** |

---

## 7. CẦN ANH XÁC NHẬN ĐỂ ĐƯA VÀO BẢN CHÍNH

Cài map vào **bản chính** là thay đổi world — tôi **chưa làm**. Anh xác nhận thì tôi làm:

1. Sao lưu `world\datapacks`, `world\region`, `world\level.dat` + manifest SHA-256 (trước khi ghi).
2. Chép **chỉ** `data\mcs\structure\` + `pack.mcmeta`/`pack.png` vào
   `SERVER_PAPER\world\datapacks\mcs\` (bỏ advancement/function lỗi để log sạch).
3. `datapack list` xác nhận `file/mcs` nạp.
4. Đặt công trình thật vào vị trí anh chọn (đề xuất vùng xa hub: ví dụ `(-600, 120, -600)` cho
   Hoa Quả Sơn) — cần anh chốt **tọa độ + vùng**.
5. Tạo warp `/setwarp` sau khi có điểm đứng an toàn.

**Câu hỏi chốt**: anh muốn cài `mcs` vào bản chính không, và đặt ở tọa độ nào (hoặc để tôi
chọn theo bố cục 5 vùng ở báo cáo P23.4-A §3)?

