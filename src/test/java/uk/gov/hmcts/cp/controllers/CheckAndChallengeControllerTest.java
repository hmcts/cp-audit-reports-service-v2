package uk.gov.hmcts.cp.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.OK;

public class CheckAndChallengeControllerTest {

    CheckAndChallengeController underTest;

    @BeforeEach
    void setUp() {
        underTest = new CheckAndChallengeController();
    }

    @Test
    void test_getUserGrantsByDatesAndAction_validRequest() {

        // Given
        final LocalDate startDate = LocalDate.of(2026, 12, 1);
        final LocalDate endDate = LocalDate.of(2026, 12, 17);

        // When
        final ResponseEntity<Void> response =
                underTest.getUserGrantsByDatesAndAction(
                        startDate,
                        endDate,
                        "CASE",
                        "VIEW"
                );

        // Then
        assertEquals(OK, response.getStatusCode());
    }

    @Test
    void test_getUserGrantsByDatesAndAction_invalidDateRange() {

        // Given
        final LocalDate startDate = LocalDate.of(2026, 12, 17);
        final LocalDate endDate = LocalDate.of(2026, 12, 1);

        // When
        final ResponseEntity<Void> response =
                underTest.getUserGrantsByDatesAndAction(
                        startDate,
                        endDate,
                        "CASE",
                        "VIEW"
                );

        // Then
        assertEquals(BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void test_getUserGrantsByDatesAndAction_nullStartDate() {

        // When
        final ResponseEntity<Void> response =
                underTest.getUserGrantsByDatesAndAction(
                        null,
                        LocalDate.of(2026, 12, 17),
                        "CASE",
                        "VIEW"
                );

        // Then
        assertEquals(BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void test_getUserGrantsByDatesAndAction_nullEndDate() {

        // When
        final ResponseEntity<Void> response =
                underTest.getUserGrantsByDatesAndAction(
                        LocalDate.of(2026, 12, 1),
                        null,
                        "CASE",
                        "VIEW"
                );

        // Then
        assertEquals(BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void test_getUserGrantsByDatesAndAction_blankAccessElement() {

        // When
        final ResponseEntity<Void> response =
                underTest.getUserGrantsByDatesAndAction(
                        LocalDate.of(2026, 12, 1),
                        LocalDate.of(2026, 12, 17),
                        "",
                        "VIEW"
                );

        // Then
        assertEquals(BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void test_getUserGrantsByDatesAndAction_nullAccessElement() {

        // When
        final ResponseEntity<Void> response =
                underTest.getUserGrantsByDatesAndAction(
                        LocalDate.of(2026, 12, 1),
                        LocalDate.of(2026, 12, 17),
                        null,
                        "VIEW"
                );

        // Then
        assertEquals(BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void test_getUserGrantsByDatesAndAction_blankAction() {

        // When
        final ResponseEntity<Void> response =
                underTest.getUserGrantsByDatesAndAction(
                        LocalDate.of(2026, 12, 1),
                        LocalDate.of(2026, 12, 17),
                        "CASE",
                        ""
                );

        // Then
        assertEquals(BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void test_getUserGrantsByDatesAndAction_nullAction() {

        // When
        final ResponseEntity<Void> response =
                underTest.getUserGrantsByDatesAndAction(
                        LocalDate.of(2026, 12, 1),
                        LocalDate.of(2026, 12, 17),
                        "CASE",
                        null
                );

        // Then
        assertEquals(BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void test_getUserGrantsByDatesAndAction_whitespaceAccessElement() {

        // When
        final ResponseEntity<Void> response =
                underTest.getUserGrantsByDatesAndAction(
                        LocalDate.of(2026, 12, 1),
                        LocalDate.of(2026, 12, 17),
                        " ",
                        "VIEW"
                );

        // Then
        assertEquals(BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void test_getUserGrantsByDatesAndAction_whitespaceAction() {

        // When
        final ResponseEntity<Void> response =
                underTest.getUserGrantsByDatesAndAction(
                        LocalDate.of(2026, 12, 1),
                        LocalDate.of(2026, 12, 17),
                        "CASE",
                        " "
                );

        // Then
        assertEquals(BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void test_getUserGrantsByDatesAndAction_sameStartAndEndDate() {

        // Given
        final LocalDate date = LocalDate.of(2026, 12, 17);

        // When
        final ResponseEntity<Void> response =
                underTest.getUserGrantsByDatesAndAction(
                        date,
                        date,
                        "CASE",
                        "VIEW"
                );

        // Then
        assertEquals(OK, response.getStatusCode());
    }
}