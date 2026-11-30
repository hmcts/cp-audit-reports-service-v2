package uk.gov.hmcts.cp.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.hmcts.cp.entities.output.User;
import uk.gov.hmcts.cp.entities.output.Users;
import uk.gov.hmcts.cp.openapi.model.AuditReportRequest.SearchCriteriaEnum;
import uk.gov.hmcts.cp.openapi.model.SelectedAuditUsers;
import uk.gov.hmcts.cp.properties.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static uk.gov.hmcts.cp.properties.CloudType.AZURE;
import static uk.gov.hmcts.cp.properties.TokenType.TEST;

@ExtendWith(MockitoExtension.class)
class UserSearchServiceTest extends SearchServiceTestBase<UserSearchService> {
    private static final String FIRST = "00000000-0000-4000-8000-000000000001";
    private static final String SECOND = "00000000-0000-4000-8000-000000000002";
    private static final SelectedAuditUsers SELECTION = new SelectedAuditUsers()
            .userEmails(List.of("First@example.org", "second@example.org", "first@example.org"));

    Users users = new Users(List.of(
            new User("userId1", "firstName1", "lastName1", "email1"),
            new User("userId2", "firstName2", "lastName2", "email2")
    ));

    @Override
    UserSearchService createSearchService() {
        return new UserSearchService(restClient, new ServiceProperties(
                "", "", new AzureProperties(List.of("test"), TEST, AZURE, null, null, null, 4, 10, null, false),
                new ClientProperties("path", new MediaProperties("application", "json")), null, null));
    }

    @Test
    void test_getUsersByIds() {

        setUpStubs();

        // Given
        when(responseSpec.body(Users.class)).thenReturn(users);

        // When
        var result = underTest.getUsersByIds("userId1,userId2");

        // Then
        assertTrue(calledUris.contains("path?userIds=userId1,userId2"));
        assertSame(users.users(), result);
    }

    @Test
    void test_getUsersByEmails() {

        setUpStubs();

        // Given
        when(responseSpec.body(Users.class)).thenReturn(users);

        // When
        var result = underTest.getUsersByEmails("email1,email2");

        // Then
        assertTrue(calledUris.contains("path?emails=email1,email2"));
        assertSame(users.users(), result);
    }

    @Test
    void resolvesTwoExactSelectedAccountsAndIgnoresUnrequestedMatches() {
        setUpStubs();
        when(responseSpec.body(Users.class)).thenReturn(new Users(List.of(
                new User(FIRST, "First", "Fixture", "FIRST@example.org"),
                new User(SECOND, "Second", "Fixture", "second@example.org"),
                new User("unmatched", "Other", "Fixture", "third@example.org"))));

        assertEquals(FIRST + "," + SECOND,
                underTest.resolveSelectedUserIds(SELECTION, null, false, SearchCriteriaEnum.CASE));
        assertTrue(calledUris.contains("path?emails=first@example.org,second@example.org"));
    }

    @Test
    void failsClosedForUnresolvedOrAmbiguousAccounts() {
        setUpStubs();
        when(responseSpec.body(Users.class)).thenReturn(
                new Users(List.of(new User(FIRST, "First", "Fixture", "first@example.org"))),
                new Users(List.of(
                        new User(FIRST, "First", "Fixture", "first@example.org"),
                        new User(SECOND, "Second", "Fixture", "first@example.org"))));

        assertThrows(IllegalArgumentException.class,
                () -> underTest.resolveSelectedUserIds(SELECTION, null, false, SearchCriteriaEnum.HEARING));
        assertThrows(IllegalArgumentException.class,
                () -> underTest.resolveSelectedUserIds(SELECTION, null, false, SearchCriteriaEnum.MATERIAL));
    }

    @Test
    void legacyRequestSkipsSelectedLookupAndConflictingScopesAreRejected() {
        assertNull(underTest.resolveSelectedUserIds(null, null, true, SearchCriteriaEnum.CASE));
        assertThrows(IllegalArgumentException.class,
                () -> underTest.resolveSelectedUserIds(SELECTION, null, true, SearchCriteriaEnum.CASE));
        assertThrows(IllegalArgumentException.class,
                () -> underTest.resolveSelectedUserIds(SELECTION, "other@example.org", false, SearchCriteriaEnum.CASE));
        assertThrows(IllegalArgumentException.class,
                () -> underTest.resolveSelectedUserIds(SELECTION, null, false, SearchCriteriaEnum.ALL_ACTIVITY));
        assertThrows(IllegalArgumentException.class,
                () -> underTest.resolveSelectedUserIds(new SelectedAuditUsers(), null, false, SearchCriteriaEnum.CASE));
        verifyNoInteractions(restClient);
    }

    @Test
    void rest_client_not_called_for_null_getUsersByIds_list() {

        // When
        underTest.getUsersByIds(null);

        // Then
        verify(restClient, never()).get();
    }

    @Test
    void rest_client_not_called_for_empty_getUsersByIds_list() {

        // When
        underTest.getUsersByIds("");

        // Then
        verify(restClient, never()).get();
    }

    @Test
    void rest_client_not_called_for_null_getUsersByEmails_list() {

        // When
        underTest.getUsersByEmails(null);

        // Then
        verify(restClient, never()).get();
    }

    @Test
    void rest_client_not_called_for_empty_getUsersByEmails_list() {

        // When
        underTest.getUsersByEmails("");

        // Then
        verify(restClient, never()).get();
    }
}
