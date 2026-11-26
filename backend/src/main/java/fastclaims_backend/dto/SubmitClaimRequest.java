package fastclaims_backend.dto;

import fastclaims_backend.enums.ClaimType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SubmitClaimRequest(

    @NotNull
    @Positive
    Long claimantId,

    @NotNull
    ClaimType type,

    @NotNull
    @PastOrPresent
    LocalDate incidentDate,

    @NotBlank
    @Size(max = 2000)
    String description,

    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 13, fraction = 2)
    BigDecimal claimedAmount

) {}