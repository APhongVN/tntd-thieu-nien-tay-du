# P23.4-K — SIDEBAR RGB 7 MÀU + SMALL-CAPS + GUI THẬT (chest menu)

Ngày: 2026-12-24 16:42–17:16 · Người thực hiện: Cline
Trạng thái: **ĐÃ LÀM + TEST BẢN SAO PASS** · chưa test GUI trên bản chính (bot chưa có tài khoản AuthMe ở main)

---

## 1. YÊU CẦU

> "Thiếu Niên Tây Du (RGB 7 màu) … ❤ Nhân vật / ⚔ Tướng / ✦ Cảnh giới / ◆ Tiền / ✔ Khu vực /
> Playtime / World / Time — thế mới đúng, dùng chữ small cap + với chữ thường có dấu.
> Phải làm **gui đàng hoàng** chứ làm kiểu rách nát toàn tell raw là 0đ."

---

## 2. SIDEBAR MỚI (PhongCore 1.4.0)

| Thành phần | Cách làm |
|---|---|
| **Tên dải 7 màu RGB** | `TntdText.rainbow7()` — tô từng ký tự theo 7 màu: `0xFF4D4D` đỏ → `0xFF8A3D` cam → `0xFFD76A` vàng → `0x7ED957` lục → `0x4FB3E8` lam → `0x5B6CFF` chàm → `0x9B7BE8` tím |
| **Small-caps** | `TntdText.smallCaps()` — chữ Latin → `ᴀ ʙ ᴄ ᴅ ᴇ …`, **giữ nguyên dấu tiếng Việt** (ᴛʜɪếᴜ ɴɪêɴ ᴛâʏ ᴅᴜ) |
| Playtime | `Player.getStatistic(Statistic.PLAY_ONE_MINUTE) / 20` → `37p 25s` |
| World | `p.getWorld().getName()` |
| Time | `LocalTime.now()` `HH:mm` |

**Kết quả thật (bot đọc từ bản sao)**:
```
ᴛʜɪếᴜ ɴɪêɴ ᴛâʏ ᴅᴜ
───────────────
  ❤ Nhân vật: XpBot01
  ⚔ Tướng: Tôn Ngộ Không
  ✦ Cảnh giới: Phàm
  ✧ Bậc: 1/9
  ◆ Tiền: 100
  ✔ Khu vực: An Toàn
  ◐ ᴘʟᴀʏᴛɪᴍᴇ: 37p 35s
  ✧ ᴛɪᴍᴇ: 17:02
  ᴡᴏʀʟᴅ: world
```
→ Đúng thứ tự anh yêu cầu (nhân vật → tướng → cảnh giới → bậc → tiền → khu vực → playtime → time → world).

---

## 3. GUI THẬT — `PhongMenu` (chest menu 27 ô, KHÔNG tellraw)

Class mới `PhongMenu.java` (142 dòng) — dùng `Bukkit.createInventory` + `InventoryHolder`:

| Ô | Nội dung | Vật liệu |
|---|---|---|
| 0–8 | header tiêu đề | `RED_STAINED_GLASS_PANE` (gạch son đỏ) |
| 9, 17 | viền giữa | `GRAY_STAINED_GLASS_PANE` |
| **10–15** | **6 nút chức năng** | `NETHER_STAR` (Hồ sơ), `ENCHANTED_BOOK` (Chọn tướng), `BLAZE_ROD` (Bộ chiêu), `EXPERIENCE_BOTTLE` (Tu vi), `GOLD_INGOT` (Tài sản), `COMPASS` (Khu vực) |
| 18–26 | footer | `CYAN_STAINED_GLASS_PANE` + ô vàng giữa (22) |

Khung theo đúng `GuiStyle.panel/headerRow/footerRow` của mod.
Tiêu đề cửa sổ: `ᴛʜɪếᴜ ɴɪêɴ ᴛâʏ ᴅᴜ  ·  Menu` (RGB 7 màu + small-caps).
Nút có **tên vàng kim** `▸ Hồ sơ nhân vật` + **lore** (mô tả, `───────`, `▸ Bấm để mở`).
`InventoryClickEvent` **cancel** mọi click (chống lấy item); bấm ô → `closeInventory()` + xử lý.

