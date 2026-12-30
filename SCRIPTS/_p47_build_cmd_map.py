# -*- coding: utf-8 -*-
"""Craft per-criterion full command lists for the P47 exam sheet (all 129).
Keyed by criterion id; value = list of exact commands to run in-game/console."""
import io, json, re, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

html = io.open('P47_CHECKLIST_PLAYTEST.html', encoding='utf-8').read()
i = html.index('const DATA = ')
e = html.index(';\n', i)
data = json.loads(html[i+12:e])

existing = {}
for s in data['sections']:
    for it in s['items']:
        existing[it['id']] = list(it.get('cmds', []))

# Manual additions for NO-CMD items (and enrich some thin ones)
extra = {
 'M0-01': ['(console) xem log: Done (...)! For help'],
 'M0-02': ['(PowerShell) netstat -ano | findstr "25579 8126"'],
 'M0-03': ['(client) Multiplayer → tab LAN xem "Thiếu Niên Tây Du"'],
 'M0-04': ['(client) F3 → Resource Packs xem SHA-1'],
 'M0-05': ['(client) /skills → xem 4 ô kỹ năng có icon pháp trận', '(client) /chetao → xem vũ khí cờ có texture riêng từng cõi'],
 'M0-07': ['(máy khác) vào IP 26.246.145.51:25579'],
 'M0-16': ['(client) Multiplayer → xem MOTD 2 dòng + icon tntd'],
 'M0-17': ['(console) đọc log khởi động: không có ERROR từ CrazyEnchantments/BetterModel/Multiverse'],
 'M0-18': ['(file) mở STAGING\\P38_SMOKE_TEST\\server.properties đối chiếu'],
 'M1-02': ['(client) mở TAB → xem footer Người chơi/Ping/TPS/Giờ'],
 'M1-03': ['(client) mở TAB → nhìn tên bạn: chỉ huy hiệu pixel, không chữ [Phàm Nhân] trùng', '(client) chat 1 câu → nhìn trước tên'],
 'M1-05': ['(client) nhìn sidebar → tiêu đề đậm gradient xanh→trắng, không ✦'],
 'M1-06': ['(client) nhìn sidebar đủ 9 dòng: Tên/Tướng/Cảnh giới/Linh Thạch/Tộc/Thẻ bài/Gia tộc/Giờ thực/Online'],
 'M1-07': ['(client) /eco give <tên bạn> 100 → sidebar đổi tiền trong ≤2s', '(client) đổi giờ → dòng Giờ thực nhảy giây'],
 'M1-09': ['(client) chat thường → tên không smallcap, 1 huy hiệu, không trùng cảnh giới'],
 'M1-11': ['(client) chat: &l&cTest → không ký tự rác (bold bị strip, màu giữ)', '(client) spam cùng câu 4–5 lần → bị chặn cảnh báo'],
 'M1-19': ['(client) đứng giữa Đại Sảnh → 16 NPC tên tách rõ, không đè nhau'],
 'M8-08': ['(client) /hoso → không lộ A_PhongVN', '(console) /lp user A_PhongVN info → UUID bảo vệ đúng'],
 'M8-10': ['(console) cuối phiên đọc log: không lỗi lặp từ Phong*/GrimAC'],
 'M9-02': ['(chờ 30–45 phút chơi) → RAM không tăng vô hạn, không crash'],
 'M9-05': ['(PowerShell) so sánh SHA256SUMS.txt P38 vs P27 vs P28'],
 'M9-06': ['(chơi thật 15–30 phút) chặt cây → đào mỏ → đánh quái → mua bán'],
 'M9-07': ['(Windows) Firewall → New Rule TCP/UDP 25579 + TCP 8126'],
 'M9-09': ['(file) server.properties: require-resource-pack=true + URL LAN'],
 'M9-10': ['(file) PhongBot/config.yml: discord.enabled=true + token env'],
}

