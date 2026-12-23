package nonprofit.repository;

// Unchecked exception for Supabase REST or Auth errors.
public class SupabaseException extends RuntimeException {
    public SupabaseException(String message) {
        super(message);
    }

    public SupabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
