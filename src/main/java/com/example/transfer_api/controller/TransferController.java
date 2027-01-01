package com.example.transfer_api.controller;

import java.net.URI;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.transfer_api.dto.PageResponse;
import com.example.transfer_api.dto.TransferRequestDto;
import com.example.transfer_api.dto.TransferResponseDto;
import com.example.transfer_api.dto.TransferSearchRequest;
import com.example.transfer_api.service.TransferService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/transfers")
@RequiredArgsConstructor
public class TransferController {

    private final TransferService transferService;

    @GetMapping
    public ResponseEntity<PageResponse<TransferResponseDto>> searchTransfers(
            @ModelAttribute @Valid TransferSearchRequest req,
            @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(transferService.searchTransfers(req, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransferResponseDto> getTransfer(@PathVariable Long id) {
        return ResponseEntity.ok(transferService.getTransfer(id));
    }

    @PostMapping
    public ResponseEntity<TransferResponseDto> transfer(@RequestBody @Valid TransferRequestDto req) {
        TransferResponseDto res = transferService.registerTransfer(req);
        return ResponseEntity.created(URI.create("/transfers/" + res.id())).body(res);
    }
}
