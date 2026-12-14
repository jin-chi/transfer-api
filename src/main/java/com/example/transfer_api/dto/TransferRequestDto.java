package com.example.transfer_api.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record TransferRequestDto(

        @NotNull(message = "必須の指定項目です")
        Long fromAccountId,

        @NotNull(message = "必須の指定項目です")
        Long toAccountId,

        @NotNull(message = "必須の指定項目です")
        @Min(value = 1, message = "1以上の値を指定してください")
        Long amount)
{

        @AssertTrue(message = "送金元と送金先に同じ口座を指定できません")
        public boolean isDifferentAccount() {
            if (fromAccountId == null || toAccountId == null) return true;
            return !fromAccountId.equals(toAccountId);
        }
}
