package com.sorpresas.bellas.catalog.api.service.impl;

import com.sorpresas.bellas.catalog.api.model.dto.response.FacetBucketOutDto;
import com.sorpresas.bellas.catalog.api.model.entity.*;
import com.sorpresas.bellas.catalog.api.repository.FacetQueryRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
class FacetQueryRepositoryImpl implements FacetQueryRepository {


    @PersistenceContext
    private EntityManager entityManager;


    @Override
    public List<FacetBucketOutDto> facetBrands(Specification<ProductVariantEntity> spec) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> cq = cb.createTupleQuery();


        Root<ProductVariantEntity> variant = cq.from(ProductVariantEntity.class);
        Join<ProductVariantEntity, ProductCatalogEntity> product = variant.join("productCatalog", JoinType.INNER);
        Join<ProductCatalogEntity, BrandEntity> brand = product.join("brand", JoinType.INNER);


        Predicate where = safeSpecPredicate(spec, variant, cq, cb);


        cq.multiselect(
                brand.get("id").alias("id"),
                brand.get("name").alias("label"),
                cb.countDistinct(variant.get("id")).alias("cnt")
        );
        cq.where(where);
        cq.groupBy(brand.get("id"), brand.get("name"));
        cq.orderBy(cb.desc(cb.countDistinct(variant.get("id"))));


        return entityManager.createQuery(cq)
                .setMaxResults(50)
                .getResultList()
                .stream()
                .map(t -> new FacetBucketOutDto(String.valueOf(t.get("id")), (String) t.get("label"), (Long) t.get("cnt")))
                .toList();
    }


    @Override
    public List<FacetBucketOutDto> facetCategories(Specification<ProductVariantEntity> spec) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> cq = cb.createTupleQuery();


        Root<ProductVariantEntity> variant = cq.from(ProductVariantEntity.class);
        Join<ProductVariantEntity, ProductCatalogEntity> product = variant.join("productCatalog", JoinType.INNER);
        Join<ProductCatalogEntity, CategoryEntity> category = product.join("category", JoinType.INNER);


        Predicate where = safeSpecPredicate(spec, variant, cq, cb);


        cq.multiselect(
                category.get("id").alias("id"),
                category.get("name").alias("label"),
                cb.countDistinct(variant.get("id")).alias("cnt")
        );
        cq.where(where);
        cq.groupBy(category.get("id"), category.get("name"));
        cq.orderBy(cb.desc(cb.countDistinct(variant.get("id"))));


        return entityManager.createQuery(cq)
                .setMaxResults(50)
                .getResultList()
                .stream()
                .map(t -> new FacetBucketOutDto(String.valueOf(t.get("id")), (String) t.get("label"), (Long) t.get("cnt")))
                .toList();
    }

    @Override
    public Map<String, List<FacetBucketOutDto>> facetAttributes(Specification<ProductVariantEntity> spec, Set<String> attributeCodes) {
        if (attributeCodes == null || attributeCodes.isEmpty()) {
            return Collections.emptyMap();
        }


        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> cq = cb.createTupleQuery();


        Root<ProductVariantEntity> variant = cq.from(ProductVariantEntity.class);
        Join<ProductVariantEntity, ProductVariantAttributeEntity> pva = variant.join("attributes", JoinType.INNER); // mappedBy="productVariant"
        Join<ProductVariantAttributeEntity, ProductAttributeDefEntity> def = pva.join("attributeDef", JoinType.INNER);


        Predicate where = safeSpecPredicate(spec, variant, cq, cb);
        Predicate inCodes = def.get("code").in(attributeCodes);


        cq.multiselect(
                def.get("code").alias("code"),
                pva.get("value").alias("value"),
                cb.countDistinct(variant.get("id")).alias("cnt")
        );
        cq.where(cb.and(where, inCodes));
        cq.groupBy(def.get("code"), pva.get("value"));
        cq.orderBy(cb.desc(cb.countDistinct(variant.get("id"))));


        List<Tuple> rows = entityManager.createQuery(cq)
                .setMaxResults(500)
                .getResultList();


        Map<String, List<FacetBucketOutDto>> out = new LinkedHashMap<>();
        for (Tuple t : rows) {
            String code = (String) t.get("code");
            String value = (String) t.get("value");
            Long cnt = (Long) t.get("cnt");
            out.computeIfAbsent(code, k -> new ArrayList<>())
                    .add(new FacetBucketOutDto(value, value, cnt));
        }
        return out;
    }


    private static Predicate safeSpecPredicate(
            Specification<ProductVariantEntity> spec,
            Root<ProductVariantEntity> root,
            CriteriaQuery<?> cq,
            CriteriaBuilder cb
    ) {
        if (spec == null) {
            return cb.conjunction();
        }
        Predicate p = spec.toPredicate(root, cq, cb);
        return (p == null) ? cb.conjunction() : p;
    }
}