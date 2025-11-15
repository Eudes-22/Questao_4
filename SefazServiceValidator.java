// Validador que consulta o serviço SEFAZ (externo).
// Deve ser executado apenas quando anteriores OK — configurado na chain.
public class SefazServiceValidator implements Validator {
    @Override
    public ValidationResult validate(NFeDocument doc) throws Exception {
        // Em produção: chamada HTTP SOAP/REST para SEFAZ, com retry/backoff.
        Object sefazOk = doc.getMetadata().get("sefazOk");
        if (sefazOk instanceof Boolean && !(Boolean) sefazOk) {
            return ValidationResult.fail("SefazServiceValidator", "SEFAZ rejeitou a NF-e.");
        }
        return ValidationResult.ok("SefazServiceValidator");
    }
}
