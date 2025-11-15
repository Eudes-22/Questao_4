// Validador de Certificado Digital (expiração & revogação).
// Em produção consultaria uma CRL/OCSP e verificaria data de validade.
public class CertificateValidator implements Validator {
    @Override
    public ValidationResult validate(NFeDocument doc) {
        Object certFlag = doc.getMetadata().get("certValid");
        if (certFlag instanceof Boolean && !(Boolean) certFlag) {
            return ValidationResult.fail("CertificateValidator", "Certificado expirado/ revogado.");
        }
        return ValidationResult.ok("CertificateValidator");
    }
}
