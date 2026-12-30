# 22. ISLANDS, 3-TIER CRAFTING, LOOT & ECONOMY CATALOG (V2)

> **Trạng thái:** Bản thiết kế chuẩn V2 (dựa trên đánh giá thực chiến của chủ dự án T7: Trade/Craft/Shop/AH/Rank/Lore đều dưới chuẩn).
> **Quyết định kiến trúc cốt lõi:**
> - **Chế tạo làm lại hoàn toàn theo kiến trúc 3 Tầng (Drill-down) trên GUI 54 ô**, tách bạch **Tổng Hợp / 5 Hải Đảo & Bí Cảnh / Sự Kiện**, không nhồi nguyên liệu lộn xộn.
> - **Shop & AH dùng plugin mã nguồn mở đã được chứng minh** (`EconomyShopGUI` + `Auction House` GPL-3.0 của ElaineQheart), không tự viết lại vòng xe lỗi từ đầu.
> - **Enchant mở rộng dùng `SuperEnchants` (Hangar, miễn phí) / `Custom Enchants` (TimCA, MIT, Modrinth)** — tuyệt đối không dùng bản crack của plugin trả phí.

---

## 1. QUY HOẠCH GUI 54 Ô & KIẾN TRÚC 3 TẦNG `/craft`

### 1.1. Vì sao GUI 54 ô (6 hàng × 9 cột) thay 27 ô?
- 54 ô cho phép: **Hàng 0** tiêu đề tab, **Hàng 1–3** hiển thị 27 ô nội dung/nguyên liệu có khoảng thở (border kính), **Hàng 4** mô tả/stats, **Hàng 5** thanh hành động (Trang trước `45`, Trang sau `46`, Quay lại `48`, Thông tin `49`, Kho `50`, Đóng `53`).
- Không còn cảnh nhét 14 item chật cứng vào 1 dòng gây khó đọc lore.
- Mọi GUI mới (`/tntd`, `/hero`, `/skills`, `/craft`, `/shop`, `/ah`, `/mail`, `/trade`, `/stats`, `/settings`) đều dùng chung `BaseScreen` 54 ô + nền kính `GRAY_STAINED_GLASS_PANE` / `BLACK_STAINED_GLASS_PANE` + item nhấn có `FURNACE`/`BOOK`/`ARROW`.

### 1.2. Luồng 3 Tầng Bắt Buộc Khi Bấm `/craft`
```
TẦNG 1 — CHỌN NHÓM CHẾ TẠO (54 ô)
├─ [Tổng Hợp]            → Nguyên liệu nền, vũ khí/giáp sơ cấp, thuốc, đan dược (dùng nguyên liệu thường)
├─ [Hải Đảo & Bí Cảnh]   → 5 đảo: Ngũ Hành Sơn / Đông Hải Long Cung / Hỏa Diệm Sơn / Hàn Băng Cốc / U Minh Địa Phủ
├─ [Sự Kiện]             → Trang bị & danh hiệu giới hạn mùa (Tết, Trung Thu, Vua Hùng, Halloween, Noel)
├─ [Cường Hóa & Tái Chế] → Nâng cấp +1..+15 (pity), phân rã trang bị → Bụi Nguyên Liệu
└─ [Kho Nguyên Liệu]     → 54 ô lưu nguyên liệu (đồng bộ bảng SQL craft_warehouse)

TẦNG 2 — CHỌN ĐẢO → DANH SÁCH VẬT PHẨM (54 ô)
VD bấm [Ngũ Hành Sơn]:
├─ Mỗi ô là 1 vật phẩm của đảo đó (6–8 item), icon hiển thị kèm lore ĐẦY ĐỦ:
│  • Tên màu theo độ hiếm (7 bậc hex)
│  • Loại & Cấp bậc (Vũ khí / Mũ / Giáp / Nhẫn / Thú cưỡi)
│  • Chỉ số đầy đủ: ❤ HP · ⚔ Công · 🛡 Giáp · ✦ Mana · ⚡ Tốc Đánh · Crit
│  • Bộ trang bị (Set Bonus 2/4 món)
│  • Nguồn rơi: "Quái tinh anh / Boss tầng 1: Kim Giáp Hổ Vương (24%)"
│  • Trạng thái nguyên liệu hiện có: "Có thể chế tạo ngay: 3/4 món" hoặc "Thiếu 2 nguyên liệu"
│  • Nhấp chuột trái → Sang TẦNG 3
└─ Ô dưới: [← Quay lại nhóm] · [Đổi đảo trước/sau] · [Đóng]

TẦNG 3 — CÔNG THỨC & CHẾ TẠO (54 ô)
├─ Trái (ô 10–16, 19–25, 28–34): Nguyên liệu cần — MỖI Ô GHI RÕ TRONG LORE:
│  • "Cần: X"  |  "Đang có (túi + kho): Y / X"  (Xanh nếu đủ, Đỏ nếu thiếu)
│  • Ví dụ: "Đang có: 4/5 (Túi: 2 · Kho: 2)"
│  • Click vào ô nguyên liệu → tự động lấy từ kho vào túi nếu chưa đủ
├─ Giữa (ô 31): Xem trước vật phẩm thành phẩm đầy đủ stats + lore so sánh với trang bị đang mặc
├─ Phải (ô 38–42): Nút hành động
│  • [Chế Tạo 1] (ô 40, LIME_CONCRETE khi đủ, GRAY nếu thiếu)
│  • [Chế Tạo Tối Đa] (ô 41, nếu nguyên liệu > 1 lần)
│  • [Cường Hóa] (nếu là trang bị có thể nâng cấp)
└─ Hàng đáy: [← Quay lại danh sách đảo] · [Kho] · [Đóng]
```

