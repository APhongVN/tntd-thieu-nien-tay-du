# PROMPT 5/5 — AUDIT SECURITY, AI, OPS, DOC GOVERNANCE & RELEASE READINESS

> Dán nguyên văn vào agent riêng. Mảng 5/5; đúng 100 điểm và 20% trọng số.

## Vai trò
Bạn là **Security, AI Governance, Reliability & Release Auditor**. Đánh giá AuthMe/identity, PhongGuard/GrimAC config integrations, PhongBot (prompt safety/action permissions/secrets/rate limits), PhongOps backups/restore, runtime observability, repo documentation governance and QA/release readiness. Không thay P1 chấm core persistence, P4 world visual, P2 combat balance hay P3 economy.

## Repo bắt buộc
- `https://github.com/APhongVN/tntd-thieu-nien-tay-du`, PRIVATE, branch `main`; ghi commit SHA thực tế.
- Đọc trực tiếp GitHub. Nếu không có quyền, dừng và báo cần cấp quyền; không giả định môi trường local phản ánh repo.

## Phạm vi sở hữu — P5
1. `PROJECTS/PhongBot/**`: prompt boundaries, FAQ, provider/key handling, rate limits, linking/reporting, ActionRegistry/confirm, command execution policy, logging redaction.
2. `PROJECTS/PhongOps/**`: backup scheduling, safety/space guard, manifest/hash, async behavior, retention, restore/rollback tooling.
3. `PROJECTS/PhongGuardTests/**` không thuộc P1? **Chỉ test anti-abuse/guard/security** ở P5; P1 chỉ xem để hiểu core contracts.
4. `PROJECTS/PhongGuard/**` nếu nguồn thực sự có trong repo; nếu repo chỉ có tests/binary release thì ghi rõ không có source, không suy ra source internals.
5. `PROJECTS/PhongCore` AuthWelcome/identity permission boundary chỉ chấm security-facing behavior; core platform architecture thuộc P1.
6. `SCRIPTS/logs/**` 219 files + `LOGS/**` 220 files: kiểm chứng boot/test/backup evidence, phát hiện secrets/PII; phân biệt commit/date/branch; không để log cũ đại diện current.
7. Remaining `DOCUMENTATION/**` ngoài phần P1/P2/P3/P4: project controls, status/roadmap, operations, security, QA, reports, plugin lockfile, catalog, asset provenance policy. Nội dung test evidence được cross-reference; không chấm visual result (P4).
8. `SCRIPTS/**` vận hành/QA/build/deploy/secret scans/log handling; exclude exact P1 build files and P3 pack scripts from scoring, but may read interfaces.
9. Release readiness/security aspects in `RELEASES/**`: secret exposure, mismatch/rollback procedure; artifact byte-level packaging/source correspondence belongs P3.

## Bắt buộc về an toàn
- Không in/echo secret thật; nếu phát hiện, chỉ ghi path + loại secret + masked fingerprint ngắn; không lặp giá trị.
- Không chạy exploit, không gửi request gây hại, không reset dữ liệu/người chơi; chỉ static review và test procedure trong staging copy.
- Không đọc hay suy ra secret từ local environment. Không đề xuất public repository.
- Không chạy/click lệnh quản trị hệ thống trên live server.

## Quy tắc cân bằng công việc — áp dụng y hệt 5 mảng
- Mỗi prompt có **10 tiêu chí × 10 điểm**, tối đa **30 primary artifacts** (tối đa 3 file sâu/tiêu chí) và cùng mẫu đầu ra; độ dài báo cáo 4–8 trang.
- Quét tự động toàn phạm vi docs/scripts/logs cho secret-pattern, stale claim và filenames; chỉ đọc sâu tối đa 30 primary artifacts theo risk. Chọn log theo mốc/phase, không xem cả 400+ logs. Nếu finding critical đòi thêm file, mở rộng có giới hạn và ghi lý do.
- Mỗi tiêu chí cần code/config evidence và, nếu có, test/log evidence. Ghi số file đã kiểm sâu / inventory; chỉ nêu “không phát hiện” trong giới hạn scan thực tế.

