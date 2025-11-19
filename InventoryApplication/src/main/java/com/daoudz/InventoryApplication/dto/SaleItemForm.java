package com.daoudz.InventoryApplication.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SaleItemForm {
    private Long productId;
    private int quantity;
    private Double discount;
}
