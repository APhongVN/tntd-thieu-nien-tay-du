# 21. HERO 40 SKILLS — CLICK-COMBO, BALANCE & 5-LAYER VFX SPEC (V2)

> **Trạng thái:** Bản thiết kế chuẩn V2 (chưa code — sẵn sàng triển khai ở Gate C của `23_OVERHAUL_V2_EXECUTION_ROADMAP.md`).
> **Nguồn SSOT hiện tại:** `PROJECTS\content\heroes\tntd_heroes.yml` (10 tướng × 4 kỹ năng = 40 kỹ năng, đã đồng bộ `SkillCatalog.java`).
> **Vấn đề gốc T8 (điểm thực tế chủ chấm: `0.0000001/100`):**
> 1. Người chơi không biết cách kích hoạt chiêu (phải mở `/ky nang` hoặc gõ lệnh `/chieu` — vi phạm nguyên tắc nhập vai).
> 2. `VfxService.java:143-160` chỉ sinh ~22 hạt `DUST` phẳng (`size 1.2f`) — mắt thường gần như không thấy.
> 3. Thiếu mô tả kỹ năng trực quan, thiếu âm thanh, thiếu hiệu ứng nổ/trúng đòn, thiếu mô hình vũ khí 3D (`.bbmodel` chưa gắn).
> 4. Resource Pack chưa được server đẩy (`resource-pack=` trống trong `server.properties`) nên texture/model/badge/font hoàn toàn không hiển thị.

---

## 1. NGUYÊN TẮC THIẾT KẾ CỐT LÕI (BẮT BUỘC)

### 1.1. Cách niệm chiêu — Wynncraft-style 3-Click Combo (KHÔNG cần gõ lệnh)
Khi đang cầm vũ khí của tướng (hoặc bật `Shift+F` chế độ chiến đấu):
- **R** = Chuột phải (`PlayerInteractEvent.RIGHT_CLICK_AIR` / `RIGHT_CLICK_BLOCK` khi tay chính giữ vũ khí tướng `tntd:weapon`)
- **L** = Chuột trái đánh thường (`EntityDamageByEntityEvent` khi chơi gần đánh quái)
- Mỗi tướng có **4 chuỗi combo 3 phím** riêng — mỗi chuỗi kích hoạt 1 kỹ năng, hiển thị ngay trên **ActionBar** + **BossBar mảnh hoặc vòng hạt cooldown**:
  | Chuỗi combo | Kỹ năng | Loại | Đặc điểm |
  |---|---|---|---|
  | `R → R → R` | **Chiêu 1** (Cơ bản) | CD ngắn 4–6s | Dùng liên tục, mana thấp |
  | `R → L → R` | **Chiêu 2** (Cơ động / Kiểm soát) | CD 8–16s | Dash / Taunt / Buff / Heal |
  | `R → L → L` | **Chiêu 3** (Burst / AoE / CC) | CD 12–22s | Mở đầu giao tranh |
  | `R → R → L` | **Chiêu 4** (Tuyệt kỹ) | CD 40–48s | Hủy diệt / Cứu đội, có Cut-in ActionBar + camera/SFX lớn |

- **Cửa sổ combo:** `1.5 giây` (`comboWindowTicks = 30`, thống nhất với `19_MASTER_OVERHAUL_SPEC_V2.md` §4.1). Hết 1.5s không bấm tiếp → reset về `∅`.
- **ActionBar Combo HUD (luôn rõ, không rối):**
  ```
  ❖ Tôn Ngộ Không  |  Combo: R → R → ?  (1.2s)  |  ❤ 120/120   ✦ 45/80
  ```
  Khi đủ 3 phím:
  ```
  ✦ KÍCH HOẠT: Kim Cô Bổng (R-R-R)  |  CD: 0s  Mana: 10
  ```
  Nếu hết Mana hoặc đang CD: hiện rõ lý do (không im lặng):
  ```
  ✖ Thiếu Mana (cần 30, hiện 12) — Hồi: /skills hoặc đánh thường
  ✖ Kim Cô Bổng đang hồi 2.4s
  ```
- **Chống spam:** debounce 180ms mỗi phím + chặn `RIGHT_CLICK_BLOCK` khi nhắm vào rương/bàn chế tạo/NPC (nếu bấm vào block tương tác thật thì ưu tiên block).
- **Hỗ trợ phụ (không bắt buộc):** `Shift + Chuột phải` mở bánh xe/GUI chọn chiêu nhanh (54-slot `/skills`), hoặc phím `F` đổi vũ khí phụ.

