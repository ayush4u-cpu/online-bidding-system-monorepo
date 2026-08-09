import pytest
from fastapi.testclient import TestClient
import os
import sys

# Add app folder to system path
sys.path.append(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from app.main import app

client = TestClient(app)

def test_health_endpoint():
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json() == {"status": "UP"}

def test_generate_description_success(monkeypatch):
    # Mock settings to use mock provider
    from app.core.config import settings
    monkeypatch.setattr(settings, "AI_PROVIDER", "mock")

    payload = {
        "productName": "iPhone 17 Pro",
        "category": "Smartphone",
        "specifications": "12GB RAM, 256GB storage, A19 chip, titanium body",
        "condition": "New"
    }
    response = client.post("/ai/products/generate-description", json=payload)
    assert response.status_code == 200
    assert "description" in response.json()
    assert "iPhone 17 Pro" in response.json()["description"]
    assert "Smartphone" in response.json()["description"]

def test_generate_description_missing_fields():
    payload = {
        "productName": "iPhone 17 Pro",
        # category is missing
        "specifications": "12GB RAM",
        "condition": "New"
    }
    response = client.post("/ai/products/generate-description", json=payload)
    assert response.status_code == 422  # Pydantic validation error
