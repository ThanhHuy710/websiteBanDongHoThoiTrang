import joblib
import re  # Thư viện chuyên dùng để nhận diện cấu trúc chữ (Link, Số điện thoại, Spam...)

print("Đang đánh thức AI...")

# 1. Nạp "Từ điển" và "Bộ não"
try:
    tfidf = joblib.load("tfidf_vectorizer.pkl")
    model = joblib.load("spam_model.pkl")
    print("✅ AI đã sẵn sàng hoạt động!\n")
except FileNotFoundError:
    print("❌ Không tìm thấy file .pkl!")
    exit()

# === LỚP BẢO VỆ CỔNG (LUẬT CỨNG) ===
def kiem_tra_luat_cung(text):
    # Quy tắc 1: Bắt mọi thể loại Link (http, https, www, .com, .vn, .bio...)
    if re.search(r'(https?://[^\s]+)|(www\.[^\s]+)|([a-zA-Z0-9]+\.[a-z]{2,})', text):
        return True, "Chứa đường link quảng cáo/spam"
    
    # Quy tắc 2: Bắt Spam ký tự (Ví dụ: 1 chữ cái bị lặp lại liên tiếp 5 lần trở lên như 'aaaaa', 'shhhhh')
    if re.search(r'(.)\1{4,}', text):
        return True, "Spam ký tự vô nghĩa"
        
    return False, ""

print("="*40)
print("   🤖 BOT KIỂM DUYỆT BÌNH LUẬN V2.0")
print("   (Đã trang bị khiên chống Link & Spam)")
print("="*40)

while True:
    text = input("\n✍️ Nhập bình luận: ")
    
    if text.lower() in ['exit', 'thoat']:
        print("Tạm biệt!")
        break
    if text.strip() == "":
        continue

    # --- BƯỚC 1: QUA TRẠM SOÁT VÉ (Lọc bằng quy tắc) ---
    vi_pham_luat, ly_do = kiem_tra_luat_cung(text)
    
    if vi_pham_luat:
        print(f"🔴 Đánh giá: VI PHẠM ({ly_do})")
        continue # Vi phạm luật cứng rồi thì cấm luôn, không cần tốn công gọi AI nữa

    # --- BƯỚC 2: GẶP THÁM TỬ AI (Phân tích ngữ nghĩa) ---
    text_vec = tfidf.transform([text])
    prediction = model.predict(text_vec)[0]
    
    if prediction == 1:
        print("🟢 Đánh giá: HỢP LỆ (Cho phép hiển thị)")
    else:
        print("🔴 Đánh giá: VI PHẠM (Từ ngữ độc hại / Chửi bới)")