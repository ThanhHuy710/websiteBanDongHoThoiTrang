from pathlib import Path
import re

import joblib
import uvicorn
from fastapi import FastAPI
from pydantic import BaseModel


BASE_DIR = Path(__file__).resolve().parent
TFIDF_PATH = BASE_DIR / "tfidf_vectorizer.pkl"
MODEL_PATH = BASE_DIR / "spam_model.pkl"


def load_ai_assets():
    try:
        vectorizer = joblib.load(TFIDF_PATH)
        classifier = joblib.load(MODEL_PATH)
        return vectorizer, classifier
    except FileNotFoundError as exception:
        raise RuntimeError(
            "Không tìm thấy tfidf_vectorizer.pkl hoặc spam_model.pkl."
        ) from exception


tfidf, model = load_ai_assets()


def kiem_tra_luat_cung(text: str) -> tuple[bool, str]:
    if re.search(
        r"(https?://[^\s]+)|(www\.[^\s]+)|([a-zA-Z0-9]+\.[a-z]{2,})",
        text,
        flags=re.IGNORECASE,
    ):
        return True, "Chứa đường link quảng cáo/spam"

    if re.search(r"(.)\1{4,}", text):
        return True, "Spam ký tự vô nghĩa"

    return False, ""


class ModerationRequest(BaseModel):
    text: str


class ModerationResponse(BaseModel):
    is_toxic: bool
    message: str


app = FastAPI(
    title="WatchStore Comment Moderation API",
    version="1.0.0",
)


@app.post("/api/moderate", response_model=ModerationResponse)
def moderate_comment(request: ModerationRequest) -> ModerationResponse:
    text = request.text.strip()
    if not text:
        return ModerationResponse(
            is_toxic=False,
            message="Nội dung trống, không cần kiểm duyệt",
        )

    violates_rule, reason = kiem_tra_luat_cung(text)
    if violates_rule:
        return ModerationResponse(is_toxic=True, message=reason)

    text_vector = tfidf.transform([text])
    prediction = int(model.predict(text_vector)[0])
    if prediction == 0:
        return ModerationResponse(
            is_toxic=True,
            message="Bình luận chứa từ ngữ không phù hợp",
        )

    return ModerationResponse(
        is_toxic=False,
        message="Nội dung hợp lệ",
    )


if __name__ == "__main__":
    uvicorn.run(app, host="0.0.0.0", port=5000)
