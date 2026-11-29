package util.paging;

/**
 * Class that identifies a page by its number and size
 */
public class Pageable{
    private final int pageNumber;
    private final int pageSize;

    /**
     * Pageable constructor
     * @param pageNumber the page number
     * @param pageSize the page size
     */
    public Pageable(int pageNumber, int pageSize){
        if(pageNumber < 0 || pageSize <= 0){
            throw new IllegalArgumentException("Page number has to be >= 0 and page size must be > 0");
        }
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
    }

    /**
     * Gets the page number
     * @return the page number
     */
    public int getPageNumber(){
        return this.pageNumber;
    }

    /**
     * Gets the page size
     * @return the page size
     */
    public int getPageSize() {
        return pageSize;
    }

    /**
     * Gets the offset of the page
     * @return offset of the page
     */
    public int getOffset(){
        return getPageNumber() * getPageSize();
    }
}
