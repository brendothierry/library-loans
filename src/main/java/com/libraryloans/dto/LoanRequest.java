package com.libraryloans.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;

public record LoanRequest(
        @NotNull String requestId,
        @NotNull List<LoanRequestItem> loans
) {}