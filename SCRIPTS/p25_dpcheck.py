import os, re, zipfile
# check remaining bad quest ids in copy cũng đã sửa; kiểm tra count files trong datapacks
for b in [r"SERVER_PAPER\world\datapacks", r"STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST\world\datapacks"]:
    print("==", b)
    for d in os.listdir(b):
        p = os.path.join(b, d)
        if os.path.isdir(p):
            n = sum(len(f) for _,_,f in os.walk(p))
            print(" ", d, n)
