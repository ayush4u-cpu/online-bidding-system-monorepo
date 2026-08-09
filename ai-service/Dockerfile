# Multi-stage production build for Python FastAPI ai-service
FROM python:3.14-slim AS build

WORKDIR /app

RUN apt-get update && apt-get install -y --no-install-recommends \
    build-essential \
    && rm -rf /var/lib/apt/lists/*

COPY requirements.txt .

# Install dependencies using precompiled binaries to avoid compilation overhead or failures
RUN pip install --no-cache-dir --user -r requirements.txt --only-binary :all: || \
    pip install --no-cache-dir --user -r requirements.txt

FROM python:3.14-slim AS runtime

RUN groupadd --system app && useradd --system --gid app --create-home --home-dir /app --shell /usr/sbin/nologin app

WORKDIR /app

COPY --from=build /root/.local /home/app/.local
COPY app /app/app

RUN chown -R app:app /app

ENV PATH=/home/app/.local/bin:$PATH \
    PYTHONUNBUFFERED=1 \
    AI_PROVIDER=gemini \
    AI_MODEL=gemini-1.5-flash \
    SERVER_PORT=8086 \
    SERVER_HOST=0.0.0.0

USER app

EXPOSE 8086

HEALTHCHECK --interval=30s --timeout=5s --start-period=10s --retries=3 \
    CMD python -c "import urllib.request; urllib.request.urlopen('http://127.0.0.1:8086/health')" || exit 1

ENTRYPOINT ["uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8086"]
