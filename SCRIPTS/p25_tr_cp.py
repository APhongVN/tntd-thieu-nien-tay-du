# Vietnamese minimal translations for CoreProtect and GrimAC and ItemEdit high-value keys
import io, re, os, shutil
root = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
cp_map = {
 "That action is not supported by the command.": "Hành động đó không được lệnh này hỗ trợ.",
 "API test successful.": "Kiểm tra API thành công.",
 "Please check config.yml": "Vui lòng kiểm tra config.yml",
 "Please run the command from the console.": "Vui lòng chạy lệnh từ console.",
 "Please wait a moment and try again.": "Vui lòng chờ một chút rồi thử lại.",
 "Container Transactions": "Giao dịch trong thùng chứa",
 "CPU cores.": "Nhân CPU.",
 "Database busy. Please try again later.": "Cơ sở dữ liệu đang bận. Vui lòng thử lại sau.",
 "Database locked. Waiting up to 15 seconds...": "CSDL đang khóa. Chờ tối đa 15 giây...",
 "Database is already in use. Please try again.": "CSDL đang được dùng. Vui lòng thử lại.",
 "Database writes halted. Please restart the server.": "Ghi CSDL đã dừng. Vui lòng khởi động lại máy chủ.",
 "Queued data will be lost when the server stops.": "Dữ liệu trong hàng đợi sẽ mất khi máy chủ dừng.",
 "Database recovery completed. Queued writes will resume.": "Khôi phục CSDL xong. Ghi hàng đợi sẽ tiếp tục.",
 "Database is unreachable. Discarding data and shutting down.": "Không kết nối được CSDL. Hủy dữ liệu và tắt máy chủ.",
 "Placed a temporary safety block under you.": "Đã đặt khối an toàn tạm thời dưới chân bạn.",
 "Success! Disabled {0}": "Thành công! Đã tắt {0}",
 "Success! Enabled {0}": "Thành công! Đã bật {0}",
 "CoreProtect Language File (en)": "Tệp ngôn ngữ CoreProtect (Tiếng Việt)",
}
for b in [root + r"\SERVER_PAPER", root + r"\STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST"]:
    p = b + r"\plugins\CoreProtect\language.yml"
    t = io.open(p, encoding="utf-8").read()
    cnt = 0
    for a, c in cp_map.items():
        if a in t: t = t.replace(a, c); cnt += 1
    io.open(p, "w", encoding="utf-8").write(t)
    print("cp lang", b, cnt)
# WorldGuard custom messages in config
for b in [root + r"\SERVER_PAPER", root + r"\STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST"]:
    p = b + r"\plugins\WorldGuard\config.yml"
    if os.path.exists(p):
        t = io.open(p, encoding="utf-8").read()
        if "messages:" not in t:
            add = "\nmessages:\n  ping-delay: 'Bạn đã bị đánh lúc %time% trước'\n  default: '&cBạn không có quyền làm điều đó ở đây.'\n  'not-allowed': '&cBạn không được phép làm điều đó.'\n  'no-permission': '&cBạn không có quyền.'\n"
            # Actually WorldGuard config doesn't support messages easily; skip risky insert
    print("wg skip", b)
