package domain.report;

import domain.User;

/**
 * A suggested friend for the current user (used in the friend suggestions report).
 * @param user          the suggested user (a friend of a friend)
 * @param mutualFriends how many friends the suggested user has in common with the current user
 */
public record FriendSuggestion(User user, long mutualFriends) {
}