### 1.2. Quy tắc 5 Tầng VFX Bắt Buộc Cho Mọi Chiêu
Mỗi kỹ năng **PHẢI** có đủ 5 tầng (không được chỉ dùng 1 `world.spawnParticle(DUST)` như hiện tại):
1. **Layer 1 — Wind-up / Sigil (0–4 ticks):** Vòng pháp trận `ItemDisplay` hoặc hạt `ENCHANT`/`SOUL_FIRE_FLAME` dưới chân người niệm, kèm âm thanh mồi (`block.enchantment_table.use` / `item.trident.riptide_1`, pitch 1.2–1.5).
2. **Layer 2 — Core Shape (1–12 ticks):** Hình dạng rõ nét — `ItemDisplay` cầm vũ khí/vòng sáng/trụ lửa/mũi tên model `tntd:skill_fx` (hoặc chùm hạt đặc ≥ 30 hạt có tốc độ tia lửa `FLAME`/`DUST_COLOR_TRANSITION`/`END_ROD`/`CRIT`/`ENCHANTED_HIT` + độ dày 2–3 lớp xoắn ốc). **Bắt buộc có ít nhất 1 `ItemDisplay`/`BlockDisplay` hoặc ≥ 35 hạt đa màu có chuyển động**, không được là 1 điểm 22 hạt đứng yên.
3. **Layer 3 — Impact + Hitstop + Sound (tại điểm nổ/trúng):** Vòng nổ bán kính `radius * 0.6`, 24 `FLAME`/`SWEEP_ATTACK`/`CRIT` hướng tâm, âm thanh nổ đúng hệ (`entity.generic.explode`, `block.anvil.land`, `entity.lightning_bolt.thunder`, `entity.wither.spawn`... pitch biến thiên), giật frame nhẹ (`hitstop` 2–3 ticks không bắt buộc với chiêu nhỏ).
4. **Layer 4 — Floating Damage + Status + ActionBar:** Số sát thương bay lên bằng `ItemDisplay` (`TextDisplay` ẩn background, màu theo loại: vàng cam = thường, đỏ = chí mạng, xanh lục = hồi máu, tím = DOT) + icon trạng thái (`🔥 Thiêu`, `❄ Đóng Băng`, `💫 Choáng`, `🛡 Khiên`, `⚡ Tăng Tốc`).
5. **Layer 5 — Aftermath / Vùng để lại (10–80 ticks):** Vệt khói/hơi/trận pháp mờ dần trên mặt đất hoặc dư chấn hạt nhỏ gợn sóng để người chơi thấy rõ khu vực ảnh hưởng.

### 1.3. Ngân sách Hiệu Năng (Bắt buộc để giữ TPS ≥ 19.5 với 10–15 người)
- Mỗi lần niệm chiêu: tối đa **≤ 120 hạt** tổng + **≤ 2 `ItemDisplay`** (tái sử dụng pool `displayPool` tự thu hồi sau 0.6–2.5s).
- Tuyệt đối không tạo entity mới mỗi tick; dùng `BukkitRunnable` 1 task chung `VfxTicker` chạy 2 tick/lần cho toàn server.
- Chiêu AoE > bán kính 8 dùng khoảng cách hạt thưa nhưng dày viền (vòng tròn ngoài + cột sáng giữa) để tiết kiệm mà không xấu.
- Tắt VFX nếu người chơi bật `/settings` → `VFX: TẮT` (lưu SQL `player_settings`).

### 1.4. Nguyên tắc Cân bằng 4–5 năm MMORPG
- Mỗi tướng có **điểm mạnh và điểm chịu** rõ ràng; không có chiêu "vô địch".
- **Bắt buộc có telegraph** với mọi chiêu nổ lớn (Ultimate CD ≥ 40s): báo trước 0.6–0.8s bằng vòng pháp trận đỏ trên mặt đất để đối thủ né/dùng khiên.
- **Chống rối mắt:** Khi cùng lúc > 8 người niệm chiêu, chiêu CD < 8s tự giảm 30% hạt lớp 1.

---

## 2. DANH SÁCH ĐẦY ĐỦ 10 TƯỚNG × 40 KỸ NĂNG + COMBO

### Bảng tổng hợp nhanh (đồng bộ `tntd_heroes.yml`)

| Tướng | Role | Vũ khí | `R-R-R` (1) | `R-L-R` (2) | `R-L-L` (3) | `R-R-L` (4 Ult) |
|---|---|---|---|---|---|---|
| **Tôn Ngộ Không** | DPS | Gậy Như Ý | Kim Cô Bổng | Cân Đẩu Vân | Hỏa Nhãn Kim Tinh | Đại Náo Thiên Cung |
| **Trư Bát Giới** | TANK | Đinh Ba | Đinh Ba Đập Đất | Khiêu Khích | Ăn No Hồi Sức | Thiên Bồng Nguyên Soái |
| **Thái Thượng Lão Quân** | MAGE | Phất Trần | Tam Muội Chân Hỏa | Bát Quái Lô | Kim Đan Hộ Thể | Thiên Hỏa Luyện Đan |
| **Dương Ngọc Hoàn** | SUPPORT | Lụa Nghê Thường | Phù Dung Tán Vũ | Hồng Nhan Khúc | Hoa Vũ Kinh Hồng | Thiên Nữ Giáng Thế |
| **Phi Thiên** | DPS | Tỳ Bà | Phi Thiên Liên Kích | Vũ Điệu Phi Thiên | Lửa Trời Xuyên Vân | Thiên Y Vô Phùng |
| **Hàng Ma** | MAGE | Hàng Ma Trượng | Hàng Ma Hỏa Chưởng | Lửa Địa Ngục | Thiêu Đốt Huyết Mạch | Đại Hỏa Thiêu Thiên |
| **Như Lai** | SUPPORT | Kim Liên | Phật Quang Phổ Chiếu | Kim Thân Bất Hoại | Ngũ Chỉ Sơn | Thiên Phật Giáng Thế |
| **Bạch Cốt Phu Nhân** | MAGE | Cốt Trảo | Xương Trắng Trào | Hút Hồn | Thi Khí Lan Tràn | Vạn Cốt Hóa Sinh |
| **Lục Nhĩ Mĩ Hầu** | DPS | Thiết Bổng | Linh Nhĩ Thính Phong | Phân Thân Ảo Ảnh | Hầu Quyền Liên Hoàn | Lục Nhĩ Chấn Thiên |
| **Đường Tam Tạng** | SUPPORT | Tích Trượng | Kim Cô Chú | Niệm Kinh Hồi Sinh | Cà Sa Bảo Hộ | Phật Quang Độ Thế |

