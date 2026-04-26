package com.sorpresas.bellas.catalog.api.model.entity;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "BRAND", schema = "BELLASDB")
public class BrandEntity extends AuditableEntity  {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, unique=true, length=100)
    private String name;

    @Column(name="slug", nullable=false, unique=true, length=140)
    private String slug;

    @Column(name="description", length=500)
    private String description;

    @Column(name="is_active", nullable=false)
    private Boolean isActive;
}
