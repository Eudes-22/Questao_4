import java.util.HashMap;
import java.util.Map;

// Representa a NF-e em memória. Contém um mapa 'metadata' para flags
// simuladas (para facilitar testes) e estado que pode ser modificado por validadores.
// Implementa createSnapshot/restore como Memento simples para rollback.
public class NFeDocument {
    private String xml;
    private String numero;
    private final Map<String,Object> metadata = new HashMap<>();

    // Simula se inserido no BD (DatabaseValidator altera isso)
    private boolean insertedToDb = false;

    public NFeDocument(String numero, String xml) {
        this.numero = numero;
        this.xml = xml;
    }

    // getters / setters
    public String getXml() { return xml; }
    public void setXml(String xml) { this.xml = xml; }
    public String getNumero() { return numero; }
    public Map<String,Object> getMetadata() { return metadata; }
    public boolean isInsertedToDb() { return insertedToDb; }
    public void setInsertedToDb(boolean v) { this.insertedToDb = v; }

    // ===== Memento / Snapshot =====
    public Snapshot createSnapshot() {
        return new Snapshot(xml, numero, new HashMap<>(metadata), insertedToDb);
    }

    public void restore(Snapshot s) {
        this.xml = s.xml;
        this.numero = s.numero;
        this.metadata.clear();
        this.metadata.putAll(s.metadata);
        this.insertedToDb = s.insertedToDb;
    }

    public static class Snapshot {
        private final String xml;
        private final String numero;
        private final Map<String,Object> metadata;
        private final boolean insertedToDb;
        private Snapshot(String xml, String numero, Map<String,Object> metadata, boolean insertedToDb) {
            this.xml = xml; this.numero = numero; this.metadata = metadata; this.insertedToDb = insertedToDb;
        }
    }

    @Override
    public String toString() {
        return "NFeDocument{" +
                "numero='" + numero + '\'' +
                ", xml='" + (xml==null? "null": xml.substring(0, Math.min(20, xml.length()))) + "..." +
                "', metadata=" + metadata +
                ", insertedToDb=" + insertedToDb +
                '}';
    }
}