---

### 2.1. Tôn Ngộ Không — DPS (Cận chiến bùng nổ / Cơ động)
*Stats: Công 5 · Thủ 3 · Khống 3 · Dọn quái 5 · Độ khó 3*
1. **Kim Cô Bổng** — `TNTD_TonNgoKhong_KimCoBong` — Combo `R-R-R` — CD 5s, Mana 10, 100% ATK, tầm 4m (single)
   - **Mô tả:** Quét gậy vàng rực theo hình vòng cung 180°, đẩy lùi nhẹ mục tiêu.
   - **VFX 5 tầng:** (1) Viền vàng `DUST_COLOR_TRANSITION` quanh gậy; (2) `SWEEP_ATTACK` + cung vàng `ItemDisplay` xoay 12 tick; (3) `CRIT` + `BLOCK.ANVIL_LAND` pitch 1.8; (4) Số sát thương vàng + dòng `[Đẩy lùi]`; (5) Vệt sao vàng tàn 10 tick.
   - **Counterplay:** Tầm ngắn 4m — đối thủ có thể né ngang hoặc bắn xa.
2. **Cân Đẩu Vân** — `TNTD_TonNgoKhong_CanDauVan` — Combo `R-L-R` — CD 8s, Mana 15, Buff cơ động, tầm 0 (buff)
   - **Mô tả:** Cưỡi mây nhảy lao tới `6m` theo hướng nhìn, miễn nhiễm đẩy lùi `1.5s` và tăng tốc `+25%` trong `3s`.
   - **VFX 5 tầng:** (1) Đám mây trắng-xanh `CLOUD` dưới chân; (2) Vệt 2 đám mây `ItemDisplay` kéo sau lưng; (3) `ENTITY_PLAYER_ATTACK_SWEEP` + `ENTITY_GENERIC_FLY`; (4) Floating `+Tốc Độ`; (5) Hạt mây tan dần 15 tick.
   - **Counterplay:** CD 8s, không gây sát thương — nếu lao sai hướng dễ rơi vào vùng khống chế.
3. **Hỏa Nhãn Kim Tinh** — `TNTD_TonNgoKhong_HoaNhanKimTinh` — Combo `R-L-L` — CD 18s, Mana 30, 140% ATK, tầm 18m (aoe)
   - **Mô tả:** Phóng tia mắt vàng rực xuyên thẳng 18m, gây sát thương diện rộng bán kính 3m ở điểm dừng và **đánh dấu lộ diện** (xuyên tàng hình `5s`).
   - **VFX 5 tầng:** (1) Hỏa nhãn phát sáng trước trán; (2) Tia sáng vàng-cam `END_ROD` + `FLAME` chạy 18m trong 5 tick; (3) Vòng nổ 3m + `ENTITY_BLAZE_SHOOT` pitch 1.6; (4) Số sát thương + icon `👁 Lộ Diện`; (5) Tàn lửa vàng cam 20 tick.
   - **Counterplay:** Bắn theo đường thẳng — né bước sang phải/trái.
4. **Đại Náo Thiên Cung** — `TNTD_TonNgoKhong_DaiNaoThienCung` — Combo `R-R-L` — CD 45s, Mana 60, 250% ATK, tầm 12m (aoe Ult)
   - **Mô tả:** Gọi 5 phân thân gậy từ trời giáng xuống vòng tròn 12m trong 3 đợt, choáng `1.2s` đợt cuối.
   - **VFX 5 tầng:** (1) Pháp trận rồng vàng `ItemDisplay` 12m + gầm trời `ENTITY_GENERIC_ROAR`; (2) 5 cột sáng dọc `FIREWORK`/`FLAME` + 5 gậy vàng giáng; (3) `ENTITY_LIGHTNING_BOLT_THUNDER` + `ENTITY_GENERIC_EXPLODE` ×3; (4) Số sát thương đỏ-vàng + `💫 Choáng 1.2s`; (5) Tro tàn vàng xoáy 40 tick.
   - **Counterplay:** Telegraph 0.8s rõ rệt ở giữa vòng — có thể chạy ra mép ngoài 12m hoặc bật khiên.

### 2.2. Trư Bát Giới — TANK (Tuyến đầu / Thu hút / Hồi phục)
*Stats: Công 3 · Thủ 5 · Khống 3 · Dọn quái 4 · Độ khó 2*
1. **Đinh Ba Đập Đất** — `TNTD_TruBatGioi_DinhBaDapDat` — Combo `R-R-R` — CD 5s, Mana 10, 90% ATK, tầm 5m (aoe)
   - **Mô tả:** Đập đinh ba xuống đất tạo chấn động bán kính 5m, làm chậm 25% trong 2s.
   - **VFX:** Vòng đất đá `BLOCK`/`EXPLOSION` + rung mặt đất + `BLOCK_STONE_BREAK` pitch 0.6; số sát thương nâu-cam + `🐌 Giảm Tốc`.
