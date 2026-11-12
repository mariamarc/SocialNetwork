package repo.filerepo;

import domain.Friendship;
import domain.User;
import domain.validator.FriendshipValidator;
import domain.validator.UserValidator;
import exception.RepoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class CorruptFilesTest {

    @Test
    void testCorruptUserNonNumericId() {
        assertThrows(RepoException.class, () -> {
            new UserFileRepository(new UserValidator(), "data/test/corruptUserNonNumericId.txt");
        });
    }

    @Test
    void testCorruptUserEmptyName() {
        assertThrows(RepoException.class, () -> {
            new UserFileRepository(new UserValidator(), "data/test/corruptUserEmptyName.txt");
        });
    }

    @Test
    void testCorruptUserMissingField() {
        assertThrows(RepoException.class, () -> {
            new UserFileRepository(new UserValidator(), "data/test/corruptUserMissingField.txt");
        });
    }

    @Test
    void testCorruptUserDuplicateId() {
        assertThrows(RepoException.class, () -> {
            new UserFileRepository(new UserValidator(), "data/test/corruptUserDuplicateId.txt");
        });
    }

    @Test
    void testCorruptUserCombined() {
        assertThrows(RepoException.class, () -> {
            new UserFileRepository(new UserValidator(), "data/test/corruptUserCombined.txt");
        });
    }

    @Test
    void testCorruptFriendshipNonNumberId() {
//        assertThrows(RepoException.class, () -> {
//            new FriendshipFileRepository(new FriendshipValidator(), "data/test/corruptFriendshipNonNumberId.txt");
//        });
    }

    @Test
    void testCorruptFriendshipMissingField() {
//        assertThrows(RepoException.class, () -> {
//            new FriendshipFileRepository(new FriendshipValidator(), "data/test/corruptFriendshipMissingField.txt");
//        });
    }

    @Test
    void testCorruptAutoFriendship() {
//        assertThrows(RepoException.class, () -> {
//            new FriendshipFileRepository(new FriendshipValidator(), "data/test/corruptAutoFriendship.txt");
//        });
    }

    @Test
    void testCorruptFriendshipSwappedDuplicate() {
//        assertThrows(RepoException.class, () -> {
//            new FriendshipFileRepository(new FriendshipValidator(), "data/test/corruptFriendshipSwappedDuplicate.txt");
//        });
    }

    @Test
    void testCorruptFriendshipNonexistentUser() {
//        assertThrows(RepoException.class, () -> {
//            new FriendshipFileRepository(new FriendshipValidator(), "data/test/corruptFriendshipNonexistentUser.txt");
//        });
    }

    @Test
    void testCorruptInvalidDate() {
//        assertThrows(RepoException.class, () -> {
//            new FriendshipFileRepository(new FriendshipValidator(), "data/test/corruptInvalidDate.txt");
//        });
    }
}
