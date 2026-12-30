# P023_20261223_XP_ENGINE — P23.2 (XpEngine + sửa lỗi reconnect)
Ngày: 2026-12-23 · Tác giả: A_PhongVN · Trạng thái: **IMPLEMENTED (chưa có người chơi test)**

## 1. Vấn đề phát hiện (bằng chứng)
- 16 người chơi đã vào server nhưng **XP = 0 toàn bộ** (`tntd_bridge_players.json`): hệ tu luyện là **vỏ rỗng** — `/tuvi` chỉ xem, không có nguồn kiếm XP.
- Người chơi bị chặn kết nối lại với "You must wait N seconds before logging-in again" → **GriefPrevention `LoginCooldownSeconds: 60`** (bytecode `PlayerEventHandler`).
- GrimAC alert (`failed Timer/TickTimer/Simulation`) chỉ ghi ở run6/run8 (6 và 14 dòng), run9 = 0 → không phải lỗi nghiêm trọng; theo dõi khi bật chống gian lận chính thức.

## 2. Việc đã làm
| # | Việc | Trạng thái | Bằng chứng |
|---|---|---|---|
| 1 | **XpEngine.java mới** — nguồn XP thật: giết quái `+3`, thú `+1`, boss `+100`, vận động `+1/30s`; có trần theo phút/giờ chống farm; không tính trong vùng an toàn (WorldGuard `tntd_spawn`) | IMPLEMENTED | `XpEngine.class` trong jar; source 131 dòng |
| 2 | **Bridge 1.2.0** — `addXp()` là lối vào duy nhất (cộng XP + báo lên bậc + lưu ngay); `isInSafeZone()` gọi WorldGuard qua reflection (đúng signature `BukkitAdapter.adapt(Location)`); đăng ký XpEngine listener; `/tuvi` hiển thị nguồn XP + trần; onJoin gợi ý cho người XP=0 | IMPLEMENTED | `run11.log`: `Enabling TntdRpgBridge v1.2.0`, `Done (104.258s)` |
| 3 | **Sửa GriefPrevention** `LoginCooldownSeconds: 60 → 3` (backup `.bak` có trước) | IMPLEMENTED | `config.yml` verify = 3 |
| 4 | Dọn file retired plugin (`TntdRpgBridge-1.0.0/1.1.0`) ra `BACKUPS\RETIRED_PLUGINS` | IMPLEMENTED | `plugins\` chỉ còn bản active |

## 3. Kiểm chứng
| Tiêu chí | Kết quả |
|---|---|
| Build | 7 class, jar 18,780 B, SHA `14B63E769E1C5246` |
| Boot | `run11.log` → `Done (104.258s)`, **0 ERROR**, 23 plugin enabled |
| Plugin version | `plugin.yml` trong jar = **1.2.0**, `TntdRpgBridge (1.2.0)` |
| XpEngine trong jar | `XpEngine.class`, `XpEngine$1.class` |
| Port | 25565 + 8100 (BlueMap), RCON vẫn tắt |
| GriefPrevention | LoginCooldownSeconds = 3 |
| **XP runtime (kill mob → cộng XP)** | **NOT TESTED** — chưa có người chơi vào sau boot. Cần người thật giết quái và kiểm `/tuvi` |

## 4. Trung thực
- **Chưa kiểm chứng runtime XP** (không có client test trong phiên này). Code đã build + load thành công, logic pure (không I/O chặn). Cần owner vào game giết quái → `/tuvi` để xác nhận XP > 0.
- World hub/realm vẫn CHƯA build. Boss vẫn CHƯA có. Quest vẫn CHƯA nhập.

## 5. Việc kế tiếp (P23.3)
1. Test XP runtime với người chơi thật (kill mob → XP tăng).
2. `/phongadmin` GUI quản trị phân trang.
3. Hub/Lobby + NPC A_PhongVN (BetterModel).
4. Quest cơ bản + boss đầu (MythicMobs).