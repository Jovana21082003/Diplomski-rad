# Local Embedding Service

Ovaj servis generiše embedding-e lokalno pomoću modela `intfloat/e5-base` za semantičku pretragu ORL radova.

## Pokretanje

```bash
cd semantic-embedding-service
python3 -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
python app.py
```

Servis se podrazumevano pokreće na `http://127.0.0.1:8001`.

## Provera

```bash
curl http://127.0.0.1:8001/health
```

## Napomena za E5

Backend već automatski šalje:

- korisničke upite kao `query: ...`
- chunkove radova kao `passage: ...`

zato u Python servisu nije potrebna dodatna obrada prefiksa.
