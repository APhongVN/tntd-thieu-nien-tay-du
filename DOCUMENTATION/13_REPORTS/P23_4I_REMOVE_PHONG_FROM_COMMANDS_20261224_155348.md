# P23.4-I — BỎ CHỮ "PHONG" KHỎI TÊN LỆNH, CHỈ GIỮ TRONG MESSAGE

Ngày: 2026-12-24 15:32–15:53 · Người thực hiện: Cline
Trạng thái: **ĐÃ SỬA + TEST THẬT (bản sao + bản chính) — PASS**

---

## 1. YÊU CẦU

> "lệnh thì đừng có chữ Phong, cái nào mà mes thì ms thêm, còn cái login reg thì cứ copy y hệt
> theo mod th, thêm chữ phong vừa vừa th, thêm lô quá rồi, bỏ chữ phong trong câu lệnh,
> thêm vào tên mod khi mes ấy"

→ (1) **Tên lệnh**: KHÔNG chữ Phong. (2) **Message**: mới có thương hiệu Phong.
(3) **Login/register**: copy y hệt câu chữ của mod (`/login`, `/register`).

---

## 2. ĐÃ SỬA

### 2.1 Bỏ 18 alias `/phong…` trong `commands.yml`

Trước: 18 alias (`phongauth`, `phongdangnhap`, `phongdangky`, `phongdangxuat`,
`phongdoimatkhau`, `phongtuvi`, `phongtuong`, `phongchieu`, `phonghoso`, `phongtntd`,
`phongbaove`, `phongtien`, `phongnap`, `phongdichuyen`, `phonghub`, `phongnhiemvu`,
`phongbangxephang`, `phongcay`).

Sau: **0 alias** — `commands.yml` chỉ còn alias gốc của Paper (`icanhasbukkit`).
→ Lệnh dùng lại tên gốc: `/login`, `/register`, `/tuvi`, `/chontuong`, `/chieu`, `/hoso`, …

### 2.2 Message AuthMe: lệnh trả về `/login`, `/register` — tiền tố vẫn PhongAuth

Đã sửa 8 dòng (script `SCRIPTS\p23_4i_fix_cmd_names.py`, 0 dòng còn `/phong`):

| Key | Nội dung |
|---|---|
| `login.login_request` | `&7[&bPhong&eAuth&7] &fVui lòng gõ &e/login <mật khẩu> &fđể đăng nhập!` |
| `registration.register_request` | `&7[&bPhong&eAuth&7] &fVui lòng gõ &c/register <mật khẩu> <nhập lại> &fđể đăng ký!` |
| `login.command_usage` | `&c✕ Cách dùng: /login <mật khẩu>` |
| `registration.command_usage` | `&c✕ Cách dùng: /register <mật khẩu> <nhập lại>` |
| `registration.name_taken` | `&c✕ Tài khoản này đã tồn tại, vui lòng dùng /login!` |
| `error.unregistered_user` | `&c✕ Bạn chưa đăng ký tài khoản! Hãy dùng /register` |
| `error.not_logged_in` | `&c✕ Bạn chưa đăng nhập! Hãy dùng /login` |
| `misc.usage_change_password` | `&c✕ Cách dùng: /changepassword <mật khẩu cũ> <mật khẩu mới>` |

→ Đúng **nguyên văn** PhongAuth mod (`MessageUtil.getAuthPrompt`).

### 2.3 Bỏ 5 alias `/phong…` khỏi `allowCommands` của AuthMe

Trước: đã thêm 5 alias (P23.4-H). Sau: **bỏ hết** — chỉ còn `/login`, `/register`, `/email`,
`/captcha`, `/2fa`, `/totp` (mặc định AuthMe). Vì lệnh Phong không còn dùng.

### 2.4 Đổi lệnh `/phongguard` → **`/tntdguard`** (plugin PhongGuard)

Lệnh duy nhất còn chữ Phong trong plugin tự viết → đổi thành `/tntdguard`.
Build lại: `PhongGuard-1.1.0.jar` **9.461 B** SHA `EEED8B7E2C22536AED56C5B2A2CB925C463952530039DF04DF2CE1F419335503`.

