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
@Table(name = "product_variant_attribute", schema = "BELLASDB",
        uniqueConstraints = {
                @UniqueConstraint(name="uk_variant_attr", columnNames={"product_variant_id","attribute_def_id"})
        })
public class ProductVariantAttributeEntity extends AuditableEntity  {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="product_variant_id", nullable=false)
    private ProductVariantEntity productVariant;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="attribute_def_id", nullable=false)
    private ProductAttributeDefEntity attributeDef;

    @Column(nullable=false, length=200)
    private String value; // "Rojo", "500ml", etc.
}
