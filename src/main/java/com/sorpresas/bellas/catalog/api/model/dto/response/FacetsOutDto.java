package com.sorpresas.bellas.catalog.api.model.dto.response;

import java.util.List;
import java.util.Map;

public record FacetsOutDto(
        List<FacetBucketOutDto> categories,
        List<FacetBucketOutDto> brands,
        List<FacetBucketOutDto> ratings,   // ej: 5,4,3,2,1
        List<FacetBucketOutDto> prices,    // ej: "0-50", "50-100" (si haces buckets)
        Map<String, List<FacetBucketOutDto>> attributes // COLOR -> [Rojo(10), Azul(5)]
) {}
