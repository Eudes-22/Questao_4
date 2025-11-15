import java.util.concurrent.*;

// Executor que roda um Validator com timeout.
// Separar essa responsabilidade facilita testes e respeito ao Single Responsibility Principle.
public class ValidatorExecutor {

    // Executor compartilhado (recomendado criar e gerenciar externamente)
    private final ExecutorService pool;

    public ValidatorExecutor(ExecutorService pool) {
        this.pool = pool;
    }

    
    // Executa o validador com timeout em ms.
    // Lança TimeoutException em caso de estouro de tempo.
    
    public ValidationResult executeWithTimeout(Validator validator, NFeDocument doc, long timeoutMs) throws Exception {
        Future<ValidationResult> f = pool.submit(() -> validator.validate(doc));
        try {
            return f.get(timeoutMs, TimeUnit.MILLISECONDS);
        } catch (TimeoutException te) {
            f.cancel(true);
            throw new TimeoutException("Validator timed out after " + timeoutMs + "ms");
        } catch (ExecutionException ee) {
            Throwable c = ee.getCause();
            if (c instanceof Exception) throw (Exception) c;
            throw new Exception(c);
        }
    }
}

