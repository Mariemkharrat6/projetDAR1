package java.com.bnpl.common.exceptions;

import java.io.Serializable;

public class BNPLException extends Exception implements Serializable {
    public BNPLException(String message) {
        super(message);
    }

    public BNPLException(String message, Throwable cause) {
        super(message, cause);
    }
}
