// Abstração de validador: cada validador implementa esta interface.
// Segue DIP (depende da abstração) e ISP (apenas métodos necessários).

@FunctionalInterface
public interface Validator {
    
    // Executa a validação (pode lançar exceção para indicar erro inesperado).
    ValidationResult validate(NFeDocument doc) throws Exception;
}

