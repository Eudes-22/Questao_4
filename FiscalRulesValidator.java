// Validador de regras fiscais (cálculo de impostos).
// Deve rodar apenas se anteriores passarem — isso é configurado na chain (predicate).
public class FiscalRulesValidator implements Validator {
    @Override
    public ValidationResult validate(NFeDocument doc) {
        Object badTax = doc.getMetadata().get("invalidTax");
        if (badTax instanceof Boolean && (Boolean) badTax) {
            return ValidationResult.fail("FiscalRulesValidator", "Cálculo de imposto inconsistente.");
        }
        return ValidationResult.ok("FiscalRulesValidator");
    }
}

