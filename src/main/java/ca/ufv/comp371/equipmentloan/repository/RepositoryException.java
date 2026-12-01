package ca.ufv.comp371.equipmentloan.repository;

/*
Storage-neutral failure raised by any repository implementation.
Services and the UI catch this, never a MongoDB driver exception.
*/
public class RepositoryException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}