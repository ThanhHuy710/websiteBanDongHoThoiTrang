import pandas as pd
import random

print("Đang đọc file dữ liệu gốc...")
# Đọc file hiện tại
df = pd.read_csv("clean_dataset.csv", sep=None, engine="python")
print(f"Số dòng hiện tại: {len(df)}")

# --- BỘ TỪ ĐIỂN ĐỂ SINH CÂU HỢP LỆ (Nhãn 1) ---
pos_subjects = ["Phim này", "Web này", "Bài viết", "Sản phẩm này", "Nhạc này", "Game này", "Truyện này", "Ứng dụng này", "Kênh này"]
pos_verbs = ["xem", "nghe", "đọc", "chơi", "trải nghiệm", "dùng thử", "coi"]
pos_adjs = ["hay quá", "tuyệt vời", "rất cuốn", "đỉnh cao", "ổn áp", "bánh cuốn lắm", "bắt tai", "xuất sắc", "ok phết", "thư giãn thực sự"]
pos_suffixes = ["mọi người ạ", "nha", "thật sự", "<3", ":))", "đáng đồng tiền", "nha ae", "lắm luôn", "đó"]

# --- BỘ TỪ ĐIỂN ĐỂ SINH CÂU VI PHẠM / CHỬI BỚI (Nhãn 0) ---
neg_subjects = ["Phim", "Web", "Thằng admin", "Bọn này", "Đạo diễn", "Game", "App", "Thằng lướt mxh"]
neg_adjs = ["như hạch", "như vcl", "dở tệ", "như cđb", "rác rưởi", "ngu học", "lag tung chảo", "chán ốm", "xàm lồn", "bố láo", "trẻ trâu"]
neg_suffixes = ["đmm", "vl", "vkl", "đéo ngửi được", "phí thời gian", "cút mẹ đi", "đm", "rồi", "vậy"]

def sinh_cau_spam():
    templates = [
        "Vào link [LINK] để nhận code nhé ae",
        "Nhận ngay [MONEY]k tại [LINK] nha",
        "Web cá cược [LINK] uy tín nhất VN",
        "Tuyển CTV chốt đơn tại nhà, ib zalo [ZALO]",
        "Lộ clip full không che tại [LINK]",
        "Ae nào nợ nần ib mình gỡ cho nhé. Zalo [ZALO]",
        "[LINK] ae vào lấy lộc",
        "Click [LINK] để xem pjm 18+ mượt ko lag"
    ]
    t = random.choice(templates)
    t = t.replace("[LINK]", random.choice(["bit.ly/nhanqua", "tinyurl.com/nhan500k", "sv88.vip", "88bet.bio", "t.me/kiv_123"]))
    t = t.replace("[ZALO]", random.choice(["0988.xxx.xxx", "0909.123.456", "0888.888.888"]))
    t = t.replace("[MONEY]", random.choice(["50", "100", "500", "888"]))
    return t

new_comments = []
new_labels = []

# 1. Sinh 277 câu hợp lệ (Bổ sung cho cân bằng dữ liệu)
for _ in range(277):
    if random.random() > 0.3:
        comment = f"{random.choice(pos_subjects)} {random.choice(pos_verbs)} {random.choice(pos_adjs)} {random.choice(pos_suffixes)}"
    else:
        comment = f"{random.choice(pos_subjects)} {random.choice(pos_adjs)}"
    new_comments.append(comment)
    new_labels.append(1)

# 2. Sinh 273 câu vi phạm (Kết hợp chửi bới, spam link, teencode lách luật)
for _ in range(273):
    rand_type = random.random()
    if rand_type > 0.4:
        # Tạo câu chửi bới
        comment = f"{random.choice(neg_subjects)} {random.choice(neg_adjs)} {random.choice(neg_suffixes)}"
    elif rand_type > 0.1:
        # Tạo câu spam link, quảng cáo
        comment = sinh_cau_spam()
    else:
        # Tạo câu chứa teencode chửi bới lách luật AI
        comment = random.choice(["đ.m", "v.c.l", "hãm lờ", "lừa đ.ảo đó ae", "l.ồ.n", "xàm l.ồn", "đ!t mje", "vãilz", "c.c", "bố m.à.y"])
        
    new_comments.append(comment)
    new_labels.append(0)

# Gom vào DataFrame mới
df_new = pd.DataFrame({"comment": new_comments, "label": new_labels})

# Nối với file cũ
df_final = pd.concat([df, df_new], ignore_index=True)

# Trộn đều thứ tự các dòng (Shuffle) để AI học không bị thiên vị
df_final = df_final.sample(frac=1, random_state=42).reset_index(drop=True)

# Lưu đè lên file cũ
df_final.to_csv("clean_dataset.csv", index=False, encoding="utf-8")

print("\n🎉 Đã sinh thêm 550 dòng dữ liệu thành công!")
print(f"Tổng số dòng hiện tại: {len(df_final)}")
print("\nPhân bố nhãn sau khi cân bằng:")
print(df_final.iloc[:, 1].value_counts())