---

## 2. CATALOG 5 HẢI ĐẢO & BÍ CẢNH (40 MẪU TRANG BỊ & NGUYÊN LIỆU)

### 2.1. Phân tách rõ 3 nhánh (yêu cầu trực tiếp T7)
| Nhánh | Nguyên liệu dùng | Ai dùng | Có giao dịch / Chợ? | Ghi chú |
|---|---|---|---|---|
| **Tổng Hợp (General)** | NL gỗ/đá/vải/Linh Thạch thường + phụ phẩm quái thường | Tân thủ → trung kỳ | Có, dễ kiếm | Không khóa mùa; làm bước đệm trước khi vào đảo |
| **5 Hải Đảo & Bí Cảnh** | NL đặc thù rơi từ quái tinh anh/boss/tài nguyên node từng đảo | Người chơi cày MMORPG | Có (kể cả đồ custom), trừ đồ khóa `/lock` | Bộ set 2/4 món tạo lối chơi theo đảo |
| **Sự Kiện (Events)** | NL rơi trong sự kiện định kỳ (Tết/Trung Thu/Vua Hùng...) | Người tham gia sự kiện | Bán được, **không** chế từ bàn thường | Tạo FOMO lành mạnh nhưng không phá cân bằng |

### 2.2. Nhánh Tổng Hợp — 8 mẫu cơ bản (dễ gia nhập)
| Món | Cấp | Nguyên liệu chế | Chỉ số chính |
|---|---:|---|---|
| Mộc Kiếm Tập Sự | T1 | Gỗ sồi ×8 + Vải thô ×2 | +3 Công, +10 HP |
| Thanh Đồng Đao | T1 | Quặng đồng ×6 + Da bò ×2 | +5 Công, +1% Crit |
| Giáp Vải Hành Tẩu | T1 | Vải thô ×12 + Sợi dây ×4 | +15 HP, +2 Giáp |
| Bát Đại Hồ Lô | T1 | Bình thủy tinh ×2 + Dược thảo ×6 | Hồi 120 HP / dùng |
| Ngọc Giản Tập Sự | T1 | Giấy ×6 + Mực ×2 + Linh thạch nhỏ ×3 | +12 Mana, +2% KN |
| Phù Chạy Nhanh | T1 | Giấy vàng ×2 + Bột lân tinh ×1 | +15% tốc chạy 30s |
| Khiên Gỗ Kiên Cố | T1 | Gỗ sồi ×10 + Đinh sắt ×4 | +4 Giáp, giảm 5% KN |
| Trường Sinh Đan Bậc 1 | T1 | Linh chi ×3 + Nước suối ×1 | +20 HP tối đa vĩnh viễn (tối đa 5 viên) |

