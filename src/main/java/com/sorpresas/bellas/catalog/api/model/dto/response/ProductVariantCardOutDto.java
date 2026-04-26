package com.sorpresas.bellas.catalog.api.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductVariantCardOutDto {

    private Long productId;
    private String productName;
    private String productSlug;
    private String productDescription;

    private Long variantId;
    private String sku;

    private BigDecimal price;
    private String currencyCode;

    private Long brandId;
    private String brandName;

    private Long categoryId;
    private String categoryName;

    private BigDecimal ratingAverage;
    private Long ratingCount;

    private Integer stock;
    private Boolean inStock;

    private String primaryImageUrl;
    private List<String> imageUrls;

    /**
     * Ejemplo:
     * {
     *   "COLOR": "Rojo",
     *   "PRESENTACION": "Caja"
     * }
     */
    private Map<String, String> attributes;
}