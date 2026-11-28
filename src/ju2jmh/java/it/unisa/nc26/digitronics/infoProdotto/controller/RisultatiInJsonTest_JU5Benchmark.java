package it.unisa.nc26.digitronics.infoProdotto.controller;

// Generato con JU2JMH da RisultatiInJsonTest (src/test/java) e rinominato con il suffisso _JU5Benchmark
// per non duplicare la classe originale. Aggiunta a mano solo la configurazione di _Benchmark.

import it.unisa.nc26.digitronics.model.bean.Prodotto;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test di unità di {@link ProdottoRicercaServlet#risultatiInJson(List)}, che converte
 * i prodotti trovati nell'array JSON restituito alla barra di ricerca.
 *
 * <p>Classe e metodi sono {@code public} di proposito: JU2JMH converte in benchmark solo
 * test pubblici (vedi {@code src/ju2jmh/java}). Non ridurne la visibilità.</p>
 */
public class RisultatiInJsonTest_JU5Benchmark {

    private static Prodotto prodotto(int id) {
        Prodotto p = new Prodotto();
        p.setIdProdotto(id);
        p.setNome("Smartphone Modello " + id);
        p.setPrezzo(199.90);
        p.setDescrizione("Descrizione del prodotto " + id);
        p.setImmagine("prodotto" + id + ".png");
        p.setVetrina(id % 2 == 0);
        p.setQuantità(10);
        p.setNomeCategoria("Smartphone");
        return p;
    }

    private static JSONArray converti(List<Prodotto> prodotti) throws Exception {
        return (JSONArray) new JSONParser().parse(ProdottoRicercaServlet.risultatiInJson(prodotti));
    }

    /**
     * Una ricerca senza risultati produce un array vuoto.
     */
    @Test
    public void nessunProdotto_arrayVuoto() throws IOException {
        assertEquals("[]", ProdottoRicercaServlet.risultatiInJson(List.of()));
    }

    /**
     * Ogni prodotto diventa un oggetto JSON con tutti gli 8 campi usati dalla pagina.
     */
    @Test
    public void unProdotto_contieneTuttiICampi() throws Exception {
        JSONObject json = (JSONObject) converti(List.of(prodotto(4))).get(0);
        assertEquals(4L, json.get("idProdotto"));
        assertEquals("Smartphone Modello 4", json.get("nome"));
        assertEquals("Descrizione del prodotto 4", json.get("descrizione"));
        assertEquals(199.90, (Double) json.get("prezzo"), 0.001);
        assertEquals(true, json.get("vetrina"));
        assertEquals("prodotto4.png", json.get("immagine"));
        assertEquals(10L, json.get("quantita"));
        assertEquals("Smartphone", json.get("nomecategoria"));
    }

    /**
     * Una ricerca generica: tutti i 100 prodotti trovati compaiono, nello stesso ordine.
     */
    @Test
    public void centoProdotti_tuttiNelloStessoOrdine() throws Exception {
        List<Prodotto> prodotti = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            prodotti.add(prodotto(i));
        }
        JSONArray json = converti(prodotti);
        assertEquals(100, json.size());
        for (int i = 0; i < 100; i++) {
            assertEquals((long) (i + 1), ((JSONObject) json.get(i)).get("idProdotto"));
        }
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
        public void benchmark_unProdotto_contieneTuttiICampi() throws java.lang.Throwable {
            this.createImplementation();
            this.runBenchmark(this.implementation()::unProdotto_contieneTuttiICampi, this.description("unProdotto_contieneTuttiICampi"));
        }

        @org.openjdk.jmh.annotations.Benchmark
        public void benchmark_centoProdotti_tuttiNelloStessoOrdine() throws java.lang.Throwable {
            this.createImplementation();
            this.runBenchmark(this.implementation()::centoProdotti_tuttiNelloStessoOrdine, this.description("centoProdotti_tuttiNelloStessoOrdine"));
        }

        private RisultatiInJsonTest_JU5Benchmark implementation;

        @java.lang.Override
        public void createImplementation() throws java.lang.Throwable {
            this.implementation = new RisultatiInJsonTest_JU5Benchmark();
        }

        @java.lang.Override
        public RisultatiInJsonTest_JU5Benchmark implementation() {
            return this.implementation;
        }
    }
}
