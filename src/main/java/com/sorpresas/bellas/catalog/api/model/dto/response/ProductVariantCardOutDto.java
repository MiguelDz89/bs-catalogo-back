package com.sorpresas.bellas.catalog.api.model.dto.response;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record ProductVariantCardOutDto(
        Long productId,
        String productName,
        Long variantId,
        String sku,
        BigDecimal price,
        String currency,
        String brandName,
        String categoryName,
        BigDecimal ratingAverage,
        Long ratingCount,
        Integer stock,                 // solo si showStock = true
        Map<String, String> attributes, // COLOR=Rojo, PRESENTACION=500ml
        List<String> imageUrls
) {}
