# RELEASE READINESS — GATE REPORT

**Date:** 2026-12-31 (UTC+7) · **Gate result: NO-GO** · Baseline score 27/100; no public release approval.

| Gate | Status | Evidence / requirement before GO |
|---|---|---|
| G1 Build & tests reproducible | **FAIL** | Remote GitHub Actions main `52763136101` failed 12/42 core tests; no wrapper; local JDK21/JDK25 tests 262 post-fix pass, but CI mismatch unresolved; `lint_lang.py` baseline exit 1 warnings. |
| G2 Database integrity/concurrency | **FAIL** | Shutdown drain race, non-transactional migrations, backupTo no verified result; live DB schema max4 vs source v10 mismatch; local core concurrency tests pass but remote fail. |
| G3 Economy escrow/trade integrity | **FAIL** | OPEN escrow persisted before debits with no per-leg durable receipt; rollback `REFUNDED` before refund and `|| true` return; FakeWallet only; no fault-injection/restart matrix. |
| G4 Auth/permissions/identity | **PARTIAL/FAIL** | Fail-closed AuthMe helper applied on branch, not live tested; owner approval generic `phong.bot.admin` not pinned owner UUID; pending confirm unbounded TTL/cap; server.properties online-mode=false white-list=false resource-pack empty. |
| G5 World topology | **FAIL runtime** | Dedicated 5 realm configs patched on branch + unit test green; disks lack five realm worlds & hub; no Paper runtime load/generate/teleport validation. |
| G6 NPC/boss/better model runtime | **BLOCKED/FAIL** | Configs patched for five boss worlds; `NpcService` silent world fallback; BetterModel Java25/class major69 not tested render/hitbox; no current logs/render proof. |
| G7 Backup & restore | **PARTIAL** | Safe backup + manifest verified; PhongOps include-worlds updated; backup validation still shallow; full isolated restore drill NOT TESTED. |
| G8 Resource pack correctness | **PARTIAL** | Pack format75/CRC/846 entries/0 invalid JSON pass; validator now portable/fail-closed (valid/missing tested); pack distribution config empty in server.properties, CI pack artifact generation missing. |
| G9 Security/public exposure | **FAIL** | Online-mode=false, whitelist false, RCON off (good), no packet/firewall/Internet exposure changes; public repo secret/asset license assurance incomplete; PhongGuard source absent. |
| G10 Player experience/visual QA current HEAD | **BLOCKED** | Historical screenshots only; no current hub/5 realm/GUI/NPC/boss/tooltip/onboarding captures; current visual quality unverified. |
| G11 Performance/load 10–30 players | **NOT TESTED** | No live TPS/MSPT/GC/entity/packet test; VFX per-viewer budget code risk; no staging load run. |
| G12 Documentation/handover | **PASS (audit artifacts)** | Audit reports, findings CSV/JSON, state JSON and handover created; project docs still stale in several places and need sync with fixes. |

**Release decision:** NO-GO until G1–G5, G9, G10 (mandatory gates) pass with current-HEAD evidence and owner security approvals. Passing local unit tests does not override P0 failures. Partial changes exist only on local working branch; remote `main` unchanged and not pushed/merged.
