package exception;

public class ValidationException extends RuntimeException{

    public ValidationException(String mesg){
        super(mesg);
    }

    public ValidationException(String msg, Throwable cause){
        super(msg, cause);
    }

}
