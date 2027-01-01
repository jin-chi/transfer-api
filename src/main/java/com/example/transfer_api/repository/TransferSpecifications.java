package com.example.transfer_api.repository;

import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.example.transfer_api.entity.Transfer;
import com.example.transfer_api.entity.TransferStatus;

public class TransferSpecifications {

    public static Specification<Transfer> hasAccountId(Long accountId) {
        return (root, query, cb) -> {
            if (accountId == null)
                return null;
            return cb.or(
                    cb.equal(root.get("fromAccount").get("id"), accountId),
                    cb.equal(root.get("toAccount").get("id"), accountId));
        };
    }

    public static Specification<Transfer> hasStatus(TransferStatus status) {
        return (root, query, cb) -> status == null ? null
                : cb.equal(root.get("status"), status);
    }

    public static Specification<Transfer> executedFromGreaterThanOrEqual(LocalDate executedFrom) {
        return (root, query, cb) -> executedFrom == null ? null
                : cb.greaterThanOrEqualTo(root.get("executedAt"), executedFrom.atStartOfDay());
    }

    public static Specification<Transfer> executedToLessThan(LocalDate executedTo) {
        return (root, query, cb) -> executedTo == null ? null
                : cb.lessThan(root.get("executedAt"), executedTo.plusDays(1).atStartOfDay());
    }

    public static Specification<Transfer> minAmountGreaterThanOrEqual(Long minAmount) {
        return (root, query, cb) -> minAmount == null ? null
                : cb.greaterThanOrEqualTo(root.get("amount"), minAmount);
    }

    public static Specification<Transfer> maxAmountLessThanOrEqual(Long maxAmount) {
        return (root, query, cb) -> maxAmount == null ? null
                : cb.lessThanOrEqualTo(root.get("amount"), maxAmount);
    }
}
