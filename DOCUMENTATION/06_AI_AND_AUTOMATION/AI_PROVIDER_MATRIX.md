# AI_PROVIDER_MATRIX — nguồn AI (cập nhật P23.0)

## 1. Gemini (chính) — ĐÃ KIỂM CHỨNG KEY
| Hạng mục | Giá trị |
|---|---|
| So key cấp | 4 (cùng dự án → **dùng chung quota**, KHÔNG lách quota) |
| Lưu key | `TNTD_WORKSPACE\SECRETS\gemini_keys.env` (cục bộ, không commit, không in log) |
| Endpoint | `https://generativelanguage.googleapis.com/v1beta/models/<model>:generateContent` |
| Header | `x-goog-api-key: <key>` |
| Model khả dụng (list API trả về) | gemini-2.5-pro, gemini-2.5-flash, gemini-2.5-flash-lite, gemini-3-flash-preview, gemini-3.1-pro-preview, gemini-3.1-flash-lite, gemini-3.5-flash, gemini-3.5-flash-lite, gemini-4-*, ... |
| **Test thực tế 2026-12-23** | `gemini-3.5-flash-lite` → **HTTP 200, reply "OK"** |
| **Lưu ý quan trọng** | `gemini-2.5-flash` → 404 "no longer available to new users" → dùng 3.5-flash-lite / 3.5-flash / flash-latest |
| Rate limit | theo dự án (cùng quota), có backoff/circuit breaker (chưa code) |

## 2. Quy tắc dùng key (LOCKED)
- Không luân chuyển key để né quota; hết quota → tắt AI + fallback knowledge base.
- Không tạo thêm project để lách giới hạn miễn phí.
- Không ghi key vào source, config plugin, DOCUMENTATION, hay Git.
- Không gửi key cho bot / không in ra console.
- Key nạp qua biến môi trường hoặc file cục bộ ngoài thư mục plugin.

## 3. Fallback
- Offline Knowledge Base (trả lời theo rule) khi AI không khả dụng hoặc hết quota.
- Phân tách model (đề xuất): flash-lite cho Helper; flash/pro cho phân tích log & lập báo cáo.