package com.libraryloans.dto;

import java.util.List;

public record LoanResult(
        String requestId,
        List<LoanResultItem> results
) {}