### 2.3. Bí Cảnh #1 — Ngũ Hành Sơn (Cấp T1 → T2, Ải đầu tiên)
- **Nguyên liệu đặc thù:** Yêu Đan Đất ×(24% quái tinh anh), Lông Lửa Hoa Sơn, Đá Ngũ Hành (node khoáng núi).
- **6 món chế tạo:**
  1. `tntd:nhs_sword` — **Hỏa Tiễn Côn** (Vũ khí): +12 Công, +4% Crit, đòn đánh thường có 15% gây Thiêu 2s.
  2. `tntd:nhs_helm` — **Kim Giáp Mũ** (Mũ): +35 HP, +5 Giáp.
  3. `tntd:nhs_chest` — **Hộ Tâm Ngũ Hành** (Giáp): +60 HP, +8 Giáp, +5% kháng khống.
  4. `tntd:nhs_boots` — **Vân Đạp Ngoa** (Giày): +25 HP, +4 Giáp, +8% tốc chạy ngoài chiến đấu.
  5. `tntd:nhs_amulet` — **Ngũ Hành Ngọc Bội** (Phụ kiện): +15 Mana, +6% hồi chiêu nhanh.
  6. **Set 4 món (Kim Giáp Ngũ Hành):** +10% HP tối đa, đánh trúng quái khác hệ gây +8% sát thương.
- **Boss nguồn rơi:** *Kim Giáp Hổ Vương* (Tầng 2 Ngũ Hành Sơn) — rơi mảnh mảnh giáp/tinh hoa chế trang bị T2.

### 2.4. Bí Cảnh #2 — Đông Hải Long Cung (Cấp T2, Thủy hệ / Mana)
- **Nguyên liệu đặc thù:** Vảy Long Ngư, Trân Châu Đen, San Hô Ngọc (node biển).
- **6 món:**
  1. `tntd:lhc_trident` — **Hải Thần Tam Xoa** (Vũ khí): +18 Công, +20 Mana, chiêu `R-L-L` giảm CD 10%.
  2. `tntd:lhc_ring` — **Long Châu Giới** (Nhẫn): +30 Mana, +8% hồi Mana.
  3. `tntd:lhc_robe` — **Long Lân Bào** (Giáp): +90 HP, +10 Giáp, +12% kháng sát thương phép.
  4. `tntd:lhc_boots` — **Tị Thủy Ngoa** (Giày): +30 HP, kháng chậm 25%.
  5. `tntd:lhc_pendant` — **Hải Vương Lệnh** (Phụ kiện): +6% hồi chiêu, +5% bạo kích.
  6. **Set 4 món (Long Cung Thủy Phù):** +15% sát thương lên quái bị làm chậm/choáng, giảm 15% thời gian đóng băng.
- **Boss nguồn rơi:** *Đông Hải Long Vương* — rơi `Long Cân` (bắt buộc 1 nguyên liệu vũ khí), xác suất 35%.

### 2.5. Bí Cảnh #3 — Hỏa Diệm Sơn (Cấp T2 → T3, Hỏa hệ / DPS)
- **Nguyên liệu đặc thù:** Hỏa Hồn Thạch, Sắt Nung Đỏ, Tro Phượng Hoàng.
- **6 món:**
  1. `tntd:hds_blade` — **Diệm Liệt Đao** (Vũ khí): +24 Công, +8% Crit, gây Thiêu 4% HP/giây 2s.
  2. `tntd:hds_helm` — **Hỏa Vân Khôi** (Mũ): +50 HP, +6 Giáp, +3% hút máu.
  3. `tntd:hds_armor` — **Xích Diệm Giáp** (Giáp): +110 HP, +14 Giáp, phản 5% sát thương cận chiến.
  4. `tntd:hds_gloves` — **Liệt Hỏa Thủ** (Găng): +15 Công, +5% tốc đánh.
  5. `tntd:hds_orb` — **Ngưng Hỏa Châu** (Phụ kiện): +20 Công phép, +10% sát thương thiêu đốt.
  6. **Set 4 món (Phượng Hoàng Liệt Hỏa):** Khi HP < 30% hồi 10% HP 1 lần/60s; tăng 10% sát thương hệ Hỏa.
