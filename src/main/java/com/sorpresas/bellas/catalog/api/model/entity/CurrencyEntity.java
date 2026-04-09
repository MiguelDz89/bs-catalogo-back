package com.sorpresas.bellas.catalog.api.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;


@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "currency", schema = "BELLASDB")
public class CurrencyEntity extends AuditableEntity  {

    @Id
    @Column(name = "code", length = 3, nullable = false)
    private String code; // PEN, USD

    @Column(name = "name", length = 60, nullable = false)
    private String name;

    @Column(name = "symbol", length = 10, nullable = false)
    private String symbol;
}

