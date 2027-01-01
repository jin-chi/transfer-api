package com.example.transfer_api.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.example.transfer_api.entity.Transfer;

public interface TransferRepository extends JpaRepository<Transfer, Long>, JpaSpecificationExecutor<Transfer> {

    @EntityGraph(attributePaths = { "fromAccount", "toAccount" })
    Optional<Transfer> findById(Long id);

    @EntityGraph(attributePaths = {"fromAccount", "toAccount"})
    Page<Transfer> findAll(Specification<Transfer> spec, Pageable pageable);
}
