package com.sorpresas.bellas.catalog.api.model.specifications;

import com.sorpresas.bellas.catalog.api.model.dto.request.ProductSearchInDto;
import com.sorpresas.bellas.catalog.api.model.entity.ProductRatingSummaryEntity;
import com.sorpresas.bellas.catalog.api.model.entity.ProductVariantAttributeEntity;
import com.sorpresas.bellas.catalog.api.model.entity.ProductVariantEntity;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public final class ProductVariantSpecifications {

    public static Specification<ProductVariantEntity> byFilters(ProductSearchInDto in) {
        return (root, query, cb) -> {
            query.distinct(true);

            var product = root.join("productCatalog");
            var brand = product.join("brand");
            var category = product.join("category");

            // visibility (1:1)
            var visibility = product.join("visibility", JoinType.INNER);

            List<Predicate> predicates = new ArrayList<>();

            // Solo visibles + publicados (ejemplo)
            predicates.add(cb.isTrue(visibility.get("visible")));
            predicates.add(cb.equal(product.get("status").get("code"), "PUBLISHED"));
            predicates.add(cb.equal(root.get("status").get("code"), "PUBLISHED"));

            // filtros básicos
            if (in.brandIds() != null && !in.brandIds().isEmpty()) {
                predicates.add(brand.get("id").in(in.brandIds()));
            }
            if (in.categoryIds() != null && !in.categoryIds().isEmpty()) {
                predicates.add(category.get("id").in(in.categoryIds()));
            }
            if (in.priceMin() != null) predicates.add(cb.ge(root.get("price"), in.priceMin()));
            if (in.priceMax() != null) predicates.add(cb.le(root.get("price"), in.priceMax()));

            // stock
            if (Boolean.TRUE.equals(in.inStockOnly())) {
                predicates.add(cb.isNotNull(root.get("stock")));
                predicates.add(cb.greaterThan(root.get("stock"), 0));
            }

            // rating mínimo (rating a nivel producto)
            if (in.ratingMin() != null) {
                Subquery<BigDecimal> sq = query.subquery(BigDecimal.class);
                Root<ProductRatingSummaryEntity> r = sq.from(ProductRatingSummaryEntity.class);
                sq.select(r.get("average"));
                sq.where(
                        cb.equal(r.get("productCatalog").get("id"), product.get("id")),
                        cb.isNull(r.get("productVariant")) // rating a nivel producto
                );
                predicates.add(cb.greaterThanOrEqualTo(sq, in.ratingMin()));
            }

            // atributos dinámicos con EXISTS por cada attribute code
            if (in.attributes() != null && !in.attributes().isEmpty()) {
                for (var entry : in.attributes().entrySet()) {
                    String attrCode = entry.getKey();
                    List<String> values = entry.getValue();
                    if (values == null || values.isEmpty()) continue;

                    Subquery<Long> sub = query.subquery(Long.class);
                    Root<ProductVariantAttributeEntity> va = sub.from(ProductVariantAttributeEntity.class);
                    Join<Object,Object> def = va.join("attributeDef");

                    sub.select(cb.literal(1L));
                    sub.where(
                            cb.equal(va.get("productVariant").get("id"), root.get("id")),
                            cb.equal(def.get("code"), attrCode),
                            va.get("value").in(values)
                    );
                    predicates.add(cb.exists(sub));
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
