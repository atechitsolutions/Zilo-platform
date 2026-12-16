"""Provider-backed AI adapters for Bazaar.

No marketplace facts are invented here. Product retrieval must be supplied by the Java API.
The service intentionally fails closed when provider credentials/configuration are absent.
"""
import os, json
from typing import Any
import httpx
from fastapi import FastAPI, HTTPException, UploadFile, File
from pydantic import BaseModel, Field

app = FastAPI(title="Bazaar AI Service", version="1.1.0")
BASE_URL = os.getenv("AI_BASE_URL", "https://api.openai.com/v1").rstrip("/")
API_KEY = os.getenv("AI_PROVIDER_API_KEY", "")
MODEL = os.getenv("AI_MODEL", "gpt-4o-mini")
TIMEOUT = float(os.getenv("AI_TIMEOUT_SECONDS", "45"))

class ListingInput(BaseModel):
    title: str = Field(min_length=3, max_length=160)
    description: str = Field(min_length=10, max_length=5000)
    category: str = Field(default="", max_length=100)
    city: str = Field(default="", max_length=100)
    price: float | None = Field(default=None, gt=0)
    seller_confirmed_facts: dict[str, Any] = Field(default_factory=dict)

class PriceInput(BaseModel):
    category: str
    brand: str = ""
    model: str = ""
    age_years: float | None = Field(default=None, ge=0)
    condition: str = ""
    city: str = ""
    comparable_asking_prices_inr: list[float] = Field(default_factory=list, max_length=100)

class FraudInput(BaseModel):
    title: str
    description: str = ""
    asking_price_inr: float | None = None
    category_median_asking_price_inr: float | None = None
    duplicate_image_match_count: int = 0
    recent_policy_violations: int = 0
    independent_reports: int = 0

class ShoppingInput(BaseModel):
    question: str
    # The Java backend must provide actual, currently published marketplace records.
    listings: list[dict[str, Any]] = Field(default_factory=list, max_length=30)

async def completion(system: str, user: str, *, json_mode: bool = True) -> str:
    if not API_KEY:
        raise HTTPException(503, "AI provider is not configured. Set AI_PROVIDER_API_KEY.")
    payload: dict[str, Any] = {
        "model": MODEL,
        "messages": [{"role": "system", "content": system}, {"role": "user", "content": user}],
        "temperature": 0.2,
    }
    if json_mode:
        payload["response_format"] = {"type": "json_object"}
    try:
        async with httpx.AsyncClient(timeout=TIMEOUT) as client:
            response = await client.post(
                f"{BASE_URL}/chat/completions", json=payload,
                headers={"Authorization": f"Bearer {API_KEY}", "Content-Type": "application/json"},
            )
            response.raise_for_status()
            data = response.json()
            return data["choices"][0]["message"]["content"]
    except httpx.HTTPStatusError as exc:
        raise HTTPException(502, f"AI provider returned HTTP {exc.response.status_code}.") from exc
    except (httpx.HTTPError, KeyError, IndexError, ValueError) as exc:
        raise HTTPException(502, "AI provider request failed or returned an invalid response.") from exc

@app.get("/health")
def health():
    return {"status": "ok", "provider_configured": bool(API_KEY), "model": MODEL if API_KEY else None}

@app.post("/v1/listing-assist")
async def listing_assist(data: ListingInput):
    prompt = {
        "provided_listing": data.model_dump(),
        "instruction": "Return JSON with title, description, keywords, category_suggestion, detected_facts, unknown_facts, suggested_price_note. Use only supplied facts. Never infer warranty, authenticity, ownership, purchase date, internal condition or specifications from absence. Keep uncertain values in unknown_facts. Seller must review output."
    }
    raw = await completion("You are a cautious classified-marketplace listing assistant. Do not invent facts.", json.dumps(prompt, ensure_ascii=False))
    try: result = json.loads(raw)
    except json.JSONDecodeError: raise HTTPException(502, "AI provider returned invalid JSON.")
    result["requires_seller_review"] = True
    return result

