# RADMIN_DEPLOYMENT.md — Radmin VPN + LAN Deployment (Phase 1 audit)

> Ngày: 17/12/2026. Trạng thái network: ĐÃ XÁC MINH thực tế (read-only). Trạng thái LAN host: CHỜ owner launch.

## 1. Network state (ĐÃ VERIFY 17/12/2026)

| Mục | Giá trị thực tế | Trạng thái |
|---|---|---|
| Radmin VPN cài đặt | `C:\Program Files (x86)\Radmin VPN\` (Radmin.exe, RvRvpnGui.exe, drvinst.exe...) | VERIFIED |
| Adapter | "Famatech Radmin VPN Ethernet Adapter" — Status **Up**, 100 Mbps, MAC 02-50-17-DA-35-01 | VERIFIED |
| IPv4 Radmin | `26.246.145.51/8` | VERIFIED |
| ConnectionState | Connected; route `26.0.0.0/8` present | VERIFIED |
| Self-ping | 26.246.145.51 → 0% loss, 0ms | VERIFIED |
| Wi-Fi (mạng thật) | 192.168.1.56/24 (song song, không ảnh hưởng Radmin overlay) | VERIFIED |

## 2. Firewall (GHI NHẬN RỦI RO — không tự sửa)

| Profile | Enabled | Ghi chú |
|---|---|---|
| Domain | **False (TẮT)** | Trạng thái hiện hữu TRƯỚC nhiệm vụ này — tôi KHÔNG tắt |
| Private | **False (TẮT)** | como trên |
| Public | **False (TẮT)** | como trên |

- Hệ quả: firewall không chặn inbound → LAN/Radmin sẽ hoạt động không cần rule, NHƯNG toàn máy đang không được firewall bảo vệ. Đây là rủi ro bảo mật có sẵn.
- Theo §5 (không tắt firewall, không expose public): tôi KHÔNG thay đổi trạng thái firewall. Khi owner muốn bật lại firewall an toàn, cần inbound rule cho interface Radmin + java.exe, không mở 0.0.0.0 ra internet.
- Đề xuất rule (CHƯA tạo — chờ owner quyết định, vì hiện firewall đang tắt nên chưa cần):
  `New-NetFirewallRule -DisplayName "TNTD LAN Radmin" -Direction Inbound -InterfaceAlias "Radmin VPN" -Program "<java.exe path>" -Action Allow`

## 3. LAN host readiness

| Mục | Trạng thái |
|---|---|
| World `TNTD_RADMIN_WORLD` tồn tại trong primary instance | VERIFIED (61 files, copy từ QA_P12, 0 diff, đã backup) |
| tntd-backup mod cài | VERIFIED (P2, SHA 8E494DF3…, 70 JAR, không dup) |
| Java runtime cho MC | VERIFIED (java-runtime-delta có mặt) |
| Không có Minecraft đang chạy | VERIFIED (0 process trước launch) |
| Open to LAN port | CHƯA XÁC ĐỊNH — Minecraft gán port LAN ngẫu nhiên (thường ~49xxx) khi host bật "Open to LAN"; đọc từ log sau khi host mở LAN |

## 4. Quy trình host LAN (cho OWNER — không tự chạy GUI)

1. Mở PrismLauncher → instance `1.21.11` → Play (chỉ 1 client, theo §6).
2. Chọn world `TNTD_RADMIN_WORLD`.
3. Esc → **Open to LAN** → Game Mode Survival → **Start LAN World**.
4. Đọc port từ chat/log: "Local game hosted on port XXXXX".
5. Người chơi khác (vanilla 1.21.11, KHÔNG cần mod) vào Multiplayer → Add Server →
   `26.246.145.51:XXXXX` (Radmin_IP:LAN_PORT).
6. Verify: peer thấy world, join được, gameplay core chạy (xem VANILLA_AUDIT_PHASE1).

## 5. Blocker thực sự (không tự xử lý được)
- **Cần owner tương tác GUI** để: launch Minecraft, chọn world, bật Open to LAN, và có **vanilla peer thật** kết nối để xác nhận §0/§4 runtime. Không thể giả lập peer (quy tắc §5/§18/§21).
- **Không chạy 2 client trên máy owner** (§6) → không thể tự test 2-player trên cùng máy.
- Mọi thứ kỹ thuật độc lập (network audit, world prep, mod install, backup) ĐÃ xong.