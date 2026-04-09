package com.sorpresas.bellas.catalog.api.model.dto.response;

import java.util.List;

public record ProductSearchOutDto(
        List<ProductVariantCardOutDto> items,
        long total,
        int page,
        int size,
        FacetsOutDto facets
) {}

