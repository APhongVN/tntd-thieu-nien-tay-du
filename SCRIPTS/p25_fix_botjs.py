p = r"STAGING\P23_3A_TESTCLIENT_20261224\p25_misc_bot.js"
t = open(p, encoding="utf-8").read()
# cut everything after the line containing "setTimeout(() => { log('TIMEOUT'); process.exit(1) }, 60000)"
idx = t.find("setTimeout(() => { log('TIMEOUT'); process.exit(1) }, 60000)")
if idx >= 0:
    t = t[:idx + len("setTimeout(() => { log('TIMEOUT'); process.exit(1) }, 60000)")]
    open(p, "w", encoding="utf-8").write(t)
print("truncated at timeout; tail:", repr(t[-160:]))
