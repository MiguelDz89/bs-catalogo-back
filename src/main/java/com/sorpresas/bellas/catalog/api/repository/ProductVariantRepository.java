package com.sorpresas.bellas.catalog.api.repository;

import com.sorpresas.bellas.catalog.api.model.entity.ProductVariantEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductVariantRepository extends JpaRepository<ProductVariantEntity, Long>,
        JpaSpecificationExecutor<ProductVariantEntity> {


    // Optional: if you want consistent fetches without N+1 when mapping cards.
// Requires proper relationship names in your entities.
    @EntityGraph(attributePaths = {
            "productCatalog",
            "productCatalog.brand",
            "productCatalog.category",
            "productCatalog.visibility"
    })
    Page<ProductVariantEntity> findAll(Specification<ProductVariantEntity> spec, Pageable pageable);
}
