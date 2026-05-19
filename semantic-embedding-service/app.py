import os
import json
import logging
from typing import List

from fastapi import FastAPI
from fastapi import Request
from pydantic import BaseModel, Field
from sentence_transformers import SentenceTransformer


MODEL_NAME = os.getenv("EMBEDDING_MODEL", "intfloat/e5-base")
HOST = os.getenv("EMBEDDING_HOST", "127.0.0.1")
PORT = int(os.getenv("EMBEDDING_PORT", "8001"))

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger("semantic-embedding-service")

app = FastAPI(title="ORL Embedding Service", version="1.0.0")
model = SentenceTransformer(MODEL_NAME)


class EmbeddingRequest(BaseModel):
    inputs: List[str] = Field(default_factory=list)
    normalize: bool = True


@app.get("/health")
def health() -> dict:
    dimension = model.get_sentence_embedding_dimension()
    return {
        "status": "ok",
        "model": MODEL_NAME,
        "dimension": dimension,
    }


def _build_embeddings(inputs: List[str], normalize: bool) -> dict:
    if not inputs:
        logger.warning("Embed request received with empty inputs.")
        raise ValueError("Embedding request does not contain inputs.")

    embeddings = model.encode(
        inputs,
        normalize_embeddings=normalize,
        convert_to_numpy=True,
        show_progress_bar=False,
    )

    embeddings_list = embeddings.tolist()
    if embeddings_list and isinstance(embeddings_list[0], (int, float)):
        embeddings_list = [embeddings_list]

    return {
        "model": MODEL_NAME,
        "dimension": model.get_sentence_embedding_dimension(),
        "embeddings": embeddings_list,
    }


@app.post("/embed")
async def embed(raw_request: Request) -> dict:
    body = await raw_request.body()
    logger.info("Received /embed request. content-length=%s body-bytes=%s", raw_request.headers.get("content-length"), len(body))
    text = body.decode("utf-8", errors="replace")
    logger.info("RAW BODY START")
    logger.info(text[:1000] if text else "<EMPTY>")
    logger.info("RAW BODY END")

    try:
        payload = json.loads(text) if text else None
    except Exception:
        logger.exception("Failed to parse request body as JSON.")
        payload = text

    logger.info("Parsed payload type: %s", type(payload).__name__ if payload is not None else "None")

    if isinstance(payload, str):
        stripped = payload.strip()
        logger.info("Payload arrived as string. Attempting nested JSON parse.")
        if stripped.startswith("{") or stripped.startswith("["):
            payload = json.loads(stripped)
            logger.info("Nested payload type: %s", type(payload).__name__)
        elif stripped:
            return _build_embeddings([stripped], True)

    if isinstance(payload, dict):
        logger.info("Payload keys: %s", list(payload.keys()))
        request = EmbeddingRequest(**payload)
        return _build_embeddings(request.inputs, request.normalize)

    if isinstance(payload, list):
        logger.info("Payload list length: %s", len(payload))
        return _build_embeddings([str(item) for item in payload], True)

    raise ValueError(f"Unsupported payload type: {type(payload).__name__}, raw={text[:300]!r}")


if __name__ == "__main__":
    import uvicorn

    uvicorn.run(app, host=HOST, port=PORT)
