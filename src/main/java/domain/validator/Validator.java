package domain.validator;


import domain.Entity;
import exception.ValidationException;

/**
 * Interface for validating an entity
 * @param <E> the entity type
 */
public interface Validator<E extends Entity<?>> {

    /**
     * Validates the given entity
     * @param entity the entity to validate
     * @throws ValidationException if the entity is not valid
     */
    public void validate(E entity) throws ValidationException;
}
