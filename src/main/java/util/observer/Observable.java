package util.observer;

public interface Observable<E extends Event> {

    void addObserver(Observer<E> observer);

    void deleteObserver(Observer<E> observer);

    void notifyObservers(E event);
}
