package com.sorpresas.bellas.catalog.api.model.dto.request;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record ProductSearchInDto(
        List<Long> categoryIds,
        List<Long> brandIds,
        BigDecimal priceMin,
        BigDecimal priceMax,
        BigDecimal ratingMin,
        Map<String, List<String>> attributes, // { "COLOR": ["Rojo","Azul"], "PRESENTACION":["500ml"] }
        Boolean inStockOnly
) {}
