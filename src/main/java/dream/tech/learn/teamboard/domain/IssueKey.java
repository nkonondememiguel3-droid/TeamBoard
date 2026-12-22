package dream.tech.learn.teamboard.domain;

import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The human-readable identifier of an issue, such as TB-13: the project key, a dash and the
 * issue's number within that project.
 */
public record IssueKey(String projectKey, int number) {

    private static final Pattern FORMAT = Pattern.compile("([A-Z]{2,10})-(\\d{1,9})");

    /** Parses "TB-13" (case-insensitive). Returns empty for anything that is not a valid key. */
    public static Optional<IssueKey> parse(String text) {
        if (text == null) {
            return Optional.empty();
        }
        Matcher m = FORMAT.matcher(text.trim().toUpperCase(Locale.ROOT));
        if (!m.matches()) {
            return Optional.empty();
        }
        int number = Integer.parseInt(m.group(2));
        return number > 0 ? Optional.of(new IssueKey(m.group(1), number)) : Optional.empty();
    }

    @Override
    public String toString() {
        return projectKey + "-" + number;
    }
}
