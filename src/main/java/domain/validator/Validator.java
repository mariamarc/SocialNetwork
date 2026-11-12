package domain.validator;


import domain.Entity;
import exception.ValidationException;

/**
 * Interface for validating an entity
 * @param <E> the entity type
 */
@FunctionalInterface
public interface Validator<E extends Entity<?>> {
    /**
     * Validates the given entity
     * @param entity the entity to validate
     * @throws ValidationException if the entity is not valid
     */
    public void validate(E entity) throws ValidationException;

    /**
     * Adds another validation rule for the current validator
     * @param other the other validator that will be added to the current validator
     * @return the new validator that contains both validations rules (from this and other)
     * @throws IllegalArgumentException if other is null
     */
    default Validator<E> andThen(Validator<E> other){
        if(other == null){
            throw new IllegalArgumentException("Other must not be null!\n");
        }

        return e -> {
            validate(e);
            other.validate(e);
        };
    }
}
