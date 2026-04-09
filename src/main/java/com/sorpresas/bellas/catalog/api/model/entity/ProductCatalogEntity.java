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
@Table(name = "product_catalog", schema = "BELLASDB")
public class ProductCatalogEntity extends AuditableEntity  {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, length=200)
    private String name;

    @Column(length=2000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="brand_id", nullable=false)
    private BrandEntity brand;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="category_id", nullable=false)
    private CategoryEntity category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="status_id", nullable=false)
    private StatusEntity status;

    // Para buscador
    @Column(length=500)
    private String searchTags; // opcional

    @OneToMany(mappedBy="productCatalog", fetch = FetchType.LAZY)
    private List<ProductVariantEntity> variants;
}
