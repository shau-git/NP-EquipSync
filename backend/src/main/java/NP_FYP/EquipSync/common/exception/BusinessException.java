package NP_FYP.EquipSync.common.exception;

import lombok.Getter;


@Getter
// a custom exception related to the business logic
public class BusinessException extends RuntimeException {
    private final ErrorCode errorCode;
    private final Object[] args;

    // constructor
    public BusinessException(final ErrorCode errorCode, final Object... args) { // ...  means passing a var args
        super(getFormatterMessage(errorCode, args)); // => super(errorCode.getDefaultMessage());
        this.errorCode = errorCode;
        this.args = args;
    }

    private static String getFormatterMessage(ErrorCode errorCode, Object[] args) {
        //System.out.println(errorCode.getDefaultMessage() + " ------------------------ BusinessException.java , line 20");
        if(args != null && args.length > 0) {
            return String.format(errorCode.getDefaultMessage(), args);
        }
        return errorCode.getDefaultMessage();
    }
}
