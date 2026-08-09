from pydantic import BaseModel, Field

class ProductDescriptionRequest(BaseModel):
    productName: str = Field(..., min_length=1, description="Name of the product")
    category: str = Field(..., min_length=1, description="Category of the product")
    specifications: str = Field(..., min_length=1, description="Detailed product specifications")
    condition: str = Field(..., min_length=1, description="Condition of the product (New, Used, Refurbished, etc.)")

class ProductDescriptionResponse(BaseModel):
    description: str = Field(..., description="Generated product description")
