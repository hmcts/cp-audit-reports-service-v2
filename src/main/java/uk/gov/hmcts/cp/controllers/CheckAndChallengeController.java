package uk.gov.hmcts.cp.controllers;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import uk.gov.hmcts.cp.openapi.api.CheckAndChallengeApi;

import java.time.LocalDate;

@Slf4j
@RestController
public class CheckAndChallengeController implements CheckAndChallengeApi {

    /**
     * Validates query parameters for Check and Challenge user grants requests filtered by date range and action.
     *
     * @param startDate inclusive start date of the requested range
     * @param endDate inclusive end date of the requested range; must not precede startDate
     * @param accessElement non-blank access element identifier
     * @param action non-blank requested action
     * @return 200 OK if parameters are valid, or 400 Bad Request if invalid
     */
    @Override
    public ResponseEntity<Void> getUserGrantsByDatesAndAction(
            final LocalDate startDate,
            final LocalDate endDate,
            final String accessElement,
            final String action) {

        log.info("getUserGrantsByDatesAndAction");

        if (startDate == null || endDate == null || startDate.isAfter(endDate)) {
            return ResponseEntity.badRequest().build();
        }

        if (accessElement == null || accessElement.isBlank() || action == null || action.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok().build();
    }
}