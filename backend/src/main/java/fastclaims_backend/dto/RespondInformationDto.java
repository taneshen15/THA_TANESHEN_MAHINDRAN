package fastclaims_backend.dto;

import jakarta.validation.constraints.*;

public record RespondInformationDto(

    @NotNull
    @Positive
    Long claimantId,

    @NotBlank
    @Size(max = 4000)
    String response

) {}