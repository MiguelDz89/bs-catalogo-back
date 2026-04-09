package com.sorpresas.bellas.catalog.api.service.impl;

import com.sorpresas.bellas.catalog.api.model.dto.request.ProductSearchInDto;
import com.sorpresas.bellas.catalog.api.model.dto.response.FacetBucketOutDto;
import com.sorpresas.bellas.catalog.api.model.dto.response.FacetsOutDto;
import com.sorpresas.bellas.catalog.api.model.dto.response.ProductSearchOutDto;
import com.sorpresas.bellas.catalog.api.model.dto.response.ProductVariantCardOutDto;
import com.sorpresas.bellas.catalog.api.model.entity.*;
import com.sorpresas.bellas.catalog.api.model.specifications.ProductVariantSpecifications;
import com.sorpresas.bellas.catalog.api.repository.*;
import com.sorpresas.bellas.catalog.api.service.ProductCatalogSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
class ProductCatalogSearchServiceImpl implements ProductCatalogSearchService {


    private final ProductVariantRepository productVariantRepository;
    private final ProductVariantAttributeRepository productVariantAttributeRepository;
    private final ProductRatingSummaryRepository productRatingSummaryRepository;
    private final ProductImageRepository productImageRepository;
    private final FacetQueryRepository facetQueryRepository;


    @Override
    @Transactional(readOnly = true)
    public ProductSearchOutDto searchV1(ProductSearchInDto in, Pageable pageable) {


        Specification<ProductVariantEntity> spec = ProductVariantSpecifications.byFilters(in);


// Page of variants
        Page<ProductVariantEntity> page = productVariantRepository.findAll(spec, pageable);
        List<ProductVariantEntity> variants = page.getContent();


        if (variants.isEmpty()) {
            return new ProductSearchOutDto(
                    List.of(),
                    page.getTotalElements(),
                    page.getNumber(),
                    page.getSize(),
                    new FacetsOutDto(List.of(), List.of(), List.of(), List.of(), Map.of())
            );
        }



// Collect ids
        List<Long> variantIds = variants.stream().map(ProductVariantEntity::getId).toList();
        List<Long> productIds = variants.stream().map(v -> v.getProductCatalog().getId()).distinct().toList();


// Rating summaries (product level)
        Map<Long, ProductRatingSummaryEntity> ratingByProductId = productRatingSummaryRepository
                .findProductLevelSummaries(productIds)
                .stream()
                .collect(Collectors.toMap(r -> r.getProductCatalog().getId(), Function.identity()));


// Attributes for these variants
        Map<Long, Map<String, String>> attrsByVariantId = productVariantAttributeRepository
                .findAllByVariantIdsWithDef(variantIds)
                .stream()
                .collect(Collectors.groupingBy(
                        pva -> pva.getProductVariant().getId(),
                        Collectors.toMap(
                                pva -> pva.getAttributeDef().getCode(),
                                ProductVariantAttributeEntity::getValue,
                                (a, b) -> a,
                                LinkedHashMap::new
                        )
                ));


// Images (variant-first, then fallback product images)
        Map<Long, List<String>> imageUrlsByVariantId = new HashMap<>();
        Map<Long, List<String>> imageUrlsByProductId = new HashMap<>();
        for (com.sorpresas.bellas.catalog.api.models.entity.ProductImageEntity img : productImageRepository.findByVariantIdsOrProductIds(variantIds, productIds)) {
            if (img.getProductVariant() != null) {
                imageUrlsByVariantId.computeIfAbsent(img.getProductVariant().getId(), k -> new ArrayList<>()).add(img.getUrl());
            } else if (img.getProductCatalog() != null) {
                imageUrlsByProductId.computeIfAbsent(img.getProductCatalog().getId(), k -> new ArrayList<>()).add(img.getUrl());
            }
        }


// Build cards
        List<ProductVariantCardOutDto> items = variants.stream().map(v -> {
            ProductCatalogEntity p = v.getProductCatalog();
            ProductCatalogVisibilityEntity vis = p.getVisibility();


            ProductRatingSummaryEntity rating = ratingByProductId.get(p.getId());
            BigDecimal avg = (rating != null) ? rating.getAverage() : BigDecimal.ZERO;
            Long cnt = (rating != null) ? rating.getCount() : 0L;


            Map<String, String> attrs = attrsByVariantId.getOrDefault(v.getId(), Map.of());


            List<String> images = imageUrlsByVariantId.get(v.getId());
            if (images == null || images.isEmpty()) {
                images = imageUrlsByProductId.getOrDefault(p.getId(), List.of());
            }


            Integer stockOut = null;
            if (vis != null && Boolean.TRUE.equals(vis.getShowStock())) {
                stockOut = v.getStock();
            }


            return new ProductVariantCardOutDto(
                    p.getId(),
                    p.getName(),
                    v.getId(),
                    v.getSku(),
                    v.getPrice(),
                    v.getCurrency(),
                    p.getBrand().getName(),
                    p.getCategory().getName(),
                    avg,
                    cnt,
                    stockOut,
                    attrs,
                    images
            );
        }).toList();


// Facets (computed over the current filtered set)
        List<FacetBucketOutDto> brandFacets = facetQueryRepository.facetBrands(spec);
        List<FacetBucketOutDto> categoryFacets = facetQueryRepository.facetCategories(spec);


// If you only want facets for attributes the UI supports, pass that whitelist.
        Set<String> attributeCodes = (in.attributes() != null) ? in.attributes().keySet() : Set.of();
        Map<String, List<FacetBucketOutDto>> attributeFacets = facetQueryRepository.facetAttributes(spec, attributeCodes);


        FacetsOutDto facets = new FacetsOutDto(
                categoryFacets,
                brandFacets,
                List.of(),
                List.of(),
                attributeFacets
        );


        return new ProductSearchOutDto(
                items,
                page.getTotalElements(),
                page.getNumber(),
                page.getSize(),
                facets
        );
    }
}










































