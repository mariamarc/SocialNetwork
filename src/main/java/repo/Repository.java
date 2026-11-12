package repo;

import domain.Entity;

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
