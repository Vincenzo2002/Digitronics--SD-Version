package it.unisa.nc26.digitronics.infoProdotto.controller;

import it.unisa.nc26.digitronics.infoProdotto.service.InfoProdottoService;
import it.unisa.nc26.digitronics.infoProdotto.service.InfoProdottoServiceImpl;
import it.unisa.nc26.digitronics.model.bean.Prodotto;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonGenerator;

import java.io.IOException;
import java.io.StringWriter;
import java.io.UncheckedIOException;
import java.util.List;

/**
 * Servlet per la ricerca di prodotti.
 * Gestisce richieste HTTP GET e POST per effettuare ricerche di prodotti tramite query.
 */
@WebServlet("/search")
public class ProdottoRicercaServlet extends HttpServlet {

    /**
     * Fabbrica dei generatori JSON di Jackson: è thread-safe e costosa da creare,
     * quindi viene condivisa da tutte le richieste.
     */
    private static final JsonFactory JSON_FACTORY = new JsonFactory();

    /**
     * Servizio per la gestione delle informazioni sui prodotti.
     */
    private InfoProdottoService infoProdottoService;

    /**
     * Costruttore di default che inizializza il servizio infoProdottoService.
     */
    public ProdottoRicercaServlet() {
        this.infoProdottoService = new InfoProdottoServiceImpl();
    }

    /**
     * Imposta un'istanza personalizzata del servizio infoProdottoService.
     *
     * @param infoProdottoService il servizio da utilizzare.
     */
    public void setProductService(InfoProdottoService infoProdottoService) {
        this.infoProdottoService = infoProdottoService;
    }

    /**
     * Gestisce le richieste HTTP GET per cercare prodotti in base a una query.
     *
     * @param request  l'oggetto HttpServletRequest contenente i dettagli della richiesta.
     * @param response l'oggetto HttpServletResponse per inviare la risposta.
     * @throws ServletException in caso di errore nella gestione della richiesta.
     * @throws IOException      in caso di errore di input/output.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String query = request.getParameter("query");

        // Delegare la ricerca al service
        List<Prodotto> risultati;
        try {
            risultati = infoProdottoService.cercaProdottoPerNome(query);
        } catch (Exception e) {
            throw new ServletException("Errore nella ricerca dei prodotti", e);
        }

        // Rispondere con i risultati in formato JSON
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(risultatiInJson(risultati));
    }

    /**
     * Gestisce le richieste HTTP POST inoltrandole al metodo doGet.
     *
     * @param request  l'oggetto HttpServletRequest contenente i dettagli della richiesta.
     * @param response l'oggetto HttpServletResponse per inviare la risposta.
     * @throws ServletException in caso di errore nella gestione della richiesta.
     * @throws IOException      in caso di errore di input/output.
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doGet(request, response);
    }

    /**
     * Converte i prodotti trovati nell'array JSON restituito alla barra di ricerca.
     *
     * <p>Il JSON viene scritto in streaming con Jackson, senza creare una mappa intermedia
     * per ogni prodotto: la conversione viene eseguita a ogni carattere digitato nella barra
     * di ricerca ed è risultata la parte più costosa della ricerca (vedi i microbenchmark).</p>
     *
     * @param risultati i prodotti trovati dalla ricerca
     * @return l'array JSON dei prodotti, come stringa
     */
    static String risultatiInJson(List<Prodotto> risultati) {
        StringWriter json = new StringWriter();
        try (JsonGenerator generatore = JSON_FACTORY.createGenerator(json)) {
            generatore.writeStartArray();
            for (Prodotto prodotto : risultati) {
                generatore.writeStartObject();
                generatore.writeNumberField("idProdotto", prodotto.getIdProdotto());
                generatore.writeStringField("nome", prodotto.getNome());
                generatore.writeStringField("descrizione", prodotto.getDescrizione());
                generatore.writeNumberField("prezzo", prodotto.getPrezzo());
                generatore.writeBooleanField("vetrina", prodotto.isVetrina());
                generatore.writeStringField("immagine", prodotto.getImmagine());
                generatore.writeNumberField("quantita", prodotto.getQuantità());
                generatore.writeStringField("nomecategoria", prodotto.getNomeCategoria());
                generatore.writeEndObject();
            }
            generatore.writeEndArray();
        } catch (IOException e) {
            // Uno StringWriter non lancia IOException: il caso non si verifica
            throw new UncheckedIOException(e);
        }
        return json.toString();
    }
}