2. **Khiêu Khích** — `TNTD_TruBatGioi_KhieuKhich` — Combo `R-L-R` — CD 12s, Mana 15, Taunt bán kính 10m (taunt)
   - **Mô tả:** Gầm vang, ép quái quanh 10m tấn công mình trong 4s và giảm sát thương quái nhận vào đồng đội 15%.
   - **VFX:** Sóng âm đỏ-cam `ItemDisplay` mở rộng 10m + `ENTITY_ENDER_DRAGON_GROWL` pitch 0.8; icon `🎯 Khiêu Khích`.
3. **Ăn No Hồi Sức** — `TNTD_TruBatGioi_AnNoHoiSuc` — Combo `R-L-L` — CD 18s, Mana 20, Hồi 18% HP tối đa trong 3s (heal)
   - **Mô tả:** Ăn dưa hấu/đào tiên hồi dần 18% máu và giảm 15% sát thương nhận trong lúc ăn.
   - **VFX:** Vòng xanh lá ấm `HEART` + `ENTITY_GENERIC_EAT` + hơi ấm vàng dịu; số hồi máu xanh `+HP`.
4. **Thiên Bồng Nguyên Soái** — `TNTD_TruBatGioi_ThienBongNguyenSoai` — Combo `R-R-L` — CD 45s, Mana 50, 180% ATK, tầm 8m (aoe Ult)
   - **Mô tả:** Hóa thân Thiên Bồng 6s: miễn khống chế, nhận -30% sát thương, mỗi chấn động đập đất gây 180% ATK.
   - **VFX:** Hào quang vàng-đỏ khổng lồ `ItemDisplay` + `ENTITY_WITHER_SPAWN` nhỏ; 3 đợt sóng đất đỏ; action bar `☀ THIÊN BỒNG NGUYÊN SOÁI — 6.0s`.

### 2.3. Thái Thượng Lão Quân — MAGE (Pháp thuật / Thiêu đốt / Khiên)
*Stats: Công 4 · Thủ 3 · Khống 5 · Dọn quái 3 · Độ khó 4*
1. **Tam Muội Chân Hỏa** — `TNTD_LaoQuan_TamMuoiChanHoa` — Combo `R-R-R` — CD 5s, Mana 12, 110% ATK, tầm 14m (aoe)
   - **Mô tả:** Phóng cầu lửa tam sắc (xanh-vàng-đỏ), nổ bán kính 2.5m để lại vệt thiêu `3s`.
   - **VFX:** Quả cầu 3 màu `FLAME` xoắn ốc + `ENTITY_BLAZE_SHOOT` pitch 1.4; nổ vòng cam xanh.
2. **Bát Quái Lô** — `TNTD_LaoQuan_BatQuaiLo` — Combo `R-L-R` — CD 14s, Mana 25, 160% ATK, tầm 10m (aoe)
   - **Mô tả:** Đặt lò Bát Quái tại điểm chỉ định 4s, hút quái nhẹ và nổ 8 phương khi kết thúc/đủ năng lượng.
   - **VFX:** Pháp trận Bát Quái 8 cạnh `ItemDisplay` trên đất + `BLOCK_BEACON_ACTIVATE`; 8 tia nổ vàng đồng tâm.
3. **Kim Đan Hộ Thể** — `TNTD_LaoQuan_KimDanHoThe` — Combo `R-L-L` — CD 20s, Mana 20, Khiên 25% HP tối đa 5s (buff)
   - **Mô tả:** Tạo Kim Đan hộ thể hấp thụ sát thương và hồi 1% Mana mỗi giây.
   - **VFX:** Quả cầu vàng bọc thân `ItemDisplay` + `BLOCK_AMETHYST_BLOCK_CHIME`; vòng khiên vàng lấp lánh.
4. **Thiên Hỏa Luyện Đan** — `TNTD_LaoQuan_ThienHoaLuyenDan` — Combo `R-R-L` — CD 42s, Mana 55, 240% ATK, tầm 12m (aoe Ult)
   - **Mô tả:** Triệu hồi lò luyện thiên hỏa 12m trong 4 đợt, đốt 5% HP mỗi giây và giảm hồi máu mục tiêu 50% trong 4s.
   - **VFX:** Trận tròn 12m lửa xanh-cam + 8 cột lửa xoáy; `ENTITY_WITHER_SHOOT` + `BLOCK_BEACON_POWER_SELECT`; số DOT tím-cam.

### 2.4. Dương Ngọc Hoàn — SUPPORT (Hỗ trợ / Hồi phục / Bảo kê đồng đội)
*Stats: Công 2 · Thủ 3 · Khống 4 · Dọn quái 3 · Độ khó 3*
1. **Phù Dung Tán Vũ** — `TNTD_NgocHoan_PhuDungTanVu` — Combo `R-R-R` — CD 6s, Mana 12, 80% ATK, tầm 8m (aoe)
   - **Mô tả:** Rắc cánh hoa phù dung gây sát thương nhẹ và hồi 2% HP cho đồng đội trúng vùng.
   - **VFX:** Mưa cánh hoa hồng-trắng `CHERRY_LEAVES`/`HEART` + `BLOCK_AZALEA_LEAVES_BREAK`; vòng sáng hồng nhạt.
