package com.cinema.system.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Entity
@Table(name = "sale_snacks")
public class SaleSnack {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "sale_id", nullable = false)
    private Sale sale;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "snack_order_id", nullable = false)
    private SnackOrder snackOrder;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;
}