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
@Table(name = "product_attribute_def", schema = "BELLASDB")
public class ProductAttributeDefEntity extends AuditableEntity  {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, unique=true, length=80)
    private String code; // COLOR, PRESENTACION

    @Column(nullable=false, length=120)
    private String label; // "Color", "Presentación"

    @Column(nullable=false)
    private Boolean facetable; // si aparece en facets

    @Column(nullable=false)
    private Boolean filterable; // si se puede filtrar

    @Column(name="is_active", nullable=false)
    private Boolean isActive;
}