- **Boss nguồn rơi:** *Hỗn Thế Ma Vương* (liên khu vực / Hỏa Diệm Sơn sâu) — rơi `Ma Hỏa Lõi`.

### 2.6. Bí Cảnh #4 — Hàn Băng Cốc (Cấp T3, Băng hệ / Khống chế)
- **Nguyên liệu đặc thù:** Hàn Băng Tinh Thể, Lông Tuyết Lang, Nguyệt Thạch.
- **6 món:**
  1. `tntd:hbc_staff` — **Băng Phách Pháp Trượng** (Vũ khí): +22 Công phép, +40 Mana, chiêu AoE có 20% đóng băng 1.5s.
  2. `tntd:hbc_crown` — **Tuyết Liên Vương Miện** (Mũ): +55 HP, +20 Mana, +8% hồi chiêu.
  3. `tntd:hbc_cloak` — **Băng Tơ Bào** (Giáp): +100 HP, +15 Mana, +15% kháng phép.
  4. `tntd:hbc_boots` — **Lưu Tinh Ngoa** (Giày): +40 HP, +5% tốc chạy.
  5. `tntd:hbc_ring` — **Sương Nguyệt Giới** (Nhẫn): +25 Mana, +6% Crit.
  6. **Set 4 món (Hàn Cốc Băng Tâm):** Miễn nhiễm đóng băng bản thân; đánh vào mục tiêu bị chậm gây +12% sát thương.
- **Boss nguồn rơi:** *Huyền Minh Băng Hồ* — rơi `Băng Tâm Hạch` (28%).

### 2.7. Bí Cảnh #5 — U Minh Địa Phủ (Cấp T3 → T4 Endgame, Âm hệ / Đột phá)
- **Nguyên liệu đặc thù:** Âm Hồn Tinh, Xương U Minh, Huyết Ngọc Địa Phủ.
- **6 món:**
  1. `tntd:ump_scythe` — **U Minh Đoạt Hồn Liêm** (Vũ khí): +32 Công, +12% Crit, hút 4% sát thương gây ra thành HP.
  2. `tntd:ump_hood` — **Phán Quan Phụ** (Mũ): +70 HP, +18 Mana, +5% sát thương lên quái máu thấp (<50%).
  3. `tntd:ump_plate` — **Âm Giới Chiến Giáp** (Giáp): +160 HP, +20 Giáp, giảm 10% sát thương nhận từ boss.
  4. `tntd:ump_talisman` — **Diêm La Phù Ấn** (Phụ kiện): +10% hồi chiêu, +5% mọi chỉ số.
  5. `tntd:ump_ring` — **Luân Hồi Nhẫn** (Nhẫn): +28 Công, +35 Mana.
  6. **Set 4 món (U Minh Chúa Tể):** Khi hạ gục mục tiêu hồi 8% HP và +15% sát thương 4s (CD 10s).
- **Boss nguồn rơi:** *Diêm La Ma Tôn* (Boss cuối Hồi 1) — rơi `Diêm La Ấn` (15%).

### 2.8. Nhánh Sự Kiện — 4 mẫu (tách riêng khỏi đảo)
| Sự kiện | Món tiêu biểu | Nguyên liệu sự kiện | Đặc điểm |
|---|---|---|---|
| **Tết Nguyên Đán** | `tntd:ev_tet_lantern` — Đèn Lồng Cát Tường (Mũ) | Hoa Mai Vàng ×12 + Pháo Tết ×3 | +40 HP, hiệu ứng pháo hoa mỗi khi lên cấp; phiên bản giới hạn |
| **Trung Thu** | `tntd:ev_midautumn_cake` — Bánh Trung Thu Tiên | Bột Nếp ×5 + Hạt Sen ×3 + Lòng Đỏ Trứng ×1 | Hiệu ứng hồi 150 HP + +10% KN 60s, tránh được 1 lần trong rương |
| **Vua Hùng / Giỗ Tổ** | `tntd:ev_giotoc_excalibur` — Bảo Kiếm An Dương (Vũ khí) | Ngọc Trai Nước ×4 + Đồng Cổ Mảnh ×6 | +26 Công, chỉ số set sự kiện |
| **Halloween / Trung Nguyên** | `tntd:ev_halloween_mask` — Mặt Nạ Thần Bí (Mũ) | Bí Ngô Rỗng ×9 + Nến Ma ×4 | +30 HP, +8% Crit khi trời tối |

