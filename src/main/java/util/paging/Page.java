package util.paging;

import java.util.List;

public class Page<E>{
    private final List<E> elementsOnPage;
    private final int totalNumberOfElements;

    public Page(List<E> elementsOnPage, int totalNumberOfElements){
        this.elementsOnPage = elementsOnPage;
        this.totalNumberOfElements = totalNumberOfElements;
    }

    public List<E> getElementsOnPage(){
        return this.elementsOnPage;
    }

    public int getTotalNumberOfElements(){
        return this.totalNumberOfElements;
    }
}
