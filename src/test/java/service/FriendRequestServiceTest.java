package service;

import domain.FriendRequest;
import domain.FriendRequestStatus;
import domain.Friendship;
import domain.Tuple;
import domain.User;
import exception.ServiceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import repo.Repository;

import java.time.LocalDateTime;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests for FriendRequestService. The repositories are replaced by Mockito mocks,
 * so the database is not used.
 */
@ExtendWith(MockitoExtension.class)
class FriendRequestServiceTest {

    @Mock private Repository<Long, FriendRequest> requestRepo;
    @Mock private Repository<Long, User> userRepo;
    @Mock private Repository<Tuple<Long, Long>, Friendship> friendshipRepo;

    private FriendRequestService service;
    private User ana;
    private User bob;

    @BeforeEach
    void setUp() {

        FriendshipService friendshipService = new FriendshipService(userRepo, friendshipRepo);
        service = new FriendRequestService(requestRepo, userRepo, friendshipService);

        ana = new User("Ana", "Pop");
        ana.setId(1L);
        bob = new User("Bob", "Ionescu");
        bob.setId(2L);
    }

    /**
     * Creates a PENDING request from Ana (1) to Bob (2), with the id 10.
     * @return the request
     */
    private FriendRequest pendingRequest() {
        FriendRequest request = new FriendRequest(1L, 2L, FriendRequestStatus.PENDING, LocalDateTime.now());
        request.setId(10L);
        return request;
    }

    @Test
    void sendRequestToYourselfThrows() {
        assertThrows(ServiceException.class, () -> service.sendRequest(1L, 1L));

        verify(requestRepo, never()).save(any());
    }

    @Test
    void sendDuplicatePendingRequestThrows() {
        when(userRepo.findOne(1L)).thenReturn(ana);
        when(userRepo.findOne(2L)).thenReturn(bob);
        // there is already a PENDING request between Ana and Bob
        when(requestRepo.toStream()).thenReturn(Stream.of(pendingRequest()));

        assertThrows(ServiceException.class, () -> service.sendRequest(1L, 2L));

        verify(requestRepo, never()).save(any());
    }

    @Test
    void sendValidRequestSavesItAsPending() {
        when(userRepo.findOne(1L)).thenReturn(ana);
        when(userRepo.findOne(2L)).thenReturn(bob);

        service.sendRequest(1L, 2L);

        ArgumentCaptor<FriendRequest> saved = ArgumentCaptor.forClass(FriendRequest.class);
        verify(requestRepo).save(saved.capture());
        assertEquals(FriendRequestStatus.PENDING, saved.getValue().getStatus());
        assertEquals(1L, saved.getValue().getFromId());
        assertEquals(2L, saved.getValue().getToId());
    }

    @Test
    void acceptRequestApprovesItAndSavesTheFriendship() {
        when(requestRepo.findOne(10L)).thenReturn(pendingRequest());
        when(userRepo.findOne(1L)).thenReturn(ana);
        when(userRepo.findOne(2L)).thenReturn(bob);

        service.respond(10L, 2L, FriendRequestStatus.APPROVED);

        // respond() saves a copy of the request with the new status, so we catch that copy
        ArgumentCaptor<FriendRequest> updated = ArgumentCaptor.forClass(FriendRequest.class);
        verify(requestRepo).update(updated.capture());
        assertEquals(FriendRequestStatus.APPROVED, updated.getValue().getStatus());

        verify(friendshipRepo).save(any(Friendship.class));
    }

    @Test
    void rejectRequestRejectsItAndDoesNotSaveAFriendship() {
        when(requestRepo.findOne(10L)).thenReturn(pendingRequest());

        service.respond(10L, 2L, FriendRequestStatus.REJECTED);

        ArgumentCaptor<FriendRequest> updated = ArgumentCaptor.forClass(FriendRequest.class);
        verify(requestRepo).update(updated.capture());
        assertEquals(FriendRequestStatus.REJECTED, updated.getValue().getStatus());

        verify(friendshipRepo, never()).save(any());
    }
}
