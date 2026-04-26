package com.sorpresas.bellas.catalog.api.service.impl;

import com.sorpresas.bellas.catalog.api.model.dto.request.ProductSearchInDto;
import com.sorpresas.bellas.catalog.api.model.dto.response.FacetBucketOutDto;
import com.sorpresas.bellas.catalog.api.model.dto.response.FacetsOutDto;
import com.sorpresas.bellas.catalog.api.model.dto.response.ProductSearchOutDto;
import com.sorpresas.bellas.catalog.api.model.dto.response.ProductVariantCardOutDto;
import com.sorpresas.bellas.catalog.api.model.entity.ProductCatalogEntity;
import com.sorpresas.bellas.catalog.api.model.entity.ProductCatalogVisibilityEntity;
import com.sorpresas.bellas.catalog.api.model.entity.ProductImageEntity;
import com.sorpresas.bellas.catalog.api.model.entity.ProductRatingSummaryEntity;
import com.sorpresas.bellas.catalog.api.model.entity.ProductVariantAttributeEntity;
import com.sorpresas.bellas.catalog.api.model.entity.ProductVariantEntity;
import com.sorpresas.bellas.catalog.api.model.specifications.ProductVariantSpecifications;
import com.sorpresas.bellas.catalog.api.repository.FacetQueryRepository;
import com.sorpresas.bellas.catalog.api.repository.ProductImageRepository;
import com.sorpresas.bellas.catalog.api.repository.ProductRatingSummaryRepository;
import com.sorpresas.bellas.catalog.api.repository.ProductVariantAttributeRepository;
import com.sorpresas.bellas.catalog.api.repository.ProductVariantRepository;
import com.sorpresas.bellas.catalog.api.service.ProductCatalogSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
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

        Specification<ProductVariantEntity> specification = ProductVariantSpecifications.byFilters(in);

        Page<ProductVariantEntity> page = productVariantRepository.findAll(specification, pageable);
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

        List<Long> variantIds = variants.stream()
                .map(ProductVariantEntity::getId)
                .toList();

        List<Long> productIds = variants.stream()
                .map(productVariantEntity -> productVariantEntity.getProductCatalog().getId())
                .distinct()
                .toList();

        Map<Long, ProductRatingSummaryEntity> ratingByProductId = productRatingSummaryRepository
                .findProductLevelSummaries(productIds)
                .stream()
                .collect(Collectors.toMap(
                        productRatingSummaryEntity -> productRatingSummaryEntity.getProductCatalog().getId(),
                        Function.identity()
                ));

        Map<Long, Map<String, String>> attributesByVariantId = productVariantAttributeRepository
                .findAllByVariantIdsWithDef(variantIds)
                .stream()
                .collect(Collectors.groupingBy(
                        productVariantAttributeEntity -> productVariantAttributeEntity.getProductVariant().getId(),
                        Collectors.toMap(
                                productVariantAttributeEntity -> productVariantAttributeEntity.getAttributeDef().getCode(),
                                ProductVariantAttributeEntity::getValue,
                                (existingValue, ignoredValue) -> existingValue,
                                LinkedHashMap::new
                        )
                ));

        Map<Long, List<ProductImageEntity>> imagesByVariantId = new LinkedHashMap<>();
        Map<Long, List<ProductImageEntity>> imagesByProductId = new LinkedHashMap<>();

        for (ProductImageEntity productImageEntity : productImageRepository.findByVariantIdsOrProductIds(variantIds, productIds)) {
            if (productImageEntity.getProductVariant() != null) {
                imagesByVariantId
                        .computeIfAbsent(productImageEntity.getProductVariant().getId(), key -> new ArrayList<>())
                        .add(productImageEntity);
            } else if (productImageEntity.getProductCatalog() != null) {
                imagesByProductId
                        .computeIfAbsent(productImageEntity.getProductCatalog().getId(), key -> new ArrayList<>())
                        .add(productImageEntity);
            }
        }

        imagesByVariantId.values().forEach(this::sortImages);
        imagesByProductId.values().forEach(this::sortImages);

        List<ProductVariantCardOutDto> items = variants.stream()
                .map(productVariantEntity -> buildCard(
                        productVariantEntity,
                        ratingByProductId,
                        attributesByVariantId,
                        imagesByVariantId,
                        imagesByProductId
                ))
                .toList();

        List<FacetBucketOutDto> brandFacets = facetQueryRepository.facetBrands(specification);
        List<FacetBucketOutDto> categoryFacets = facetQueryRepository.facetCategories(specification);

        Set<String> attributeCodes = new LinkedHashSet<>();
        if (in != null && in.attributes() != null) {
            attributeCodes.addAll(in.attributes().keySet());
        }
        attributesByVariantId.values().forEach(attributeMap -> attributeCodes.addAll(attributeMap.keySet()));

        Map<String, List<FacetBucketOutDto>> attributeFacets = facetQueryRepository
                .facetAttributes(specification, attributeCodes);

        FacetsOutDto facetsOutDto = new FacetsOutDto(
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
                facetsOutDto
        );
    }

    private ProductVariantCardOutDto buildCard(
            ProductVariantEntity productVariantEntity,
            Map<Long, ProductRatingSummaryEntity> ratingByProductId,
            Map<Long, Map<String, String>> attributesByVariantId,
            Map<Long, List<ProductImageEntity>> imagesByVariantId,
            Map<Long, List<ProductImageEntity>> imagesByProductId
    ) {
        ProductCatalogEntity productCatalogEntity = productVariantEntity.getProductCatalog();
        ProductCatalogVisibilityEntity productCatalogVisibilityEntity = productCatalogEntity.getVisibility();

        ProductRatingSummaryEntity productRatingSummaryEntity = ratingByProductId.get(productCatalogEntity.getId());
        BigDecimal ratingAverage = productRatingSummaryEntity != null
                ? productRatingSummaryEntity.getAverage()
                : BigDecimal.ZERO;
        Long ratingCount = productRatingSummaryEntity != null
                ? productRatingSummaryEntity.getCount()
                : 0L;

        Map<String, String> attributes = attributesByVariantId.getOrDefault(
                productVariantEntity.getId(),
                Map.of()
        );

        List<ProductImageEntity> images = imagesByVariantId.get(productVariantEntity.getId());
        if (images == null || images.isEmpty()) {
            images = imagesByProductId.getOrDefault(productCatalogEntity.getId(), List.of());
        }

        List<String> imageUrls = images.stream()
                .map(ProductImageEntity::getUrl)
                .toList();

        String primaryImageUrl = imageUrls.isEmpty() ? null : imageUrls.get(0);

        Integer stock = null;
        if (productCatalogVisibilityEntity != null && Boolean.TRUE.equals(productCatalogVisibilityEntity.getShowStock())) {
            stock = productVariantEntity.getStock();
        }

        Boolean inStock = productVariantEntity.getStock() != null
                ? productVariantEntity.getStock() > 0
                : null;

        return ProductVariantCardOutDto.builder()
                .productId(productCatalogEntity.getId())
                .productName(productCatalogEntity.getName())
                .productSlug(productCatalogEntity.getSlug())
                .productDescription(productCatalogEntity.getDescription())
                .variantId(productVariantEntity.getId())
                .sku(productVariantEntity.getSku())
                .price(productVariantEntity.getPrice())
                .currencyCode(productVariantEntity.getCurrency().getCode())
                .brandId(productCatalogEntity.getBrand().getId())
                .brandName(productCatalogEntity.getBrand().getName())
                .categoryId(productCatalogEntity.getCategory().getId())
                .categoryName(productCatalogEntity.getCategory().getName())
                .ratingAverage(ratingAverage)
                .ratingCount(ratingCount)
                .stock(stock)
                .inStock(inStock)
                .primaryImageUrl(primaryImageUrl)
                .imageUrls(imageUrls)
                .attributes(attributes)
                .build();
    }

    private void sortImages(List<ProductImageEntity> images) {
        images.sort(
                Comparator
                        .comparing(
                                (ProductImageEntity productImageEntity) -> Boolean.TRUE.equals(productImageEntity.getIsPrimary())
                        )
                        .reversed()
                        .thenComparing(ProductImageEntity::getDisplayOrder)
                        .thenComparing(ProductImageEntity::getId)
        );
    }
}