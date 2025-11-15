// Separação de responsabilidades: somente validadores que modificam o documento
// implementam essa interface e sabem como reverter suas mudanças.
// Segue Interface Segregation (IS).
public interface TransactionalValidator extends Validator {
    
    // Restaura o estado original usando o snapshot fornecido.
    
    void rollback(NFeDocument doc, NFeDocument.Snapshot snapshot) throws Exception;
}

