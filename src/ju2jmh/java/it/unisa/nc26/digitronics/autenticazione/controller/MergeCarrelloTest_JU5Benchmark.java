package it.unisa.nc26.digitronics.autenticazione.controller;

// Generato con JU2JMH da MergeCarrelloTest (src/test/java) e rinominato con il suffisso _JU5Benchmark
// per non duplicare la classe originale. Aggiunta a mano solo la configurazione di _Benchmark.

import it.unisa.nc26.digitronics.model.bean.ItemCarrello;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test di unità di {@link AutenticazioneServlet#mergeCarrello}, che al login unisce il
 * carrello della sessione a quello salvato nel database.
 *
 * <p>Classe e metodi sono {@code public} di proposito: JU2JMH converte in benchmark solo
 * test pubblici (vedi {@code src/ju2jmh/java}). Non ridurne la visibilità.</p>
 */
public class MergeCarrelloTest_JU5Benchmark {

    private static ItemCarrello item(int idProdotto, int quantità) {
        ItemCarrello item = new ItemCarrello();
        item.setIdUtente(1);
        item.setIdProdotto(idProdotto);
        item.setQuantità(quantità);
        return item;
    }

    /**
     * I prodotti presenti solo nella sessione vengono aggiunti al carrello del database.
     */
    @Test
    public void prodottiDiversi_vengonoAggiunti() {
        List<ItemCarrello> carrelloDB = new ArrayList<>(List.of(item(1, 1)));
        List<ItemCarrello> carrelloSessione = new ArrayList<>(List.of(item(2, 3)));
        AutenticazioneServlet.mergeCarrello(carrelloDB, carrelloSessione);
        assertEquals(2, carrelloDB.size());
        assertEquals(2, carrelloDB.get(1).getIdProdotto());
        assertEquals(3, carrelloDB.get(1).getQuantità());
    }

    /**
     * Percorso critico: per lo stesso prodotto le quantità vengono sommate, senza duplicati.
     */
    @Test
    public void stessoProdotto_quantitaSommate() {
        List<ItemCarrello> carrelloDB = new ArrayList<>(List.of(item(1, 2)));
        List<ItemCarrello> carrelloSessione = new ArrayList<>(List.of(item(1, 3)));
        AutenticazioneServlet.mergeCarrello(carrelloDB, carrelloSessione);
        assertEquals(1, carrelloDB.size());
        assertEquals(5, carrelloDB.get(0).getQuantità());
    }

    /**
     * Carrelli con 50 prodotti ciascuno e metà in comune: 75 prodotti, quantità sommate solo per i comuni.
     */
    @Test
    public void carrelliGrandi_metaInComune() {
        List<ItemCarrello> carrelloDB = new ArrayList<>();
        List<ItemCarrello> carrelloSessione = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            carrelloDB.add(item(i, 1));
            carrelloSessione.add(item(i + 25, 1));
        }
        AutenticazioneServlet.mergeCarrello(carrelloDB, carrelloSessione);
        assertEquals(75, carrelloDB.size());
        assertEquals(1, carrelloDB.get(0).getQuantità());
        assertEquals(2, carrelloDB.get(25).getQuantità());
        assertEquals(1, carrelloDB.get(74).getQuantità());
    }

    /**
     * Senza prodotti in sessione il carrello del database resta invariato.
     */
    @Test
    public void sessioneVuota_carrelloDBInvariato() {
        List<ItemCarrello> carrelloDB = new ArrayList<>(List.of(item(1, 2)));
        AutenticazioneServlet.mergeCarrello(carrelloDB, new ArrayList<>());
        assertEquals(1, carrelloDB.size());
        assertEquals(2, carrelloDB.get(0).getQuantità());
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
        public void benchmark_stessoProdotto_quantitaSommate() throws java.lang.Throwable {
            this.createImplementation();
            this.runBenchmark(this.implementation()::stessoProdotto_quantitaSommate, this.description("stessoProdotto_quantitaSommate"));
        }

        @org.openjdk.jmh.annotations.Benchmark
        public void benchmark_carrelliGrandi_metaInComune() throws java.lang.Throwable {
            this.createImplementation();
            this.runBenchmark(this.implementation()::carrelliGrandi_metaInComune, this.description("carrelliGrandi_metaInComune"));
        }

        private MergeCarrelloTest_JU5Benchmark implementation;

        @java.lang.Override
        public void createImplementation() throws java.lang.Throwable {
            this.implementation = new MergeCarrelloTest_JU5Benchmark();
        }

        @java.lang.Override
        public MergeCarrelloTest_JU5Benchmark implementation() {
            return this.implementation;
        }
    }
}
