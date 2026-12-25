import io
p = r"PROJECTS\PhongCore\core\src\main\java\vtn\aphongvn\phong\core\PhongCore.java"
p = r"PROJECTS\PhongCore\core\src\main\java\vn\aphongvn\phong\core\PhongCore.java"
t = io.open(p, encoding="utf-8").read()
old = '''        msg(sender, "Đã thưởng " + target.getName() + ": +" + (long) money + " Linh Thạch, +" + gained
                + " XP (lý do: " + reason + ", tx=" + txId + ")");'''
new = '''        if (money > 0) {
            try {
                var ecoPlugin = Bukkit.getPluginManager().getPlugin("PhongEconomy");
                if (ecoPlugin != null) {
                    Object f = ecoPlugin.getClass().getMethod("faucet").invoke(ecoPlugin);
                    String rl = reason.toLowerCase();
                    if (rl.contains("quest") || rl.contains("nhiemvu")) {
                        f.getClass().getMethod("recordQuestFaucet", int.class).invoke(f, (int) money);
                    } else if (rl.contains("boss")) {
                        f.getClass().getMethod("recordBossPool", int.class).invoke(f, (int) money);
                    } else {
                        f.getClass().getMethod("recordQuestFaucet", int.class).invoke(f, (int) money);
                    }
                }
            } catch (Throwable ignored) {}
        }
        msg(sender, "Đã thưởng " + target.getName() + ": +" + (long) money + " Linh Thạch, +" + gained
                + " XP (lý do: " + reason + ", tx=" + txId + ")");'''
if old in t:
    t = t.replace(old, new)
    io.open(p, "w", encoding="utf-8").write(t)
    print("PhongCore faucet hook added")
else:
    print("target not found")
# remove duplicate recordQuestFaucet from QuestService.payReward to avoid double count
p2 = r"PROJECTS\PhongWorld\src\main\java\vn\tntd\world\QuestService.java"
t2 = io.open(p2, encoding="utf-8").read()
old2 = '''        if (ok && money > 0) {
            try {
                var ecoPlugin = Bukkit.getPluginManager().getPlugin("PhongEconomy");
                if (ecoPlugin != null) {
                    Object f = ecoPlugin.getClass().getMethod("faucet").invoke(ecoPlugin);
                    f.getClass().getMethod("recordQuestFaucet", int.class).invoke(f, money);
                }
            } catch (Throwable ignored) {}
        }
        return ok;'''
if old2 in t2:
    t2 = t2.replace(old2, "        return ok;")
    io.open(p2, "w", encoding="utf-8").write(t2)
    print("QuestService duplicate removed")
else:
    print("QuestService target not found")
