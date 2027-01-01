# -*- coding: utf-8 -*-
"""P48 batch17: update COMMAND_REFERENCE.md with new P48 commands."""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
p = 'DOCUMENTATION/05_PLUGIN_SYSTEM/COMMAND_REFERENCE.md'
s = io.open(p, encoding='utf-8').read()
block = '''
## 6. LỆNH P48 BỔ SUNG (PhongCore/PhongRpg/PhongWorld/PhongNpc/PhongBot)
| Lệnh | Nguồn | Mô tả |
|---|---|---|
| `/tongmon` (alias `/giatoc`) | PhongCore | Tông môn: create/join/leave/info/list, `/tongmon linhmach` (GUI Linh Mạch), `/tongmon congnap [all]`, `/tongmon top`, `/tongmon taodao`, `/tongmon daolanh`, `/tongmon nangcapdao` |
| `/tyvo <người chơi>\\|accept\\|deny` | PhongCore | Lôi Đài Tỷ Võ 1v1 an toàn |
| `/donate <mã>` | PhongCore | Nạp mã donate 1đ = 2 Linh Thạch Thượng Cổ (LTTC) |
| `/donateshop` | PhongCore | Cửa hàng LTTC (túi linh thạch, đan, thú cưỡi) |
| `/tntd admin` | PhongCore | Bảng quản trị GUI (cấp tu vi/linh thạch, spawn boss, PvP, VFX, đóng băng kinh tế) |
| `/tntd whitelistip add\\|remove\\|list` | PhongCore | Whitelist IP giới hạn kết nối |
| `/hoantien <tướng>` (alias `/refund`) | PhongRpg | Hoàn tiền Đầu Tướng chưa kích hoạt trong túi |
| `/code <mã>` | PhongWorld | Giftcode (`WELCOME2027`, `NEWBIETAYDU` mẫu trong config) |
| `/lichsu` | PhongWorld | Biên niên sử server |
| `/dogiam` | PhongWorld | Thiên Địa Đồ Giám |
| `/bp` | PhongWorld | Battle Pass tuần |
| `/bounty <người chơi> <linh thạch>` | PhongWorld | Sổ Thù Hận treo thưởng |
| `/phongthuy` | PhongWorld | Phong Thuỷ +2% EXP vĩnh viễn |
| `/baoquan` | PhongWorld | Bật/tắt Bế Quan offline |
| `/npc tp\\|rename\\|skin ...` | PhongNpc | Admin quản lý NPC (cần `phong.npc.admin`) |
| `/bot` hoặc `/bot keys health` | PhongBot | Mở GUI xem trạng thái key Gemini |
'''
if 'LỆNH P48 BỔ SUNG' not in s:
    s = s.rstrip('\n') + '\n' + block
    io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
    print('COMMAND_REFERENCE updated')
else:
    print('already updated')
