package itms.data;

/** Sample data could not be read or is inconsistent. The message names the file and line. */
public class DataLoadException extends Exception {

    private static final long serialVersionUID = 1L;

    public DataLoadException(String message) {
        super(message);
    }

    public DataLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
