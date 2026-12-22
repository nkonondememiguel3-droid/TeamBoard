package dream.tech.learn.teamboard.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IssueTest {

    @Test
    void newIssueIsOpenAndUnresolved() {
        Issue issue = new Issue();
        assertEquals(IssueStatus.OPEN, issue.getStatus());
        assertNull(issue.getResolvedAt());
    }

    @Test
    void movingToDoneSetsResolvedAt() {
        Issue issue = new Issue();
        issue.setStatus(IssueStatus.DONE);
        assertNotNull(issue.getResolvedAt());
    }

    @Test
    void stayingDoneKeepsTheOriginalResolvedAt() {
        Issue issue = new Issue();
        issue.setStatus(IssueStatus.DONE);
        var resolvedAt = issue.getResolvedAt();
        issue.setStatus(IssueStatus.DONE);
        assertEquals(resolvedAt, issue.getResolvedAt());
    }

    @Test
    void movingAwayFromDoneClearsResolvedAt() {
        Issue issue = new Issue();
        issue.setStatus(IssueStatus.DONE);
        issue.setStatus(IssueStatus.IN_REVIEW);
        assertNull(issue.getResolvedAt());
    }

    @Test
    void overdueOnlyWhenDueDatePassedAndNotDone() {
        Issue issue = new Issue();
        assertFalse(issue.isOverdue());

        issue.setDueDate(LocalDate.now().minusDays(1));
        assertTrue(issue.isOverdue());

        issue.setStatus(IssueStatus.DONE);
        assertFalse(issue.isOverdue());

        issue.setStatus(IssueStatus.OPEN);
        issue.setDueDate(LocalDate.now());
        assertFalse(issue.isOverdue());
    }
}
