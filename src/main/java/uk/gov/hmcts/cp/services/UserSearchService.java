package uk.gov.hmcts.cp.services;

import io.opentelemetry.api.internal.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import uk.gov.hmcts.cp.entities.output.User;
import uk.gov.hmcts.cp.entities.output.Users;
import uk.gov.hmcts.cp.openapi.model.AuditReportRequest.SearchCriteriaEnum;
import uk.gov.hmcts.cp.openapi.model.SelectedAuditUsers;
import uk.gov.hmcts.cp.properties.ServiceProperties;
import uk.gov.hmcts.cp.utility.RecordUtils;

import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.IntStream;

@Component
public record UserSearchService(
        RestClient restClient,
        ServiceProperties settings
) {
    private static final int MIN_SELECTED_USERS = 2;
    private static final int MAX_SELECTED_USERS = 50;
    private static final int EMAIL_LOOKUP_BATCH_SIZE = 10;
    private static final Pattern EMAIL = Pattern.compile("[^\\s,@]+@[^\\s,@]+");

    public String resolveSelectedUserIds(final SelectedAuditUsers selected, final String singleEmail, final Boolean allUsers,
                                         final SearchCriteriaEnum criteria) {
        return selected == null ? null : resolveSelectedAccounts(selected, singleEmail, allUsers, criteria);
    }

    private String resolveSelectedAccounts(final SelectedAuditUsers selected, final String singleEmail,
                                           final Boolean allUsers, final SearchCriteriaEnum criteria) {
        final List<String> emails = selected.getUserEmails();
        if (singleEmail != null || !Boolean.FALSE.equals(allUsers) || criteria == null
                || criteria == SearchCriteriaEnum.ALL_ACTIVITY || emails == null || emails.size() > MAX_SELECTED_USERS) {
            throw new IllegalArgumentException("Invalid selected-user scope");
        }
        final List<String> names = emails.stream().map(UserSearchService::normaliseEmail).distinct().toList();
        if (names.size() < MIN_SELECTED_USERS) {
            throw new IllegalArgumentException("Select at least two distinct users");
        }
        final List<String> ids = IntStream.iterate(0, index -> index < names.size(),
                        index -> index + EMAIL_LOOKUP_BATCH_SIZE)
                .mapToObj(index -> names.subList(index, Math.min(index + EMAIL_LOOKUP_BATCH_SIZE, names.size())))
                .flatMap(batch -> {
                    final List<User> results = getUsersByEmails(String.join(",", batch));
                    return batch.stream().map(name -> exactUserId(results, name));
                }).distinct().toList();
        if (ids.size() < MIN_SELECTED_USERS) {
            throw new IllegalArgumentException("Selected emails must identify at least two distinct accounts");
        }
        return String.join(",", ids);
    }

    private static String normaliseEmail(final String value) {
        if (value == null || value.length() > 254 || !EMAIL.matcher(value.strip()).matches()) {
            throw new IllegalArgumentException("Invalid selected user email");
        }
        return value.strip().toLowerCase(Locale.ROOT);
    }

    private static String exactUserId(final List<User> results, final String name) {
        final List<String> matching = results.stream()
                .filter(user -> user.email() != null && name.equalsIgnoreCase(user.email().strip()))
                .map(User::userId)
                .distinct().toList();
        if (matching.size() != 1 || matching.getFirst() == null) {
            throw new IllegalArgumentException("A selected user did not resolve to exactly one account");
        }
        final String raw = matching.getFirst();
        final String canonical = UUID.fromString(raw).toString();
        if (!canonical.equalsIgnoreCase(raw)) {
            throw new IllegalArgumentException("Selected account has an invalid UUID");
        }
        return canonical;
    }

    public List<User> getUsersByIds(final String userIds) {
        return getUsers("userIds", userIds);
    }

    public List<User> getUsersByEmails(final String emails) {
        return getUsers("emails", emails);
    }

    private List<User> getUsers(final String filter, final String value) {

        return StringUtils.isNullOrEmpty(value) ?
                List.of() :
                RecordUtils.getRecords(
                        restClient, settings.users(), filter, value, Users.class
                ).users();
    }
}
