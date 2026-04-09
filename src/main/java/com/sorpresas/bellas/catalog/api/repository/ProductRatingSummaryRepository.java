package com.sorpresas.bellas.catalog.api.repository;

import com.sorpresas.bellas.catalog.api.model.entity.ProductRatingSummaryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRatingSummaryRepository extends JpaRepository<ProductRatingSummaryEntity, Long> {


    // Rating a nivel producto (productVariant IS NULL)
    @Query("""
    select prs
    from ProductRatingSummaryEntity prs
    where prs.productCatalog.id in :productIds
    and prs.productVariant is null
    """)
    List<ProductRatingSummaryEntity> findProductLevelSummaries(@Param("productIds") List<Long> productIds);
}
