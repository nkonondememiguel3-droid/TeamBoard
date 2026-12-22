package dream.tech.learn.teamboard.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IssueKeyTest {

    @Test
    void parsesAValidKey() {
        IssueKey key = IssueKey.parse("TB-13").orElseThrow();
        assertEquals("TB", key.projectKey());
        assertEquals(13, key.number());
        assertEquals("TB-13", key.toString());
    }

    @Test
    void acceptsLowerCaseAndSurroundingSpaces() {
        assertEquals(new IssueKey("WEB", 2), IssueKey.parse("  web-2 ").orElseThrow());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "TB", "TB-", "-13", "T-1", "TB-0", "TB-abc", "TOOLONGPROJ-1", "TB 13", "TB-1-2"})
    void rejectsInvalidKeys(String text) {
        assertTrue(IssueKey.parse(text).isEmpty());
    }
}
