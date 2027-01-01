package com.example.transfer_api.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import com.example.transfer_api.entity.TransferStatus;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;

public record TransferSearchRequest(

        Long accountId,

        TransferStatus status,

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate executedFrom,

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate executedTo,

        @Min(value = 1, message = "1以上の値を指定してください")
        Long minAmount,

        @Min(value = 1, message = "1以上の値を指定してください")
        Long maxAmount
) {
        @AssertTrue(message = "executedTo は executedFrom 以降の日付を指定してください")
        private boolean isValidDateRange() {
            if (executedFrom == null || executedTo == null) return true;
            return !executedTo.isBefore(executedFrom);
        }

        @AssertTrue(message = "maxAmount は minAmount 以上を指定してください")
        private boolean isValidAmountRange() {
            if (maxAmount == null || minAmount == null) return true;
            return minAmount <= maxAmount;
        }
}
