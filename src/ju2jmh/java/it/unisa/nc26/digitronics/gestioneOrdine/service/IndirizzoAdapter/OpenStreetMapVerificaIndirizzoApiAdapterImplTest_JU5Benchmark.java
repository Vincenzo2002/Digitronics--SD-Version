package it.unisa.nc26.digitronics.gestioneOrdine.service.IndirizzoAdapter;

// Generato con JU2JMH da OpenStreetMapVerificaIndirizzoApiAdapterImplTest (src/test/java) e rinominato con il suffisso _JU5Benchmark
// per non duplicare la classe originale. Aggiunta a mano solo la configurazione di _Benchmark.

import com.fasterxml.jackson.core.JsonProcessingException;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Test di unità di {@link OpenStreetMapVerificaIndirizzoApiAdapterImpl}: costruzione dell'URL,
 * interpretazione della risposta JSON di Nominatim e chiamata HTTP. Nessun test effettua chiamate
 * di rete: le risposte dell'API sono stringhe JSON scritte nel test e la connessione è un mock.
 *
 * <p>La classe e i test {@code contieneIndirizzo_*} sono {@code public} di proposito: JU2JMH
 * converte in benchmark solo test pubblici (vedi {@code src/ju2jmh/java}). Non ridurne la visibilità.</p>
 */
public class OpenStreetMapVerificaIndirizzoApiAdapterImplTest_JU5Benchmark {

    private static final String RISPOSTA_ROMA = """
        [{"address": {"road": "Via Antonio Cantore", "city": "Roma", "postcode": "00195"}}]
        """;

    // --- Costruzione dell'URL ---
    /**
     * L'URL contiene la query codificata ed è limitato all'Italia.
     */
    @Test
    void costruisciUrl_componeLaQueryPerNominatim() {
        String url = OpenStreetMapVerificaIndirizzoApiAdapterImpl.costruisciUrl("Piazza Duomo", "84011", "Pogerola");
        assertEquals("https://nominatim.openstreetmap.org/search" + "?q=Piazza+Duomo%2C+84011%2C+Pogerola%2C+Italia&format=json&addressdetails=1&countrycodes=it", url);
    }

    @Test
    void costruisciUrl_codificaICaratteriSpecialiNelParametroDiRicerca() {
        String url = OpenStreetMapVerificaIndirizzoApiAdapterImpl.costruisciUrl("Via Città 100% + A & B #2", "00100", "Roma");
        URI indirizzo = URI.create(url);
        assertEquals("q=Via+Citt%C3%A0+100%25+%2B+A+%26+B+%232%2C+00100%2C+Roma%2C+Italia" + "&format=json&addressdetails=1&countrycodes=it", indirizzo.getRawQuery());
        assertNull(indirizzo.getFragment());
    }

    // --- Indirizzo trovato ---
    @Test
    public void contieneIndirizzo_corrispondenzaEsatta_true() throws JsonProcessingException {
        assertTrue(OpenStreetMapVerificaIndirizzoApiAdapterImpl.contieneIndirizzo(RISPOSTA_ROMA, "Via Antonio Cantore", "00195", "Roma"));
    }

    /**
     * Città e via vengono confrontate senza distinguere maiuscole e minuscole.
     */
    @Test
    public void contieneIndirizzo_maiuscoleDiverse_true() throws JsonProcessingException {
        assertTrue(OpenStreetMapVerificaIndirizzoApiAdapterImpl.contieneIndirizzo(RISPOSTA_ROMA, "via antonio cantore", "00195", "ROMA"));
    }

    /**
     * La via indicata può essere solo una parte del nome restituito.
     */
    @Test
    public void contieneIndirizzo_viaParziale_true() throws JsonProcessingException {
        assertTrue(OpenStreetMapVerificaIndirizzoApiAdapterImpl.contieneIndirizzo(RISPOSTA_ROMA, "Cantore", "00195", "Roma"));
    }

    /**
     * Una frazione (hamlet) vale come città.
     */
    @Test
    public void contieneIndirizzo_cittaComeFrazione_true() throws JsonProcessingException {
        String json = """
            [{"address": {"road": "Piazza Duomo", "hamlet": "Pogerola", "postcode": "84011"}}]
            """;
        assertTrue(OpenStreetMapVerificaIndirizzoApiAdapterImpl.contieneIndirizzo(json, "Piazza Duomo", "84011", "Pogerola"));
    }

    /**
     * Un paese (village) vale come città.
     */
    @Test
    public void contieneIndirizzo_cittaComePaese_true() throws JsonProcessingException {
        String json = """
            [{"address": {"road": "Via Roma", "village": "Furore", "postcode": "84010"}}]
            """;
        assertTrue(OpenStreetMapVerificaIndirizzoApiAdapterImpl.contieneIndirizzo(json, "Via Roma", "84010", "Furore"));
    }

