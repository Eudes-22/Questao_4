import java.util.*;
import java.util.concurrent.TimeoutException;
import java.util.function.Predicate;

// Engine que monta e executa a cadeia de validadores.
// Responsabilidades:
// - Respeitar predicates condicionais por nó (executar somente se condição satisfazer)
// - Aplicar timeout por validador via ValidatorExecutor
// - Gerenciar CircuitBreaker (interromper cadeia quando aberto)
// - Suportar rollback para validadores transacionais (em caso de falha posterior)
// Esse design usa Chain of Responsibility (para encadeamento) + Strategy (Predicate para política condicional).
public class ValidationChain {

    private static class Node {
        final Validator validator;
        final long timeoutMs;
        final Predicate<State> shouldRun;
        Node(Validator v, long timeoutMs, Predicate<State> shouldRun) {
            this.validator = v; this.timeoutMs = timeoutMs; this.shouldRun = shouldRun;
        }
    }

    public static class State {
        public boolean lastSuccess = true;
        public String lastValidator = null;
        public String lastMessage = null;
    }

    private final List<Node> nodes = new ArrayList<>();
    private final ValidatorExecutor executor;
    private final CircuitBreaker circuitBreaker;
    // Stack para rollback: guarda pares (TransactionalValidator, Snapshot) na ordem de execução
    private final Deque<Map.Entry<TransactionalValidator, NFeDocument.Snapshot>> txStack = new ArrayDeque<>();

    public ValidationChain(ValidatorExecutor executor, CircuitBreaker cb) {
        this.executor = executor;
        this.circuitBreaker = cb;
    }

    public void add(Validator v, long timeoutMs, Predicate<State> shouldRun) {
        nodes.add(new Node(v, timeoutMs, shouldRun));
    }

    
    // Executa a cadeia de validação conforme regras.
    
    public ValidationResult run(NFeDocument doc) {
        if (circuitBreaker.isOpen()) {
            return ValidationResult.fail("Chain", "Circuit breaker aberto, validações suspensas.");
        }

        State state = new State();

        for (Node node : nodes) {
            if (!node.shouldRun.test(state)) {
                // pular condicionalmente
                System.out.println("[CHAIN] Pulando " + node.validator.getClass().getSimpleName());
                continue;
            }

            System.out.println("[CHAIN] Executando " + node.validator.getClass().getSimpleName());
            try {
                // antes de executar, se é transacional, criamos snapshot (para possível rollback)
                NFeDocument.Snapshot snapshot = null;
                if (node.validator instanceof TransactionalValidator) {
                    snapshot = doc.createSnapshot();
                }

                ValidationResult res = executor.executeWithTimeout(node.validator, doc, node.timeoutMs);

                if (res.isSuccess()) {
                    circuitBreaker.recordSuccess();
                    state.lastSuccess = true;
                    state.lastValidator = res.getValidatorName();
                    state.lastMessage = res.getMessage();
                    // se transacional e sucesso, empilha para rollback futuro
                    if (node.validator instanceof TransactionalValidator) {
                        txStack.push(new AbstractMap.SimpleEntry<>((TransactionalValidator) node.validator, snapshot));
                    }
                    // continua para o próximo
                    continue;
                } else {
                    // validação falhou — registra no circuito e faz rollback
                    circuitBreaker.recordFailure();
                    state.lastSuccess = false;
                    state.lastValidator = res.getValidatorName();
                    state.lastMessage = res.getMessage();
                    System.out.println("[CHAIN] Falha em " + res.getValidatorName() + " -> " + res.getMessage());
                    rollbackAll(doc);
                    // se circuit breaker abriu após essa falha, reporta isso
                    if (circuitBreaker.isOpen()) {
                        return ValidationResult.fail(res.getValidatorName(), "Falha e circuit breaker abriu: " + res.getMessage());
                    }
                    return res;
                }

            } catch (TimeoutException te) {
                circuitBreaker.recordFailure();
                System.out.println("[CHAIN] Timeout em " + node.validator.getClass().getSimpleName() + " : " + te.getMessage());
                rollbackAll(doc);
                if (circuitBreaker.isOpen()) {
                    return ValidationResult.fail("Timeout", "Timeout e circuit breaker abriu.");
                }
                return ValidationResult.fail("Timeout", "Timeout no validador: " + te.getMessage());
            } catch (Exception ex) {
                circuitBreaker.recordFailure();
                System.out.println("[CHAIN] Erro em " + node.validator.getClass().getSimpleName() + " : " + ex.getMessage());
                rollbackAll(doc);
                if (circuitBreaker.isOpen()) {
                    return ValidationResult.fail("Erro", "Erro e circuit breaker abriu: " + ex.getMessage());
                }
                return ValidationResult.fail("Erro", "Erro no validador: " + ex.getMessage());
            }
        }

        // todas as validações (necessárias) concluídas com sucesso
        return ValidationResult.ok("Chain");
    }

    private void rollbackAll(NFeDocument doc) {
        while (!txStack.isEmpty()) {
            Map.Entry<TransactionalValidator, NFeDocument.Snapshot> e = txStack.pop();
            try {
                System.out.println("[ROLLBACK] Executando rollback em " + e.getKey().getClass().getSimpleName());
                e.getKey().rollback(doc, e.getValue());
            } catch (Exception ex) {
                // log e continuar (não deixamos o rollback impedir outros rollbacks)
                System.err.println("[ROLLBACK] Falha ao reverter: " + ex.getMessage());
            }
        }
    }
}

