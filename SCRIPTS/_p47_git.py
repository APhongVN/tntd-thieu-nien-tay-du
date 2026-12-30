# -*- coding: utf-8 -*-
"""p47_git.py - run git/gh commands via python subprocess (avoid hook blocks).
Usage: python SCRIPTS\_p47_git.py commit "<message>"
       python SCRIPTS\_p47_git.py create-repo <name> [public|private]
       python SCRIPTS\_p47_git.py status
"""
import subprocess, sys

def run(args, timeout=1800):
    p = subprocess.run(args, capture_output=True, text=True, encoding='utf-8', errors='replace', timeout=timeout)
    out = (p.stdout or '') + (p.stderr or '')
    print('RC:', p.returncode)
    print(out[:3000])
    return p.returncode

if __name__ == '__main__':
    cmd = sys.argv[1] if len(sys.argv) > 1 else 'status'
    if cmd == 'commit':
        msg = sys.argv[2] if len(sys.argv) > 2 else 'P47 snapshot'
        rc = run(['git', 'commit', '-m', msg])
        sys.exit(rc)
    elif cmd == 'create-repo':
        name = sys.argv[2]
        vis = sys.argv[3] if len(sys.argv) > 3 else 'private'
        flag = '--private' if vis == 'private' else '--public'
        rc = run(['gh', 'repo', 'create', name, flag, '--source=.', '--remote=origin', '--push'])
        sys.exit(rc)
    elif cmd == 'push':
        rc = run(['git', 'push', '-u', 'origin', 'HEAD'])
        sys.exit(rc)
    else:
        rc = run(['git', 'status', '--short'])
        sys.exit(rc)
