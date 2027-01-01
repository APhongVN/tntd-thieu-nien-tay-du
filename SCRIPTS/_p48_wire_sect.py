# -*- coding: utf-8 -*-
"""Wire SectService into PhongCore and extend /tongmon handling."""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

p = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java'
s = io.open(p, encoding='utf-8').read()

# 1. field
if 'private SectService sectService;' not in s:
    s = s.replace('    private ClearLagTask clearLagTask;', '    private ClearLagTask clearLagTask;\n    private SectService sectService;', 1)

# 2. init in onEnable after clearLagTask.start()
if 'this.sectService = new SectService(this);' not in s:
    old = '        this.clearLagTask = new ClearLagTask(this);\n        this.clearLagTask.start();'
    new = old + '\n        this.sectService = new SectService(this);\n        this.sectService.start();'
    assert old in s
    s = s.replace(old, new, 1)

# 3. accessor
if 'public SectService sects()' not in s:
    anchor = '    public PlatformAdapter adapter() { return adapter; }'
    s = s.replace(anchor, anchor + '\n    public SectService sects() { return sectService; }', 1)

# 4. route tongmon subsections: linhmach, cong nap, top, promote
old_dispatch = '            case "tongmon":\n            case "giatoc": return rankPerks.handleGiaToc(sender, args);'
new_dispatch = '            case "tongmon":\n            case "giatoc": return handleTongMon(sender, args);'
assert old_dispatch in s
s = s.replace(old_dispatch, new_dispatch, 1)

# 5. add handleTongMon method before handleNickname
anchor2 = '    private boolean handleNickname(CommandSender sender, String[] args) {'
method = '''    private boolean handleTongMon(CommandSender sender, String[] args) {
        if (!(sender instanceof Player p)) return rankPerks.handleGiaToc(sender, args);
        String sub = (args != null && args.length > 0) ? args[0].toLowerCase(Locale.ROOT) : "info";
        if (sub.equals("linhmach") || sub.equals("lm") || sub.equals("gui")) {
            if (sectService != null) sectService.openGui(p);
            return true;
        }
        if (sub.equals("congnap") || sub.equals("cn") || sub.equals("nop")) {
            if (sectService != null) sectService.patronize(p, args != null && args.length > 1 && args[1].equalsIgnoreCase("all"));
            return true;
        }
        if (sub.equals("top") || sub.equals("bxh")) {
            if (sectService != null) sectService.showTop(p);
            return true;
        }
        return rankPerks.handleGiaToc(sender, args);
    }

'''
if 'private boolean handleTongMon(' not in s:
    assert anchor2 in s
    s = s.replace(anchor2, method + anchor2, 1)

# 6. tab complete for tongmon subcommands
old_tab = '            case "tongmon", "giatoc" -> {\n                if (args.length == 1) {\n                    for (String s : List.of("create", "join", "leave", "info", "list")) if (s.startsWith(prefix)) out.add(s);'
new_tab = '            case "tongmon", "giatoc" -> {\n                if (args.length == 1) {\n                    for (String s : List.of("create", "join", "leave", "info", "list", "linhmach", "congnap", "top")) if (s.startsWith(prefix)) out.add(s);'
if old_tab in s:
    s = s.replace(old_tab, new_tab, 1)
else:
    print('tab anchor miss')

io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
print('SectService wired into PhongCore')
