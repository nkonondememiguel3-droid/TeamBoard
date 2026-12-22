package dream.tech.learn.teamboard.domain.validation;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FutureOrTodayDateValidatorTest {

    // "Today" is fixed at 20/12/2026 so the test does not depend on when it runs.
    private final FutureOrTodayDateValidator validator = new FutureOrTodayDateValidator(
            Clock.fixed(Instant.parse("2026-12-20T10:00:00Z"), ZoneOffset.UTC));

    @Test
    void nullIsValid() {
        assertTrue(validator.isValid(null, null));
    }

    @Test
    void todayIsValid() {
        assertTrue(validator.isValid(LocalDate.of(2026, 12, 20), null));
    }

    @Test
    void futureIsValid() {
        assertTrue(validator.isValid(LocalDate.of(2027, 1, 5), null));
    }

    @Test
    void yesterdayIsInvalid() {
        assertFalse(validator.isValid(LocalDate.of(2026, 12, 19), null));
    }
}
