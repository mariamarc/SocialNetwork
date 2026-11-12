package domain;

/**
 * Entity class representing an entity with a unique ID
 * @param <ID> the unique id of the entity
 */
public class Entity<ID> {
    protected ID id;

    public ID getId(){
        return this.id;
    }

    public void setId(ID newId){
        this.id = newId;
    }

}