Tên **plugin** vẫn `PhongGuard` (đó là tên mod/plugin, không phải tên lệnh — đúng yêu cầu
"lệnh thì đừng có chữ Phong").

---

## 3. KIỂM CHỨNG THẬT

### 3.1 Bản sao (port 25577, bot XpBot05/06)

```
CHAT < [PhongAuth] Vui lòng gõ /register <mật khẩu> <nhập lại> để đăng ký!
CMD /register
CHAT < ✔ Đăng ký tài khoản thành công!
CHAT < ✔ Đăng nhập thành công!
CHAT < [PhongAuth] Chào XpBot06! Máy chủ Thiếu Niên Tây Du đang bảo vệ bạn.
CHAT < [PhongAuth] Vui lòng đăng nhập hoặc đăng ký để chơi.
CHAT < ❖ Người tạo mod: A_PhongVN
```
Xác nhận `/phongdangky` đã **không còn**: `Unknown or incomplete command` / bị chặn.

### 3.2 Bản chính (port 25565, bot XpBot07)

```
CHAT < [PhongAuth] Vui lòng gõ /register <mật khẩu> <nhập lại> để đăng ký!
CMD /register
CHAT < ✔ Đăng ký tài khoản thành công!
CHAT < ✔ Đăng nhập thành công!
CHAT < [PhongAuth] Chào XpBot07! Máy chủ Thiếu Niên Tây Du đang bảo vệ bạn.
CHAT < ❖ Người tạo mod: A_PhongVN
```

### 3.3 `/tntdguard` + `/phongguard`

| Lệnh | Kết quả |
|---|---|
| `/tntdguard status` | ✅ `[TNTD] PhongGuard — chống bot/spam/crash của [TNTD]` + `Chat: 800ms, tối đa 20/phút` |
| `/phongguard status` | ✅ **không còn** — `Unknown or incomplete command` |

### 3.4 Kiểm tra không còn chữ Phong trong lệnh

| Nơi | Số lệnh chứa "phong" |
|---|---|
| `commands.yml` | **0** |
| `messages_vn.yml` (`/phong…`) | **0** |
| `AuthMe\config.yml` (`allowCommands`) | **0** |
| `plugin.yml` các plugin | `tntd`, `hoso`, `tntdguard`, `tuvi`, `chontuong`, `chieu` — **0 chữ phong** |

---

## 4. SỰ CỐ ĐÃ XỬ LÝ

- **BOM UTF-8** do PowerShell `Set-Content` ghi vào `PhongGuard.java` → javac báo
  `illegal character: '\ufeff'`. Đã xoá 3 byte BOM đầu file → build OK.
- **Bot test ghi 1 record** (`XpBot07`, xp=1) vào bridge store **bản chính** → đã xoá đúng record,
  store về **22 hồ sơ**, so sánh dòng với gốc: **diff = 0**.
- Server bản chính tự khởi động lại sau `stop` (15:47:32) → gửi `stop` lần nữa → `java=0`.

---

## 5. BACKUP

`BACKUPS\P23_4I_REMOVE_PHONG_CMD_20261224-153257\PRE\`
`commands.yml`, `messages_vn.yml`, `authme_config.yml`, `bridge_pre_cleanup.json`.

## 6. TRẠNG THÁI CUỐI (15:53)

| Hạng mục | Giá trị |
|---|---|
| `java` | 0 |
| Port 25565 / 25577 | trống |
| Bridge store | 22 hồ sơ, **diff = 0** so với gốc |
| Lệnh | **0 lệnh có chữ "Phong"** |
| Message | `[PhongAuth]` + `❖ Người tạo mod: A_PhongVN` (giữ thương hiệu) |
| PhongGuard | 1.1.0 (9.461 B, SHA `EEED8B7E…335503`), lệnh `/tntdguard` |
| AuthMe | `messagesLanguage: vn`, `perPlayerLocale: false` |
