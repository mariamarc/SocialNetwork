package domain.criteria;

import domain.User;

import java.util.Set;
import java.util.function.Predicate;

public class UserCriteria {

    private UserCriteria() {}

    public static Predicate<User> byLastName(String lastName){
        return u -> u.getLastName().equals(lastName);
    }

    public static Predicate<User> nameStartsWith(String prefix){
        return u -> u.getFirstName().startsWith(prefix);
    }

    public static  Predicate<User> withoutFriends(Set<Long> idsWithFriends){
        return u -> ! idsWithFriends.contains(u.getId());
    }
}
