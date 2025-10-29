package com.libraryloans.dto;

public record LoanResultItem(
        Long book_id,
        boolean success,
        String message
) {}
