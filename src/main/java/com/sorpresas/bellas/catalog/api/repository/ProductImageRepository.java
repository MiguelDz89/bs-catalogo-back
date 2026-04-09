package com.sorpresas.bellas.catalog.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductImageRepository extends JpaRepository<com.sorpresas.bellas.catalog.api.models.entity.ProductImageEntity, Long> {


    @Query("""
    select img
    from ProductImageEntity img
    where (img.productVariant is not null and img.productVariant.id in :variantIds)
    or (img.productCatalog is not null and img.productCatalog.id in :productIds)
    """)
    List<com.sorpresas.bellas.catalog.api.models.entity.ProductImageEntity> findByVariantIdsOrProductIds(
            @Param("variantIds") List<Long> variantIds,
            @Param("productIds") List<Long> productIds
    );
}
