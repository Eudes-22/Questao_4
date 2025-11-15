// Circuit Breaker simples que abre após 'threshold' falhas consecutivas.
// Em produção você poderia adicionar half-open, cooldown, timestamps, etc.
public class CircuitBreaker {
    private final int threshold;
    private int consecutiveFailures = 0;
    private boolean open = false;

    public CircuitBreaker(int threshold) { this.threshold = threshold; }

    public synchronized void recordSuccess() {
        consecutiveFailures = 0;
        // opcional: se estava open, implementaria lógica de half-open etc.
    }

    public synchronized void recordFailure() {
        consecutiveFailures++;
        if (consecutiveFailures >= threshold) open = true;
    }

    public synchronized boolean isOpen() { return open; }

    public synchronized void reset() { open = false; consecutiveFailures = 0; }
}

