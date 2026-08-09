from pydantic_settings import BaseSettings, SettingsConfigDict
from typing import Optional
import os

class Settings(BaseSettings):
    AI_API_KEY: Optional[str] = None
    AI_PROVIDER: str = "gemini"  # Default provider
    AI_MODEL: str = "gemini-1.5-flash"  # Default model
    SERVER_PORT: int = 8086
    SERVER_HOST: str = "0.0.0.0"

    model_config = SettingsConfigDict(
        env_file=".env",
        env_file_encoding="utf-8",
        extra="ignore"
    )

    def validate_keys(self):
        # Allow running without API key only if provider is mock (for testing)
        if self.AI_PROVIDER != "mock" and not self.AI_API_KEY:
            raise ValueError("AI_API_KEY environment variable is mandatory unless AI_PROVIDER is set to 'mock'")

settings = Settings()
try:
    settings.validate_keys()
except ValueError as e:
    import sys
    print(f"Startup Configuration Error: {e}", file=sys.stderr)
    # Note: We won't exit hard here if we want to run unit tests with mock, but validation will be checked in routers/services.
