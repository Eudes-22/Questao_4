// Resultado padrão de uma validação.
public class ValidationResult {
    private final boolean success;
    private final String message;
    private final String validatorName;

    public ValidationResult(boolean success, String message, String validatorName) {
        this.success = success;
        this.message = message;
        this.validatorName = validatorName;
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public String getValidatorName() { return validatorName; }

    public static ValidationResult ok(String validatorName) {
        return new ValidationResult(true, "OK", validatorName);
    }
    public static ValidationResult fail(String validatorName, String message) {
        return new ValidationResult(false, message, validatorName);
    }

    @Override
    public String toString() {
        return (success ? "[OK] " : "[FAIL] ") + validatorName + " - " + message;
    }
}

