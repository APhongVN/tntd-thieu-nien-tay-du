import json
steps = [
 {"type":"cmd","cmd":"op QuestBot01","wait":0.5},
 {"type":"cmd","cmd":"tp QuestBot01 0 143 0","wait":1.0},
 {"type":"bot_bg","script":"p25_misc_bot.js","out":"p25_questwalk2_out.txt","args":["25577","QuestBot01","TestPass123","questwalk"],"timeout":30,"wait":16.0},
 {"type":"join","timeout":25,"wait":0.5},
 {"type":"cmd","cmd":"phongadmin economy report","wait":1.0},
 {"type":"cmd","cmd":"bot_bg","wait":0.1}
]
json.dump(steps, open(r"SCRIPTS\p25_steps_verify4a.json", "w", encoding="utf-8"), ensure_ascii=False, indent=1)
print("verify4a written")
