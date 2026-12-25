import json
steps = [
 {"type":"cmd","cmd":"op QuestBot01","wait":0.5},
 {"type":"cmd","cmd":"forceload add -660 -660 -540 -540","wait":1.0},
 {"type":"bot","script":"p25_schem_bot.js","out":"p25_schem_hq2_out.txt","args":["25577","M2Bot01","TestPass123","-600","142","-600","hoaquason"],"timeout":30,"wait":1.0},
 {"type":"bot_bg","script":"p25_misc_bot.js","out":"p25_questfin_out.txt","args":["25577","QuestBot01","TestPass123","quest_take_wait"],"timeout":35,"wait":7.5},
 {"type":"cmd","cmd":"questadmin finish QuestBot01 TNTD_Daily_1","wait":2.0},
 {"type":"cmd","cmd":"questadmin finish QuestBot01 TNTD_HoaQuaSon_1","wait":2.0},
 {"type":"cmd","cmd":"phongadmin economy report","wait":1.0},
 {"type":"join","timeout":25,"wait":0.5},
 {"type":"cmd","cmd":"tntd reward QuestBot01 0 100 test_pill","wait":0.5},
 {"type":"cmd","cmd":"tntdguard flag QuestBot01 3","wait":0.5},
 {"type":"cmd","cmd":"tntdguard testxp QuestBot01 100","wait":1.0},
 {"type":"cmd","cmd":"tntdguard status","wait":1.0},
 {"type":"cmd","cmd":"phongadmin economy report","wait":1.0}
]
json.dump(steps, open(r"SCRIPTS\p25_steps_verify5.json", "w", encoding="utf-8"), ensure_ascii=False, indent=1)
print("ok5")
