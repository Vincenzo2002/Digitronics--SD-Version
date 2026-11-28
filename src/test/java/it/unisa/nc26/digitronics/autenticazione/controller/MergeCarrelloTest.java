package it.unisa.nc26.digitronics.autenticazione.controller;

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
public class MergeCarrelloTest {

    private static ItemCarrello item(int idProdotto, int quantità) {
        ItemCarrello item = new ItemCarrello();
        item.setIdUtente(1);
        item.setIdProdotto(idProdotto);
        item.setQuantità(quantità);
        return item;
    }

    /** I prodotti presenti solo nella sessione vengono aggiunti al carrello del database. */
    @Test
    public void prodottiDiversi_vengonoAggiunti() {
        List<ItemCarrello> carrelloDB = new ArrayList<>(List.of(item(1, 1)));
        List<ItemCarrello> carrelloSessione = new ArrayList<>(List.of(item(2, 3)));

        AutenticazioneServlet.mergeCarrello(carrelloDB, carrelloSessione);

        assertEquals(2, carrelloDB.size());
        assertEquals(2, carrelloDB.get(1).getIdProdotto());
        assertEquals(3, carrelloDB.get(1).getQuantità());
    }

    /** Percorso critico: per lo stesso prodotto le quantità vengono sommate, senza duplicati. */
    @Test
    public void stessoProdotto_quantitaSommate() {
        List<ItemCarrello> carrelloDB = new ArrayList<>(List.of(item(1, 2)));
        List<ItemCarrello> carrelloSessione = new ArrayList<>(List.of(item(1, 3)));

        AutenticazioneServlet.mergeCarrello(carrelloDB, carrelloSessione);

        assertEquals(1, carrelloDB.size());
        assertEquals(5, carrelloDB.get(0).getQuantità());
    }

    /** Carrelli con 50 prodotti ciascuno e metà in comune: 75 prodotti, quantità sommate solo per i comuni. */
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

    /** Senza prodotti in sessione il carrello del database resta invariato. */
    @Test
    public void sessioneVuota_carrelloDBInvariato() {
        List<ItemCarrello> carrelloDB = new ArrayList<>(List.of(item(1, 2)));

        AutenticazioneServlet.mergeCarrello(carrelloDB, new ArrayList<>());

        assertEquals(1, carrelloDB.size());
        assertEquals(2, carrelloDB.get(0).getQuantità());
    }
}
