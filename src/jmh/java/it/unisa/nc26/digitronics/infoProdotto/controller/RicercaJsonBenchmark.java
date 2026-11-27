package it.unisa.nc26.digitronics.infoProdotto.controller;

import it.unisa.nc26.digitronics.model.bean.Prodotto;
import org.openjdk.jmh.annotations.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Misura la conversione in JSON dei risultati della ricerca
 * ({@link ProdottoRicercaServlet#risultatiInJson(List)}), eseguita a ogni carattere
 * digitato nella barra di ricerca, subito dopo la query misurata da ProdottoDAOBenchmark.
 *
 * <p>La lista dei prodotti è costruita in {@link #prepara()}: niente database e niente
 * rete. Il numero di risultati segue le dimensioni del catalogo usate per la query,
 * così i due benchmark insieme danno il costo lato server di una ricerca.</p>
 */
@Fork(2)
@Warmup(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 10, time = 1, timeUnit = TimeUnit.SECONDS)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@State(Scope.Benchmark)
public class RicercaJsonBenchmark {

    /** Numero di prodotti restituiti dalla ricerca. */
    @Param({"10", "100", "1000"})
    public int risultati;

    private List<Prodotto> prodotti;

    @Setup(Level.Trial)
    public void prepara() {
        prodotti = new ArrayList<>(risultati);
        for (int i = 0; i < risultati; i++) {
            String categoria = (i % 2 == 0) ? "Smartphone" : "Audio";
            Prodotto p = new Prodotto();
            p.setIdProdotto(i + 1);
            p.setNome(categoria + " Modello " + i);
            p.setPrezzo(100 + i + 0.99);
            p.setDescrizione("Descrizione del prodotto " + i);
            p.setImmagine("prodotto" + i + ".png");
            p.setVetrina(i % 5 == 0);
            p.setQuantità(10);
            p.setNomeCategoria(categoria);
            prodotti.add(p);
        }
    }

    @Benchmark
    public String risultatiInJson() {
        return ProdottoRicercaServlet.risultatiInJson(prodotti);
    }
}
