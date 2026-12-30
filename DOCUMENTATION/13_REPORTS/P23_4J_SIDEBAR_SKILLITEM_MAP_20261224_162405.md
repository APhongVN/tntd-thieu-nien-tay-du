# P23.4-J — SIDEBAR/TAB THEO PALETTE MOD, SKILL CLICK CHUỘT PHẢI, MAP VÀO BẢN CHÍNH

Ngày: 2026-12-24 16:00–16:24 · Người thực hiện: Cline
Trạng thái: **PARTIAL** — làm xong 3/6 việc; 3 việc còn lại ghi rõ lý do.

| # | Yêu cầu | Kết quả |
|---|---|---|
| 1 | Sidebar/tab đẹp theo mod | ✅ **XONG** — PhongCore 1.3.0 (palette + glyph mod) |
| 2 | Skill click chuột phải item | ✅ **XONG** — TntdRpgBridge 1.4.0 (`SkillItems`) |
| 3 | Map vào bản chính | ✅ **XONG** — 143 structure vào `world\datapacks\mcs` |
| 4 | Style chat kiểu AntiLog/PhongProfile/PhongAuth | ⚠️ **CHƯA** — không có source "antilog acc"/"phong profile" trong máy |
| 5 | Hiệu ứng skill (VFX) | ⚠️ **CHƯA** — cần client thật để đo; chưa dựng |
| 6 | Resource pack tự tạo | ⚠️ **CHƯA** — `RESOURCEPACKS\` rỗng |

---

## 1. SIDEBAR + TAB THEO PALETTE CỦA MOD (PhongCore 1.3.0)

**Nguồn thiết kế thật đã đọc**:
- `PROJECTS\ThieuNienTayDu\src\main\java\A_TNTD\rpg\gui\TntdPalette.java` (7.509 B)
- `...\gui\TntdGlyphs.java` (4.326 B)
- `...\systems\ScoreboardManager.java` (18.217 B)

**Đã chép vào PhongCore** (2 class mới + viết lại `updateBoard`):
- `TntdPalette.java` — 19 màu RGB hex (`GOLD 0xFFD76A`, `JADE 0x2FBF9E`, `AZURE 0x4FB3E8`,
  `VERMILION 0xD9482F`, `IVORY 0xF2ECDD`, `MIST 0x9AA3B2`, `BASALT 0x232631`, `SAND 0xD8B87A`,
  `VITAL_GOLD 0xFFD24A`, `VITAL_HP 0xFF5C5C`…), `RANK_TIER[9]`, `rankTier()`, `darken()`.
- `TntdGlyphs.java` — glyph **BMP-only** (an toàn font vanilla): `❤ ✦ ⚔ ✚ ✧ ◐ ◆ ❖ ✔ ✖ ◈ ○ ★ ▸ ◎ ⟲`
  + glyph ngũ cõi `☁ ☸ ≈ ☠ ♨`.
- `updateBoard()` viết lại: dùng `TextColor.color(rgb)` (API Adventure — đã verify
  `TextColor.color(int)` sau khi `fromRgb` không tồn tại).

**Kết quả thật (bot đọc scoreboard bản sao)**:
```
✦ THIẾU NIÊN TÂY DU ✦
───────────────
  ❤ Nhân vật: XpBot01
  ⚔ Tướng: chưa chọn
  ✦ Cảnh giới: Phàm
  ✧ Bậc: 1/9
  ✔ Khu vực: An Toàn
  ❖ Quyền: default
  ◆ Tiền: 100
