package util.paging;

public class Pageable{
    private final int pageNumber;
    private final int pageSize;

    public Pageable(int pageNumber, int pageSize){
        if(pageNumber < 0 || pageSize <= 0){
            throw new IllegalArgumentException("Page number has to be >= 0 and page size must be > 0");
        }
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
    }

    public int getPageNumber(){
        return this.pageNumber;
    }

    public int getPageSize() {
        return pageSize;
    }

    public int getOffset(){
        return getPageNumber() * getPageSize();
    }
}
