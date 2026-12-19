package domain.report;

import domain.User;

/**
 * A user together with the number of friends they have (used in the Top N report).
 * @param user      the user
 * @param nrFriends how many friends the user has
 */
public record UserStat(User user, long nrFriends) {
}
