package com.sorpresas.bellas.catalog.api.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "customer_address", schema = "BELLASDB",
        indexes = {@Index(name="idx_addr_customer", columnList="customer_id")})
public class CustomerAddressEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="customer_id", nullable=false)
    private CustomerEntity customer;

    @Column(name="label", length=80)
    private String label;

    @Column(name="country", nullable=false, length=80)
    private String country;

    @Column(name="department", length=80)
    private String department;

    @Column(name="province", length=80)
    private String province;

    @Column(name="district", length=80)
    private String district;

    @Column(name="address1", nullable=false, length=200)
    private String address1;

    @Column(name="address2", length=200)
    private String address2;

    @Column(name="reference", length=200)
    private String reference;

    @Column(name="postal_code", length=20)
    private String postalCode;

    @Column(name="is_default", nullable=false)
    private Boolean isDefault;
}