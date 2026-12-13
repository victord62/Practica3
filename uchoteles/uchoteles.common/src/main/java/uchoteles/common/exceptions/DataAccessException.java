package uchoteles.common.exceptions;

public class DataAccessException extends RuntimeException {
	
	private static final long serialVersionUID = 1L;

	public DataAccessException(String string) {
		super(string);
	}
	
	public DataAccessException() {
		super();
	}
}