    /**
     * Basta che uno dei risultati corrisponda, anche se i precedenti non hanno l'indirizzo.
     */
    @Test
    public void contieneIndirizzo_secondoRisultatoCorrisponde_true() throws JsonProcessingException {
        String json = """
            [{"display_name": "senza address"},
             {"address": {"road": "Via Antonio Cantore", "city": "Roma", "postcode": "00195"}}]
            """;
        assertTrue(OpenStreetMapVerificaIndirizzoApiAdapterImpl.contieneIndirizzo(json, "Via Antonio Cantore", "00195", "Roma"));
    }

    // --- Indirizzo non trovato ---
    @Test
    public void contieneIndirizzo_nessunRisultato_false() throws JsonProcessingException {
        assertFalse(OpenStreetMapVerificaIndirizzoApiAdapterImpl.contieneIndirizzo("[]", "Via Antonio Cantore", "00195", "Roma"));
    }

    @Test
    public void contieneIndirizzo_rispostaNonArray_false() throws JsonProcessingException {
        assertFalse(OpenStreetMapVerificaIndirizzoApiAdapterImpl.contieneIndirizzo("{}", "Via Antonio Cantore", "00195", "Roma"));
    }

    @Test
    public void contieneIndirizzo_capDiverso_false() throws JsonProcessingException {
        assertFalse(OpenStreetMapVerificaIndirizzoApiAdapterImpl.contieneIndirizzo(RISPOSTA_ROMA, "Via Antonio Cantore", "00196", "Roma"));
    }

    @Test
    public void contieneIndirizzo_cittaDiversa_false() throws JsonProcessingException {
        assertFalse(OpenStreetMapVerificaIndirizzoApiAdapterImpl.contieneIndirizzo(RISPOSTA_ROMA, "Via Antonio Cantore", "00195", "Milano"));
    }

    @Test
    public void contieneIndirizzo_viaDiversa_false() throws JsonProcessingException {
        assertFalse(OpenStreetMapVerificaIndirizzoApiAdapterImpl.contieneIndirizzo(RISPOSTA_ROMA, "Via Nazionale", "00195", "Roma"));
    }

    @Test
    public void contieneIndirizzo_risultatoSenzaAddress_false() throws JsonProcessingException {
        assertFalse(OpenStreetMapVerificaIndirizzoApiAdapterImpl.contieneIndirizzo("[{\"display_name\": \"Roma\"}]", "Via Antonio Cantore", "00195", "Roma"));
    }

    @Test
    public void contieneIndirizzo_jsonNonValido_lanciaEccezione() {
        assertThrows(JsonProcessingException.class, () -> OpenStreetMapVerificaIndirizzoApiAdapterImpl.contieneIndirizzo("non è json", "Via Antonio Cantore", "00195", "Roma"));
    }

    // --- Verifica completa con la connessione HTTP simulata ---
    /**
     * Adapter la cui connessione verso Nominatim è sostituita da {@code connessione}.
     */
    private static OpenStreetMapVerificaIndirizzoApiAdapterImpl adapterCon(HttpURLConnection connessione) {
        return new OpenStreetMapVerificaIndirizzoApiAdapterImpl() {

            @Override
            HttpURLConnection apriConnessione(String url) {
                return connessione;
            }
        };
    }

    private static HttpURLConnection connessioneCheRisponde(int codice, String corpo) throws IOException {
        HttpURLConnection connessione = mock(HttpURLConnection.class);
        when(connessione.getResponseCode()).thenReturn(codice);
        when(connessione.getInputStream()).thenReturn(new ByteArrayInputStream(corpo.getBytes(StandardCharsets.UTF_8)));
        return connessione;
    }

    /**
     * Percorso critico: la richiesta è una GET con User-Agent e la risposta contiene l'indirizzo.
     */
    @Test
    void verifica_indirizzoTrovato_true() throws IOException {
        HttpURLConnection connessione = connessioneCheRisponde(200, RISPOSTA_ROMA);
        assertTrue(adapterCon(connessione).verifica("Via Antonio Cantore", "00195", "Roma"));
        verify(connessione).setRequestMethod("GET");
        verify(connessione).setRequestProperty("User-Agent", "Mozilla/5.0 (compatible; Digitronics/1.0)");
    }

    /**
     * Una risposta su più righe viene letta per intero.
     */
    @Test
    void verifica_rispostaSuPiuRighe_true() throws IOException {
        String json = "[{\"address\":\n {\"road\": \"Via Antonio Cantore\",\n" + " \"city\": \"Roma\", \"postcode\": \"00195\"}}]";
        assertTrue(adapterCon(connessioneCheRisponde(200, json)).verifica("Via Antonio Cantore", "00195", "Roma"));
    }