2. **Hồng Nhan Khúc** — `TNTD_NgocHoan_HongNhanKhuc` — Combo `R-L-R` — CD 14s, Mana 20, Hồi 20% HP cho 1 đồng đội gần nhất + thanh tẩy thiêu/chậm (heal)
   - **Mô tả:** Gảy khúc đàn hồi sinh, hồi máu tức thời và xóa 1 trạng thái xấu.
   - **VFX:** Dây âm thanh hồng chạy từ người chơi sang đồng đội + `BLOCK_NOTE_BLOCK_HARP` + `BLOCK_BELL_RESONATE`; số xanh `+HP`.
3. **Hoa Vũ Kinh Hồng** — `TNTD_NgocHoan_HoaVuKinhHong` — Combo `R-L-L` — CD 18s, Mana 25, 120% ATK, tầm 12m (aoe)
   - **Mô tả:** Vũ điệu hoa bay tạo vòng hoa quanh đồng đội, giảm 20% sát thương nhận vào 3s và đẩy lùi nhẹ quái.
   - **VFX:** Vòng hoa bay quanh nhóm + `ENTITY_EVOKER_CAST_SPELL` pitch 1.5; icon `🛡 Bảo Hộ`.
4. **Thiên Nữ Giáng Thế** — `TNTD_NgocHoan_ThienNuGiangThe` — Combo `R-R-L` — CD 44s, Mana 55, Hồi 35% HP nhóm 14m + bất tử tạm 1.5s (heal Ult)
   - **Mô tả:** Hiện thân Thiên Nữ: hồi máu toàn đội bán kính 14m, thanh tẩy toàn bộ debuff, tặng khiên 15% HP trong 4s.
   - **VFX:** Cột ánh sáng vàng hồng cao 20 block + cánh thiên nữ `ItemDisplay`; `BLOCK_BEACON_ACTIVATE` + `ENTITY_VILLAGER_CELEBRATE`; action bar `🌸 THIÊN NỮ GIÁNG THẾ`.

### 2.5. Phi Thiên — DPS (Xạ thủ tầm xa / Bắn tỉa)
*Stats: Công 5 · Thủ 2 · Khống 2 · Dọn quái 5 · Độ khó 4*
1. **Phi Thiên Liên Kích** — `TNTD_PhiThien_PhiThienLienKich` — Combo `R-R-R` — CD 4s, Mana 8, 85% ATK, tầm 16m (single)
   - **Mô tả:** Bắn 3 mũi tên ánh sáng liên tiếp vào mục tiêu gần tâm ngắm, mỗi mũi +10% sát thương nếu trúng liên tục.
   - **VFX:** 3 vệt tên sáng tím-vàng `END_ROD` + `ENTITY_ARROW_SHOOT` pitch 1.4.
2. **Vũ Điệu Phi Thiên** — `TNTD_PhiThien_VuDieuPhiThien` — Combo `R-L-R` — CD 10s, Mana 16, Buff né 25% + tầm bắn +4m trong 4s (buff)
   - **Mô tả:** Lướt nhẹ ra sau `4m` để lại ảo ảnh, tăng khoảng cách an toàn khi xả chiêu.
   - **VFX:** Hai vệt tím cam sau lưng + `ENTITY_ENDERMAN_TELEPORT` pitch 1.7; icon `💨 Né Tránh`.
3. **Lửa Trời Xuyên Vân** — `TNTD_PhiThien_LuaTroiXuyenVan` — Combo `R-L-L` — CD 16s, Mana 28, 160% ATK, tầm 20m (single)
   - **Mô tả:** Bắn 1 mũi tiễn hỏa xuyên thấu mục tiêu đầu tiên và nổ nhỏ phía sau 3m.
   - **VFX:** Mũi tên khổng lồ `ItemDisplay` kèm đuôi lửa cam-xanh chạy 20m; nổ `ENTITY_FIREWORK_ROCKET_LARGE_BLAST`.
4. **Thiên Y Vô Phùng** — `TNTD_PhiThien_ThienYVoPhung` — Combo `R-R-L` — CD 40s, Mana 50, 220% ATK, tầm 16m (aoe Ult)
   - **Mô tả:** Bắn chùm 12 tên thiên thạch phủ vùng 16m trong 2s, mục tiêu trúng đòn thứ 2 chịu thêm 15%.
   - **VFX:** Vòng ngắm đỏ vàng trên đất + 12 vệt tên rơi + `ENTITY_FIREWORK_ROCKET_TWINKLE` + `ENTITY_GENERIC_EXPLODE` nhẹ; số sát thương đỏ liên tục.

### 2.6. Hàng Ma — MAGE (Sát thương thiêu đốt liên tục / Hủy diệt)
*Stats: Công 4 · Thủ 2 · Khống 4 · Dọn quái 4 · Độ khó 3*
1. **Hàng Ma Hỏa Chưởng** — `TNTD_HangMa_HangMaHoaChuong` — Combo `R-R-R` — CD 5s, Mana 12, 120% ATK, tầm 12m (single)
   - **Mô tả:** Chưởng lửa đỏ cam đốt mục tiêu trong 3s.
   - **VFX:** Bàn tay lửa `ItemDisplay` + đường lửa `FLAME` + `ENTITY_BLAZE_BURN`.
