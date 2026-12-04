package util.observer;

public interface Observer<E extends Event> {
    void update(E event);
}
