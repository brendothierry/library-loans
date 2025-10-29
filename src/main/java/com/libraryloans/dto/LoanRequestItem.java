package com.libraryloans.dto;


import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record LoanRequestItem(
        @NotNull Long book_id,
        @NotNull LocalDate start_date,
        @NotNull LocalDate finish_date
) {}