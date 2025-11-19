package com.daoudz.InventoryApplication.entity.sale;

import com.daoudz.InventoryApplication.entity.user.User;
import com.daoudz.InventoryApplication.enums.SaleStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sales")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"saleItems", "user"})
public class Sale {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime saleDate;

    private BigDecimal totalAmount;

    @Column(name = "customer_name")
    private String customerName;

    @Enumerated(EnumType.STRING)
    private SaleStatus status = SaleStatus.PAID;

    @Column(nullable = false)
    private BigDecimal globalDiscount = BigDecimal.ZERO;


    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @OneToMany(mappedBy = "sale", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SaleItem> saleItems = new ArrayList<>();
}
