package com.sorpresas.bellas.catalog.api.model.entity;
import jakarta.persistence.*;
import lombok.*;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;


@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "product_variant", schema = "BELLASDB",indexes = {
        @Index(name="idx_variant_product", columnList="product_catalog_id"),
        @Index(name="idx_variant_price", columnList="price")
})
public class ProductVariantEntity extends AuditableEntity  {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="product_catalog_id", nullable=false)
    private ProductCatalogEntity productCatalog;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="status_id", nullable=false)
    private StatusEntity status;

    @Column(name = "sku", nullable = false, unique = true, length = 80)
    private String sku;

    @Column(name = "price", nullable = false, precision = 18, scale = 2)
    private BigDecimal price;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "currency_code", nullable = false, referencedColumnName = "code")
    private CurrencyEntity currency;

    @Column(name = "stock")
    private Integer stock;
}
