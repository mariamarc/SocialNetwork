package service;

import domain.User;
import org.junit.jupiter.api.Test;
import repo.Repository;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;

class SmokeTest {
    @Test
    void mockWorks() {
        Repository<Long, User> repo = mock(Repository.class);
        assertNull(repo.findOne(1L));
    }
}