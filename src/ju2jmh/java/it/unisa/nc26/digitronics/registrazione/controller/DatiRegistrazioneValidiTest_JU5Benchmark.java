package it.unisa.nc26.digitronics.registrazione.controller;

// Generato con JU2JMH da DatiRegistrazioneValidiTest (src/test/java) e rinominato con il suffisso _JU5Benchmark
// per non duplicare la classe originale. Aggiunta a mano solo la configurazione di _Benchmark.

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test di unità di {@link RegistrazioneServlet#datiRegistrazioneValidi}, che controlla
 * il formato di nome, cognome, email e password inseriti nel form di registrazione.
 *
 * <p>Classe e metodi sono {@code public} di proposito: JU2JMH converte in benchmark solo
 * test pubblici (vedi {@code src/ju2jmh/java}). Non ridurne la visibilità.</p>
 */
public class DatiRegistrazioneValidiTest_JU5Benchmark {

    /**
     * Percorso critico: dati corretti, tutti i controlli vengono eseguiti e superati.
     */
    @Test
    public void datiValidi_true() {
        assertTrue(RegistrazioneServlet.datiRegistrazioneValidi("Mario", "Rossi", "mario.rossi@studenti.unisa.it", "password1"));
    }

    /**
     * Un'email senza dominio di primo livello non è valida.
     */
    @Test
    public void emailSenzaDominio_false() {
        assertFalse(RegistrazioneServlet.datiRegistrazioneValidi("Mario", "Rossi", "mario.rossi@unisa", "password1"));
    }

    /**
     * La password deve avere almeno 8 caratteri.
     */
    @Test
    public void passwordTroppoCorta_false() {
        assertFalse(RegistrazioneServlet.datiRegistrazioneValidi("Mario", "Rossi", "mario.rossi@studenti.unisa.it", "pass1"));
    }

    /**
     * Un campo mancante rende i dati non validi senza lanciare eccezioni.
     */
    @Test
    public void nomeMancante_false() {
        assertFalse(RegistrazioneServlet.datiRegistrazioneValidi(null, "Rossi", "mario.rossi@studenti.unisa.it", "password1"));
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
        public void benchmark_datiValidi_true() throws java.lang.Throwable {
            this.createImplementation();
            this.runBenchmark(this.implementation()::datiValidi_true, this.description("datiValidi_true"));
        }

        @org.openjdk.jmh.annotations.Benchmark
        public void benchmark_emailSenzaDominio_false() throws java.lang.Throwable {
            this.createImplementation();
            this.runBenchmark(this.implementation()::emailSenzaDominio_false, this.description("emailSenzaDominio_false"));
        }

        private DatiRegistrazioneValidiTest_JU5Benchmark implementation;

        @java.lang.Override
        public void createImplementation() throws java.lang.Throwable {
            this.implementation = new DatiRegistrazioneValidiTest_JU5Benchmark();
        }

        @java.lang.Override
        public DatiRegistrazioneValidiTest_JU5Benchmark implementation() {
            return this.implementation;
        }
    }
}
