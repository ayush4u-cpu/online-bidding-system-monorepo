# OBS AI Service

Microservice for generating professional product descriptions using Generative AI (Google Gemini / API Provider Client), implemented in **Python** using **FastAPI**.

## Purpose

The AI Service takes key product details (name, category, specifications, condition) and automatically generates a compelling, professional, e-commerce-ready description paragraph. This allows sellers to generate description templates and edit them before publishing.

## Architecture

```text
Seller -> React Frontend -> API Gateway -> Product Service -> AI Service -> Generative AI API (Gemini)
```

1. **Frontend**: Seller inputs Name, Category, Specifications, and Condition, then clicks **Generate AI Description**.
2. **Product Service**: Receives the request and forwards it internally to `ai-service` on port `8086`.
3. **AI Service**: Validates input data, formats the e-commerce system prompt, sends it to the isolated Generative AI layer, and returns the response.

## API Endpoints

### 1. Description Generation
- **Method**: `POST`
- **Path**: `/ai/products/generate-description`
- **Request Body**:
```json
{
  "productName": "iPhone 17 Pro",
  "category": "Smartphone",
  "specifications": "12GB RAM, 256GB storage, A19 chip, titanium body",
  "condition": "New"
}
```
- **Response**:
```json
{
  "description": "The iPhone 17 Pro combines premium titanium construction with powerful performance, featuring 12GB RAM, 256GB storage, and the latest A19 chip. Designed for users looking for flagship performance and a premium smartphone experience."
}
```

### 2. Health check
- **Method**: `GET`
- **Path**: `/health`
- **Response**:
```json
{
  "status": "UP"
}
```

## Environment Variables

The service loads the following configuration variables:

- `AI_API_KEY`: API key for Gemini / Generative AI provider. (Mandatory in production).
- `AI_PROVIDER`: `gemini` or `mock`. Defaults to `gemini`.
- `AI_MODEL`: Model version (e.g. `gemini-1.5-flash`). Defaults to `gemini-1.5-flash`.
- `SERVER_PORT`: Port to listen on. Defaults to `8086`.
- `SERVER_HOST`: Host to bind to. Defaults to `0.0.0.0`.

## Local Setup

### 1. Installation

Create a virtual environment and install the dependencies:
```bash
python -m venv venv
# On Windows
venv\Scripts\activate
# On Unix
source venv/bin/activate

pip install -r requirements.txt
```

### 2. Running the Server

Start FastAPI with Uvicorn:
```bash
uvicorn app.main:app --host 0.0.0.0 --port 8086 --reload
```

### 3. Running Unit Tests

Verify the endpoints and schemas:
```bash
pytest tests/
```

## Docker Execution

Build the Docker image:
```bash
docker build -t obs/ai-service:latest .
```

Run the container:
```bash
docker run -d -p 8086:8086 -e AI_API_KEY="your-api-key" obs/ai-service:latest
```

## Jenkins & AWS Deployment

The service contains a `Jenkinsfile` configuring a declarative pipeline that compiles requirements, executes tests, packages a production Docker container, pushes to Amazon ECR (`obs/ai-service`), and deploys SSH agent instructions to EC2 using `deploy.sh`.
