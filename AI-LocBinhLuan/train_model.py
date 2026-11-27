import pandas as pd
from sklearn.model_selection import train_test_split
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.ensemble import RandomForestClassifier, StackingClassifier
from sklearn.naive_bayes import MultinomialNB
from sklearn.linear_model import LogisticRegression
from sklearn.metrics import accuracy_score, classification_report, f1_score
import joblib

# --- 1. TẢI DỮ LIỆU ---
print("1. Đang tải dữ liệu...")
df = pd.read_csv("clean_dataset.csv", encoding="utf-8")
df = df.dropna()
print(f"-> Tổng số dòng dữ liệu: {len(df)}")

X = df.iloc[:, 0].astype(str) 
y = df.iloc[:, 1].astype(int) 

# --- 2. CHIA DỮ LIỆU THEO TỶ LỆ 70/20/10 ---
# Bước 1: Tách 10% cho tập Test (Dữ liệu hoàn toàn mới để đánh giá cuối cùng)
X_train_val, X_test, y_train_val, y_test = train_test_split(
    X, y, test_size=0.10, random_state=42, stratify=y
)

# Bước 2: Trong 90% còn lại, tách tiếp 20% tổng làm tập Validation (Tối ưu)
# (20% của tổng xấp xỉ 22.2% của tập train_val hiện tại)
X_train, X_val, y_train, y_val = train_test_split(
    X_train_val, y_train_val, test_size=0.222, random_state=42, stratify=y_train_val
)

print(f"-> Tập Huấn luyện (Train - 70%): {len(X_train)} dòng")
print(f"-> Tập Tối ưu (Val - 20%): {len(X_val)} dòng")
print(f"-> Tập Kiểm tra (Test - 10%): {len(X_test)} dòng")

# Xuất tập Test ra file để demo
df_test = pd.DataFrame({'comment': X_test, 'label': y_test})
df_test.to_csv("Test_Data.csv", index=False, encoding="utf-8")

# --- 3. BIẾN ĐỔI VĂN BẢN (TF-IDF) ---
print("\n2. Đang biến đổi văn bản thành số (TF-IDF)...")
tfidf = TfidfVectorizer(ngram_range=(1, 2), max_features=5000)

# Chỉ học từ vựng (fit) từ tập Train
X_train_vec = tfidf.fit_transform(X_train)
X_val_vec = tfidf.transform(X_val)
X_test_vec = tfidf.transform(X_test)

# --- 4. THIẾT LẬP MÔ HÌNH STACKING ---
print("3. Đang thiết lập mô hình Stacking Ensemble...")
base_models = [
    ('nb', MultinomialNB()), 
    ('rf', RandomForestClassifier(n_estimators=100, random_state=42, n_jobs=-1)) 
]
meta_model = LogisticRegression()
model = StackingClassifier(estimators=base_models, final_estimator=meta_model, cv=5)

# --- 5. HUẤN LUYỆN ---
print("4. BẮT ĐẦU HUẤN LUYỆN AI...")
model.fit(X_train_vec, y_train)

# --- 6. ĐÁNH GIÁ TRÊN TẬP VALIDATION (TẬP TỐI ƯU) ---
print("\n🔍 ĐÁNH GIÁ TRÊN TẬP VALIDATION (20%):")
y_val_pred = model.predict(X_val_vec)
val_acc = accuracy_score(y_val, y_val_pred)
print(f"🎯 Accuracy (Val): {val_acc * 100:.2f}%")

# --- 7. ĐÁNH GIÁ CUỐI CÙNG TRÊN TẬP TEST (10%) ---
print("\n🎉 KẾT QUẢ CUỐI CÙNG TRÊN TẬP TEST (10%):")
y_test_pred = model.predict(X_test_vec)
test_acc = accuracy_score(y_test, y_test_pred)
test_f1 = f1_score(y_test, y_test_pred, average='weighted')

print(f"🎯 Accuracy (Test): {test_acc * 100:.2f}%")
print(f"🎯 F1-Score (Test): {test_f1 * 100:.2f}%")
print("\n📊 BẢNG ĐÁNH GIÁ CHI TIẾT TẬP TEST:")
print(classification_report(y_test, y_test_pred, target_names=["0 (Vi phạm)", "1 (Hợp lệ)"]))

# --- 8. LƯU MÔ HÌNH ---
print("\n5. Đang lưu Bộ não AI vào máy tính...")
joblib.dump(tfidf, "tfidf_vectorizer.pkl")
joblib.dump(model, "spam_model.pkl")

print("✅ Hoàn tất! Model mới đã sẵn sàng phục vụ Web.")