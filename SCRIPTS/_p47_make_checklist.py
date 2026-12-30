# -*- coding: utf-8 -*-
"""Parse P46_CHECKLIST_PLAYTEST.html -> extract DATA JSON -> patch criteria text
per P46 user notes (v3) -> write new P47 checklist HTML with same engine."""
import io, json, re, sys, os
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

SRC = 'P46_CHECKLIST_PLAYTEST.html'
DST = 'P47_CHECKLIST_PLAYTEST.html'

html = io.open(SRC, encoding='utf-8').read()

m = re.search(r'const DATA = (\{.*?\});\n', html, re.S)
if not m:
    # fallback: find between 'const DATA = ' and ';\n\n'
    idx = html.index('const DATA = ')
    end = html.index(';\n', idx)
    js = html[idx + len('const DATA = '):end]
else:
    js = m.group(1)
data = json.loads(js)
print('sections:', len(data['sections']))
total = sum(len(s['items']) for s in data['sections'])
print('criteria:', total)

# ---- P46 user notes per criterion (from failed_criteria + context) ----
notes = {
    # Muc 0
    'M0-05': 'Yêu cầu P47: làm model thật cho 4 kỹ năng skill_slot_1..4, 6 Cờ flag_weapon_*, 5 boss_* — KHÔNG được chỉ là 4 tờ giấy trắng.',
    'M0-09': 'Ghi chú P46: trả lời Dài dòng; tự thêm dòng kẻ "---" vô nghĩa; chỉ giữ 1 bot helper chat. P47: rút gọn, màu, không kẻ ngang.',
    'M0-11': 'Ghi chú P46: chưa có mã màu, không xuống dòng, viết đoạn khó đọc. P47: /ask phải có màu, xuống dòng rõ, gạch đầu dòng gọn.',
    'M0-12': 'Ghi chú P46: gán phím = mở khung chat, gõ phím mình muốn (không phải nút xoay vòng); ô skill mặc định là ô 1 2 3 4; GUI đẹp nhưng lore item thiếu màu, khó đọc.',
    'M0-15': 'Ghi chú P46: kick sau 3 lần sai mật khẩu; tăng thời gian đăng nhập & đăng ký lên 120s.',
    'M0-16': 'Ghi chú P46 (mẫu của user):\n§6✦ §e§lᴛʜɪếᴜ ɴɪêɴ ᴛâʏ ᴅᴜ §6✦ §8[§f1.x.x - 1.x.x §8] - §a{onlinePlayers}§7/§a{maxPlayers}\n§aʀᴘɢ §8• §bꜱᴜʀᴠɪᴠᴀʟ §8• §dᴇxᴘʟᴏʀᴇ §8┃ §fᴀᴅᴍɪɴ: §eᴀ_ᴘʜᴏɴɢᴠɴ\nsmallcap + chữ thường nếu có dấu.',
    # Muc 1
    'M1-03': 'Ghi chú P46: huy hiệu cảnh giới pixel phải là chữ TIẾNG VIỆT ĐẦY ĐỦ CÓ DẤU (vd "Phàm Nhân"); nếu không làm được pixel thì viết đủ chữ ở mọi rank.',
    'M1-04': 'Ghi chú P46: Thần Cảnh màu gold, Tiên Cảnh màu aqua; vật phẩm rank mua về dùng được trên tay hoặc bán /ah; lên rank cao hơn được nhưng KHÔNG được tụt xuống thấp hơn; Huyết Cảnh/Thần Cảnh không hiện chỉ số.',
    'M1-06': 'Ghi chú P46: dòng PLAYER & SERVER in đậm; giá trị "Tướng" sau 2 chấm màu trắng hơi xấu; giờ thực cũng vậy; thẻ bài KHÔNG phải 1/30 — thẻ bài phải xịn dần theo phẩm chất (~20 thẻ); item lore thẻ bài còn cơ bản, cần hiệu ứng nhấp nháy giống tên tướng; name không cần quá dài; bỏ số 1-11.',
    'M1-07': 'Ghi chú P46: tên tướng trên sidebar NHÁY như lúc mua mới.',
    'M1-11': 'Ghi chú P46: chat vẫn CHƯA gõ được ký tự màu — cần xem lại.',
    'M1-12': 'Ghi chú P46: ẩn thanh máu XP; thay bằng 2 thanh hình chữ nhật (máu & mana); ActionBar KHÔNG cần hiện máu/mana.',
    'M1-13': 'Ghi chú P46: vẫn CHƯA có tên NPC; nhân vật đỡ hơn lần trước nhưng chưa đạt, chưa khớp thế giới.',
    'M1-14': 'Ghi chú P46: /npc list phải MỞ GUI (không phải chat text).',
    'M1-19': 'Ghi chú P46: vẫn chưa thấy tên NPC.',
    # Muc 2
    'M2-01': 'Ghi chú P46: các mục nhỏ trong /ce CHƯA có nút quay lại. P47: thêm back-button cho mọi menu con.',
    'M2-02': 'Ghi chú P46: mỗi sách phải mỗi thiết kế khác nhau; KHÔNG phải sách nào cũng mạnh hết; ~10 cuốn xịn nhất; chỉ số sách xịn mạnh hơn sách thường; kỹ năng đặc biệt giống nhau thì cái mạnh nhất mới được — vd hồi máu: Hạnh Phúc phải thắng sách hồi máu thường; Thanh Tẩy yếu hơn Tái Sinh.',
    'M2-06': 'Ghi chú P46: CHƯA thấy cuốn nào trong /enchants. P47: 5 cuốn mới phải hiện trong GUI.',
    # Muc 3
    'M3-01': 'Ghi chú P46: /hero thiếu giá tham khảo; chưa có skin đầu nhân vật; toàn màu vàng + trắng nhìn không đẹp; chưa xuống dòng rõ; thanh ngăn cách trên/dưới phải dài bằng nhau (chỉ dài hơn ~1 ký tự); tên mỗi tướng mỗi màu mỗi phong cách; bỏ nút chọn; bỏ dấu "..." cuối mô tả; sắp xếp rẻ nhất tới đắt nhất; 10 thường/10 tầm trung/10 bá; xếp giá giống /heroshop.',
    'M3-07': 'Ghi chú P46: cờ = item BANNER; đặt tên hay hợp lý; không được trắng toàn bộ; thiết kế lore theo ảnh mẫu thư mục 12; GUI TNTD cũng vậy nhưng bên trong phải nhiều hơn 4 món.',
    'M3-08': 'Ghi chú P46: lore còn xấu — làm lại theo ảnh mẫu thư mục 12.',
    'M3-09': 'Ghi chú P46: vẫn chưa có model riêng cho 4 ô kỹ năng.',
    'M3-10': 'Ghi chú P46: lore khó đọc xấu — làm theo ảnh mẫu vũ khí sự kiện thư mục 12.',
    'M3-11': 'Ghi chú P46: đã nói ở M0-12 — gán phím qua khung chat.',
    'M3-13': 'Ghi chú P46: sửa lore + GUI để bố cục sau còn mở thêm ải khác; item lore khó đọc xấu tệ.',
    'M3-15': 'Ghi chú P46: thêm ô ép ngọc TRỐNG (4 ô) trên vũ khí; ép ngọc vào mới hiện; mặc định có sẵn 4 ô trống.',
    # Muc 4
    'M4-03': 'Ghi chú P46: tộc mua giống hero (Tộc Lệnh tradable), bán được /ah.',
    'M4-04': 'Ghi chú P46: đổi thành "Biệt Danh"; /nick chỉ admin dùng; biệt danh là MUA; thêm 2 biệt danh nữa.',
    # Muc 5
    'M5-01': 'Ghi chú P46: màu chưa đa dạng, xấu khó nhìn khó đọc; bỏ 2 cuốn sách ghi chú.',
    'M5-03': 'Ghi chú P46: BỎ lệnh /cast.',
    'M5-04': 'Ghi chú P46: nâng cấp VFX mạnh hơn 10x; bỏ item display, bỏ dòng chữ, dồn hết vào particle; kéo dài thời gian +2s; một số tướng mạnh bay được.',
    'M5-06': 'Ghi chú P46: /top phải có gợi ý (tab-complete).',
    # Muc 6
    'M6-01': 'Ghi chú P46 (rank mới 15 bậc): Phàm Nhân, Luyện Khí, Khai Nguyên, Ly Hợp, Chân Nguyên, Thần Du, Siêu Phàm, Nhập Thánh, Thánh Vương, Hư Vương, Đạo Nguyên, Đế Tôn, Khai Thiên, Tạo Vật, Sáng Thế. Sáng Thế = đấng sáng tạo; Khai Thiên+ chênh lệch rất lớn, khó tu; map 1 tới Thần Du, map 2 cần Thần Du, map 3 cần Đạo Nguyên; từ Thần Du bay được, ưu đãi tăng dần (không chỉ tăng số lượng).',
    'M6-08': 'Ghi chú P46: mở rộng thẻ bài ~20 thẻ theo phẩm chất như đã nói ở M1-06.',
    'M6-13': 'Ghi chú P46: lệnh trong /help phải màu KHÁC so với các dòng còn lại cho dễ nhìn.',
    # Muc 7
    'M7-01': 'Ghi chú P46: GUI shop còn kém — lên mạng học hỏi shop đẹp.',
    'M7-04': 'Ghi chú P46: dòng 2 của mô tả nhiệm vụ KHÔNG có mũi tên (viết như 1 đoạn văn).',
    'M7-05': 'Ghi chú P46: phải có nút Về Đại Sảnh; phải TP giữa 5 world KHÁC NHAU (không cùng 1 map).',
    'M7-06': 'Ghi chú P46: bay lên còn giật giật chưa mượt; sét còn ít; /rtp cũng bay; hiệu ứng chưa đủ ngầu.',
    'M7-07': 'Ghi chú P46: 5 cõi là 5 world độc lập thực sự (không chia tọa độ); Multiverse alias đang trống cần đặt tên đẹp.',
    'M7-10': 'Ghi chú P46: lore /events đọc không ra màu sắc, kém.',
    'M7-11': 'Ghi chú P46: mỗi boss 1 tên riêng + hiệu ứng riêng giống hero; càng mạnh càng nhiều hiệu ứng; xếp gọn gàng chừa chỗ update boss sự kiện.',
    'M7-12': 'Chưa kiểm (mục trống trong P46): spawn boss BetterModel trong client xác nhận model 3D + phase 70/35 + reward.',
}