2. **Lửa Địa Ngục** — `TNTD_HangMa_LuaDiaNguc` — Combo `R-L-R` — CD 12s, Mana 22, 150% ATK, tầm 10m (aoe)
   - **Mô tả:** Nứt đất phun dung nham bán kính 5m, để lại vũng lửa 3s.
   - **VFX:** Vòng tròn đỏ-đen `LAVA`/`SOUL_FIRE_FLAME` + `BLOCK_LAVA_POP` + `ENTITY_BLAZE_SHOOT`.
3. **Thiêu Đốt Huyết Mạch** — `TNTD_HangMa_ThieuDotHuyetMach` — Combo `R-L-L` — CD 18s, Mana 25, 130% ATK + DOT 3% HP/giây trong 5s (dot)
   - **Mô tả:** Khắc ấn lửa đỏ lên mục tiêu; nếu mục tiêu chết trong lúc bị đốt sẽ lan sang 1 mục tiêu gần nhất.
   - **VFX:** Ấn lửa đỏ quay quanh mục tiêu `ItemDisplay` + `ENTITY_WITHER_SHOOT` pitch 0.7; số DOT tím đỏ.
4. **Đại Hỏa Thiêu Thiên** — `TNTD_HangMa_DaiHoaThieuThien` — Combo `R-R-L` — CD 43s, Mana 55, 230% ATK, tầm 12m (aoe Ult)
   - **Mô tả:** Tạo biển lửa bán kính 12m trong 4s, thiêu 4% HP/giây và giảm 20% phòng ngự quái.
   - **VFX:** Pháp trận đỏ-cam 12m khổng lồ + cột lửa xoáy + `ENTITY_ENDER_DRAGON_GROWL` pitch 0.9; số DOT tím đỏ dày.

### 2.7. Như Lai — SUPPORT (Hộ vệ / Khống chế tuyến đầu)
*Stats: Công 3 · Thủ 5 · Khống 4 · Dọn quái 3 · Độ khó 3*
1. **Phật Quang Phổ Chiếu** — `TNTD_NhuLai_PhatQuangPhoChieu` — Combo `R-R-R` — CD 6s, Mana 12, 100% ATK, tầm 10m (aoe)
   - **Mô tả:** Vòng kim quang quét 10m gây sát thương nhẹ và hồi 3% HP cho bản thân.
   - **VFX:** Vòng hoa sen vàng `ItemDisplay` + `BLOCK_BELL_USE` + hạt vàng `END_ROD`.
2. **Kim Thân Bất Hoại** — `TNTD_NhuLai_KimThanBatHoai` — Combo `R-L-R` — CD 20s, Mana 25, Giảm 45% sát thương nhận 4s + miễn gián đoạn (buff)
   - **Mô tả:** Hóa Kim Thân hộ thể, giảm mạnh sát thương và chống choáng/đẩy lùi.
   - **VFX:** Lớp da vàng kim `ItemDisplay`/`HAPPY_VILLAGER` xung quanh thân + `BLOCK_ANVIL_USE` pitch 1.5.
3. **Ngũ Chỉ Sơn** — `TNTD_NhuLai_NguChiSon` — Combo `R-L-L` — CD 16s, Mana 25, 150% ATK, tầm 10m (cc)
   - **Mô tả:** Ấn bàn tay núi vàng rơi xuống vùng 5m, trói chân/choáng `1.8s`.
   - **VFX:** Bàn tay vàng khổng lồ rơi xuống `ItemDisplay` + `BLOCK_ANVIL_LAND` pitch 0.6 + vòng chấn động đất; icon `💫 Trói Chân`.
4. **Thiên Phật Giáng Thế** — `TNTD_NhuLai_ThienPhatGiangThe` — Combo `R-R-L` — CD 48s, Mana 60, 220% ATK, tầm 14m (aoe Ult)
   - **Mô tả:** Triệu hồi 3 tượng Phật kim quang giáng xuống 14m, gây sát thương thiêng liêng (xuyên 50% giáp) và hồi 20% HP đồng đội trong vùng.
   - **VFX:** Cột sáng vàng trắng 25 block × 3 đợt + hoa sen khổng lồ dưới đất + `ENTITY_LIGHTNING_BOLT_THUNDER` + `BLOCK_BEACON_POWER_SELECT`.
   - **Counterplay:** Telegraph 0.9s — cột sáng hiện mờ trước 10 tick.

### 2.8. Bạch Cốt Phu Nhân — MAGE (Triệu hồi / Hút máu / Nguyền rủa)
*Stats: Công 4 · Thủ 2 · Khống 5 · Dọn quái 3 · Độ khó 4*
1. **Xương Trắng Trào** — `TNTD_BachCot_XuongTrangTrao` — Combo `R-R-R` — CD 5s, Mana 12, 110% ATK, tầm 12m (aoe)
   - **Mô tả:** Phun chùm gai xương trắng theo hình quạt gây sát thương và giảm 10% tốc chạy.
   - **VFX:** Mũi gai trắng `BONE`/`ItemDisplay` phóng hình quạt + `BLOCK_BONE_BLOCK_BREAK`.
2. **Hút Hồn** — `TNTD_BachCot_HutHon` — Combo `R-L-R` — CD 12s, Mana 20, 90% ATK + Hồi 50% sát thương thành HP (dot)
   - **Mô tả:** Sợi chỉ tím xanh nối vào mục tiêu hút máu trong 3s, sinh 1 Linh Hồn (tối đa 3).
   - **VFX:** Dây xích tím `ItemDisplay` nối bản thân-mục tiêu + `ENTITY_WITHER_AMBIENT` nhẹ; số hồi máu xanh.
