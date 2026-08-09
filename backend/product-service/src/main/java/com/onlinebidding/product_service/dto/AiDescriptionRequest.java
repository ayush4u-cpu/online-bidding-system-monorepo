package com.onlinebidding.product_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiDescriptionRequest {
    private String productName;
    private String category;
    private String specifications;
    private String condition;
}
