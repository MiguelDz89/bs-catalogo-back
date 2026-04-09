package com.sorpresas.bellas.catalog.api.model.entity;

import jakarta.persistence.*;
import lombok.*;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.List;


@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "product_rating_summary", schema = "BELLASDB",
        uniqueConstraints = {
                @UniqueConstraint(name="uk_rating_product_variant", columnNames={"product_catalog_id","product_variant_id"})
        })
public class ProductRatingSummaryEntity extends AuditableEntity  {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="product_catalog_id", nullable=false)
    private ProductCatalogEntity productCatalog;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="product_variant_id")
    private ProductVariantEntity productVariant; // nullable: rating solo a nivel producto

    @Column(nullable=false, precision=3, scale=2)
    private BigDecimal average; // 0.00 - 5.00

    @Column(nullable=false)
    private Long count;
}
