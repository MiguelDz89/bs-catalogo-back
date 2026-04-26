package com.sorpresas.bellas.catalog.api.model.entity;

import jakarta.persistence.*;
import lombok.*;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.List;


@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "product_catalog", schema = "BELLASDB",
        indexes = {
                @Index(name = "idx_product_catalog_brand", columnList = "brand_id"),
                @Index(name = "idx_product_catalog_category", columnList = "category_id"),
                @Index(name = "idx_product_catalog_status", columnList = "status_id")
        })
public class ProductCatalogEntity extends AuditableEntity  {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    // DDL: VARCHAR(220) NOT NULL UNIQUE
    @Column(name = "slug", nullable = false, unique = true, length = 220)
    private String slug;

    // DDL: VARCHAR(4000)
    @Column(name = "description", length = 4000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "brand_id", nullable = false)
    private BrandEntity brand;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private CategoryEntity category;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "status_id", nullable = false)
    private StatusEntity status;

    // DDL: VARCHAR(800)
    @Column(name = "search_tags", length = 800)
    private String searchTags;

    @OneToMany(mappedBy = "productCatalog", fetch = FetchType.LAZY)
    private List<ProductVariantEntity> variants;

    @OneToOne(mappedBy = "productCatalog", fetch = FetchType.LAZY)
    private ProductCatalogVisibilityEntity visibility;
}
