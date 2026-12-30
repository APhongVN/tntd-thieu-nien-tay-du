# CULTIVATION_RANKS.md — Audit hệ Cảnh giới/Rank (T-015)

> Ngày 17/12/2026. Audit source SkillEngine + ModCommandsUtils + QuestManager.

## 1. Hệ rank hiện có (ĐÃ IMPLEMENT)

**9 bậc tu luyện (SkillEngine.RANK_NAMES):**
`§7Thổ → §eThủy → §bHỏa → §dThổ → §6Kim → §cHuyết → §5Huyền → §dThần → §6Tiên`
(ngũ hành Thổ-Thủy-Hỏa-Kim + các bậc cao Huyết/Huyền/Thần/Tiên — hòa Tây Du/Tu Tiên)

**Progression (XP-based, không tuyến tính vô hạn):**
- `getRankLevel(xp)`: duyệt `RANK_XP[]` ngưỡng, trả bậc tương ứng → có cap (bậc 9 Tiên).
- `DMG_BONUS[] = {0, 0.50, 1.20, 2.00, 1.50, 2.00, 2.60, 3.20, 4.20}` — curve không tuyến tính (có giảm ở bậc 4 → diminishing returns).
- `HP_BONUS[] = {0, 40, 240, 540, 960, 1500, 1980, 2460, 2880}` — máu cộng theo bậc.
- Khớp giữa SkillEngine và ModCommands.getRankDamageBonus/getRankHealthBonus (ghi chú "khớp" trong source → nhất quán).

**Integration:** QuestManager gate quest theo `minRankLevel` (so sánh `getRankLevel(getXP(player))`) → rank ảnh hưởng nội dung, đúng vai trò progression.

## 2. đối chiếu yêu cầu §8

| Yêu cầu §8 | Hiện có? | Gap |
|---|---|---|
| Tên gọi + lore | Có tên (9 bậc); lore ngắn | Chưa có lore đầy đủ từng bậc |
| Điều kiện đột phá | Có (XP threshold RANK_XP) | "Đột phá" thuần XP; chưa có trial/boss gate riêng cho đột phá |
| EXP/tu luyện yêu cầu | Có (RANK_XP) | Đã đủ |
| Stat progression | Có (DMG_BONUS, HP_BONUS) | Đã đủ, có diminishing |
| Ability unlock | Cần verify | Chưa rõ rank mở khóa kỹ năng nào |
| Trial requirement | CHƯA rõ | Đề xuất gate đột phá bằng Kiếp Nạn trial |
| Visual indication | Có (màu § trong tên) | Chưa có particle/name-prefix trong game |
| Rank rewards | CHƯA rõ | Cần xác định |
| Cap | Có (bậc 9) | Đã đủ, không vô hạn |
| Balance curve + diminishing | Có (DMG_BONUS giảm bậc 4) | Đã đủ |
| PvP normalization | CHƯA | Gap |
| Chống exploit | XP-based tự nhiên; cần verify không farm vô hạn | Cần test |
| Persistent data | Có (DataManager XP) | Đã đủ |

## 3. Phân biệt rõ (theo §8 — không nhầm lẫn)
- **Race (Tộc):** 8 tộc, RaceType, độc lập.
- **Rank (Cảnh giới):** 9 bậc tu luyện, XP-based.
- **Combat level / social rank / team position:** tách biệt.
- Source giữ Race và Rank riêng (RaceManager vs SkillEngine.RANK) → đúng yêu cầu "race và rank là hai hệ thống độc lập".

## 4. Kết luận + đề xuất
- Hệ rank **đã implement tốt**: 9 bậc, XP cap, diminishing curve, integration quest, server-side.
- **Gap chính:** trial-gated breakthrough, ability-unlock theo rank, rank rewards, PvP normalization, visual indication.
- **Đề xuất (cần owner duyệt đụng source):** gate đột phá bậc cao bằng hoàn thành Kiếp Nạn trial (tận dụng hệ 81 Kiếp Nạn có sẵn) → tăng chiều sâu, không XP-farm vô hạn.
- Trạng thái: AUDIT COMPLETE (source-level); runtime rank test = cần owner.