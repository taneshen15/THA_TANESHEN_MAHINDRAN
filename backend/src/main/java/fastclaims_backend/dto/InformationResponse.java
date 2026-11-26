package fastclaims_backend.dto;

import fastclaims_backend.entity.InformationRequest;
import fastclaims_backend.enums.InformationRequestStatus;

import java.time.LocalDateTime;

public record InformationResponse(

    Long id,
    Long claimId,
    String question,
    String response,
    InformationRequestStatus status,
    LocalDateTime requestedAt,
    LocalDateTime respondedAt

) {

    public static InformationResponse from(
            InformationRequest request) {

        return new InformationResponse(
            request.getId(),
            request.getClaim().getId(),
            request.getQuestion(),
            request.getResponse(),
            request.getStatus(),
            request.getRequestedAt(),
            request.getRespondedAt()
        );
    }
}