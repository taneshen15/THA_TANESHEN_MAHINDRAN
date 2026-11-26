package fastclaims_backend.dto;

import jakarta.validation.constraints.*;

public record RequestInformationDto(

    @NotNull
    @Positive
    Long officerId,

    @NotBlank
    @Size(max = 2000)
    String question

) {}