#!/usr/bin/env python3
"""build_kb.py — sinh Knowledge Base offline cho FAQ/RAG (IDEA-0873) từ tài liệu và config (chỉ đọc, KHÔNG đọc SECRETS)."""
import json, os

ROOT = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
OUT = os.path.join(ROOT, "DOCUMENTATION", "KNOWLEDGE_BASE.json")

def main():
    entries = []
    sources = [
        ("DOCUMENTATION/08_OPERATIONS/INDEX_CURRENT_TRUTH.md", "general"),
        ("DOCUMENTATION/08_OPERATIONS/MODERATION_GUIDE.md", "moderation"),
        ("DOCUMENTATION/08_OPERATIONS/EMERGENCY_RUNBOOKS.md", "ops"),
    ]
    for rel, cat in sources:
        p = os.path.join(ROOT, rel.replace("/", os.sep))
        if os.path.isfile(p):
            txt = open(p, encoding="utf-8", errors="ignore").read()
            entries.append({"source": rel, "category": cat, "content": txt[:8000]})
    # FAQ config của PhongBot (không phải SECRETS)
    cfg = os.path.join(ROOT, "PROJECTS", "PhongBot", "src", "main", "resources", "config.yml")
    if os.path.isfile(cfg):
        entries.append({"source": "PhongBot/config.yml", "category": "faq", "content": open(cfg, encoding="utf-8", errors="ignore").read()[:8000]})
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    with open(OUT, "w", encoding="utf-8") as f:
        json.dump(entries, f, ensure_ascii=False, indent=2)
    print(f"PASS build_kb: {len(entries)} entries -> {OUT}")

if __name__ == "__main__":
    main()
