package repo.dbrepo;

import domain.FriendRequest;
import domain.FriendRequestStatus;
import domain.Friendship;
import domain.Tuple;
import domain.validator.Validator;
import exception.RepoException;
import repo.Repository;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class FriendRequestDbRepository implements Repository<Long, FriendRequest> {
    private final Validator<FriendRequest> validator;
    private final String dbUrl;
    private final String dbUser;
    private final String dbPassword;

    /**
     * The constructor for FriendRequestDbRepository
     * @param val the friend request validator
     * @param dbUrl the database url
     * @param dbUser the database user
     * @param dbPassword the database password
     */
    public FriendRequestDbRepository(Validator<FriendRequest> val, String dbUrl, String dbUser, String dbPassword){
        this.validator = val;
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
    public FriendRequest findOne(Long id){
        if(id == null){
            throw new IllegalArgumentException("Id must not be null!");
        }

        try(Connection connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
            PreparedStatement statement = connection.prepareStatement("SELECT * FROM friendRequests WHERE id = ?")){

            statement.setLong(1, id);
            try(ResultSet result = statement.executeQuery()){
                if(result.next()){
                    Long fromId = result.getLong("from_id");
                    Long toId = result.getLong("to_id");
                    String stringStatus = result.getString("status");
                    FriendRequestStatus status = FriendRequestStatus.valueOf(stringStatus);
                    LocalDateTime date = result.getTimestamp("date").toLocalDateTime();

                    FriendRequest friendRequest = new FriendRequest(fromId, toId, status, date);
                    friendRequest.setId(id);

                    return friendRequest;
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
    public Iterable<FriendRequest> findAll(){
        List<FriendRequest> friendshipsRequests = new ArrayList<>();

        try(Connection connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
            PreparedStatement statement = connection.prepareStatement("SELECT * FROM friendRequests ORDER BY id"))
        {
            try(ResultSet result = statement.executeQuery()){
                while (result.next()) {
                    Long fromId = result.getLong("from_id");
                    Long toId = result.getLong("to_id");
                    String stringStatus = result.getString("status");
                    FriendRequestStatus status = FriendRequestStatus.valueOf(stringStatus);
                    LocalDateTime date = result.getTimestamp("date").toLocalDateTime();

                    FriendRequest friendRequest = new FriendRequest(fromId, toId, status, date);
                    friendRequest.setId(result.getLong("id"));

                    friendshipsRequests.add(friendRequest);
                }
            }

            return friendshipsRequests;
        }
        catch(SQLException e){
            throw new RepoException("Repo exception concerning database in find all: " + e.getMessage(), e);
        }
    }


    // CRUD (CREATE, READ, UPDATE, DELETE)

    /**
     * Stores an entity
     * @param entity - the entity to add
     * @return null - if the entity was saved, or entity - if the entity already exists
     * @throws IllegalArgumentException if entity is null
     * @throws exception.ValidationException if entity is not valid
     */
    public FriendRequest save(FriendRequest entity){
        if(entity == null){
            throw new IllegalArgumentException("Entity cannot be null!");
        }

        // validate
        validator.validate(entity);

        String sqlStatement = "INSERT INTO friendRequests(from_id, to_id, status, date) VALUES (?, ?, ?, ?)";

        try(Connection connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
            PreparedStatement statement = connection.prepareStatement(sqlStatement))
        {
            statement.setLong(1, entity.getFromId());
            statement.setLong(2,entity.getToId());
            statement.setString(3, entity.getStatus().toString());
            statement.setTimestamp(4, Timestamp.valueOf(entity.getRequestedDate()));
            int result = statement.executeUpdate();

            if(result == 0){
                return entity;
            }

        }
        catch(SQLException e){
            throw new RepoException("Repo exception concerning database in save: " + e.getMessage(), e);
        }

        return null;
    }

    /**
     * Deletes an entity by ID
     * @param id - the ID of the entity to delete
     * @return the deleted entity with the given ID, or null if the entity does not exist
     * @throws IllegalArgumentException if id is null
     */
    public FriendRequest delete(Long id){
        FriendRequest found = findOne(id);
        if(found == null){
            return null;
        }

        try(Connection connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
            PreparedStatement statement = connection.prepareStatement("DELETE FROM friendRequests WHERE id = ?"))
        {
            statement.setLong(1,id);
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
    public FriendRequest update(FriendRequest entity){
        if(entity == null){
            throw new IllegalArgumentException("Entity cannot be null!");
        }

        validator.validate(entity);

        String sql = "UPDATE friendRequests SET status = ? WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            String stringStatus = entity.getStatus().toString();
            statement.setString(1, stringStatus);
            statement.setLong(2, entity.getId());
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
