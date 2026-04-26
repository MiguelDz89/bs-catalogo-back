package com.sorpresas.bellas.catalog.api.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "status_group", schema = "BELLASDB")
public class StatusGroupEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="code", nullable=false, unique=true, length=50)
    private String code;

    @Column(name="description", nullable=false, length=200)
    private String description;

    @Column(name="is_active", nullable=false)
    private Boolean isActive;
}