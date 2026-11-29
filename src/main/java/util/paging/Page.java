package util.paging;

import java.util.List;

/**
 * Class that stores elements from a page and the total number of elements from all pages
 * @param <E> the type of the elements on the page
 */
public class Page<E>{
    private final List<E> elementsOnPage;
    private final int totalNumberOfElements;

    /**
     * Page constructor
     * @param elementsOnPage the elements on a page
     * @param totalNumberOfElements the total number of elements from all pages
     */
    public Page(List<E> elementsOnPage, int totalNumberOfElements){
        this.elementsOnPage = elementsOnPage;
        this.totalNumberOfElements = totalNumberOfElements;
    }

    /**
     * Gets the elements from the current page
     * @return list of the elements
     */
    public List<E> getElementsOnPage(){
        return this.elementsOnPage;
    }

    /**
     * Gets the total number of elements
     * @return total number of elements
     */
    public int getTotalNumberOfElements(){
        return this.totalNumberOfElements;
    }
}
