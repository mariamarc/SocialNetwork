package domain.report;

import domain.FriendRequestStatus;

/**
 * The number of friend requests that have a given status (used in the statistics report).
 * @param status the status of the requests
 * @param count  how many requests have this status
 */
public record StatusCount(FriendRequestStatus status, long count) {
}
