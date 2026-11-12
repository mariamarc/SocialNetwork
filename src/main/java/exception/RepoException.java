package exception;

public class RepoException extends RuntimeException{

    public RepoException(String msg){
        super(msg);
    }

    public RepoException(String msg, Throwable cause){
        super(msg, cause);
    }
}