# enrich thin existing lists
enrich = {
 'M0-08': ['/phongadmin bot keys health'],
 'M0-12': ['/settings', '(chờ 10 phút chơi) xem BotHelper nhắn tự động'],
 'M0-15': ['/register Test1234 Test1234', '/login Test1234', '(sai pass 3 lần) → bị kick'],
 'M1-04': ['/lp user P46Verify parent info'],
 'M1-12': ['/skills', '(client) đứng yên dùng chiêu → ActionBar 2 thanh chữ nhật máu+mana, KHÔNG có số HP/Mana'],
 'M1-13': ['/phongadmin npc list', '(client) nhìn 21 NPC: tên + danh hiệu nổi trên đầu'],
 'M1-14': ['/npc list → MỞ GUI (không phải chat text)'],
 'M1-20': ['/phongadmin npc list', '(client) kill 1 NPC → respawn đúng vị trí + skin'],
 'M2-01': ['/ce', '(client) bấm 1 mục con → phải có NÚT QUAY LẠI'],
 'M2-02': ['/enchants', '/segui', '(client) lọc bậc + loại trang bị'],
 'M2-06': ['/enchants → tìm 5 cuốn Hạnh Phúc/Chớp Nhoáng/Trâu Thánh/Túy Quyền Cuồng Long/Phá Thiên', '/ce book TrauThanh 5 1 P47Verify'],
 'M3-01': ['/hero', '(client) kiểm: mỗi tướng 1 màu riêng, có giá, có đầu skin, không "..." cuối lore, thanh kẻ trên/dưới dài bằng nhau, xếp giá tăng dần'],
 'M3-07': ['/kho 1', '(client) kéo cờ ra rương rồi cầm lại — cờ là item BANNER, không trắng toàn bộ'],
 'M3-09': ['/skills', '(client) 4 ô hotbar icon pháp trận skill_slot_1..4 KHÁC NHAU, không phải tờ giấy'],
 'M3-10': ['/skills', '(client) hover 4 ô → lore theo mẫu thư mục 12: header trang trí + stats + Cẩm Thuật + 4 ô ngọc'],
 'M3-11': ['/settings', '(client) bấm Phím Chiêu 1 → GUI đóng, mở khung chat, GÕ SỐ 1..9 mình muốn (không xoay vòng)'],
 'M3-13': ['/chetao', '(client) lore nguyên liệu rõ cần có/thiếu; bố cục còn chỗ mở ải mới'],
 'M3-15': ['/enhance', '(client) hover vũ khí → có 4 Ô NGỌC TRỐNG sẵn, ép ngọc vào mới hiện hiệu ứng'],
 'M4-03': ['/toc', '/eco give <tên> 5000', '(client) mua tộc → nhận Tộc Lệnh tradable, bán được /ah'],
 'M4-04': ['/nickname', '(client) tiêu đề "Biệt Danh", 14 thẻ, tất cả phải MUA'],
 'M5-01': ['/skills', '(client) màu lore đa dạng, rõ ràng, KHÔNG có 2 cuốn sách ghi chú'],
 'M5-03': ['/cast 1 → PHẢI BÁO LỆNH ĐÃ BỎ (không chạy)'],
 'M5-04': ['/skills', '(client) cast 3-4 chiêu khác nhau: chỉ particle KHÔNG item display, không dòng chữ, dài hơn cũ +2s, tướng mạnh bay được'],
 'M5-06': ['/stats', '/top (tab-complete phải gợi ý)'],
 'M6-01': ['/rank', '(client) 15 bậc: Phàm Nhân → Luyện Khí → Khai Nguyên → Ly Hợp → Chân Nguyên → Thần Du → Siêu Phàm → Nhập Thánh → Thánh Vương → Hư Vương → Đạo Nguyên → Đế Tôn → Khai Thiên → Tạo Vật → Sáng Thế'],
 'M6-08': ['/thebai', '(client) ~20 thẻ phẩm chất xịn dần, tên nháy như tướng, lore đẹp, không số 1-11'],
 'M6-13': ['/help', '(client) 12 thẻ: LỆNH phải màu khác hẳn các dòng khác'],
 'M7-01': ['/shop', '/sellall', '(client) so sánh với shop server lớn: 6 mục, 140 món, giá LT đầy đủ'],
 'M7-04': ['/nhiemvu', '(client) lore nhiệm vụ: dòng 2 mô tả KHÔNG có mũi tên (viết như đoạn văn)'],
 'M7-05': ['/warps', '(client) đủ 5 cõi + nút Về Đại Sảnh (1 nút duy nhất) + RTP sinh tồn'],
 'M7-06': ['/warps', '(client) TP 1 cõi: đứng yên 3s khóa chân, bay lên MƯỢT không giật, sét 2 đầu, /rtp cũng bay'],
 'M7-07': ['mv list', '/phongadmin world status', '/rtp', '(file) Multiverse worlds.yml: 5 alias không trống'],
 'M7-10': ['/events', '(client) lore lịch sự kiện có màu rõ ràng'],
 'M7-11': ['/boss', '(client) 5 boss tên riêng, hiệu ứng riêng, mạnh thì nhiều hiệu ứng hơn, GUI chừa slot trống cho boss sự kiện'],
 'M7-12': ['/phongadmin boss spawn HonTheMaVuong', '(client) model 3D hiện, không ô tím, phase 70/35 hoạt động'],
 'M6-11': ['/hoso'],
 'M6-14': ['/settings'],
 'M2-04': ['/gkitz', '(client) 3 slot 12/14/16 màu cam/xanh/đỏ, lore tiếng Việt 100%'],
 'M2-10': ['/segui', '/sebooks'],
}

merged = {}
for s in data['sections']:
    for it in s['items']:
        cid = it['id']
        cmds = []
        base = existing.get(cid, [])
        cmds.extend(base)
        for c in enrich.get(cid, []):
            if c not in cmds:
                cmds.append(c)
        if not cmds:
            cmds = extra.get(cid, ['(client) kiểm tra trực tiếp: ' + it['text'][:80]])
        merged[cid] = cmds

# write mapping json for the sheet builder
io.open('SCRIPTS/_p47_cmd_map.json', 'w', encoding='utf-8').write(
    json.dumps(merged, ensure_ascii=False, indent=1))
cnt = sum(len(v) for v in merged.values())
print('items with cmds:', len(merged), 'total cmds:', cnt)
