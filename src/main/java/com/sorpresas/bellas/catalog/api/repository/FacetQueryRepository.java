package com.sorpresas.bellas.catalog.api.repository;

import com.sorpresas.bellas.catalog.api.model.dto.response.FacetBucketOutDto;
import com.sorpresas.bellas.catalog.api.model.entity.ProductVariantEntity;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface FacetQueryRepository {
    List<FacetBucketOutDto> facetBrands(Specification<ProductVariantEntity> spec);
    List<FacetBucketOutDto> facetCategories(Specification<ProductVariantEntity> spec);
    Map<String, List<FacetBucketOutDto>> facetAttributes(Specification<ProductVariantEntity> spec, Set<String> attributeCodes);
}
