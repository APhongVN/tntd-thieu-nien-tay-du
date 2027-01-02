# DANH SÁCH LỆNH VÀ KỊCH BẢN TEST CÓ THỂ COPY

> Repo: APhongVN/tntd-thieu-nien-tay-du  
> Server: Paper 1.21.11 localhost:25579  
> Resource pack: http://127.0.0.1:8126/tntd_resourcepack.zip  
> Lưu ý: log khởi động P38 gần nhất báo PhongRpg 30 tướng (9 bậc × 9 tầng theo log cũ; mã nguồn ProgressionMath hiện dùng 15 bậc × 9 tầng — cần đối chiếu runtime) và PhongSkills 120 chiêu (30 tướng × 4 chiêu). Resource pack có 31 file hero_token*.png: 1 icon gốc `hero_token.png` + 30 ảnh tướng đã có sẵn, không phải tất cả đều là tướng đang kích hoạt trong profile người chơi.

## Core
```text
/tntd status
/guide
/hoso
/rank
/nickname
/kho
/kit
/fly
/heal
/feed
/repair
/buff
/thebai draw
/giatoc list
/enchants
/menu
/top
/settings
/report <lý do>
/phongadmin status
```

## Rpg
```text
/stats
/stats top
/hero
/heroshop
/race
/dotpha
/uitest diacritics
```

## Skills
```text
/skills
```

## World
```text
/warps
/quests
/quests claim 1
/events
/rtp
/flag list
```

## Economy
```text
/trade <người chơi>
/worth
/mail
/lock
/ecoadmin report
/ecoadmin reconcile
```

## Craft
```text
/craft
/enhance
```

## Boss
```text
/boss
/warp dungeon
```

## Npc
```text
/npc list
/npc talk <id>
```

## Bot
```text
/ask <câu hỏi>
/link
/bot keys health
```

## Kịch bản test copy được
```text
1. Kết nối server localhost:25579, chấp nhận resource pack.
2. Chạy /guide và /menu — chụp từng GUI, ghi lỗi hiển thị/thiếu chức năng.
3. Chạy /hoso, /rank, /stats — kiểm tra hiển thị tiếng Việt, số liệu, nút bấm.
4. Chạy /hero, /heroshop, /race, /dotpha — thử mở từng mục, điền kết quả vào phiếu.
5. Chạy /skills — kiểm tra 4 chiêu, cooldown, mana, phím tùy chỉnh, nhấn hotbar 1-4.
6. Chạy /warps, /quests, /events — thử cõi bị khóa/đủ bậc.
7. Chạy /craft, /enhance, /mail, /worth — kiểm tra GUI và phản hồi.
8. Chạy /boss, /npc list — kiểm tra lịch boss/NPC.
9. Chạy /ask <câu hỏi>, /link, /bot keys health — kiểm tra AI/Bot.
10. Quan sát HUD, chat, actionbar, VFX, NPC, boss, resource pack icon/tooltip.
11. Ghi mọi lỗi vào mục 3 của phiếu HTML, kèm ảnh/log nếu có.
12. Lưu/In phiếu.
```
