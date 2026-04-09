package com.sorpresas.bellas.catalog.api.repository;

import com.sorpresas.bellas.catalog.api.model.entity.ProductVariantAttributeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductVariantAttributeRepository extends JpaRepository<ProductVariantAttributeEntity, Long> {


    @Query("""
    select pva
    from ProductVariantAttributeEntity pva
    join fetch pva.attributeDef ad
    where pva.productVariant.id in :variantIds
    """)
    List<ProductVariantAttributeEntity> findAllByVariantIdsWithDef(@Param("variantIds") List<Long> variantIds);
}
