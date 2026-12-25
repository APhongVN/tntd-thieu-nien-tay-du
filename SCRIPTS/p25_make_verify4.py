import json
steps = [
 {"type":"cmd","cmd":"op M2Bot01","wait":0.5},
 {"type":"bot_bg","script":"p25_misc_bot.js","out":"p25_questwalk_out.txt","args":["25577","QuestBot01","TestPass123","questwalk"],"timeout":30,"wait":14.0},
 {"type":"join","timeout":25,"wait":0.5},
 {"type":"cmd","cmd":"phongadmin economy report","wait":1.0},
 {"type":"cmd","cmd":"bot_bg","wait":0.1},
 {"type":"cmd","cmd":"op QuestBot01","wait":0.5},
 {"type":"bot_bg","script":"p25_misc_bot.js","out":"p25_pill2_out.txt","args":["25577","QuestBot01","TestPass123","pill2"],"timeout":30,"wait":6.0},
 {"type":"cmd","cmd":"chetao give QuestBot01 XpPill 1","wait":6.5},
 {"type":"cmd","cmd":"tntd reward QuestBot01 0 100 test_pill","wait":4.0},
 {"type":"join","timeout":25,"wait":0.5},
 {"type":"cmd","cmd":"tntdguard flag QuestBot01 3","wait":1.0},
 {"type":"cmd","cmd":"tntdguard testxp QuestBot01 100","wait":1.0},
 {"type":"cmd","cmd":"tntdguard status","wait":1.0},
 {"type":"cmd","cmd":"phongadmin economy report","wait":1.0}
]
json.dump(steps, open(r"SCRIPTS\p25_steps_verify4.json", "w", encoding="utf-8"), ensure_ascii=False, indent=1)
print("verify4 steps written")
