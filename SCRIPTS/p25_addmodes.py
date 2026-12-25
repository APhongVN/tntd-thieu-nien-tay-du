p = r"STAGING\P23_3A_TESTCLIENT_20261224\p25_misc_bot.js"
t = open(p, encoding="utf-8").read()
add = """
  } else if (mode === 'questwalk') {
    setTimeout(() => { log('CMD /quests take TNTD_Daily_1'); bot.chat('/quests take TNTD_Daily_1') }, 6200)
    setTimeout(() => { log('WALK forward'); bot.setControlState('forward', true) }, 7800)
    setTimeout(() => { bot.setControlState('forward', false); log('WALK stop') }, 9800)
    setTimeout(() => { log('CMD /quests'); bot.chat('/quests') }, 12500)
    setTimeout(() => { log('DONE questwalk'); bot.quit(); process.exit(0) }, 16500)
  } else if (mode === 'pill2') {
    setTimeout(() => { log('CMD /tuvi before'); bot.chat('/tuvi') }, 5000)
    setTimeout(() => { log('EQUIP hotbar slot 36'); try { bot.equip(bot.inventory.slots[36], 'hand').catch(e => log('equip err ' + e.message)) } catch (e) { log('equip err ' + e.message) } }, 8000)
    setTimeout(() => { try { bot.activateItem(); log('DRINK XpPill') } catch (e) { log('drink err ' + e.message) } }, 9500)
    setTimeout(() => { log('CMD /tuvi after pill'); bot.chat('/tuvi') }, 13000)
    setTimeout(() => { log('DONE pill2'); bot.quit(); process.exit(0) }, 17500)
"""
idx = t.rfind("  }\n})")
if idx > 0:
    t = t[:idx] + add + t[idx:]
    open(p, "w", encoding="utf-8").write(t)
print("patched modes")
