package repo;

import domain.Entity;
import util.paging.Page;
import util.paging.Pageable;

/**
 * Interface for storing that allows paging
 * @param <ID> the id of the repository
 * @param <E> the entity that is stored
 */
public interface PagingRepository<ID, E extends Entity<ID>> extends Repository<ID, E> {
    public Page<E> findAllOnPage(Pageable pageable);
}
