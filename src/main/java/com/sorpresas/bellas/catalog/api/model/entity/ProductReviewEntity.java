package com.sorpresas.bellas.catalog.api.model.entity;

import com.sorpresas.bellas.catalog.api.model.entity.ProductCatalogEntity;
import com.sorpresas.bellas.catalog.api.model.entity.ProductVariantEntity;
import com.sorpresas.bellas.catalog.api.model.entity.StatusEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;


@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "product_review", schema = "BELLASDB",
        indexes = {
                @Index(name = "idx_review_product", columnList = "product_catalog_id, created_at"),
                @Index(name = "idx_review_variant", columnList = "product_variant_id, created_at")
        })
public class ProductReviewEntity extends AuditableEntity  {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // NOT NULL
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_catalog_id", nullable = false)
    private ProductCatalogEntity productCatalog;

    // NULLABLE (ON DELETE SET NULL en DB)
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "product_variant_id")
    private ProductVariantEntity productVariant;

    // Sin FK por ahora (si luego agregas customer, lo cambias a @ManyToOne)
    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "rating", nullable = false)
    private Integer rating;

    @Column(name = "title", length = 200)
    private String title;

    @Column(name = "comment", length = 2000)
    private String comment;

    // NOT NULL
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "status_id", nullable = false)
    private StatusEntity status;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    void onCreate() {
        OffsetDateTime now = OffsetDateTime.now();
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
