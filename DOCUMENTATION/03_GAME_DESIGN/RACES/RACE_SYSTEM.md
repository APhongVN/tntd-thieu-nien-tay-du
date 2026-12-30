# RACE_SYSTEM.md — Audit hệ Tộc hiện có + Gap analysis (T-014)

> Ngày 17/12/2026. Audit source `A_TNTD/rpg/races/` (8 file). KHÔNG tự chế mới — đánh giá cái đã có.

## 1. Hệ tộc TNTD hiện có (ĐÃ IMPLEMENT, server-authoritative)

**RaceType enum — 8 tộc** (RaceType.java, ghi rõ "No custom registry or client-side asset required" → vanilla-compatible):

| Tộc | Tên VN | Theme | Ability | Balance note | CD(s) | Mana |
|---|---|---|---|---|---|---|
| HUMAN | Nhân Tộc | Thích nghi | Đoàn tâm | Quỹ đa dụng, không lợi thế địa hình | — | — |
| WOLF | Lang Tộc | Săn đuổi | Lang ảnh | Tăng tốc ngắn; yếu khi bị khống chế | 25 | 5 |
| DEMON | Quỷ Tộc | Bùng phát | Ma uyên | Khiên chấn có giới hạn; tiêu hao nộ lớn | 3x | — |
| BLOOD | Huyết Tộc | Sinh mệnh | Hồi nguyệt | Hồi máu có trần; **suy yếu dưới ánh sáng** | — | — |
| AQUATIC | Hải Tộc | Thủy vực | Triều tịch | Lợi thế trong nước; kém cơ động trên cạn | — | — |
| FAIRY | Tiên Tộc | Nhẹ linh | Tiên vũ | Giảm rơi nhẹ; không bay tự do | 30 | 3 |
| DRAGON | Long Tộc | Kiên cố | Long uy | Chống đẩy lùi tức thời; hồi lâu | 45 | 4 |
| CELESTIAL | Thiên Tộc | Hỗ trợ | Thiên từ | Hỗ trợ đồng minh gần; yếu khi đơn độc | — | — |

## 2. Kiến trúc (đã đúng chuẩn §0/§7)
- **Server-authoritative:** RaceManager ghi chú "all actions run on the integrated server thread"; `init(MinecraftServer)`, `of(ServerPlayerEntity)`, `level(...)` — không phụ thuộc client mod.
- **Vanilla-compatible:** không custom registry/asset; RaceGui + RaceCommands server-side.
- **Persistence:** RaceStore → `tntd_data/` (per-world), RaceProgression THRESHOLDS {0,150,450,1000,2000}, MAX_LEVEL=5 (cap, không tuyến tính vô hạn).
- **Cân bằng:** mỗi tộc có strength + weakness rõ (BLOOD yếu sáng, AQUATIC yếu cạn, CELESTIAL yếu đơn độc) → không tộc mạnh tuyệt đối.
- **Đã có test:** RaceLifecycleGameTests + RaceOtherGameTests (GameTest).

## 3. đối chiếu yêu cầu §7 — Gap analysis

| Yêu cầu §7 | Hiện có? | Gap |
|---|---|---|
| Lore + nguồn gốc | Một phần (theme/balance ngắn) | Chưa có lore đầy đủ từng tộc |
| Ngoại hình vanilla-compatible | Có (không custom asset) | Chưa có visual indication rõ trong game (particle/name suffix?) |
| Nội tại + Active ability | Có (abilityName + balance) | Đã đủ khung |
| Strength/Weakness | Có | Đã đủ |
| **Day/Night modifiers** | BLOOD có "suy yếu dưới ánh sáng" (gián tiếp) | CHƯA có hệ day/night modifier chính thức cho các tộc khác |
| **Moon-phase modifiers** | CHƯA | Thiếu hoàn toàn (nguyệt linh hypothetical) |
| Dimension modifiers | CHƯA | Thiếu |
| Weather modifiers | CHƯA | Thiếu |
| Progression | Có (RaceProgression, cap 5) | Đã đủ |
| Cooldowns | Có (cooldownSeconds) | Đã đủ |
| Combat role / PvE / PvP balance | Balance note có | Chưa có PvP normalization riêng |
| Counterplay | Weakness có | Đã đủ khung |
| Chọn tộc / đổi tộc / bảo vệ data | RaceStore + RaceCommands | Cần verify đổi tộc có reset hợp lý |

## 4. Kết luận + đề xuất
- Hệ tộc TNTD **đã implement tốt ở tầng server + vanilla-compatible + có cap + có weakness** — nền tảng chắc, KHÔNG cần xây lại hay tạo hệ trùng.
- **Gap chính so với §7:** day/night + moon-phase + weather/dimension modifiers (hiện chỉ BLOOD có hiệu ứng sáng gián tiếp). Đây là enhancement, có thể thêm vào RaceManager (server-side, dùng `world.isDay()`, `world.getTime()`/moon phase, `world.isRaining()`) mà không cần client mod.
- **Đề xuất (cần owner duyệt đụng source):** bổ sung `RaceEnvironmentModifier` server-side đọc time/weather/dimension từ ServerWorld, áp buff/debuff có trần. Đây là task tương lai, KHÔNG tự implement trong lần này (tránh mở rộng source không kiểm soát).
- Trạng thái: AUDIT COMPLETE (source-level); runtime race test = cần owner launch.