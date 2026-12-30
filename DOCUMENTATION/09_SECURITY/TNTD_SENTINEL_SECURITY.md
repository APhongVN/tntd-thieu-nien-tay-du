# TNTD_SENTINEL_SECURITY.md — Design hệ bảo mật TNTD (T-018)

> Ngày 17/12/2026. DESIGN (chưa code). Nguyên tắc §10: không sao chép source trái license; không tuyên bố mạnh hơn GrimAC khi chưa benchmark.
> Bối cảnh: instance ĐÃ có các mod bảo vệ (packetward, panda-anti-exploit, panda-anti-spam, crashexploitfixer, antilog/PhongAntiLog, Noob-NBTAC[disabled]). TNTD Sentinel KHÔNG thay thế các mod này — nó là lớp server-authoritative riêng cho gameplay TNTD.

## 1. Nguyên tắc thiết kế (học từ pattern anti-cheat hiện đại, không copy)

- **Server-authoritative:** mọi kiểm tra chạy trên server thread (Fabric server events), không tin client. Vanilla client không cần cài gì.
- **Evidence-score, không ban tức thì:** một tín hiệu yếu ≠ vi phạm. Tích lũy điểm bằng chứng theo thời gian; chỉ hành động khi vượt ngưỡng + có nhiều tín hiệu độc lập.
- **False-positive control:** whitelist hành vi hợp lệ (teleport hợp lệ từ portal TNTD, knockback combat, latency cao qua Radmin). Recheck trước khi restriction.
- **Graceful degradation:** log + alert admin trước, restriction tạm thời sau, human review, appeal. Không auto-permanent-ban.

## 2. Các lớp kiểm tra (thiết kế)

### 2.1 Anti-bot / connection
- Join rate limit (số kết nối/giây từ cùng IP/Radmin subnet).
- Connection flood control (handshake incomplete).
- Duplicate session detection (cùng UUID online 2 chỗ).
- Invalid handshake / abnormal join pattern detection.
- Graceful temporary throttle (không block vĩnh viễn, throttle + log).

### 2.2 Anti-spam
- Chat cooldown + repeat-message detection.
- Command cooldown (rate limit theo player).
- NPC interaction rate limiting (chống spam GUI trade/quest).
- Auction/trade spam protection.
- Packet abuse limits (số packet/giây bất thường).

### 2.3 Anti-cheat (movement/combat/inventory)
- **Movement:** speed/fly detection (so vị trí server tính được vs client báo), invalid teleport (TRỪ teleport hợp lệ từ RealmPortals — phải whitelist), reach.
- **Combat:** attack cadence (đánh nhanh bất thường), reach, combat consistency (sát thương khớp vũ khí + rank bonus có sẵn).
- **Inventory:** unauthorized transaction (mua/bán không qua ShopManager/AuctionManager hợp lệ), dup attempt (đối chiếu MoneyLedger.once() idempotency).
- **Command:** unauthorized command execution (đối chiếu PERMISSION_MATRIX — command admin-gated mà player thường gọi = dấu hiệu exploit).

## 3. Tích hợp với hệ TNTD hiện có (tận dụng, không重建)

| Hệ có sẵn | Sentinel dùng lại để |
|---|---|
| MoneyLedger.once() idempotent | Phát hiện dup transaction (transactionId trùng) |
| TransactionJournal | Audit trail mọi giao dịch nghi vấn |
| PERMISSION_MATRIX (26 admin cmd gated) | Cảnh báo nếu player thường gọi lệnh admin-gated |
| RealmPortals teleport | Whitelist teleport hợp lệ (tránh false-positive fly/teleport) |
| SkillEngine rank DMG_BONUS | Validate sát thương khớp rank (combat consistency) |
| AuthBootstrap/AuthManager | Session validation, duplicate session |

## 4. Admin dashboard (vanilla-compatible, §10)
- Không bắt client cài anti-cheat.
- Dashboard = server-side: lệnh `/tntd sentinel` (admin-gated) + scoreboard/actionbar alert cho admin online + ghi log vào `tntd_data/sentinel/`.
- Evidence hiển thị dạng text vanilla (chat/log), không custom GUI bắt buộc.

## 5. Hành động & appeal
- Evidence score < ngưỡng: chỉ log.
- Ngưỡng trung: alert admin + recheck.
- Ngưỡng cao + nhiều tín hiệu: temporary restriction (vd vô hiệu hóa command nhạy cảm tạm thời) →human review.
- Appeal: lệnh `/tntd appeal` (player) → ghi log → admin review.
- KHÔNG auto-ban chỉ vì 1 tín hiệu yếu.

## 6. Quan hệ với mod anti-cheat có sẵn trong instance
- `packetward` + `panda-anti-exploit` + `crashexploitfixer`: lớp packet/exploit chung (có sẵn, giữ nguyên).
- `antilog (PhongAntiLog)` + `phongcheckprofiles`: hệ Phong (logging/profile).
- **TNTD Sentinel bổ sung lớp riêng cho gameplay TNTD** (rank/quest/trade/portal-aware) mà các mod chung không biết ngữ cảnh. Không xung đột, không thay thế.

## 7. Trạng thái + gate
- Trạng thái: **DESIGNED** (chưa code, chưa test).
- Gate còn lại: implement (cần đụng source TNTD → owner duyệt) → build → unit test (evidence-score logic) → runtime test (false-positive với portal/teleport hợp lệ) → benchmark so sánh (nếu tuyên bố).
- KHÔNG tuyên bố vận hành hay mạnh hơn GrimAC khi chưa có bằng chứng runtime.
- Ghi vào ledger: Phase 5, cần owner duyệt implement.