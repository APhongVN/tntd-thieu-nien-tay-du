# CLINE_TASK_TEMPLATE.md — Mẫu giao task nhỏ cô lập (IDEA-0990)

```markdown
# TASK T<nn> — <tên ngắn gọn>
## Nhánh Git: sprint-p0/T<nn>-<slug>
## Mã liên quan: ISSUE-<xxx> / IDEA-<xxxx>
## File được phép sửa:
- PROJECTS/<Module>/src/main/java/.../<File>.java
- PROJECTS/<Module>/src/test/java/.../<File>Test.java
## File cấm chạm:
- SERVER_PAPER/** (production)
- SECRETS/**
- DOCUMENTATION/15_COMPREHENSIVE_AUDIT_READONLY/**
## Thay đổi cụ thể:
1. ...
2. ...
## Test bắt buộc (chạy thật, dán kết quả):
- `cd PROJECTS/<Module> && <gradle> --offline test --tests "*<Name>Test*"` → PASS x/y
## Xác minh thêm (nếu có):
- `python SCRIPTS\p27_preflight.py`
- `PRAGMA integrity_check` = ok
## Rollback:
- `git checkout main -- <file>` hoặc `git revert <commit>`
## Điều kiện DONE:
- [ ] Build + test PASS thật
- [ ] Không sửa file cấm
- [ ] Cập nhật `DOCUMENTATION\16_REMEDIATION_TRACKER.md` kèm commit hash + log test
```

**Quy ước:** 1 task = 1 commit sạch = 1–3 IDEA; không gộp nhiều module vào cùng commit; không chấm điểm nếu chưa có log thật.
