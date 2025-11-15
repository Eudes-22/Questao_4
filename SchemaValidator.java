// Validador de Schema XML contra XSD.
// - Responsabilidade única: validar estrutura.
public class SchemaValidator implements Validator {
    @Override
    public ValidationResult validate(NFeDocument doc) {
        // Em produção: carregar XSD e validar via javax.xml.validation
        if (doc.getXml() == null || !doc.getXml().contains("<NFe")) {
            return ValidationResult.fail("SchemaValidator", "XML não contém elemento <NFe>.");
        }
        return ValidationResult.ok("SchemaValidator");
    }
}

