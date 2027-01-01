# -*- coding: utf-8 -*-
"""Rewrite thebai GUI: 21 cards all shown in one GUI (7 x 3 rows), spinner animation on draw, lucky streak."""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

p = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/RankPerksHandler.java'
s = io.open(p, encoding='utf-8').read()
start = s.index('    private void openTheBaiGui(Player p, boolean freeAvailable, String today, int totalDrawn, int page) {')
end = s.index('    private CardDef rollCard() {')
new_gui = '''    private void openTheBaiGui(Player p, boolean freeAvailable, String today, int totalDrawn, int page) {
        vn.aphongvn.phong.core.gui.BaseScreen base = new vn.aphongvn.phong.core.gui.BaseScreen(plugin.menus());
        List<String> owned = collectedCards(plugin, p.getUniqueId());
        vn.aphongvn.phong.api.MenuService.Menu menu = base.create("Thẻ Bài Phúc Lợi · " + owned.size() + "/21", 54);
        List<String> info = List.of(
                vn.aphongvn.phong.api.LoreComposer.typeTag("phúc lợi", "#FACC15"),
                vn.aphongvn.phong.api.LoreComposer.divider("§8", 30),
                "§fLượt miễn phí hôm nay: " + (freeAvailable ? "§aCòn 1 lượt (reset 00:00)" : "§cĐã dùng hôm nay"),
                "§fLượt rút thêm: §e" + EXTRA_DRAW_COST + " Linh Thạch §f/ lượt",
                "§fBộ sưu tập: §b" + owned.size() + "§f/§e21 §fthẻ (7 cùi · 7 trung · 7 xịn)",
                "§fTổng thẻ đã rút: §e" + totalDrawn + " thẻ"
        );
        menu.getInventory().setItem(4, makeGuiIcon(Material.NETHER_STAR, "§6✦ " + TextStyle.smallCapsVi("Bộ Sưu Tập Thẻ Bài"), info));

        // P48 (M1-07/M6-08): 21 thẻ hiện đủ trong 1 GUI — 3 hàng x 7 cột: 10..16, 19..25, 28..34
        int[] slots = {
                10, 11, 12, 13, 14, 15, 16,
                19, 20, 21, 22, 23, 24, 25,
                28, 29, 30, 31, 32, 33, 34
        };
        for (int k = 0; k < CARDS.length && k < slots.length; k++) {
            CardDef c = CARDS[k];
            boolean has = owned.contains(c.id);
            List<String> lore = new ArrayList<>();
            lore.add("§8[" + TextStyle.hexTag(c.hex1) + TextStyle.smallCapsVi(c.rarity) + "§8]");
            lore.add(vn.aphongvn.phong.api.LoreComposer.divider("§8", 26));
            lore.add("§f" + c.desc);
            lore.add("§fTỉ lệ: §e" + c.weight + "%");
            lore.add(has ? "§a✔ Đã thu thập" : "§7○ Chưa thu thập — rút tại /thebai");
            ItemStack it = makeGuiIcon(Material.PAPER, c.styleName(), lore);
            vn.aphongvn.phong.api.ItemModelUtil.apply(it, c.model);
            menu.getInventory().setItem(slots[k], it);
        }

        int streak = luckyStreak(p.getUniqueId());
        ItemStack freeBtn = makeGuiIcon(freeAvailable ? Material.LIME_CONCRETE : Material.GRAY_DYE,
                freeAvailable ? "§a✦ Rút Miễn Phí (1/1)" : "§cĐã Dùng Lượt Miễn Phí",
                List.of(freeAvailable ? "§fBấm để quay 1 thẻ ngẫu nhiên miễn phí!" : "§fQuay lại sau §e00:00 §fđêm (giờ Việt Nam).",
                        "§fChuỗi may mắn: §e" + streak + "§f/§e10"));
        base.buttonNoDebounce(menu, 39, freeBtn, player -> {
            performCardDraw(player, freeAvailable, today, totalDrawn);
        });

        boolean luckyReady = streak >= 10;
        ItemStack paidBtn = makeGuiIcon(luckyReady ? Material.NETHER_STAR : Material.GOLD_BLOCK,
                luckyReady ? "§6✦ Quay May Mắn Xịn (Miễn Phí — Chuỗi 10!)" : "§e✦ Rút Thêm (" + EXTRA_DRAW_COST + " Linh Thạch)",
                List.of(luckyReady ? "§fChuỗi may mắn 10/10: lần này §eMIỄN PHÍ§f và tăng 30% tỉ lệ thẻ xịn!"
                                   : "§fTrả §e" + EXTRA_DRAW_COST + " Linh Thạch §fđể quay ngay 1 thẻ mới.",
                        "§fChuỗi may mắn: §e" + streak + "§f/§e10 §8(đủ 10 → lượt xịn miễn phí)"));
        base.buttonNoDebounce(menu, 41, paidBtn, player -> {
            performCardDraw(player, !luckyReady, today, totalDrawn);
        });

        base.setCloseAt(menu, 53);
        plugin.menus().open(p, menu);
    }

    /** P48: chuỗi quay may mắn (0..10) — đủ 10 lần quay thì lượt kế tiếp là nút xịn miễn phí + boost 30% tỉ lệ thẻ xịn. */
    private int luckyStreak(UUID id) {
        try {
            String raw = plugin.database().get(id, "thebai_lucky");
            if (raw != null && !raw.isBlank()) return Math.max(0, Math.min(10, Integer.parseInt(raw.trim())));
        } catch (Throwable ignored) { }
        return 0;
    }

    private void setLuckyStreak(UUID id, int v) {
        try { plugin.database().put(id, "thebai_lucky", String.valueOf(Math.max(0, Math.min(10, v)))); } catch (Throwable ignored) { }
    }

    /** P48: hiệu ứng quay — ẩn hết thẻ, hiện 1 ô giữa nhấp nháy random ~5 giây (100 ticks) rồi mới trao thẻ. */
    private void playSpinAnimation(Player p, boolean useFree, String today, int totalDrawn, Runnable onDone) {
        try {
            vn.aphongvn.phong.api.MenuService.Menu spin = plugin.menus().createMenu(
                    TextStyle.plainStyle(TextStyle.legacy("§6✦ Đang Quay Thẻ Bài ✦")), 27);
            plugin.menus().open(p, spin);
            final int[] tick = {0};
            new org.bukkit.scheduler.BukkitRunnable() {
                @Override public void run() {
                    if (!p.isOnline() || tick[0] >= 100) {
                        cancel();
                        if (p.isOnline()) {
                            p.closeInventory();
                            onDone.run();
                        }
                        return;
                    }
                    CardDef rc = CARDS[java.util.concurrent.ThreadLocalRandom.current().nextInt(CARDS.length)];
                    ItemStack it = makeGuiIcon(Material.PAPER, rc.styleName(),
                            List.of("§fPhẩm chất: §e" + rc.rarity, "§7Đang quay..."));
                    vn.aphongvn.phong.api.ItemModelUtil.apply(it, rc.model);
                    spin.getInventory().setItem(13, it);
                    try { plugin.adapter().playSound(p, "UI_BUTTON_CLICK", 0.4f, 1.0f + (tick[0] % 10) * 0.05f); } catch (Throwable ignored) { }
                    tick[0] += 4;
                }
            }.runTaskTimer(plugin, 0L, 4L);
        } catch (Throwable t) {
            onDone.run();
        }
    }

'''
s = s[:start] + new_gui + s[end:]