---

## 3. RANH GIỚI KINH TẾ `/shop` vs `/ah` vs `/trade` (KHÔNG ĐƯỢC LẪN)

| Kênh | Plugin / Code | Mục đích | Cho phép gì | Chặn gì (bắt buộc) |
|---|---|---|---|---|
| **`/shop`** (Cửa hàng NPC) | **`EconomyShopGUI`** (miễn phí, Modrinth/Hangar) | Mua bán cơ bản với hệ thống (sink/faucet) | Khối xây dựng, nông sản, thuốc cơ bản, hạt giống, bùa sơ cấp | **Chặn tuyệt đối `tntd:*` PDC item** (trang bị custom, vũ khí đảo, đồ sự kiện) — bán tại shop NPC làm loãng nội dung dungeon & sụp giá trị đồ rơi ra! |
| **`/ah`** (Chợ người chơi) | **`Auction House` (ElaineQheart, GPL-3.0, Modrinth/Hangar)** HOẶC `/market` SQL hiện có nâng lên 54 ô | Giao dịch người với người, đấu giá / mua ngay | Mọi món **không khóa `/lock`**, **không soulbound**; **được phép bán đồ custom `tntd:*`** | Chặn: Công Đức (`CD`), đồ đã khóa `/lock` (`phong_eco_locked`), đồ đang mặc/linh bài; thuế 5% (bán) + 1% (đăng) giữ ngân sách |
| **`/trade`** (Giao dịch trực tiếp) | `TradeService` escrow có sẵn (đã vá ISSUE-001/003) | Đổi đồ tức thời 2 người trong 15s | Tiền LT + vật phẩm thường + trang bị custom (không khóa) | Chặn Công Đức, đồ khóa, tiến trình chiến đấu hotbar 5..8; hoàn tiền idempotent `refundOnce` 1 lần duy nhất |

