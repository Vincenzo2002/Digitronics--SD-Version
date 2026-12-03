package it.unisa.nc26.digitronics.model.bean;

/**
 * Classe che rappresenta un elemento di un ordine.
 */
/*@ nullable_by_default @*/
public class ItemOrdine {
    private int idItemOrdine;
    private String nome;
    private String immagine;
    private /*@ spec_public @*/ double prezzo;
    private /*@ spec_public @*/ int quantità;
    private int idProdotto;
    private int idOrdine;

    //@ public invariant quantità >= 0;
    //@ public invariant 0.0 <= prezzo && prezzo <= Double.MAX_VALUE;

    /**
     * Restituisce l'ID dell'item ordine.
     *
     * @return l'ID dell'item ordine
     */
    public /*@ pure @*/ int getIdItemOrdine() {
        return idItemOrdine;
    }

    /**
     * Imposta l'ID dell'item ordine.
     *
     * @param idItemOrdine l'ID dell'item ordine
     */
    public void setIdItemOrdine(int idItemOrdine) {
        this.idItemOrdine = idItemOrdine;
    }

    /**
     * Restituisce il nome dell'item ordine.
     *
     * @return il nome dell'item ordine
     */
    public /*@ spec_pure @*/ String getNome() {
        return nome;
    }

    /**
     * Imposta il nome dell'item ordine.
     *
     * @param nome il nome dell'item ordine
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * Restituisce l'immagine associata all'item ordine.
     *
     * @return l'immagine associata all'item ordine
     */
    public /*@ spec_pure @*/ String getImmagine() {
        return immagine;
    }

    /**
     * Imposta l'immagine associata all'item ordine.
     *
     * @param immagine l'immagine associata all'item ordine
     */
    public void setImmagine(String immagine) {
        this.immagine = immagine;
    }

    /**
     * Restituisce il prezzo dell'item ordine.
     *
     * @return il prezzo dell'item ordine
     */
    //@ ensures \result == prezzo;
    public /*@ pure @*/ double getPrezzo() {
        return prezzo;
    }

    /**
     * Imposta il prezzo dell'item ordine.
     *
     * @param prezzo il prezzo dell'item ordine
     */
    /*@ public normal_behavior
      @   requires 0.0 <= prezzo && prezzo <= Double.MAX_VALUE;
      @   assignable this.prezzo;
      @   ensures this.prezzo == prezzo;
      @*/
    public void setPrezzo(double prezzo) {
        this.prezzo = prezzo;
    }

    /**
     * Restituisce la quantità dell'item ordine.
     *
     * @return la quantità dell'item ordine
     */
    //@ ensures \result == quantità;
    public /*@ pure @*/ int getQuantità() {
        return quantità;
    }

    /**
     * Imposta la quantità dell'item ordine.
     *
     * @param quantità la quantità dell'item ordine
     */
    /*@ public normal_behavior
      @   requires quantità >= 0;
      @   assignable this.quantità;
      @   ensures this.quantità == quantità;
      @*/
    public void setQuantità(int quantità) {
        this.quantità = quantità;
    }

    /**
     * Restituisce l'ID del prodotto associato all'item ordine.
     *
     * @return l'ID del prodotto associato all'item ordine
     */
    public /*@ pure @*/ int getIdProdotto() {
        return idProdotto;
    }

    /**
     * Imposta l'ID del prodotto associato all'item ordine.
     *
     * @param idProdotto l'ID del prodotto associato all'item ordine
     */
    public void setIdProdotto(int idProdotto) {
        this.idProdotto = idProdotto;
    }

    /**
     * Restituisce l'ID dell'ordine a cui l'item appartiene.
     *
     * @return l'ID dell'ordine a cui l'item appartiene
     */
    public /*@ spec_pure @*/ int getIdOrdine() {
        return idOrdine;
    }

    /**
     * Imposta l'ID dell'ordine a cui l'item appartiene.
     *
     * @param idOrdine l'ID dell'ordine a cui l'item appartiene
     */
    public void setIdOrdine(int idOrdine) {
        this.idOrdine = idOrdine;
    }
}
