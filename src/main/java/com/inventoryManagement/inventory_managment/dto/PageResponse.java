package com.inventoryManagement.inventory_managment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PageResponse<T> {

    private List<T> items;

    private int currentPage;

    private int totalPages;

    private long totalElements;

    private boolean first;

    private boolean last;
}