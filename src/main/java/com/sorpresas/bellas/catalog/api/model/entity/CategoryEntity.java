package com.sorpresas.bellas.catalog.api.model.entity;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "CATEGORY", schema = "BELLASDB",
        indexes = {@Index(name="idx_category_parent", columnList="parent_id")})
public class CategoryEntity extends AuditableEntity  {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="parent_id")
    private CategoryEntity parent;

    @Column(name="name", nullable=false, length=120)
    private String name;

    @Column(name="slug", nullable=false, unique=true, length=140)
    private String slug;

    @Column(name="description", length=500)
    private String description;

    @Column(name="is_active", nullable=false)
    private Boolean isActive;
}