    @Test
    void verifica_indirizzoNonTrovato_false() throws IOException {
        assertFalse(adapterCon(connessioneCheRisponde(200, "[]")).verifica("Via Inesistente", "00000", "Nessuna"));
    }

    /**
     * Un codice HTTP diverso da 200 è un errore della verifica.
     */
    @Test
    void verifica_rispostaNon200_lanciaEccezione() throws IOException {
        HttpURLConnection connessione = connessioneCheRisponde(503, "");
        RuntimeException ex = assertThrows(RuntimeException.class, () -> adapterCon(connessione).verifica("Via Antonio Cantore", "00195", "Roma"));
        assertEquals("Errore durante la verifica dell'indirizzo: " + "Errore durante la connessione all'API di OpenStreetMap: 503", ex.getMessage());
    }

    /**
     * Un errore di rete diventa un errore della verifica, con la causa originale.
     */
    @Test
    void verifica_erroreDiRete_lanciaEccezione() throws IOException {
        HttpURLConnection connessione = mock(HttpURLConnection.class);
        IOException causa = new IOException("rete non raggiungibile");
        when(connessione.getResponseCode()).thenThrow(causa);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> adapterCon(connessione).verifica("Via Antonio Cantore", "00195", "Roma"));
        assertSame(causa, ex.getCause());
    }

    /**
     * Senza sostituzioni l'adapter apre una connessione HTTP verso l'URL indicato (senza inviarla).
     */
    @Test
    void apriConnessione_creaConnessioneHttpVersoLUrl() throws IOException {
        String url = OpenStreetMapVerificaIndirizzoApiAdapterImpl.costruisciUrl("Via Roma", "84010", "Furore");
        HttpURLConnection connessione = new OpenStreetMapVerificaIndirizzoApiAdapterImpl().apriConnessione(url);
        assertEquals(url, connessione.getURL().toString());
    }

    // Configurazione aggiunta a mano (JU2JMH non la genera): la stessa dei benchmark in src/jmh/java,
    // compreso il warmup dinamico con AMBER (vedi i benchmark in src/jmh/java per le opzioni da riga di comando)
    @org.openjdk.jmh.annotations.DynamicHalt(model = "oscnn")
    @org.openjdk.jmh.annotations.Fork(2)
    @org.openjdk.jmh.annotations.Warmup(iterations = 10, time = 1, timeUnit = java.util.concurrent.TimeUnit.SECONDS)
    @org.openjdk.jmh.annotations.Measurement(iterations = 10, time = 1, timeUnit = java.util.concurrent.TimeUnit.SECONDS)
    @org.openjdk.jmh.annotations.BenchmarkMode(org.openjdk.jmh.annotations.Mode.AverageTime)
    @org.openjdk.jmh.annotations.OutputTimeUnit(java.util.concurrent.TimeUnit.MICROSECONDS)
    @org.openjdk.jmh.annotations.State(org.openjdk.jmh.annotations.Scope.Thread)
    public static class _Benchmark extends se.chalmers.ju2jmh.api.JU2JmhBenchmark {

        @org.openjdk.jmh.annotations.Benchmark
        public void benchmark_contieneIndirizzo_corrispondenzaEsatta_true() throws java.lang.Throwable {
            this.createImplementation();
            this.runBenchmark(this.implementation()::contieneIndirizzo_corrispondenzaEsatta_true, this.description("contieneIndirizzo_corrispondenzaEsatta_true"));
        }

        @org.openjdk.jmh.annotations.Benchmark
        public void benchmark_contieneIndirizzo_secondoRisultatoCorrisponde_true() throws java.lang.Throwable {
            this.createImplementation();
            this.runBenchmark(this.implementation()::contieneIndirizzo_secondoRisultatoCorrisponde_true, this.description("contieneIndirizzo_secondoRisultatoCorrisponde_true"));
        }

        @org.openjdk.jmh.annotations.Benchmark
        public void benchmark_contieneIndirizzo_nessunRisultato_false() throws java.lang.Throwable {
            this.createImplementation();
            this.runBenchmark(this.implementation()::contieneIndirizzo_nessunRisultato_false, this.description("contieneIndirizzo_nessunRisultato_false"));
        }

        private OpenStreetMapVerificaIndirizzoApiAdapterImplTest_JU5Benchmark implementation;

        @java.lang.Override
        public void createImplementation() throws java.lang.Throwable {
            this.implementation = new OpenStreetMapVerificaIndirizzoApiAdapterImplTest_JU5Benchmark();
        }

        @java.lang.Override
        public OpenStreetMapVerificaIndirizzoApiAdapterImplTest_JU5Benchmark implementation() {
            return this.implementation;
        }
    }
}
