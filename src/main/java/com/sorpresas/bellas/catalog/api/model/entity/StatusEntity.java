package com.sorpresas.bellas.catalog.api.model.entity;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "STATUS", schema = "BELLASDB",
        uniqueConstraints = {
                @UniqueConstraint(name="uk_status_group_code", columnNames={"status_group_id","code"})
        })
public class StatusEntity extends AuditableEntity  {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="status_group_id", nullable=false)
    private StatusGroupEntity statusGroup;

    @Column(name="code", nullable=false, unique=true, length=50)
    private String code; // DRAFT, PUBLISHED, INACTIVE

    @Column(name="description", nullable=false, length=200)
    private String description;

    @Column(name="is_active", nullable=false)
    private Boolean isActive;
}
