package com.sorpresas.bellas.catalog.api.model.entity;



import jakarta.persistence.*;
import lombok.*;


@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "product_image", schema = "BELLASDB",
        indexes = {
                @Index(name = "idx_img_catalog", columnList = "product_catalog_id, display_order"),
                @Index(name = "idx_img_variant", columnList = "product_variant_id, display_order")
        })

public class ProductImageEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_catalog_id")
    private ProductCatalogEntity productCatalog;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_variant_id")
    private ProductVariantEntity productVariant;

    @Column(name = "url", nullable = false, columnDefinition = "text")
    private String url;

    @Column(name = "alt_text", length = 200)
    private String altText;

    @Builder.Default
    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 0;

    @Builder.Default
    @Column(name = "is_primary", nullable = false)
    private Boolean isPrimary = false;
}
