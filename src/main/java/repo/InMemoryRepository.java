package repo;

import domain.Entity;
import domain.User;
import domain.validator.Validator;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * InMemoryRepository class implements the Repository interface and manages entities in memory
 * @param <ID> the unique ID type of the repository
 * @param <E> the entity type
 */
public class InMemoryRepository<ID, E extends Entity<ID>> implements Repository<ID, E>{
    private final Map<ID, E> entities = new HashMap<>();
    private final Validator<E> validator;

    public InMemoryRepository(Validator<E> valid){
        this.validator = valid;
    }

    /**
     * Finds an entity by a given ID
     * @param id - the ID of the entity, cannot be null
     * @return the entity with the given ID or null if the ID does not exist
     * @throws IllegalArgumentException if the ID is null
     */
    @Override
    public E findOne(ID id){
        if(id == null){
            throw new IllegalArgumentException("Id cannot be null!");
        }
        return entities.get(id);
    }

    /**
     * Returns all entities
     * @return all entities
     */
    @Override
    public Iterable<E> findAll(){
        return Collections.unmodifiableCollection(entities.values());
    }

    // CRUD (CREATE, READ, UPDATE, DELETE)

    /**
     * Stores an entity
     * @param entity - the entity we want to add
     * @return null - if the entity was saved, or entity - if the entity already exists
     * @throws IllegalArgumentException if the entity is null
     * @throws exception.ValidationException if the entity is not valid
     */
    @Override
    public E save(E entity){
        if(entity == null){
            throw new IllegalArgumentException("Entity cannot be null!\n");
        }

        this.validator.validate(entity);

        // Only if the entity is an user (we set the id) -> for MEMORY, FILE and DATABASE
        if(entity.getId() == null && entity instanceof User){
            long id = toStream()
                    .mapToLong(e -> (Long) e.getId())
                    .max()
                    .orElse(0) + 1;
            ((User) entity).setId(id);
        }

        if(entities.putIfAbsent(entity.getId(), entity) != null){
            return entity;
        }
        return null;
    }

    /**
     * Deletes an entity by ID
     * @param id - the ID of the entity we want to delete
     * @return the entity with the given ID if successfully deleted, or null if the entity does not exist
     * @throws IllegalArgumentException if the ID is null
     */
    @Override
    public E delete(ID id){
        if(id == null){
            throw new IllegalArgumentException("Id cannot be null!\n");
        }
        return entities.remove(id);
    }

    /**
     * Updates an entity
     * @param entity - the new entity to update
     * @return null if the entity was modified, or entity if the entity ID does not exist
     * @throws IllegalArgumentException if the entity is null
     * @throws exception.ValidationException if the entity is not valid
     */
    @Override
    public E update(E entity){
        if(entity == null){
            throw new IllegalArgumentException("Entity cannot be null!");
        }

        validator.validate(entity);
        if(entities.replace(entity.getId(), entity) == null){
            return entity;
        }
        return null;
    }

}