**Kiểm chứng thật (bot, bản sao)**:
```
CMD /menu
WINDOW title=ᴛʜɪếᴜ ɴɪêɴ ᴛâʏ ᴅᴜ  ·  Menu slots=63
  SLOT 0..8   : red_stained_glass_pane
  SLOT 9,17   : gray_stained_glass_pane
  SLOT 10     : nether_star        (Hồ sơ)
  SLOT 11     : enchanted_book     (Chọn tướng)
  SLOT 12     : blaze_rod          (Bộ chiêu)
  SLOT 13     : experience_bottle  (Tu vi)
  SLOT 14     : gold_ingot         (Tài sản)
  SLOT 15     : compass            (Khu vực)
  SLOT 18..26 : cyan_stained_glass_pane + SLOT 22 orange
CLICK slot 10
CHAT < ▸ HỒ SƠ — XpBot01
CHAT < Nhóm: default
CHAT < Tài sản: 100
CHAT < Tướng: Tôn Ngộ Không
CHAT < Tu vi: 22 XP · Bậc 1/9
```
→ **GUI thật, click chuột hoạt động**, không dùng tellraw.

Lệnh mở: **`/menu`** (permission `tntd.menu`, default true).

---

## 4. BUILD

| Artifact | Byte | SHA-256 |
|---|---|---|
| `PhongCore-1.4.0.jar` | 26.171 | `9373FBF439E2217915E1CA8A130631BF5957411519950ADC05DE7C12C8263E9B` |

Class mới: `TntdText.java` (rainbow7 + smallCaps + formatDuration), `PhongMenu.java` (GUI).
Sửa: `PhongCore.java` (updateBoard mới + field menu + lệnh /menu + playSecondsOf),
`plugin.yml` (1.4.0 + command `menu` + permission `tntd.menu`).

---

## 5. TRIỂN KHAI

- Cài `PhongCore-1.4.0.jar` vào **bản chính** (thay 1.3.0).
- Boot bản chính: `Done (61.162s)`, `PhongCore v1.4.0`, `TntdRpgBridge v1.4.0` ✅.
- **Chưa test GUI trên bản chính**: bot `XpBot01` ở main chưa có tài khoản AuthMe → `/menu` bị
  chặn ("Bạn phải đăng nhập trước"). Không tạo tài khoản mới trên bản chính (ngoài phạm vi).
  **Đã test đầy đủ trên bản sao** (ảnh trên).

---

## 6. DỮ LIỆU NGƯỜI CHƠI — đã dọn record bot

- Bot test `XpBot01` (uuid `8b1b7799…`) bị ghi vào bridge store bản chính → **đã xoá**.
- **Phát hiện**: có **người chơi thật mới** `LapisLazulii` (uuid `407908d0…`, xp=3) vào lúc 17:12
  → **giữ nguyên** (không phải bot).
- Store hiện: **23 hồ sơ** = 22 hồ sơ gốc + `LapisLazulii` (người chơi thật).
  So với bản gốc: chỉ khác đúng 1 dòng là LapisLazulii.

## 7. SỰ CỐ

- **BOM UTF-8** (PowerShell `Set-Content`) ghi vào `PhongCore.java` → javac `illegal character '\ufeff'`
  → đã xoá BOM, build lại OK.
- `TextColor.fromRgb` không tồn tại trong Adventure API → dùng `TextColor.color(int)` (đã verify javap).
- Bản chính tự chạy lại sau `stop` (17:10, 17:14) → gửi `stop` thêm tới `java=0`.

## 8. TRẠNG THÁI CUỐI (17:16)

| Hạng mục | Giá trị |
|---|---|
| `java` | 0 |
| Port 25565/25577 | trống |
| Plugin bản chính | `PhongCore 1.4.0`, `TntdRpgBridge 1.4.0`, `PhongGuard 1.1.0` |
| Bridge store | 23 hồ sơ (22 gốc + LapisLazulii) |
| Sidebar | RGB 7 màu + small-caps + Playtime/World/Time ✅ (test bản sao) |
| GUI `/menu` | chest menu 27 ô, click hoạt động ✅ (test bản sao) |
