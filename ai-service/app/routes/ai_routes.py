from fastapi import APIRouter, HTTPException, Depends
from app.schemas.product_schema import ProductDescriptionRequest, ProductDescriptionResponse
from app.services.ai_service import AIService, AIServiceException
import logging

logger = logging.getLogger("ai-service")
router = APIRouter(prefix="/ai")

def get_ai_service():
    return AIService()

@router.post("/products/generate-description", response_model=ProductDescriptionResponse)
async def generate_description(request: ProductDescriptionRequest, ai_service: AIService = Depends(get_ai_service)):
    logger.info("AI generation request received")
    
    # Request validation is handled by FastAPI/Pydantic
    try:
        description = ai_service.generate_product_description(
            product_name=request.productName,
            category=request.category,
            specifications=request.specifications,
            condition=request.condition
        )
        return ProductDescriptionResponse(description=description)
    except AIServiceException as e:
        logger.error(f"Failed to generate description: {str(e)}")
        raise HTTPException(status_code=502, detail=str(e))
    except Exception as e:
        logger.error(f"Internal service error: {str(e)}")
        raise HTTPException(status_code=500, detail="An unexpected internal error occurred.")
