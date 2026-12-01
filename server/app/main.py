import os
from typing import Literal

import httpx
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field

app = FastAPI(title="Local AI API", version="0.1.0")


class ChatRequest(BaseModel):
    model: str = Field(min_length=1, max_length=200)
    messages: list[dict[str, str]] = Field(min_length=1)


class ChatResponse(BaseModel):
    mode: Literal["cloud"] = "cloud"
    content: str


@app.get("/health")
def health() -> dict[str, str]:
    return {"status": "ok", "service": "local-ai-api"}


@app.post("/v1/chat", response_model=ChatResponse)
async def cloud_chat(request: ChatRequest) -> ChatResponse:
    """Explicit cloud-only proxy. Local mode must never call this endpoint."""
    base_url = os.getenv("CLOUD_API_BASE_URL", "").rstrip("/")
    api_key = os.getenv("CLOUD_API_KEY", "")
    if not base_url or not api_key:
        raise HTTPException(status_code=503, detail="Cloud provider is not configured")

    try:
        async with httpx.AsyncClient(timeout=120.0) as client:
            response = await client.post(
                f"{base_url}/chat/completions",
                headers={"Authorization": f"Bearer {api_key}"},
                json={"model": request.model, "messages": request.messages, "stream": False},
            )
            response.raise_for_status()
            payload = response.json()
            content = payload["choices"][0]["message"]["content"]
            if not isinstance(content, str):
                raise ValueError("Provider returned a non-text response")
            return ChatResponse(content=content)
    except (httpx.HTTPError, KeyError, IndexError, ValueError) as exc:
        raise HTTPException(status_code=502, detail="Cloud provider request failed") from exc
