package dream.tech.learn.teamboard.domain.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.Clock;
import java.time.LocalDate;

public class FutureOrTodayDateValidator implements ConstraintValidator<FutureOrTodayDate, LocalDate> {

    private final Clock clock;

    /** Used by the validation provider. */
    public FutureOrTodayDateValidator() {
        this(Clock.systemDefaultZone());
    }

    /** Lets tests fix "today". */
    FutureOrTodayDateValidator(Clock clock) {
        this.clock = clock;
    }

    @Override
    public boolean isValid(LocalDate value, ConstraintValidatorContext context) {
        return value == null || !value.isBefore(LocalDate.now(clock));
    }
}
