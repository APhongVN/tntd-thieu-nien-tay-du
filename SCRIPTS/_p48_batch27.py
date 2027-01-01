# -*- coding: utf-8 -*-
"""P48 batch27: append new v2 commands to COMMAND_REFERENCE.md."""
import io
p = 'DOCUMENTATION/05_PLUGIN_SYSTEM/COMMAND_REFERENCE.md'
s = io.open(p, encoding='utf-8').read()
add = '''| `/baisu [nhan <sư phụ>|huy]` | PhongWorld | Bái Sư Thu Đồ |
| `/daolu [moi <tên>|dongy|tp|huy]` | PhongWorld | Kết Nghĩa / Đạo Lữ (dịch chuyển tới nhau) |
| `/tieco` | PhongWorld | Tiệc Linh Tửu Tông Môn (+30% EXP 30 phút, 5.000 Linh Thạch) |
| `/thiendao` | PhongWorld | Thiên Đạo Bảng — danh hiệu độc nhất (tự gán Top Tông Môn) |
| `/daugia [dat <số tiền>]` | PhongWorld | Vạn Bảo Lâu — đấu giá trực tiếp |
| `/tongmon chucvu <người chơi> <truonglao|noimon|ngoaimon>` | PhongCore | Tông Chủ phân chức vụ thành viên (quyền xây đảo) |
'''
if '/baisu' not in s:
    s = s.rstrip('\n') + '\n' + add
    io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
    print('docs updated')
else:
    print('docs already')