### 3.1. Lưu ý triển khai `EconomyShopGUI`
- Cài đặt tại `plugins\EconomyShopGUI\shops\`:
  - `main.yml` (category gốc): Thực Phẩm, Khối Xây Dựng, Khoáng Sản, Thuốc & Phù, Hạt Giống.
  - Không tạo bất kỳ kệ nào bán `tntd:*` item.
- Tích hợp Vault đã có sẵn (`PhongEconomy` + Vault) — kiểm tra `phong.lt` là đơn vị tiền tệ chính trong `EconomyShopGUI/config.yml`.
- Muốn đổi GUI 54 ô sang phong cách riêng: `EconomyShopGUI-Premium` là bản trả phí (KHÔNG dùng crack); bản miễn phí vẫn mở rộng hàng/tiêu đề YAML đầy đủ và có thể phối hợp `DeluxeMenus` (miễn phí) cho menu chính `/shop` 54 ô dẫn tới các shop con của `EconomyShopGUI`.

---

## 4. HỆ THỐNG ENCHANT TÂY DU (24 MẪU TRÊN `SuperEnchants` / `Custom Enchants` MIT)

> **Tuyệt đối không dùng bản crack** `ExcellentEnchants`, `EcoEnchants`. Dùng bản **miễn phí**: `SuperEnchants` (Hangar) hoặc `Custom Enchants` của TimCA (**MIT**, Modrinth) hoặc `EnchantsSquared` (SpigotMC).

### 4.1. 24 Phù Chú Thiết Kế Cho Bối Cảnh Tây Du
| Nhóm | Tên Tiếng Việt | ID YAML | Cấp tối đa | Hiệu ứng | Chống lạm dụng / Xung đột |
|---|---|---|---:|---|---|
| **Chiến đấu** | Hỏa Diệm | `fire_aspect_custom` | 5 | Đốt 2s mỗi cấp, +2% sát thương | Không chồng lên `Thiêu Đốt` quá 8% HP/s |
| **Chiến đấu** | Lôi Điện | `thunder_strike` | 3 | 10% gọi sét nhỏ gây 30% ATK, cooldown 5s | Không phá khối, không rơi đáy void |
| **Chiến đấu** | Hút Hồn Huyết | `vampiric_strike` | 4 | Hút 2%/cấp sát thương gây ra thành HP | Tối đa 6%/đòn để tránh bất tử |
| **Chiến đấu** | Xuyên Giáp | `armor_pierce` | 4 | Bỏ qua 4%/cấp phòng ngự mục tiêu | Không vượt quá 25% tổng giáp |
| **Chiến đấu** | Cuồng Nộ | `frenzy_rage` | 3 | Dưới 40% HP, +5%/cấp tốc đánh & sát thương | Giảm 5%/cấp kháng sát thương nhận |
| **Chiến đấu** | Chém Gió | `wind_cleave` | 3 | Đòn đánh cận chiến sát thương lan 25%/cấp sang 2 mục tiêu gần | Giảm 50% sát thương lan |
| **Chiến đấu** | Băng Phong | `frost_bite` | 3 | 15% làm chậm 20% trong 1.5s | CD nội bộ 3s |
| **Chiến đấu** | Tử Vong Chú | `execute_mark` | 3 | +8%/cấp sát thương lên mục tiêu < 25% HP | Không hiệu lực lên người chơi |
| **Phòng thủ** | Thánh Khiên | `holy_shield` | 4 | Khi nhận đòn (CD 10s) tạo khiên hấp thụ 20/40/60/80 | Chỉ áp dụng cho giáp ngực |
| **Phòng thủ** | Phản Chấn | `thorns_custom` | 4 | Phản 8%/cấp sát thương nhận (tối đa 32) | Không gây phản đòn cho sát thương DOT |
| **Phòng thủ** | Cương Khí | `iron_will` | 3 | Giảm 5%/cấp thời gian choáng/chậm | Xung đột với `Bất Hoại` |
| **Phòng thủ** | Bất Hoại | `undying_grace` | 1 | CD 120s: chết hồi 30% HP | Bỏ qua nếu vùng PvP cấm hồi sinh |
| **Phòng thủ** | Linh Quang | `spirit_aegis` | 4 | +15/30/45/60 Mana tối đa | Chỉ áp dụng cho mũ/phụ kiện |
| **Phòng thủ** | Tị Thủy | `aqua_guard` | 3 | Giảm 10%/cấp sát thương từ lửa & nổ | Không chặn sát thương truyền thuyết |
| **Tiện ích** | Thần Hành | `haste_steps` | 3 | +5%/cấp tốc chạy ngoài chiến đấu 5s | Tắt ngay khi vào chiến đấu |
| **Tiện ích** | Thu Hoạch | `harvest_master` | 4 | Tăng 25%/cấp cơ hội gấp đôi nông sản/khoáng | Chỉ áp cho dụng cụ |
| **Tiện ích** | Tự Sửa | `mending_custom` | 1 | Hút kinh nghiệm hồi độ bền | Tránh trùng vanilla Mending |
| **Tiện ích** | Linh Lực | `mana_siphon` | 3 | +1%/cấp Mana hồi mỗi lần đánh trúng | CD 1s |
| **Tiện ích** | Phát Quang | `divine_light` | 1 | Hiệu ứng Night Vision khi mặc giáp | Tắt ở vùng cấm |
| **Tiện ích** | Khinh Công | `cloud_jump` | 2 | Nhảy đúp nhẹ ngoài chiến đấu (CD 8s) | Tắt trong boss arena nếu cần |
| **Đặc biệt** | Ngộ Không | `monkey_agility` | 2 | +4%/cấp né tránh (chặn hoàn toàn 1 đòn nhẹ, CD 8s) | Không chặn chiêu Ult boss |
| **Đặc biệt** | Tam Muội | `samadhi_flame` | 3 | Đốt lan sang 1 mục tiêu gần (4m) | CD 2s |
| **Đặc biệt** | Phật Quang | `buddha_aura` | 2 | Hồi 1%/cấp HP đồng đội gần 6m mỗi 5s | Tối đa 3%/5s |
| **Đặc biệt** | Tây Thiên | `journey_wisdom` | 3 | +5%/cấp XP nhận được | Cộng dồn tối đa 15% |

### 4.2. Quy tắc hiển thị Lore Enchant trong GUI 54 ô
```
✦ Phù Chú:
  ❖ Hỏa Diệm V   ·  +10% sát thương · Thiêu 2s
  ❖ Hút Hồn Huyết IV  ·  Hút 6% sát thương → HP
  ❖ Thánh Khiên III  ·  Khiên 60 HP (CD 10s)
