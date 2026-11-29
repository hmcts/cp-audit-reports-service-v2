package uk.gov.hmcts.cp.entities.input;

import io.opentelemetry.api.internal.StringUtils;
import uk.gov.hmcts.cp.utility.HearingId;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.stream.Stream;

public record ReportRequest(
        String auditUserId,
        String auditUserEmail,
        String auditReportReference,
        String startDate,
        String endDate,
        boolean allUsers,
        String userId,
        String userEmail,
        String searchCriteria,
        String caseId,
        String caseUrn,
        String materialIds,
        String hearingId,
        @JsonInclude(JsonInclude.Include.NON_NULL) String selectedUserIds
) {

    public ReportRequest {

        if (Stream.of(auditUserId, auditUserEmail, auditReportReference, startDate, endDate).
                anyMatch(StringUtils::isNullOrEmpty) ||
                !allUsers && selectedUserIds == null && StringUtils.isNullOrEmpty(userEmail) ||
                selectedUserIds != null && (allUsers || userEmail != null || userId != null ||
                        selectedUserIds.isBlank() || "ALL_ACTIVITY".equals(searchCriteria)) ||
                switch (searchCriteria) {
                    case "CASE" -> StringUtils.isNullOrEmpty(caseUrn);
                    case "MATERIAL" -> StringUtils.isNullOrEmpty(materialIds);
                    case "HEARING" -> !HearingId.isValid(hearingId);
                    case "ALL_ACTIVITY" -> allUsers;
                    default -> true;
        }) {
            throw new IllegalArgumentException();
        }
    }
}