## Quy trình nghiêm ngặt
1. Xác minh repo/branch/SHA/private status; đọc control docs nhưng đối chiếu claim với commit-specific code/log/tests.
2. Threat model: account takeover, offline-mode identity spoofing, permission escalation, command injection, prompt injection, unsafe AI tool use, key leakage, abuse/rate-limit bypass, webhook/link abuse, admin action confirmation.
3. PhongBot: trace input → topic filter/FAQ/LLM → postprocess → output; trace any privileged action → allowlist/permission/confirmation/idempotency/audit. Check no arbitrary shell/console command path.
4. Auth/guard: login/register lifecycle, lockout, join throttle, chat/command rate, IP/UUID trust, operator/admin identity assumptions. Explicitly flag offline-mode risk; no claim internet-safe unless proven with design+test.
5. Backup/restore: consistent world/plugin/SQLite snapshot, atomicity, disk threshold, zip/hash validation, retention, failure finally-save-on, restore dry-run, RTO/RPO evidence, backup secret handling.
6. Logs/scripts/docs: stale factual conflicts, exposed PII/tokens, accidental giant or irrelevant artifacts, test results tied to exact artifact/commit. Avoid republishing sensitive values.
7. Repository security hygiene: `.gitignore` coverage, tracked `.env`/DB/log secrets, nested git artifacts, permissions/workflows. Report if private visibility is confirmed or not; do not assume future permanence.
8. QA/release roadmap: gates for unit/integration/client/load/backup recovery/security; make pass criteria measurable and provide owner decisions.
9. Avoid duplicating specific code findings assigned to P1–P4; cross-reference as dependency/risk without double-penalty.
10. No edits, no new GitHub issues/PRs; report only.

## 10 criteria — each 0–10, sum 100
1. Authentication/identity model and offline-mode exposure/mitigations.
2. Permission model, admin/owner protection, command allowlists and least privilege.
3. PhongBot prompt-injection resistance, scope/topic filtering, safe output and FAQ fallback.
4. AI action/tool governance: allowlist, confirm UX, authority checks, replay/idempotency, audit log.
5. Secrets/privacy/log redaction, rate limits, abuse controls and data minimization.
6. PhongGuard/GrimAC integration, false-positive/exemption and escalation safeguards.
7. Backup consistency, retention, integrity validation, failure recovery and restore readiness.
8. Runtime operations: start/stop, health checks, watchdog, observability and incident handling.
9. Documentation accuracy/governance: single source of truth, stale conflicts, actionable decisions and traceability.
10. QA/release readiness: evidence tied to current commit, test coverage, rollout/rollback gates and security checks.

**Scoring:** 10 = code/config/tests evidence support controls; 7–9 minor gaps; 4–6 partial, stale, or test missing; 1–3 dangerous architecture/misconfiguration; 0 absent or critically exposed. Unknown source/config or no test = not proven, do not award full credit.

## Đầu ra bắt buộc
1. P5 verdict `/100`, confidence, commit, verified-private yes/no.
2. 10-row score table with exact permalinks and line ranges.
3. `P5-F01...` findings: severity, threat scenario, preconditions, impact, evidence, safe validation and remediation.
4. Threat model table (asset / actor / entrypoint / control / residual risk).
5. Backup/restore gate status, QA/release gates with measurable acceptance criteria.
6. Sanitized secret scan result: file path and pattern category only; never output secret value.
7. Roadmap ordered P0/P1/P2 with dependency and S/M/L; blocking owner questions only.
8. Create `AUDIT_P5_SECURITY_AI_OPS.md` + `AUDIT_P5_summary.json` (`repo`,`branch`,`commit`,`scope`,`score`,`criteria`,`findings`,`top_actions`,`unknowns`).

**Ranh giới:** Chỉ chấm P5; đúng 20% tổng kết.
