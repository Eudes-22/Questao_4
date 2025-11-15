// Validador que verifica duplicidade e realiza uma 'inserção preliminar'.
// É Transactional: sabe como reverter sua alteração via rollback.
// Em produção, essa inserção deveria usar transação do banco — preferível do que rollback na aplicação.
public class DatabaseValidator implements TransactionalValidator {

    @Override
    public ValidationResult validate(NFeDocument doc) throws Exception {
        Object duplicate = doc.getMetadata().get("duplicate");
        if (duplicate instanceof Boolean && (Boolean) duplicate) {
            return ValidationResult.fail("DatabaseValidator", "Duplicidade detectada.");
        }
        // simula inserção preliminar
        doc.setInsertedToDb(true);
        doc.getMetadata().put("dbId", "SIMULADO-" + System.currentTimeMillis());
        return ValidationResult.ok("DatabaseValidator");
    }

    @Override
    public void rollback(NFeDocument doc, NFeDocument.Snapshot snapshot) throws Exception {
        // restaura snapshot (método genérico)
        doc.restore(snapshot);
        System.out.println("[DatabaseValidator] rollback efetuado: inserção preliminar revertida.");
    }
}
