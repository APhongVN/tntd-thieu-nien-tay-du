import json
steps = [
 {"type":"cmd","cmd":"op M2Bot01","wait":0.5},
 {"type":"cmd","cmd":"forceload add -660 -660 -540 -540","wait":0.8},
 {"type":"cmd","cmd":"forceload add 540 -660 660 -540","wait":0.8},
 {"type":"cmd","cmd":"forceload add -660 540 -540 660","wait":0.8},
 {"type":"cmd","cmd":"forceload add 540 540 660 660","wait":0.8},
 {"type":"cmd","cmd":"forceload add -90 -1490 90 -1310","wait":0.8},
 {"type":"bot","script":"p25_schem_bot.js","out":"p25_schem_hoaquason_out.txt","args":["25577","M2Bot01","TestPass123","-600","142","-600","hoaquason"],"timeout":30,"wait":1.0},
 {"type":"bot","script":"p25_schem_bot.js","out":"p25_schem_longcung_out.txt","args":["25577","M2Bot01","TestPass123","600","142","-600","longcung"],"timeout":30,"wait":1.0},
 {"type":"bot","script":"p25_schem_bot.js","out":"p25_schem_diaphu_out.txt","args":["25577","M2Bot01","TestPass123","-600","142","600","diaphu"],"timeout":30,"wait":1.0},
 {"type":"bot","script":"p25_schem_bot.js","out":"p25_schem_thiendinh_out.txt","args":["25577","M2Bot01","TestPass123","600","142","600","thiendinh"],"timeout":30,"wait":1.0},
 {"type":"bot","script":"p25_schem_bot.js","out":"p25_schem_taythien_out.txt","args":["25577","M2Bot01","TestPass123","0","142","-1400","taythien"],"timeout":30,"wait":1.0},
 {"type":"cmd","cmd":"phongadmin economy report","wait":1.0},
 {"type":"cmd","cmd":"tntd reward QuestBot01 0 100 test_pill","wait":1.0}
]
json.dump(steps, open(r"SCRIPTS\p25_steps_schem.json", "w", encoding="utf-8"), ensure_ascii=False, indent=1)
print("schem2 steps")
