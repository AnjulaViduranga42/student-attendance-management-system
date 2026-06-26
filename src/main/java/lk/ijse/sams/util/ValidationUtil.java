package lk.ijse.sams.util;

public class ValidationUtil {
    private ValidationUtil() {
    }

    // Shared validation helper prevents duplicated null/empty checks across services.
    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
