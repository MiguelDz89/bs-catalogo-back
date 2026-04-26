package com.sorpresas.bellas.catalog.api.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "customer", schema = "BELLASDB")
public class CustomerEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="email", nullable=false, unique=true, length=200)
    private String email;

    @Column(name="full_name", nullable=false, length=200)
    private String fullName;

    @Column(name="phone", length=40)
    private String phone;

    @Column(name="is_active", nullable=false)
    private Boolean isActive;
}