# Update performCardDraw: wrap with spin animation start + lucky streak handling; replace method signature block up to reward switch.
old_sig = '    private void performCardDraw(Player p, boolean useFree, String today, int totalDrawn) {'
i = s.index(old_sig)
j = s.index('        CardDef c = rollCard();', i)
new_head = '''    private void performCardDraw(Player p, boolean useFree, String today, int totalDrawn) {
        // P48: kiểm tra điều kiện trước, sau đó chạy hiệu ứng quay ~5 giây rồi mới trao thẻ
        boolean luckyReady = luckyStreak(p.getUniqueId()) >= 10;
        boolean actuallyFree = useFree || luckyReady;
        if (!actuallyFree) {
            if (plugin.economy() == null || !plugin.economy().isVaultAvailable()) {
                plugin.msg(p, "§cKinh tế chưa sẵn sàng.");
                return;
            }
            var pay = plugin.economy().withdraw(p.getUniqueId(), EXTRA_DRAW_COST, "thebai_draw");
            if (!pay.isSuccess()) {
                plugin.msg(p, "§cKhông đủ §e" + EXTRA_DRAW_COST + " Linh Thạch §cđể rút thẻ bài!");
                return;
            }
        } else if (useFree && !luckyReady) {
            plugin.database().put(p.getUniqueId(), "thebai_free_day", today);
        }
        final boolean finalFree = actuallyFree;
        final boolean finalLucky = luckyReady;
        playSpinAnimation(p, finalFree, today, totalDrawn, () -> completeCardDraw(p, finalFree, finalLucky, today, totalDrawn));
    }

    private void completeCardDraw(Player p, boolean useFree, boolean lucky, String today, int totalDrawn) {
        if (useFree && lucky) {
            setLuckyStreak(p.getUniqueId(), 0);
        } else {
            int st = luckyStreak(p.getUniqueId());
            setLuckyStreak(p.getUniqueId(), st >= 10 ? 0 : st + 1);
        }
        int nextCount = totalDrawn + 1;
        plugin.database().put(p.getUniqueId(), "thebai_count", String.valueOf(nextCount));
'''
s = s[:i] + new_head + s[j:]

# rollCard: lucky boost 30% toward rare cards (weight multiplier x1.3 for BAO/THAN/TUYET when lucky)
s = s.replace('''    private CardDef rollCard() {
        int total = 0;
        for (CardDef c : CARDS) total += c.weight;
        int r = RNG.nextInt(Math.max(1, total));
        int acc = 0;
        for (CardDef c : CARDS) {
            acc += c.weight;
            if (r < acc) return c;
        }
        return CARDS[0];
    }''', '''    private CardDef rollCard() {
        return rollCard(false);
    }

    private CardDef rollCard(boolean luckyBoost) {
        int total = 0;
        for (CardDef c : CARDS) total += effectiveWeight(c, luckyBoost);
        int r = RNG.nextInt(Math.max(1, total));
        int acc = 0;
        for (CardDef c : CARDS) {
            acc += effectiveWeight(c, luckyBoost);
            if (r < acc) return c;
        }
        return CARDS[0];
    }

    private static int effectiveWeight(CardDef c, boolean luckyBoost) {
        if (!luckyBoost || c.rarity == null) return c.weight;
        String r = c.rarity.toUpperCase(Locale.ROOT);
        if ("TUYET".equals(r) || "BAO".equals(r) || "THAN".equals(r)) return (int) Math.round(c.weight * 1.3 + 0.5);
        return c.weight;
    }''')

# use lucky roll inside completeCardDraw
s = s.replace('        CardDef c = rollCard();\n        recordCard(p.getUniqueId(), c.id);', '        CardDef c = rollCard(lucky);\n        recordCard(p.getUniqueId(), c.id);')

io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
print('thebai GUI + spin + lucky patched')
