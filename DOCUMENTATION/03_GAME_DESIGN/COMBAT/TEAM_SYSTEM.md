# TEAM_SYSTEM.md — Audit hệ Hành Đoàn/Clan (T-016)

> Ngày 17/12/2026. Audit source ClanManager.java (12.6KB) + ClanPersistenceStore.java (8.6KB).
> Yêu cầu §9: không dùng tên "Team" chung chung; đề xuất "HÀNH ĐOÀN" cho Tây Du.

## 1. Hệ Clan hiện có (ĐÃ IMPLEMENT, server-authoritative)

**ClanManager — các phương thức (toàn bộ `synchronized`, server-thread):**
- `createClan(player, clanName)` — tạo + trở thành leader.
- `leaveClan(player)` — rời.
- `inviteToClan(leader, target)` — mời (leader-only).
- `joinClan(player, clanName)` — tham gia.
- `deleteClan(player)` — giải tán.
- `getPlayerClan / getPlayerClanName / isSameClan / getAllClans` — truy vấn.
- `openGui(player)` — GUI clan.
- `Clan` có `level`, `createdTime`.

**Persistence:** ClanPersistenceStore → `tntd_data/` (per-world), `init(MinecraftServer)` + `save()`.

**Command:** `clan` (RaceCommands/ClanManager openGui).

## 2. đối chiếu yêu cầu §9

| Yêu cầu §9 | Hiện có? | Gap |
|---|---|---|
| Create | Có (createClan) | Đã đủ |
| Rename | CHƯA rõ | Cần verify/thêm |
| Invite | Có (inviteToClan) | Đã đủ |
| Accept/Decline | Cần verify | Invite có nhưng accept/decline flow chưa rõ |
| Leave | Có (leaveClan) | Đã đủ |
| Kick | CHƯA rõ | Cần thêm/thêm verify |
| Disband | Có (deleteClan) | Đã đủ |
| Leadership transfer | CHƯA rõ | Gap |
| Roles/Permissions | CHƯA rõ (chỉ leader?) | Gap — cần role hệ thống |
| Member cap | CHƯA rõ | Cần verify |
| Team level | Có (`level`) | Đã đủ khung |
| Team objectives | CHƯA | Gap |
| Team rewards | CHƯA | Gap |
| Team storage | CHƯA (cân nhắc) | Optional |
| Team chat | CHƯA | Gap |
| Leaderboard (top clan, contribution, kill, boss, trial, wealth, weekly, seasonal) | CHƯA | Gap lớn — chưa có leaderboard |

## 3. Đánh giá
- Nền tảng Clan **đã có CRUD cơ bản + persistence + synchronized (an toàn thread) + server-authoritative + GUI**.
- **Tên "Clan" nên đổi/thêm alias "HÀNH ĐOÀN"** theo §9 (bản sắc Tây Du) — cosmetic, cần owner duyệt.
- **Gap lớn nhất:** chưa có role hệ thống, leadership transfer, team objectives/rewards, team chat, và **leaderboard** (yêu cầu §9 liệt kê 8 loại leaderboard).

## 4. Đề xuất (cần owner duyệt đụng source)
1. Thêm role (LEADER/ELDER/MEMBER) + permission gate nội bộ clan.
2. Leadership transfer an toàn (không để clan mồ côi).
3. Leaderboard server-side dùng scoreboard vanilla (vanilla-compatible, không cần client mod) — Top Hành Đoàn, contribution, wealth.
4. Team chat qua channel server-side (không bắt client mod).
5. Đổi tên/alias "HÀNH ĐOÀN".

## 5. Kết luận
- Clan hiện tại = nền tảng CRUD vững, nhưng **chưa đạt độ sâu §9** (thiếu role/transfer/objectives/rewards/chat/leaderboard).
- Đây là enhancement có giá trị thực, nhưng đụng source → cần owner duyệt, KHÔNG tự implement lần này.
- Trạng thái: AUDIT COMPLETE (source-level); các gap ghi vào ledger Phase 4.