3. **Thi Khí Lan Tràn** — `TNTD_BachCot_ThiKhiLanTran` — Combo `R-L-L` — CD 18s, Mana 25, 140% ATK, tầm 8m (aoe)
   - **Mô tả:** Tỏa khí độc tím quanh người 8m, gây sát thương và giảm 20% hồi máu địch 4s.
   - **VFX:** Sương khí tím đen `SOUL`/`SMOKE` cuộn tròn 8m + `ENTITY_ELDER_GUARDIAN_CURSE`.
4. **Vạn Cốt Hóa Sinh** — `TNTD_BachCot_VanCotHoaSinh` — Combo `R-R-L` — CD 46s, Mana 55, 240% ATK, tầm 12m (aoe Ult)
   - **Mô tả:** Dùng Linh Hồn tích lũy triệu hồi bão xương 12m trong 4s, mỗi Linh Hồn +10% sát thương và hồi HP bản thân.
   - **VFX:** Pháp trận xương trắng-tím 12m + vòng xoáy 24 mảnh xương `ItemDisplay` + `ENTITY_WITHER_SPAWN` nhỏ pitch 1.4.

### 2.9. Lục Nhĩ Mĩ Hầu — DPS (Đấu sĩ linh hoạt / Phân thân)
*Stats: Công 4 · Thủ 3 · Khống 3 · Dọn quái 5 · Độ khó 3*
1. **Linh Nhĩ Thính Phong** — `TNTD_LucNhi_LinhNhiThinhPhong` — Combo `R-R-R` — CD 5s, Mana 10, 90% ATK, tầm 6m (single)
   - **Mô tả:** Đòn đánh nhanh xuyên phòng ngự 15%, phát hiện quái ẩn gần đó trong 12m.
   - **VFX:** Vệt cung xanh nhạt + sóng tai âm thanh `ItemDisplay` + `ENTITY_PLAYER_ATTACK_CRIT`.
2. **Phân Thân Ảo Ảnh** — `TNTD_LucNhi_PhanThanAoAnh` — Combo `R-L-R` — CD 16s, Mana 22, Tạo 2 ảo ảnh kế bên 5s (buff)
   - **Mô tả:** Tạo 2 ảo ảnh gây 30% ATK (không kéo aggro) và khiến người chơi dịch chuyển nhẹ thoát khóa mục tiêu.
   - **VFX:** 2 `ArmorStand` gắn skin/ItemDisplay mờ xanh tím + `ENTITY_ILLUSIONER_MIRROR_MOVE`.
3. **Hầu Quyền Liên Hoàn** — `TNTD_LucNhi_HauQuyenLienHoan` — Combo `R-L-L` — CD 12s, Mana 20, 150% ATK, tầm 5m (single)
   - **Mô tả:** 4 cú quyền nối tiếp trong 0.8s, cú cuối đấm văng mục tiêu 3m.
   - **VFX:** 4 chớp quyền vàng-xanh liên tiếp + `ENTITY_PLAYER_ATTACK_SWEEP` ×4 + `BLOCK_ANVIL_LAND` pitch 2.0; số sát thương liên tiếp.
4. **Lục Nhĩ Chấn Thiên** — `TNTD_LucNhi_LucNhiChanThien` — Combo `R-R-L` — CD 44s, Mana 55, 240% ATK, tầm 10m (aoe Ult)
   - **Mô tả:** Phóng 6 đạo chấn động hình lục giác bán kính 10m làm choáng quái 1s mỗi đạo.
   - **VFX:** 6 cột sóng âm lục-gold bật lên theo vòng 10m + `ENTITY_GENERIC_EXPLODE` + `ENTITY_ENDER_DRAGON_GROWL`.

### 2.10. Đường Tam Tạng — SUPPORT (Cứu đội / Khống chế yêu quái / Không sát thương nặng)
*Stats: Công 1 · Thủ 4 · Khống 4 · Dọn quái 2 · Độ khó 2*
1. **Kim Cô Chú** — `TNTD_TamTang_KimCoChu` — Combo `R-R-R` — CD 6s, Mana 12, 80% ATK, tầm 10m (cc)
   - **Mô tả:** Niệm chú tạo vòng vàng siết yêu quái, làm chậm 40% và giảm 15% sát thương gây ra 3s.
   - **VFX:** Vòng tròn chữ vàng `ItemDisplay` siết dần + `BLOCK_BELL_USE` + `ENCHANT` xoáy; icon `⛓ Kim Cô`.
2. **Niệm Kinh Hồi Sinh** — `TNTD_TamTang_NiemKinhHoiSinh` — Combo `R-L-R` — CD 14s, Mana 20, Hồi 22% HP mục tiêu đồng đội (heal)
   - **Mô tả:** Hồi máu đồng đội trong 3s và xóa thiêu đốt/độc.
   - **VFX:** Chuỗi ký tự vàng bay từ tích trượng sang đồng đội + `BLOCK_NOTE_BLOCK_CHIME` + `HEART`.
