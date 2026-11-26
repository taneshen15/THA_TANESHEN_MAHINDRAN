package fastclaims_backend.dto;

import fastclaims_backend.enums.ClaimStatus;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record UpdateClaimStatusRequest(

    @NotNull
    @Positive
    Long officerId,

    @NotNull
    ClaimStatus status,

    @Size(max = 2000)
    String assessmentNotes,

    @DecimalMin("0.00")
    @Digits(integer = 13, fraction = 2)
    BigDecimal estimatedLiability,

    @DecimalMin("0.00")
    @Digits(integer = 13, fraction = 2)
    BigDecimal settlementAmount,

    @Size(max = 2000)
    String decisionReason

) {}