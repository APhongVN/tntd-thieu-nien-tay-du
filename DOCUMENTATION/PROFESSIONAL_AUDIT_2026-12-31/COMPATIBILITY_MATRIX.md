# COMPATIBILITY MATRIX — TNTD

Reference date: 2026-12-31. Sources checked via web search summaries (not full online docs fetched): PaperMC Getting Started (includes Java 21 for Minecraft 1.20–1.21.11; Java 25 for 26.1+), PaperMC scheduler docs (main-thread safety; async for blocking I/O, back to global/region/entity scheduler for Bukkit API), Modrinth BetterModel page summary (3.9.0 supports Paper/Folia/Spigot/Fabric; Java API, MythicMobs integration), EngineHub WorldGuard 7.0.17 (Paper/Bukkit; requires WorldEdit; Java 21+ for MC 1.20.6+), Adventure MiniMessage docs (Paper natively supports; use safe parsing for untrusted input), Minecraft Wiki pack format facts (1.21.11 format 75, min_format/max_format arrays since 1.21.9).

## Runtime/JDK matrix

| Component | Required / target | Observed local | Status |
|---|---|---|---|
| Paper 1.21.11-133 | Java 21 officially recommended for MC 1.21.11; Java 25 listed for 26.1+ | `SERVER_PAPER/start.bat` pins `C:\Program Files\Java\jdk-25.0.4`; prior log runs Java 25.0.4 | Conditional tested on Java25; JDK25 is **deviation** driven by dependency bytecode, not Paper default |
| JDK 21.0.11/21.0.12 | Compile/test Java modules | Local Gradle 9.4.1 tests offline all 9 project modules pass pre/post (262 post tests) | PASS for build/test logic only; no Paper live startup with JDK21 tested because installed plugin JARs include Java25 classes |
| JDK 25.0.4 | Compile/test & run installed plugin JARs | Local Gradle tests all modules pass baseline; prior latest.log Java25 startup Done (46.5s) | PASS for tests + historical startup; not Paper recommended default |
| Gradle distribution | Reproducible wrapper | `C:\Gradle\gradle-9.5.1` launch fails missing kotlin-compiler-embeddable JAR; cached wrapper dist 9.4.1 works offline; no plugin wrappers tracked | FAIL reproducibility; CI remote fails |
| PhongCore core | Java release 16, Paper API 1.16.5-SNAPSHOT; local jars from SERVER_PAPER | Compiles with JDK21/JDK25; CI core 42 tests (remote 12 fail; local pass) | Divergent target; witness remote failing CI |

## Installed plugin inventory (SERVER_PAPER/plugins, selected SHA-256 prefix and class major)

| JAR | Plugin/version | Class major | Notes |
|---|---|---:|---|
| paper-1.21.11-133.jar (server root) | Paper 1.21.11 build 133 | — | Server runtime |
| bettermodel-3.9.0-SNAPSHOT-564-paper.jar | BetterModel 3.9.0-SNAPSHOT-564 | 69 (Java 25) | Forces Java25 runtime; no model render test; do not upgrade blindly |
| worldedit-bukkit-7.4.7-beta-01.jar | WorldEdit 7.4.7-beta-01 | 69 | Java25 class major |
| worldguard-bukkit-7.0.17.jar | WorldGuard 7.0.17 | 65 | Requires WorldEdit; has unused handle in SkillService |
| AuthMe-6.1.0-Spigot-1.21.jar | AuthMe 6.1.0-b2795 | 65 | ForceSingleSession=true in config; fail-closed code branch applied, runtime not tested |
| LuckPerms-Bukkit-5.5.95.jar | LuckPerms 5.5.95 | 55 | Permission matrix/owner UUID still open |
| bluemap-5.16-spigot.jar | BlueMap 5.16 | 65 | Prior log loading only old maps; five worlds absent |
| MythicMobs-5.14.0.jar | MythicMobs 5.14.0-SNAPSHOT-local | 65 | Source/license from local JAR not verified online |
| grimac-bukkit-2.3.75-71a1e59.jar | GrimAC 2.3.75 | 61 | No live anti-cheat test |
| ViaVersion-5.13.3-SNAPSHOT.jar / ViaBackwards-5.13.3-SNAPSHOT.jar | ViaVersion/ViaBackwards 5.13.3-SNAPSHOT | 61 | Snapshot versions risk; not independently fetched |
| Quests-5.3.2.jar | Quests 5.3.2-b570 | 52 | Legacy class version runs Java25 |
| EssentialsX-2.22.1.jar / Chat | Essentials 2.22.1 | 52 | EssentialsChat depends classic pattern; no new install |
| Other plugins | AuraSkills 2.4.2; CoreProtect-CE 25.0; GravesX 2026.4.9.3; GriefPrevention 16.18.7; ItemEdit 4.0.2; LanBroadcasterPaper 2.4.0; PlaceholderAPI 2.12.3; TimberReplant 1.2; VaultUnlocked 2.21.1; Veinminer 2.14.1+1.21.11; PhongGuard 2.0.0; custom PhongBoss/Bot/Core/Craft/Economy/Npc/Ops/Rpg/Skills/World JARs major 60 | 52–65 | PhongGuard source absent; custom JARs potentially stale versus current source (deployment not performed) |

## Resource pack

| Check | Expected | Actual | Status |
|---|---|---|---|
| `pack.mcmeta` format | `pack_format: 75`, `min_format:[75,0]`, `max_format:[75,255]` | matches on source and P27 ZIP | PASS static |
| Namespace/no vanilla override | `assets/tntd/*`, no `assets/minecraft/*` | 847 source files, 269 item definitions, 0 invalid JSON; ZIP 846 entries CRC None | PASS static |
| Distribution config | server.properties `resource-pack` URL/SHA; require resource pack | both empty / `require-resource-pack=false` | FAIL deployment gate |
| Current client visual proof | screenshot current pack in Paper 1.21.11 | historical Dec19 prompt only | BLOCKED |

## Dependency/recommendation decisions

- Do **not** replace BetterModel/WorldEdit or remove JDK25 pin without staging proof: class major 69 verified local; Paper docs standard Java21 conflict. Test Paper startup on JDK21 (will fail BetterModel/WorldEdit) and JDK25 (known prior log) before owner target choice; document Java25 deviation.
- WorldGuard needs WorldEdit installed (installed) and Java21+ (satisfied by JDK25); update skill safe-zone to query WG flags if policy requires.
- MiniMessage available via Paper/Adventure but repo uses legacy `§` strings extensively; don't inject untrusted player chat as MiniMessage/legacy formatting.
- No plugins/assets purchased/downloaded during this pass; license CSV/release artifact license not re-verified all; mark existing 35 JARs as operational inventory with unknown source license for some (MythicMobs/Via snapshots etc).
