package domain;

import java.util.Objects;

/**
 * Represents a tuple of two entities or values.
 * @param <E1> the type of the first element
 * @param <E2> the type of the second element
 */
public class Tuple<E1, E2> {
    private final E1 entity1;
    private final E2 entity2;

    /**
     * Constructs a Tuple with two elements.
     * @param entity1 the first element
     * @param entity2 the second element
     */
    public Tuple(E1 entity1, E2 entity2){
        this.entity1 = entity1;
        this.entity2 = entity2;
    }

    /**
     * Returns the first element of the tuple.
     * @return the first element
     */
    public E1 getEntity1() {
        return entity1;
    }

    /**
     * Returns the second element of the tuple.
     * @return the second element
     */
    public E2 getEntity2() {
        return entity2;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null) return false;
        if (this.getClass() != o.getClass()) return false;

        Tuple<?, ?> other = (Tuple<?, ?>) o;
        return Objects.equals(entity1, other.entity1)
                && Objects.equals(entity2, other.entity2);
    }

    @Override
    public int hashCode() {
        return Objects.hash(entity1, entity2);
    }

    @Override
    public String toString() {
        return "(" + entity1 + ", " + entity2 + ")";
    }

}
