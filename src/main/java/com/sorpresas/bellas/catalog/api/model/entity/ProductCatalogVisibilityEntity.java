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
@Table(name = "product_catalog_visibility", schema = "BELLASDB")
public class ProductCatalogVisibilityEntity extends AuditableEntity  {


    @Id
    @Column(name="product_catalog_id")
    private Long productCatalogId;

    @OneToOne(fetch=FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name="product_catalog_id")
    private ProductCatalogEntity productCatalog;

    @Column(name="visible", nullable=false)
    private Boolean visible;

    @Column(name="display_order", nullable=false)
    private Integer displayOrder;// para ordenar en listados

    @Column(name="show_stock", nullable=false)
    private Boolean showStock;// si el stock se mostrará al cliente

}

