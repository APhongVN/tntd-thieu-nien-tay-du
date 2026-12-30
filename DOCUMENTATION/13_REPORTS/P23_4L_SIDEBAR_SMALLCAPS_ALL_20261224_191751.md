# P23.4-L — Sidebar small-caps TOÀN BỘ nhãn (PhongCore 1.5.1)

Thời điểm: 2026-12-24 19:17:51

## Yêu cầu chủ server
- "smallcap là small hết": MỌI nhãn trên sidebar phải qua smallCaps(), không chỉ 3 dòng cuối.
- Thứ tự dòng cuối giữ đúng: Playtime / World / Time.
- Tiêu đề "Thiếu Niên Tây Du" RGB 7 màu.

## Thay đổi (PhongCore 1.5.0 -> 1.5.1)
File: SERVER_PAPER\phong\plugin\PhongCore\src\main\java\vn\aphongvn\phong\core\PhongCore.java
- 9 nhãn sidebar đều bọc TntdText.smallCaps(): Nhân vật, Tướng, Cảnh giới, Bậc, Tiền, Khu vực, Playtime, World, Time
- plugin.yml version 1.5.0 -> 1.5.1

## Kiểm chứng offline (Java 25, CapsProbe)
- Time -> ᴛɪᴍᴇ ; World -> ᴡᴏʀʟᴅ ; Playtime -> ᴘʟᴀʏᴛɪᴍᴇ
- Khu vực -> ᴋʜᴜ ᴠựᴄ ; Tiền -> ᴛɪềɴ ; Bậc -> ʙậᴄ ; Cảnh giới -> ᴄảɴʜ ɢɪớɪ
- Tướng -> ᴛướɴɢ ; Nhân vật -> ɴʜâɴ ᴠậᴛ ; Thiếu Niên Tây Du -> ᴛʜɪếᴜ ɴɪêɴ ᴛâʏ ᴅᴜ
Ghi chú kỹ thuật: Unicode KHÔNG có small-caps cho chữ có dấu tiếng Việt; NFD+combining marks bị client vẽ lỗi
(ra số 770/769 — đã test). Nên ASCII -> small-caps, chữ có dấu giữ chữ thường (cùng x-height).

## Build
- PhongCore-1.5.1.jar 26.345 B  SHA-256 50DBD94165B8B52D4372165DED13A24BDA6202F28CFBDC9171B260D824D7EBC5
- Đã cài SERVER_PAPER\plugins\PhongCore-1.5.1.jar (xoá 1.4.0)

## Runtime (bản chính, cửa sổ terminal hiển thị)
- [18:38:36] Loading server plugin PhongCore v1.5.1
- [18:38:49] PhongCore enabled - tac gia A_PhongVN | Vault=true LuckPerms=true
- [18:39:13] Done (56.168s)!
- Có người chơi thật online (ST_CHIKIEN, SwRet_13) -> KHÔNG dừng server.

## Backup
BACKUPS\P23_4L_SIDEBAR_ALLCAPS_20261224-182723\PRE\(PhongCore-1.4.0.jar, PhongCore.java, TntdText.java)

## Trạng thái
- Server chính: ĐANG CHẠY (pid 17660), port 25565 listen, PhongCore 1.5.1
- Test client trên bản chính: NOT TESTED (đang có người chơi thật, không gửi bot vào)