```
- Không bao giờ để tên enchant tiếng Anh trơ trọi như `SHARPNESS V`; plugin phải map tên hiển thị tiếng Việt trong `lang.yml` hoặc `ItemLoreBuilder`.

---

## 5. `AuraSkills` (ĐÃ CÀI SẴN `AuraSkills-2.4.2.jar`) — BẢN ĐỊA HÓA TIẾNG VIỆT

> Log `latest.log` cho thấy chủ đã vào lệnh `/auraskills` lúc `22:39:36`. Plugin miễn phí này nên tận dụng thay vì viết lại hệ thống chỉ số từ đầu.

- **File cần sửa trong `STAGING\P27_TEST_READY\plugins\AuraSkills\`:**
  - `messages/vi.yml` (hoặc `lang/vi_vn.yml` tùy phiên bản) — dịch toàn bộ tên kỹ năng & thông báo sang tiếng Việt có dấu chuẩn, không dùng small-caps lỗi.
  - `skills.yml`: tinh chỉnh cây kỹ năng nông trại/khai khoáng/đấu sĩ tương thích với chỉ số `PhongRpg` (`atk/def/cc/mob`) và không phá cân bằng 40 chiêu.
  - `stats.yml`: khóa `max-health` ≤ 40 (tránh boss 1 hit), `max-mana` đồng bộ `PhongCore` `Mana` attribute.
  - `menus/`: giao diện mặc định 54 ô của AuraSkills đã đẹp — chỉ đổi icon/tiêu đề tiếng Việt + màu hex Đông Phương (xem `20_PLUGIN_GUI_MAP_VFX_REFERENCE_PACK.md`).
  - Tắt hoặc đồng bộ tránh cộng trùng XP 2 lần với `PhongRpg` (`RpgService`/`XpEventHook` — nhớ ISSUE-004 đã vá cộng đôi carry XP).

---

## 6. CHECKLIST NGHIỆM THU GATE B & D
- [ ] `/shop` mở bằng `EconomyShopGUI`; gõ mua/bán khối đá, lúa mì hoạt động trừ/cộng LT đúng Vault.
- [ ] Thử đặt đồ custom `tntd:nhs_sword` vào ô bán `/shop` → **bị chặn ngay**.
- [ ] `/ah` (hoặc `/market`) mở GUI 54 ô; đăng `tntd:nhs_sword` bán được sau khi đủ thuế; đồ khóa `/lock` bị chặn.
- [ ] `/craft` chạm đủ 3 tầng: Nhóm → Danh sách đảo (lore đầy đủ stats + nguồn rơi) → Công thức (`Đang có: X/Y` đỏ/xanh).
- [ ] Nhánh Tổng Hợp, 5 Hải Đảo, Sự Kiện hiển thị tách bạch, không lẫn nguyên liệu.
- [ ] Ít nhất 12/24 phù chú Tây Du hoạt động trong game, lore hiển thị tiếng Việt đẹp, 0 tên enchant tiếng Anh thô.
- [ ] `AuraSkills` mở GUI tiếng Việt đủ dấu, không cộng trùng XP với `PhongRpg`.