3. **Cà Sa Bảo Hộ** — `TNTD_TamTang_CaSaBaoHo` — Combo `R-L-L` — CD 22s, Mana 25, Khiên phép 22% HP cho đồng đội 5s (buff)
   - **Mô tả:** Phủ áo Cà Sa vàng đỏ che chở đồng đội, giảm 25% sát thương nhận vào và miễn khống chế 2s.
   - **VFX:** Lớp áo Cà Sa `ItemDisplay` tỏa ánh đỏ vàng + `BLOCK_CLOTH_PLACE` + `ITEM_ARMOR_EQUIP_GOLD`.
4. **Phật Quang Độ Thế** — `TNTD_TamTang_PhatQuangDoThe` — Combo `R-R-L` — CD 45s, Mana 55, Hồi 30% HP nhóm 13m + giảm 30% sát thương 5s (heal Ult)
   - **Mô tả:** Kinh văn Phật quang phủ 13m: hồi máu nhóm, thanh tẩy debuff và giảm sát thương kẻ địch trong vùng 30%.
   - **VFX:** Trận kinh văn vàng 13m + cột sáng 20 block + `BLOCK_BEACON_ACTIVATE` + `ENTITY_LIGHTNING_BOLT_THUNDER` rất dịu (pitch 0.5).

---

## 3. KIẾN TRÚC KỸ THUẬT TRIỂN KHAI (KHI CHỦ DUYỆT CODE)

| Thành phần | File / Module | Việc cần làm |
|---|---|---|
| **Click Combo Listener** | `PhongSkills/.../ComboCastListener.java` (mới) | Lắng nghe `PlayerInteractEvent` (R) & `EntityDamageByEntityEvent` (L); lưu trạng thái combo per-UUID (`ArrayDeque<Character>` + timestamp); đủ 3 phím → gọi `SkillCastService.cast(player, skillId)`; hủy combo khi đổi sang tay/đổi vũ khí khác. |
| **Skill Engine** | `PhongSkills/.../SkillCastService.java` | Kiểm tra: tướng khớp hero, CD, Mana, đang trong vùng an toàn `tntd_spawn` (không bắn trong spawn), `featureFlags.skillsEnabled`; gọi `VfxService.playSkill5Layers(...)` + áp dụng hiệu ứng qua `MythicMobs` skill API hoặc thuần Bukkit `Attribute`/`PotionEffect`/`DamageType`. |
| **5-Layer VFX Engine** | `PhongSkills/.../VfxService.java` (viết lại) | 1 `VfxTicker` chạy 2 tick; pool `ItemDisplay`; 5 hàm dùng chung `playSigil`, `playSlashArc`, `playBeam`, `playImpactRing`, `playFloatingNumber`; mỗi chiêu gọi tổ hợp 5 hàm với màu/vận tốc/âm thanh riêng. Xóa vòng lặp 22 hạt `DUST` cũ ở dòng 143-160. |
| **ActionBar Combo HUD** | `PhongSkills/.../ComboHudTask.java` | Hiển thị `❖ <Tướng> | Combo: R → R → ? (1.2s) | ❤ HP ✦ Mana` ở ActionBar; tự ẩn sau 4s không dùng chiêu để nhường chỗ cho ActionBar thường. |
| **Skill Tooltips** | `PhongSkills/.../SkillCatalog.java` + `HeroSelectGui` | Mỗi kỹ năng trong GUI 54 ô ghi rõ: tên, combo `[Chuột Phải] [Chuột Phải] [Chuột Phải]`, Mana, Hồi chiêu, Sát thương %, Mô tả tiếng Việt có dấu, `Telegraph` nếu là Ult. |
| **3D Model vũ khí** | `RESOURCEPACKS\tntd_pack` + `BetterModel` | Gắn `custom_model_data` cho 10 vũ khí (Gậy Như Ý, Đinh Ba, Phất Trần, Lụa Nghê Thường, Tỳ Bà, Hàng Ma Trượng, Kim Liên, Cốt Trảo, Thiết Bổng, Tích Trượng) + 5 boss; hiện tại chỉ có `.bbmodel` mẫu, phải tạo/export JSON model & bind vào Resource Pack format 75 (`overrides` hoặc `items` definition 1.21.4+). |
| **Âm thanh riêng** | `RESOURCEPACKS\tntd_pack\assets\tntd\sounds\` | Sinh WAV CC0 bằng Python (hợp âm trống trận/xoẹt gậy/nổ phép) hoặc dùng vanilla sound pitch cao/rộng líp; ghi giấy phép vào `ASSET_LICENSE_LEDGER.csv`. |

---

## 4. TIÊU CHÍ ĐẠT GATE C (NGHIỆM THU BẰNG VIDEO/ẢNH)
- [ ] Cầm vũ khí bấm `R-R-R` / `R-L-R` / `R-L-L` / `R-R-L` kích hoạt **đủ 40/40 chiêu**, 0 lệnh gõ tay.
- [ ] Quay clip 10–15s mỗi tướng thấy rõ **5 tầng VFX** (pháp trận, hình chiêu, nổ, số bay lên, dư chấn) + âm thanh.
- [ ] Mở `/hero` thấy mô tả + combo đầy đủ tiếng Việt có dấu, 0 lỗi font, 0 bold.
- [ ] Server 10 người cast cùng lúc: TPS ≥ 19.5, MSPT p95 ≤ 30ms.
- [ ] Không còn bất kỳ chỗ nào bắt người chơi gõ `/ky nang` hoặc `/chieu` để đánh trong hướng dẫn.