Người tạo: A_PhongVN
```
Tab header/footer: `✦ THIẾU NIÊN TÂY DU — <bậc>` / `Tướng: …` / `Tu vi: N · Bậc n/9` /
`/help — bảng lệnh Tân Thủ`.

Build: `PhongCore-1.3.0.jar` **18.964 B** SHA `0672551BEA47A347EDFEDD2DE7E75FD92D429B02784F4A2E0195ACAAAF7FBA09`.

---

## 2. SKILL CLICK CHUỘT PHẢI ITEM (TntdRpgBridge 1.4.0)

**Class mới**: `SERVER_PAPER\src\main\java\vn\tntd\bridge\SkillItems.java`

| Phần | Chi tiết |
|---|---|
| Item | 4 "Linh Bài" ở ô hotbar 1–4: `nether_star`, `blaze_powder`, `ender_eye`, `prismarine_shard` |
| Tên | `§6§l★ §fKim Co Bong` … (glyph ★ ✧ ❖ ✦) |
| Lore | Tướng, "Cách dùng: Chuột phải", số chiêu, `ID: TNTD_...` (để nhận diện) |
| Bắt sự kiện | `PlayerInteractEvent` — `RIGHT_CLICK_AIR` **và** `RIGHT_CLICK_BLOCK` |
| Người chơi nhận | khi chạy `/chontuong <số\|tên>` → `SkillItems.give(p, hero)` |
| Gọi chiêu | qua `SkillCast.cast(...)` — **giữ nguyên** hồi chiêu + Linh Khí |

**Kiểm thử thật (bot, bản sao)**:
```
CMD /chontuong 1
✔ Đã chọn tướng: Tôn Ngộ Không
Đã nhận 4 Linh Bài ở ô 1-4 — Chuột phải để dùng chiêu.
HOTBAR: 36:nether_star | 37:blaze_powder | 38:ender_eye | 39:prismarine_shard
RIGHT-CLICK slot 0  → ✦ Kim Co Bong (-15 Linh Khí)
RIGHT-CLICK slot 1  → ✦ Can Dau Van (-40 Linh Khí)
```
→ **click chuột phải item thi triển chiêu được**, trừ đúng Linh Khí.

Build: `TntdRpgBridge-1.4.0.jar` **22.630 B** SHA `C4B39BFE1426B8BC6DF792A7F454CC2E09E56EEFDD34C1EA15D411933367A3FE`.

---

## 3. MAP VÀO BẢN CHÍNH (143 structure)

Trước: `world\datapacks` chỉ có `bukkit`.
Sau: **`bukkit, mcs`** — chép từ bản sao đã test (P23.4-A):
- `pack.mcmeta` (pack_format 48), `pack.png`
- `data\mcs\structure\` — **143 tệp .nbt** (temple/castle/tower/fleet/sky_palace/village/buddha)

**Chỉ chép `structure/`** (bỏ `advancement`, `function`, `tags`, `worldgen` vì datapack viết cho 1.21.0
gây lỗi parse trên 1.21.11 — đã thấy 8 dòng ERROR ở bản sao). JAR/plugins khác không đụng.

---

## 4. CHƯA LÀM (ghi rõ lý do)

| Việc | Lý do | Cách làm tiếp |
|---|---|---|
| **"Style chat kiểu AntiLog acc, PhongProfile"** | Trong máy **không có source** của "antilog acc"/"phong profile" (chỉ có `phongauth.json` là dữ liệu mật khẩu). Đã tìm toàn workspace — không có thư mục/tệp nào khớp | Cần chủ server chỉ tên tệp/jar cụ thể, hoặc tôi tự thiết kế style chat mới theo palette TNTD (đã có `TntdPalette`) |
| **Hiệu ứng skill (VFX)** | Chưa dựng; muốn "đẹp, xịn" cần xem trên client thật để tinh chỉnh (không có client trong phiên) | Tôi làm hồ sơ VFX (đã có 40 skill trong `tntd_skills.yml`), dựng thử 1–2 chiêu rồi cần anh vào xem |
| **Resource pack** | `RESOURCEPACKS\` rỗng; cần thiết kế bộ asset (font, icon skill, GUI) | Tôi tạo pack gốc 1.21 (pack.mcmeta + font + item model) rồi bàn giao |

---

## 5. FILE ĐÃ SỬA / TẠO

**Sửa (bản chính)**:
- `plugins\PhongCore-1.3.0.jar` (thay 1.2.0 — sidebar/tab mới)
- `plugins\TntdRpgBridge-1.4.0.jar` (thay 1.3.0 — skill chuột phải)
- `world\datapacks\mcs\` (mới — 143 structure)

**Tạo mới**:
- `src\main\java\vn\tntd\bridge\SkillItems.java`
- `phong\...\core\TntdPalette.java`, `TntdGlyphs.java`
- `STAGING\P23_3A_TESTCLIENT_20261224\skill_item_test.js`
- Báo cáo này

## 6. TRẠNG THÁI CUỐI (16:24)

| Hạng mục | Giá trị |
|---|---|
| `java` | 0 (đã dừng sạch) |
| Plugin bản chính | 24 JAR — `TntdRpgBridge 1.4.0`, `PhongCore 1.3.0`, `PhongGuard 1.1.0` |
| `world\datapacks` | `bukkit, mcs` (143 structure) |
| Bridge store | 22 hồ sơ |
| Lệnh | 0 lệnh chứa chữ "Phong" (P23.4-I) |
| Message | `[PhongAuth]` + `❖ Người tạo mod: A_PhongVN` |

**Chưa test trên bản chính** sau khi cài PhongCore 1.3.0 + TntdRpgBridge 1.4.0 (chỉ test bản sao).
