package com.daoudz.InventoryApplication.dto;

import com.daoudz.InventoryApplication.enums.SaleStatus;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class SaleForm {
    private String customerName;
    private List<SaleItemForm> items;
    private Double discount;
    private SaleStatus saleStatus;
}
