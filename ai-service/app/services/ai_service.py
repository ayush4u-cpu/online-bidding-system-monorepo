import google.generativeai as genai
from app.core.config import settings
import logging

logger = logging.getLogger("ai-service")

class AIServiceException(Exception):
    pass

class AIService:
    def __init__(self):
        self.provider = settings.AI_PROVIDER.lower()
        self.model = settings.AI_MODEL
        self.api_key = settings.AI_API_KEY
        
        if self.provider == "gemini":
            if self.api_key:
                genai.configure(api_key=self.api_key)
            else:
                logger.warning("Gemini AI API key is not configured!")

    def generate_product_description(self, product_name: str, category: str, specifications: str, condition: str) -> str:
        logger.info(f"AI description generation started for product: '{product_name}' under category '{category}' using provider '{self.provider}'")

        if self.provider == "mock":
            # Mock provider for testing/fallback
            return f"The {product_name} combines premium build quality with powerful performance, featuring {specifications}. Perfectly suited for users looking for a high-quality {category} experience in {condition} condition."

        if self.provider == "gemini":
            if not self.api_key:
                raise AIServiceException("Gemini API key is not set. Cannot fulfill generation request.")
            
            # Construct a controlled, strict e-commerce system prompt
            system_prompt = (
                "You are an expert e-commerce copywriter. Generate a professional, compelling, and readable product description "
                "based ONLY on the details provided. Follow these constraints strictly:\n"
                "1. Use ONLY the information supplied (name, category, specifications, condition).\n"
                "2. DO NOT invent specifications, make unsupported claims, or exaggerate details.\n"
                "3. Write cohesive, readable paragraphs. Highlight key features without bullet points unless necessary.\n"
                "4. Maintain a professional, persuasive e-commerce tone.\n"
                "5. Keep the description concise (approximately 2-3 sentences, max 100 words).\n"
                "6. Do not include arbitrary formatting or system tags in your final text."
            )
            
            prompt = (
                f"Product Details:\n"
                f"- Name: {product_name}\n"
                f"- Category: {category}\n"
                f"- Specifications: {specifications}\n"
                f"- Condition: {condition}\n\n"
                f"Generate description:"
            )

            try:
                # Use Gemini model
                model = genai.GenerativeModel(
                    model_name=self.model,
                    system_instruction=system_prompt
                )
                response = model.generate_content(prompt)
                
                if not response or not response.text:
                    raise AIServiceException("AI provider returned a malformed or empty response")
                
                desc = response.text.strip()
                logger.info("AI description generation completed successfully")
                return desc
            except Exception as e:
                logger.error(f"AI provider error: {str(e)}")
                raise AIServiceException(f"Error communicating with Generative AI API: {str(e)}")

        raise AIServiceException(f"Unsupported AI provider: {self.provider}")
