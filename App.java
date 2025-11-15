import java.util.concurrent.Executors;
import java.util.function.Predicate;

public class App {
    public static void main(String[] args) {
        // Executor compartilhado para timeouts
        ValidatorExecutor executor = new ValidatorExecutor(Executors.newCachedThreadPool());
        CircuitBreaker cb = new CircuitBreaker(3); // abre após 3 falhas
        ValidationChain chain = new ValidationChain(executor, cb);

        // Predicado que verifica se últimos validadores passaram — usado para condicionalidade
        Predicate<ValidationChain.State> previousPassed = s -> s.lastSuccess;

        // Monta a cadeia. Note: passamos timeout específico por nó (ms).
        chain.add(new SchemaValidator(), 1000, s -> true);            // sempre
        chain.add(new CertificateValidator(), 800, s -> true);        // sempre
        chain.add(new DatabaseValidator(), 1500, previousPassed);     // executa apenas se anteriores passarem
        chain.add(new FiscalRulesValidator(), 1200, previousPassed);  // restrição: só se anteriores passarem
        chain.add(new SefazServiceValidator(), 3000, previousPassed); // restrição: só se anteriores passarem

        // Documentos de teste
        NFeDocument doc = new NFeDocument("12345", "<NFe>conteudo</NFe>");
        // flags para simular diferentes cenários:
        doc.getMetadata().put("certValid", true);
        doc.getMetadata().put("duplicate", false);
        doc.getMetadata().put("invalidTax", false);
        doc.getMetadata().put("sefazOk", true);

        System.out.println("Antes: " + doc);
        ValidationResult result = chain.run(doc);
        System.out.println("Resultado: " + result);
        System.out.println("Depois: " + doc);

        // Observação: encerre o pool do executor quando apropriado (não mostrado aqui).
        System.exit(0);
    }
}
