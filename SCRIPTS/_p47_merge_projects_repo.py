# -*- coding: utf-8 -*-
"""Plan: merge nested PROJECTS repo history INTO root repo as plain files.

Steps (run from workspace root):
1. In nested repo: commit all pending changes (132 dirty files) as P47 snapshot.
2. In root repo: remove gitlink entry (git rm --cached PROJECTS), delete nested
   .git dir, then git add PROJECTS/ as normal files.
3. Commit in root: "P47: merge nested PROJECTS repo into main repo (plain files)".

Result: every plugin source file visible in the single GitHub repo.
"""
import subprocess, sys, shutil, os

ROOT = r'C:\Users\ASUS\Desktop\TNTD_WORKSPACE'
PROJ = os.path.join(ROOT, 'PROJECTS')
NESTED_GIT = os.path.join(PROJ, '.git')

def run(args, cwd=ROOT, timeout=600):
    p = subprocess.run(args, cwd=cwd, capture_output=True, text=True,
                       encoding='utf-8', errors='replace', timeout=timeout)
    out = ((p.stdout or '') + (p.stderr or '')).strip()
    print('RC:', p.returncode, '|', ' '.join(args)[:90])
    if out:
        print(out[:1500])
    print('---')
    return p.returncode

def main():
    # 1. nested commit pending changes
    rc = run(['git', '--git-dir=PROJECTS/.git', '--work-tree=PROJECTS', 'add', '-A'])
    rc = run(['git', '--git-dir=PROJECTS/.git', '--work-tree=PROJECTS',
              '-c', 'user.name=A_PhongVN', '-c', 'user.email=aphongvn@local',
              'commit', '-m', 'P47: final snapshot before merge into main repo'])
    if rc not in (0, 1):
        print('!! nested commit failed rc', rc)
        sys.exit(1)

    # 2. root: remove gitlink
    run(['git', 'rm', '--cached', 'PROJECTS'])

    # 3. delete nested .git (it is a directory repo)
    if os.path.isdir(NESTED_GIT):
        # safety: keep a backup of nested git dir? 1MB only - rename to .git_bak_in_root
        shutil.move(NESTED_GIT, os.path.join(PROJ, '.git_merged_backup'))
        print('moved nested .git -> .git_merged_backup')

    # 4. root: add PROJECTS as plain files
    rc = run(['git', 'add', 'PROJECTS'], timeout=1200)
    if rc != 0:
        print('!! add failed')
        sys.exit(1)

    # 5. commit
    rc = run(['git', '-c', 'user.name=A_PhongVN', '-c', 'user.email=aphongvn@local',
              'commit', '-m', 'P47: merge nested PROJECTS repo into main repo as plain files (all 10 plugin sources + core-api)'])
    if rc != 0:
        print('!! root commit failed')
        sys.exit(1)

    # verify
    run(['git', 'ls-files', 'PROJECTS/PhongCore/core/src', 'PROJECTS/PhongRpg/src'],
        timeout=120)
    run(['git', 'ls-files', 'PROJECTS'], timeout=120)

if __name__ == '__main__':
    main()
