package repo.dbrepo;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import domain.validator.Validator;
import exception.RepoException;
import repo.Repository;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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
        if(id == null){
            throw new IllegalArgumentException("Id must not be null!");
        }

        try(Connection connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
            PreparedStatement statement = connection.prepareStatement("SELECT * FROM friendships WHERE id1 = ?, id2 = ?")){

                statement.setLong(1, id.getEntity1());
                statement.setLong(2, id.getEntity2());
                try(ResultSet result = statement.executeQuery()){
                    if(result.next()){
                        LocalDateTime friendsFrom = LocalDateTime.parse(result.getString("friends_from"));
                        Friendship friendship = new Friendship(id.getEntity1(), id.getEntity2(), friendsFrom);
                        friendship.setId(id);
                        return friendship;
                    }
                    return null;
                }
        }
        catch( SQLException e){
            throw new RepoException("Repo exception concerning database in find one: " + e.getMessage(), e);
        }
    }

    /**
     * Returns all entities
     * @return all entities
     */
    public Iterable<Friendship> findAll(){
        List<Friendship> friendships = new ArrayList<>();

        try(Connection connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
            PreparedStatement statement = connection.prepareStatement("SELECT * FROM friendships ORDER BY id"))
        {
            try(ResultSet result = statement.executeQuery()){
                while (result.next()) {
                    Long id1 = result.getLong("id1");
                    Long id2 = result.getLong("id2");
                    LocalDateTime friendsFrom = LocalDateTime.parse(result.getString("friends_from"));

                    Friendship friendship = new Friendship(id1, id2, friendsFrom);
                    Tuple<Long, Long> id = new Tuple<>(id1, id2);
                    friendship.setId(id);

                    friendships.add(friendship);
                }
            }

            return friendships;
        }
        catch(SQLException e){
            throw new RepoException("Repo exception concerning database in find all: " + e.getMessage(), e);
        }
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
        if(entity == null){
            throw new IllegalArgumentException("Entity cannot be null!");
        }

        // validate
        validator.validate(entity);

        String sqlStatement = "INSERT INTO friendships(id1,id2,friends_from) VALUES (?, ?, ?)";

        try(Connection connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
            PreparedStatement statement = connection.prepareStatement(sqlStatement, Statement.RETURN_GENERATED_KEYS))
        {
            statement.setLong(1,entity.getFirstUserId());
            statement.setLong(2,entity.getSecondUserId());
            statement.setTimestamp(3, Timestamp.valueOf(entity.getFriendshipStartDate()));
            statement.executeUpdate();

            try(ResultSet keys = statement.getGeneratedKeys()){
                keys.next();
                Tuple<Long, Long> id = new Tuple<>(keys.getLong("id1"), keys.getLong("id2"));
                entity.setId(id);
            }

        }
        catch(SQLException e){
            throw new RepoException("Repo exception concerning database in save: " + e.getMessage(), e);
        }

        return null;
    }

    /**
     * Deletes an entity by ID
     * @param id - the ID of the entity we want to delete
     * @return the entity with the given ID if successfully deleted, or null if the entity does not exist
     * @throws IllegalArgumentException if id is null
     */
    public Friendship delete(Tuple<Long, Long> id){
        Friendship found = findOne(id);
        if(found == null){
            return null;
        }

        try(Connection connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
            PreparedStatement statement = connection.prepareStatement("DELETE FROM friendships WHERE id1 = ?, id2 = ?"))
        {
            statement.setLong(1,id.getEntity1());
            statement.setLong(2,id.getEntity2());
            statement.executeUpdate();
        }
        catch(SQLException e){
            throw new RepoException("Repo exception concerning database in delete: " + e.getMessage(), e);
        }

        return found;

    }

    /**
     * Updates an entity
     * @param entity - the new entity to update
     * @return null if the entity was modified, or entity if the entity ID does not exist
     * @throws IllegalArgumentException if entity is null
     * @throws exception.ValidationException if entity is not valid
     */
    public Friendship update(Friendship entity){
        if(entity == null){
            throw new IllegalArgumentException("Entity cannot be null!");
        }

        validator.validate(entity);

        String sql = "UPDATE users SET friends_from = ? WHERE id1 = ?, id2 = ?";
        try (Connection connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            Timestamp friendsFrom = Timestamp.valueOf(entity.getFriendshipStartDate());
            statement.setTimestamp(1, friendsFrom);
            int rows = statement.executeUpdate();

            if(rows == 0){
                return entity;
            }
            else {
                return null;
            }

        } catch (SQLException e) {
            throw new RepoException("Repo exception concerning database in update: " + e.getMessage(), e);
        }

    }
}
