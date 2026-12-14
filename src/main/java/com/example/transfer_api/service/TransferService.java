package com.example.transfer_api.service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.transfer_api.dto.TransferRequestDto;
import com.example.transfer_api.dto.TransferResponseDto;
import com.example.transfer_api.entity.Account;
import com.example.transfer_api.entity.Transfer;
import com.example.transfer_api.entity.TransferStatus;
import com.example.transfer_api.exception.AccountNotFoundException;
import com.example.transfer_api.exception.InsufficientBalanceException;
import com.example.transfer_api.exception.TransferNotFoundException;
import com.example.transfer_api.repository.AccountRepository;
import com.example.transfer_api.repository.TransferRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TransferService {

    private final TransferRepository transferRepository;
    private final AccountRepository accountRepository;

    public TransferResponseDto getTransfer(Long id) {
        Transfer transfer = transferRepository.findById(id)
                .orElseThrow(() -> new TransferNotFoundException("指定された送金履歴が見つかりませんでした"));
        return TransferResponseDto.from(transfer);
    }

    @Transactional(noRollbackFor = InsufficientBalanceException.class)
    public TransferResponseDto registerTransfer(TransferRequestDto req) {

        Long fromAccountId = req.fromAccountId();
        Long toAccountId = req.toAccountId();

        Long firstAccountId = fromAccountId > toAccountId ? toAccountId : fromAccountId;
        Long secondAccountId = fromAccountId > toAccountId ? fromAccountId : toAccountId;

        Account firstAccount = accountRepository.findByIdForUpdate(firstAccountId)
                .orElseThrow(() -> new AccountNotFoundException("指定された口座が見つかりませんでした"));
        Account secondAccount = accountRepository.findByIdForUpdate(secondAccountId)
                .orElseThrow(() -> new AccountNotFoundException("指定された口座が見つかりませんでした"));

        Account fromAccount = firstAccount.getId().equals(fromAccountId) ? firstAccount : secondAccount;
        Account toAccount = firstAccount.getId().equals(toAccountId) ? firstAccount : secondAccount;

        if (fromAccount.getBalance() - req.amount() < 0) {
            transferRepository.save(Transfer.builder()
                    .fromAccount(fromAccount)
                    .toAccount(toAccount)
                    .amount(req.amount())
                    .status(TransferStatus.FAILED)
                    .executedAt(LocalDateTime.now().truncatedTo(ChronoUnit.MICROS))
                    .failureReason("残高不足")
                    .build());
            throw new InsufficientBalanceException("残高が不足しています");
        }

        fromAccount.setBalance(fromAccount.getBalance() - req.amount());
        toAccount.setBalance(toAccount.getBalance() + req.amount());

        Transfer transfer = transferRepository.save(Transfer.builder()
                .fromAccount(fromAccount)
                .toAccount(toAccount)
                .amount(req.amount())
                .status(TransferStatus.COMPLETED)
                .executedAt(LocalDateTime.now().truncatedTo(ChronoUnit.MICROS))
                .build());

        return TransferResponseDto.from(transfer);
    }
}
