import io, re
root = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
root_servers = [root + r"\SERVER_PAPER", root + r"\STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST"]
gr_map = [
 ("Alerts enabled", "Đã bật cảnh báo"), ("Alerts disabled", "Đã tắt cảnh báo"),
 ("Verbose enabled", "Đã bật verbose"), ("Verbose disabled", "Đã tắt verbose"),
 ("Brands enabled", "Đã bật brand"), ("Brands disabled", "Đã tắt brand"),
 ("joined using", "đã kết nối bằng"), ("You must specify a target as the console!", "Console phải chỉ định người chơi!"),
 ("Reloading config...", "Đang nạp lại cấu hình..."), ("Config has been reloaded.", "Đã nạp lại cấu hình."),
 ("Failed to reload config.", "Nạp lại cấu hình thất bại."), ("Player is exempt or offline!", "Người chơi được miễn trừ hoặc đang offline!"),
 ("Player is not on this server!", "Người chơi không ở máy chủ này!"), ("You cannot be exempt to use this command!", "Bạn không thể tự miễn trừ khi dùng lệnh này!"),
 ("Click here to return to previous location", "Bấm vào đây để quay lại vị trí cũ"),
 ("You can only do this after spectating a player", "Chỉ dùng được sau khi quan sát người chơi"),
 ("You cannot use this command on yourself!", "Bạn không thể dùng lệnh này lên chính mình!"),
 ("failed", "vi phạm"), ("Description:", "Mô tả:"),
 ("Toggle alerts", "Bật/tắt cảnh báo"), ("Toggle brands", "Bật/tắt brand"),
 ("View player info", "Xem thông tin người chơi"), ("View this help message", "Xem trợ giúp này"),
 ("Developer Prediction output", "Xuất dự đoán (dev)"), ("Developer ms/prediction", "ms/dự đoán (dev)"),
 ("Reloads the config", "Nạp lại cấu hình"), ("Spectate a player", "Quan sát người chơi"),
 ("Shows every flag to you, without buffers", "Hiện mọi cờ, không gom"), ("Uploads a debug log for prediction flags", "Tải log gỡ lỗi"),
 ("Session list (newest first)", "Danh sách phiên (mới nhất trước)"), ("Jump to page N of the session list", "Tới trang N danh sách phiên"),
 ("Session detail (most recent violations first)", "Chi tiết phiên (vi phạm mới nhất trước)"),
 ("Session detail, violation page N", "Chi tiết phiên, trang vi phạm N"),
 ("This command can only be used by players!", "Lệnh này chỉ người chơi dùng được!"),
 ("This command can only be used by players or the console!", "Lệnh này chỉ người chơi hoặc console dùng được!"),
 ("Discord webhooks are not enabled!", "Webhook Discord chưa bật!"), ("test message", "tin nhắn thử"),
 ("Discord webhook test succeeded!", "Thử webhook Discord thành công!"), ("Discord webhook test failed!", "Thử webhook Discord thất bại!"),
]
for b in root_servers:
    p = b + r"\plugins\GrimAC\messages.yml"
    if not io.open(p, encoding="utf-8").read().startswith("#"):
        pass
    t = io.open(p, encoding="utf-8").read()
    cnt = 0
    for a, c in gr_map:
        if a in t: t = t.replace(a, c); cnt += 1
    io.open(p, "w", encoding="utf-8").write(t)
    print("grim", b, cnt)
# set GravesX default vi-VN
for b in root_servers:
    p = b + r"\plugins\GravesX\config\config.yml"
    t = io.open(p, encoding="utf-8").read()
    t = t.replace("    default: en-US", "    default: vi-VN", 1)
    io.open(p, "w", encoding="utf-8").write(t)
    print("graves default vi-VN", b)
# ItemEdit: set default en (copy en.yml -> vi.yml with key messages translated minimally) -> better not huge; set default en and translate first 12 lines + help strings using dict
ie_map = [
 ("Command for Players only", "Lệnh chỉ dành cho người chơi"),
 ("You need to hold an item in hand", "Bạn cần cầm vật phẩm trên tay"),
 ("You lack of permission %permission%", "Bạn thiếu quyền %permission%"),
 ("You don''t have permission to use this command", "Bạn không có quyền dùng lệnh này"),
 ("You can''t use this text, it contains blocked words", "Không thể dùng văn bản này vì chứa từ bị chặn"),
 ("You can''t rename this item", "Bạn không thể đổi tên vật phẩm này"),
 ("You can''t edit lore on this item", "Bạn không thể sửa lore vật phẩm này"),
 ("You can''t add more lore lines on this item", "Bạn không thể thêm dòng lore cho vật phẩm này"),
 ("You can''t set lines longer than %limit% chars", "Bạn không thể đặt dòng dài quá %limit% ký tự"),
 ("You can''t set names longer than %limit% chars", "Bạn không thể đặt tên dài quá %limit% ký tự"),
 ("Help", "Trợ giúp"), ("Go to page %target%", "Tới trang %target%"),
 ("wrong-material", "wrong-material"),
]
for b in root_servers:
    p = b + r"\plugins\ItemEdit\languages\en.yml"
    t = io.open(p, encoding="utf-8").read()
    cnt = 0
    for a, c in ie_map:
        if a in t: t = t.replace(a, c); cnt += 1
    io.open(p, "w", encoding="utf-8").write(t)
    print("itemedit", b, cnt)
