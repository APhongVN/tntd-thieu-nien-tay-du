import subprocess, re, json, sys
from pathlib import Path

# Fast, read-only secret scan across every reachable blob in Git history.
# Output is intentionally redacted: path, rule, line, and a masked sample only.
ROOT = Path(r'C:\Users\ASUS\Desktop\TNTD_WORKSPACE')

rules = [
    ('PRIVATE_KEY', re.compile(rb'-----BEGIN (?:RSA |EC |OPENSSH |DSA )?PRIVATE KEY-----')),
    ('GITHUB_TOKEN', re.compile(rb'\b(?:ghp_[A-Za-z0-9]{30,}|gho_[A-Za-z0-9]{30,}|github_pat_[A-Za-z0-9_]{40,})\b')),
    ('GOOGLE_API_KEY', re.compile(rb'\bAIza[0-9A-Za-z_\-]{30,}\b')),
    ('AWS_ACCESS_KEY', re.compile(rb'\bAKIA[0-9A-Z]{16}\b')),
    ('SLACK_TOKEN', re.compile(rb'\bxox[baprs]-[A-Za-z0-9-]{20,}\b')),
    ('DISCORD_BOT_TOKEN', re.compile(rb'(?<![A-Za-z0-9])(?:[MN][A-Za-z\d_-]{23,27})\.[A-Za-z\d_-]{6}\.[A-Za-z\d_-]{27,}(?![A-Za-z0-9])')),
    ('URL_CREDENTIALS', re.compile(rb'(?i)https?://[^\s/:@]+:[^\s/@]{8,}@[^\s/]+')),
]

def mask(data: bytes) -> str:
    s = data.decode('utf-8', 'replace').strip()[:220]
    s = re.sub(r'(?i)(AIza|gh[po]?[usr]_|xox[baprs]-)[A-Za-z0-9_./+-]{6,}', r'\1[REDACTED]', s)
    s = re.sub(r'(?i)(https?://[^\s/:@]+:)[^\s/@]+(@)', r'\1[REDACTED]\2', s)
    return s

listing = subprocess.run(
    ['git', 'cat-file', '--batch-all-objects', '--batch-check=%(objectname) %(objecttype) %(objectsize)'],
    cwd=ROOT, capture_output=True, text=True, encoding='utf-8', errors='replace', check=True,
)

blobs = []
for line in listing.stdout.splitlines():
    parts = line.split()
    if len(parts) == 3 and parts[1] == 'blob':
        oid, _, size = parts
        n = int(size)
        if 0 < n <= 25 * 1024 * 1024:
            blobs.append((oid, n))

batch = subprocess.run(
    ['git', 'cat-file', '--batch'],
    cwd=ROOT, input=('\n'.join(o for o, _ in blobs) + '\n').encode('ascii'),

    capture_output=True, check=True,
).stdout

# Parse the binary batch stream: "<oid> blob <size>\n<content>\n"
pos = 0
results = []
for oid, size in blobs:
    nl = batch.index(b'\n', pos)
    header = batch[pos:nl].decode('ascii', 'replace')
    pos = nl + 1
    content = batch[pos:pos + size]
    pos += size + 1  # trailing newline
    if not header.endswith(str(size)):
        results.append({'oid': oid, 'error': 'parse-mismatch', 'header': header})
        continue
    if b'\x00' in content[:4096]:
        continue
    for line_no, line in enumerate(content.splitlines(), 1):
        for rule, rx in rules:
            m = rx.search(line)
            if m:
                results.append({
                    'oid': oid, 'line': line_no, 'rule': rule,
                    'fingerprint': m.group(0)[:4].decode('ascii', 'replace') + '...',
                    'sample': mask(line),
                })

print('SCANNED_BLOBS', len(blobs))
print('FINDINGS', len(results))
for r in results:
    print(json.dumps(r, ensure_ascii=False))
