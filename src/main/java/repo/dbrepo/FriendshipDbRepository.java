package repo.dbrepo;

import domain.Friendship;
import domain.Tuple;
import domain.validator.Validator;
import repo.Repository;

public class FriendshipDbRepository implements Repository<Tuple<Long, Long>, Friendship> {
    private final Validator<Friendship> validator;
    private final String dbUrl;
    private final String dbUser;
    private final String dbPassword;

    public FriendshipDbRepository(Validator<Friendship> validator, String dbUrl, String dbUser, String dbPassword){
        this.validator = validator;
        this.dbUrl = dbUrl;
        this.dbUser = dbUser;
        this.dbPassword = dbPassword;
    }

    /**
     * Finds an entity by a given ID
     * @param id - the ID of the entity, cannot be null
     * @return the entity with the given ID or null if the ID does not exist
     * @throws IllegalArgumentException if id is null
     */
    public Friendship findOne(Tuple<Long, Long> id){
        throw new UnsupportedOperationException("findOne is not implemented yet!");
    }

    /**
     * Returns all entities
     * @return all entities
     */
    public Iterable<Friendship> findAll(){
        throw new UnsupportedOperationException("findAll is not implemented yet!");
    }

    // CRUD (CREATE, READ, UPDATE, DELETE)

    /**
     * Stores an entity
     * @param entity - the entity we want to add
     * @return null - if the entity was saved, or entity - if the entity already exists
     * @throws IllegalArgumentException if entity is null
     * @throws exception.ValidationException if entity is not valid
     */
    public Friendship save(Friendship entity){
        throw new UnsupportedOperationException("save is not implemented yet!");
    }

    /**
     * Deletes an entity by ID
     * @param id - the ID of the entity we want to delete
     * @return the entity with the given ID if successfully deleted, or null if the entity does not exist
     * @throws IllegalArgumentException if id is null
     */
    public Friendship delete(Tuple<Long, Long> id){
        throw new UnsupportedOperationException("delete is not implemented yet!");
    }

    /**
     * Updates an entity
     * @param entity - the new entity to update
     * @return null if the entity was modified, or entity if the entity ID does not exist
     * @throws IllegalArgumentException if entity is null
     * @throws exception.ValidationException if entity is not valid
     */
    public Friendship update(Friendship entity){
        throw new UnsupportedOperationException("update is not implemented yet!");
    }
}