@app.post("/v1/price-estimate")
async def price_estimate(data: PriceInput):
    prices = sorted(data.comparable_asking_prices_inr)
    if len(prices) < 3:
        return {"available": False, "reason": "At least three real comparable asking prices are required.", "comparable_count": len(prices), "currency": "INR"}
    prompt = {"product": data.model_dump(), "comparables_asking_prices_inr": prices,
      "instruction": "Return JSON: quick_sale_price_inr, recommended_price_inr, premium_asking_price_inr, confidence (low/medium/high), methodology, limitations. These are asking-price estimates, not transaction prices. Do not claim more precision than the comparables support."}
    raw = await completion("You estimate used-goods asking prices conservatively. Never claim asking prices are completed sales.", json.dumps(prompt, ensure_ascii=False))
    try: result = json.loads(raw)
    except json.JSONDecodeError: raise HTTPException(502, "AI provider returned invalid JSON.")
    result["currency"] = "INR"; result["comparable_count"] = len(prices); result["data_type"] = "asking_prices"
    return result

@app.post("/v1/fraud-assess")
async def fraud_assess(data: FraudInput):
    # Transparent rule signals are evidence for review, not an automated ban decision.
    signals = []
    score = 0
    if data.duplicate_image_match_count > 0: score += min(25, 10 * data.duplicate_image_match_count); signals.append("duplicate_or_reused_images")
    if data.recent_policy_violations > 0: score += min(30, 15 * data.recent_policy_violations); signals.append("recent_policy_violations")
    if data.independent_reports > 0: score += min(30, 10 * data.independent_reports); signals.append("independent_user_reports")
    if data.asking_price_inr and data.category_median_asking_price_inr and data.category_median_asking_price_inr > 0:
        ratio = data.asking_price_inr / data.category_median_asking_price_inr
        if ratio < 0.35: score += 15; signals.append("price_far_below_category_median")
    score = min(score, 100)
    level = "LOW" if score < 25 else "MEDIUM" if score < 50 else "HIGH"
    return {"risk_score": score, "risk_level": level, "signals": signals,
            "recommended_action": "NORMAL_REVIEW" if score < 25 else "ADDITIONAL_CHECKS" if score < 50 else "MANUAL_REVIEW",
            "automated_permanent_ban": False, "disclaimer": "Signals are not proof of fraud. A trained moderator must review evidence and allow appeal."}

@app.post("/v1/shopping-assistant")
async def shopping_assistant(data: ShoppingInput):
    if not data.listings:
        return {"answer": "No matching live marketplace listings were supplied. Try changing the search filters.", "listing_ids": []}
    prompt = {"question": data.question, "available_listings": data.listings,
      "instruction": "Answer only from supplied listing records. Cite exact listing IDs in listing_ids. Do not invent price, stock, availability, specs or seller trust. Mention missing fields explicitly."}
    raw = await completion("You are Bazaar's shopping assistant. Only recommend records provided in context.", json.dumps(prompt, ensure_ascii=False))
    try: result = json.loads(raw)
    except json.JSONDecodeError: raise HTTPException(502, "AI provider returned invalid JSON.")
    allowed = {str(x.get("id")) for x in data.listings if x.get("id") is not None}
    result["listing_ids"] = [str(x) for x in result.get("listing_ids", []) if str(x) in allowed]
    return result

@app.post("/v1/voice/transcription")
async def voice_transcription(file: UploadFile = File(...)):
    if not API_KEY: raise HTTPException(503, "AI provider is not configured. Set AI_PROVIDER_API_KEY.")
    if file.content_type not in {"audio/webm", "audio/wav", "audio/mpeg", "audio/mp4", "audio/ogg"}:
        raise HTTPException(415, "Unsupported audio type.")
    content = await file.read(15 * 1024 * 1024 + 1)
    if len(content) > 15 * 1024 * 1024: raise HTTPException(413, "Audio file exceeds 15 MB.")
    try:
        async with httpx.AsyncClient(timeout=TIMEOUT) as client:
            response = await client.post(f"{BASE_URL}/audio/transcriptions", headers={"Authorization": f"Bearer {API_KEY}"},
                data={"model": os.getenv("AI_TRANSCRIPTION_MODEL", "whisper-1"), "language": "hi"},
                files={"file": (file.filename or "voice.webm", content, file.content_type)})
            response.raise_for_status()
            return {"text": response.json().get("text", ""), "language_hint": "hi", "requires_user_confirmation": True}
    except httpx.HTTPError as exc: raise HTTPException(502, "Speech transcription provider request failed.") from exc
