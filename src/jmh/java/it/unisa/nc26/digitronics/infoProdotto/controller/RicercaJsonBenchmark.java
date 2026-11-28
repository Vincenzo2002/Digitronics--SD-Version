package it.unisa.nc26.digitronics.infoProdotto.controller;

import it.unisa.nc26.digitronics.model.bean.Prodotto;
import org.openjdk.jmh.annotations.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Misura la conversione in JSON dei risultati della ricerca
 * ({@link ProdottoRicercaServlet#risultatiInJson(List)}), eseguita a ogni carattere
 * digitato nella barra di ricerca, subito dopo la query.
 *
 * <p>La lista dei prodotti è costruita in {@link #prepara()}: niente database e niente
 * rete. Varia il numero di risultati, per vedere come cresce il costo quando una
 * ricerca generica restituisce gran parte del catalogo.</p>
 */
@Fork(2)
// Warmup ricavato da AMBER: warmup giudicato stabile entro 10,7 s in 59 fork su 60 (benchmarks/amber.txt)
@Warmup(iterations = 10, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 10, time = 1, timeUnit = TimeUnit.SECONDS)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
// Warmup dinamico con AMBER: decide lui quante iterazioni eseguire (le iterazioni vanno portate
// a 100 ms con -w 100ms -r 100ms). @Warmup e @Measurement restano la configurazione fissa,
// usata quando AMBER è disattivato con -hmodel ""
@DynamicHalt(model = "oscnn")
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
    public String risultatiInJson() throws IOException {
        return ProdottoRicercaServlet.risultatiInJson(prodotti);
    }
}
