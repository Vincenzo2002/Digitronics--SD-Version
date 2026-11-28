package it.unisa.nc26.digitronics.gestioneOrdine.controller;

// Generato con JU2JMH da ValidaDatiCheckoutTest (src/test/java) e rinominato con il suffisso _JU5Benchmark
// per non duplicare la classe originale. Aggiunta a mano solo la configurazione di _Benchmark.

import it.unisa.nc26.digitronics.utils.MyServletException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test di unità di {@link GestioneOrdineServlet#validaDatiCheckout}, che controlla il formato
 * dei campi del form di checkout e la scadenza della carta di credito.
 *
 * <p>Classe e metodi sono {@code public} di proposito: JU2JMH converte in benchmark solo
 * test pubblici (vedi {@code src/ju2jmh/java}). Non ridurne la visibilità.</p>
 */
public class ValidaDatiCheckoutTest_JU5Benchmark {

    /**
     * Scadenza lontana: il caso valido resta valido in qualunque giorno venga eseguito.
     */
    private static final String SCADENZA_VALIDA = "12/99";

    private static void valida(String cap, String numeroCarta, String scadenzaCarta) throws MyServletException {
        GestioneOrdineServlet.validaDatiCheckout("Mario", "Rossi", "Via Giovanni Paolo II", "132", cap, "Fisciano", "+393331234567", "Mario Rossi", "123", numeroCarta, scadenzaCarta);
    }

    /**
     * Percorso critico: con tutti i campi corretti nessun controllo fallisce.
     */
    @Test
    public void datiValidi_nessunaEccezione() {
        assertDoesNotThrow(() -> valida("84084", "4111111111111111", SCADENZA_VALIDA));
    }

    /**
     * Il numero della carta può essere scritto a gruppi di quattro cifre separati da spazi.
     */
    @Test
    public void numeroCartaConSpazi_accettato() {
        assertDoesNotThrow(() -> valida("84084", "4111 1111 1111 1111", SCADENZA_VALIDA));
    }

    /**
     * Il CAP deve essere composto da esattamente cinque cifre.
     */
    @Test
    public void capNonNumerico_lanciaEccezione() {
        MyServletException ex = assertThrows(MyServletException.class, () -> valida("84O84", "4111111111111111", SCADENZA_VALIDA));
        assertEquals("CAP non valido. Deve contenere esattamente 5 caratteri numerici", ex.getMessage());
    }

    /**
     * Una carta scaduta viene rifiutata anche se tutti i formati sono corretti.
     */
    @Test
    public void cartaScaduta_lanciaEccezione() {
        MyServletException ex = assertThrows(MyServletException.class, () -> valida("84084", "4111111111111111", "01/20"));
        assertEquals("La carta di credito è scaduta.", ex.getMessage());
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
        public void benchmark_datiValidi_nessunaEccezione() throws java.lang.Throwable {
            this.createImplementation();
            this.runBenchmark(this.implementation()::datiValidi_nessunaEccezione, this.description("datiValidi_nessunaEccezione"));
        }

        @org.openjdk.jmh.annotations.Benchmark
        public void benchmark_cartaScaduta_lanciaEccezione() throws java.lang.Throwable {
            this.createImplementation();
            this.runBenchmark(this.implementation()::cartaScaduta_lanciaEccezione, this.description("cartaScaduta_lanciaEccezione"));
        }

        private ValidaDatiCheckoutTest_JU5Benchmark implementation;

        @java.lang.Override
        public void createImplementation() throws java.lang.Throwable {
            this.implementation = new ValidaDatiCheckoutTest_JU5Benchmark();
        }

        @java.lang.Override
        public ValidaDatiCheckoutTest_JU5Benchmark implementation() {
            return this.implementation;
        }
    }
}
