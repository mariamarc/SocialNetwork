package domain.report;

import java.time.LocalDateTime;

/**
 * One event from a user's history (a friendship or a friend request), used in the history report.
 * @param date        when the event happened
 * @param type        the kind of event: "Friendship", "Request sent" or "Request received"
 * @param description a short text about the event (the other user and, for requests, the status)
 */
public record HistoryEntry(LocalDateTime date, String type, String description) {
}
