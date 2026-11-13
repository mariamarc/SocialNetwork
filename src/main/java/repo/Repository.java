package repo;

import domain.Entity;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Interface defining CRUD methods with a unique ID and entity type
 * @param <ID> the unique ID type
 * @param <E> the entity type
 */
public interface Repository<ID, E extends Entity<ID>> {

    /**
     * Finds an entity by a given ID
     * @param id - the ID of the entity, cannot be null
     * @return the entity with the given ID or null if the ID does not exist
     * @throws IllegalArgumentException if id is null
     */
    public E findOne(ID id);

    /**
     * Returns all entities
     * @return all entities
     */
    public Iterable<E> findAll();

    /**
     * Streams all entities of this repository.
     * @return a sequential stream over the stored entities
     */
    default Stream<E> toStream() {
        return StreamSupport.stream(findAll().spliterator(), false);
    }

    /**
     * Finds a list of entities that satisfy a given condition
     * @param p the condition that the entities must satisfy
     * @return the list with the entities that satisfy p
     * @throws IllegalArgumentException if p is null
     */
    default List<E> findAll(Predicate<E> p){
        if(p == null){
            throw new IllegalArgumentException("Predicate must not be null!\n");
        }

//        List<E> l = new ArrayList<>();
//        for(E entity : findAll())
//        {
//            if(p.test(entity))
//            {
//                l.add(entity);
//            }
//        }

        return toStream().filter(p).collect(Collectors.toList());
    }

    // CRUD (CREATE, READ, UPDATE, DELETE)

    /**
     * Stores an entity
     * @param entity - the entity to add
     * @return null - if the entity was saved, or entity - if the entity already exists
     * @throws IllegalArgumentException if entity is null
     * @throws exception.ValidationException if entity is not valid
     */
    public E save(E entity);

    /**
     * Deletes an entity by ID
     * @param id - the ID of the entity to delete
     * @return the deleted entity with the given ID, or null if the entity does not exist
     * @throws IllegalArgumentException if id is null
     */
    public E delete(ID id);

    /**
     * Updates an entity
     * @param entity - the new entity to update
     * @return null if the entity was modified, or entity if the entity ID does not exist
     * @throws IllegalArgumentException if entity is null
     * @throws exception.ValidationException if entity is not valid
     */
    public E update(E entity);
}
