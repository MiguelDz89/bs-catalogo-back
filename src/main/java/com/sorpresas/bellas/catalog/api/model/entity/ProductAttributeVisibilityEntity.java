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
@Table(name = "product_attribute_visibility", schema = "BELLASDB",
        uniqueConstraints = {
                @UniqueConstraint(name="uk_product_attr_vis", columnNames={"product_catalog_id","attribute_def_id"})
        })
public class ProductAttributeVisibilityEntity extends AuditableEntity  {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="product_catalog_id", nullable=false)
    private ProductCatalogEntity productCatalog;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="attribute_def_id", nullable=false)
    private ProductAttributeDefEntity attributeDef;

    @Column(nullable=false)
    private Boolean visible; // si se muestra en la ficha/listado

    @Column(nullable=false)
    private Integer displayOrder;
}
