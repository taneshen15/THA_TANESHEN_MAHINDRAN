package fastclaims_backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AssignClaimRequest(

    @NotNull
    @Positive
    Long officerId

) {}