count = 0
for s in data['sections']:
    for it in s['items']:
        if it['id'] in notes:
            it['detail'] = (it['detail'] + '\n\n[P47 GHI CHÚ MỚI] ' + notes[it['id']]).strip()
            count += 1
print('patched details:', count)

# ---- Determine prev status to mark P47 required re-check items ----
prev = {}
try:
    st = json.load(io.open(r'C:\Users\ASUS\.gemini\antigravity\brain\5781e41d-3e6f-4a36-be65-fe4a5b207fce\.user_uploaded\media_1798562640548_4801eb9d.json', encoding='utf-8'))
    prev = st.get('status', {})
    print('prev status entries:', len(prev))
except Exception as e:
    print('no prev state', e)

# patch header text: P47 version
html2 = html.replace('const DATA = ' + js + ';\n', 'const DATA = ' + json.dumps(data, ensure_ascii=False) + ';\n')
# Fallback if replace failed (js re-serialized differently) — rebuild via marker
if 'const DATA = ' + js + ';\n' not in html:
    idx = html.index('const DATA = ')
    end = html.index(';\n', idx)
    head = html[:idx]
    tail = html[end + 2:]
    html2 = head + 'const DATA = ' + json.dumps(data, ensure_ascii=False) + ';\n' + tail

html2 = html2.replace('Thiếu Niên Tây Du P46 (Bản Đầy Đủ v2)', 'Thiếu Niên Tây Du P47 (Bản Đầy Đủ v3)')
html2 = html2.replace('Checklist Playtest Chi Tiết — Thiếu Niên Tây Du P46 (v2)', 'Checklist Playtest Chi Tiết — Thiếu Niên Tây Du P47 (v3)')
html2 = html2.replace('Mốc P45 tham chiếu 22/100', 'Mốc P46 tham chiếu 22/100 (điểm do chủ dự án chấm lại)')
html2 = html2.replace('Mốc tham chiếu từ P45: <strong>22 / 100</strong>', 'Mốc tham chiếu từ P46: <strong>22 / 100</strong> (chưa tự nâng)')
html2 = html2.replace('localStorage key <code>tntd_p46_playtest_v2</code>', 'localStorage key <code>tntd_p46_playtest_v2</code> (P47 dùng chung để giữ dữ liệu cũ)')
html2 = html2.replace('Cảnh báo rà soát tĩnh P46 (đối chiếu', 'Cảnh báo rà soát tĩnh P47 (đối chiếu')
html2 = html2.replace('tntd_p46_playtest_v2', 'tntd_p46_playtest_v2')

io.open(DST, 'w', encoding='utf-8').write(html2)
print('WROTE', DST, os.path.getsize(DST), 'bytes')
