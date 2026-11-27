package repo.dbrepo;


import domain.User;
import domain.validator.Validator;
import exception.RepoException;
import repo.PagingRepository;
import repo.Repository;
import exception.ValidationException;
import util.paging.Page;
import util.paging.Pageable;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDbRepository implements PagingRepository<Long, User> {
    private final Validator<User> validator;
    private final String dbUrl;
    private final String dbUser;
    private final String dbPassword;

    public UserDbRepository(Validator<User> valid, final String dbUrl, final String dbUser, final String dbPassword){
        this.validator = valid;
        this.dbUrl = dbUrl;
        this.dbUser = dbUser;
        this.dbPassword = dbPassword;
    }

    @Override
    /**
     * Finds an entity by a given ID
     * @param id - the ID of the entity, cannot be null
     * @return the entity with the given ID or null if the ID does not exist
     * @throws IllegalArgumentException if id is null
     * @throws RepoException if the connection to the database fails
     */
    public User findOne(Long id){
        if(id == null){
            throw new IllegalArgumentException("Id must not be null!");
        }

        try(Connection connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
            PreparedStatement statement = connection.prepareStatement("SELECT * FROM users WHERE id = ?")){

            statement.setLong(1, id);
            try(ResultSet result = statement.executeQuery()){
                if(result.next()){
                    User user = new User(result.getString("first_name"), result.getString("last_name") );
                    user.setId(id);
                    return user;
                }
                return null;
            }
        }
        catch(SQLException e){
            throw new RepoException("Repo exception concerning database in find one: " + e.getMessage(), e);
        }

    }

    /**
     * Returns all entities
     * @return all entities
     */
    public Iterable<User> findAll(){
        List<User> users = new ArrayList<>();

        try(Connection connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
            PreparedStatement statement = connection.prepareStatement("SELECT * FROM users ORDER BY id"))
        {
            try(ResultSet result = statement.executeQuery()){
                while (result.next()) {
                    Long id = result.getLong("id");
                    String firstName = result.getString("first_name");
                    String lastName = result.getString("last_name");

                    User user = new User(firstName, lastName);
                    user.setId(id);
                    users.add(user);
                }
            }

            return users;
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
    public User save(User entity){
        if(entity == null){
            throw new IllegalArgumentException("Entity cannot be null!");
        }

        // validate
        validator.validate(entity);

        String sqlStatement = "INSERT INTO users(first_name,last_name) VALUES (?, ?)";

        try(Connection connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
            PreparedStatement statement = connection.prepareStatement(sqlStatement, Statement.RETURN_GENERATED_KEYS))
        {
            statement.setString(1,entity.getFirstName());
            statement.setString(2,entity.getLastName());
            int result = statement.executeUpdate();

            if(result == 0){
                return entity;
            }

            try(ResultSet keys = statement.getGeneratedKeys()){
                keys.next();
                entity.setId(keys.getLong("id"));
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
    public User delete(Long id){
        User found = findOne(id);
        if(found == null){
            return null;
        }

        try(Connection connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
            PreparedStatement statement = connection.prepareStatement("DELETE FROM users WHERE id = ?"))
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
    public User update(User entity){
        if(entity == null){
            throw new IllegalArgumentException("Entity cannot be null!");
        }

        validator.validate(entity);

        String sql = "UPDATE users SET first_name = ?, last_name = ? WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, entity.getFirstName());
            statement.setString(2, entity.getLastName());
            statement.setLong(3, entity.getId());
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


    public Page<User> findAllOnPage(Pageable pageable){

        List<User> usersOnPage = new ArrayList<>();

        String pageSql = "SELECT * FROM users ORDER BY id LIMIT ? OFFSET ?";
        String countSql = "SELECT count(*) FROM users";

        try(Connection connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
            PreparedStatement pageStatement = connection.prepareStatement(pageSql);
            PreparedStatement countStatement = connection.prepareStatement(countSql))
        {
            pageStatement.setInt(1, pageable.getPageSize());
            pageStatement.setInt(2, pageable.getOffset());

            try(ResultSet pageResult = pageStatement.executeQuery()){
                while (pageResult.next()) {
                    Long id = pageResult.getLong("id");
                    String firstName = pageResult.getString("first_name");
                    String lastName = pageResult.getString("last_name");

                    User user = new User(firstName, lastName);
                    user.setId(id);
                    usersOnPage.add(user);
                }
            }

            int total;
            try(ResultSet countResult = countStatement.executeQuery()){
                countResult.next();
                total = countResult.getInt(1);
            }

            return new Page<>(usersOnPage, total);
        }
        catch (SQLException e){
            throw new RepoException("Repo exception concerning database in find all on page: " + e.getMessage(), e);
        }

    }
}
