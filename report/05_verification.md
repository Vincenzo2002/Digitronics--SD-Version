# Lab 5 — Verifica JML di Digitronics

## 1. Configurazione

Abbiamo usato OpenJML 21.0.29 e JDK 21. I contratti sono in `src/main/java`.

- **ESC.** `./mvnw verify -P openjml` verifica Model e Services con il classpath Maven. `-Xprefer:source` dà priorità ai sorgenti.
- **RAC.** `./mvnw verify -P openjml-rac` compila e carica le classi RAC con `jmlruntime.jar`. Per i Services di prodotto e registrazione, `--nullable-by-default` ammette `null` nei riferimenti non annotati. Il profilo usa `ConPool.class` perché compilare il sorgente con RAC causava una `NullPointerException` interna a OpenJML su `System::getenv`.

## 2. Specifications Added

Le specifiche coprono i bean del Model e i Services.

| Classe o metodo | Precondizione (`requires`) | Postcondizione (`ensures`) | Invariante (`invariant`) |
|---|---|---|---|
| **Model** | | | |
| `ItemCarrello` | Quantità ≥ 0 nel setter. | Il setter memorizza la quantità. | Quantità ≥ 0. |
| `ItemOrdine`, `Prodotto` | Nei setter, quantità ≥ 0 e prezzo finito e ≥ 0. | I setter memorizzano quantità, prezzo o, per `Prodotto`, immagine. | Quantità ≥ 0 e prezzo finito e ≥ 0. |
| `Ordine`, `MetodoSpedizione` | Totale e costo finiti e ≥ 0 nei rispettivi setter. | I setter memorizzano il totale o il costo ricevuto. | Totale e costo finiti e ≥ 0. |
| `Recensione` | `setPunteggio()` accetta un voto da 1 a 5. | Il setter memorizza il voto ricevuto. | Punteggio da 0 a 5, con valore iniziale 0. |
| `Utente` | `setPasswordHash()` richiede una password non nulla. | Al ritorno normale l’hash è non nullo. | Hash `null` oppure di 90 caratteri. |
| **Services** | | | |
| `fetchItemOrder()` | — | Lista delle righe non vuota al ritorno normale. | — |
| `registraUtente()` | Utente, nome, cognome, email, hash e data di nascita non nulli. | ID positivo al ritorno normale. | — |
| `saveOrdine()` | Ordine, nome, cognome, via, civico, CAP, città, metodo di spedizione e data non nulli. | ID positivo al ritorno normale. | — |
| `saveItemOrdine()` | Riga, nome e immagine non nulli. ID ordine positivo. | — | — |
| `saveRecensione()` | Recensione non nulla, titolo di 1–255 caratteri, descrizione non nulla e non vuota, voto da 1 a 5. | L’ID resta quello precedente oppure è positivo. | — |
| `modificaProdotto()` | Prodotto non nullo. | Conserva la nuova immagine se fornita e non vuota. | — |
| `aggiungiProdotto()` | Prodotto non nullo. | — | — |

Il trattino indica una clausola assente. I getter con `ensures` restituiscono il rispettivo campo. I getter selezionati usano `pure` o `spec_pure`. `assignable` limita le scritture dei setter al campo indicato. I risultati di autenticazione e delle ricerche di prodotto, categoria e spedizione sono `nullable`.

## 3. Risultati ESC

| Metodi | Analizzati | Verificati | Prove aperte |
|---|---:|---:|---:|
| Model | 104 | 103 | 1 |
| Services | 11 | 0 | 11 |

Gli avvisi `NullField` riguardano la non nullità di campi come i riferimenti ai DAO e all’adapter degli indirizzi. In registrazione, il costruttore inizializza `utenteDAO` e il setter può sostituirlo. In una copia temporanea, ESC ha dimostrato `utenteDAO != null` prima di `doSave()`. L’asserzione dopo la chiamata resta aperta, come alcuni invarianti di `Prodotto` e l’ID positivo di `registraUtente()`.

Contratti sui DAO potrebbero limitare le scritture con `assignable` e garantire risultati come l’ID generato al ritorno normale. Abbiamo escluso i DAO dalle specifiche JML e controllato la persistenza con i test di integrazione.

Nel Model resta aperto `setPasswordHash()`: `PasswordHasher.hash()` non ha un contratto JML e la lunghezza dell’hash non è dimostrabile.

Con 12 metodi ancora da verificare, OpenJML termina con codice `6` e Maven riporta `BUILD FAILURE`.

## 4. Risultati RAC

Sono passati **19 test RAC**. I 9 del Model coprono voti 1 e 5, quantità 0, hash di password vuota, verificabile, con caratteri non ASCII, ripetuta e già salvata. RAC ha rilevato le violazioni attese per il voto 0 e la password `null`.

Nei Services, 7 test coprono modifiche, aggiunte e ricerche di prodotto, inclusi prodotto o categoria assenti. Il test H2 controlla il salvataggio della nuova immagine. I 3 test di registrazione usano un DAO simulato: con ID `42` il metodo restituisce l’ID, con ID `0` RAC rileva la violazione della postcondizione e l’errore del DAO viene propagato.

In `aggiungiProdotto()`, `signals` specifica il messaggio «Categoria non esistente» per `MyServletException`. Spostare la clausola dall’interfaccia all’implementazione ha risolto un errore di compilazione RAC.

## 5. Esito della verifica

ESC ha dimostrato i vincoli del Model su quantità, importi e voti. RAC conferma i contratti nei casi eseguiti. Le prove ESC sull’hash e sui Services restano aperte. In una verifica separata, la suite Java ha superato tutti i **387 test**.

Dopo il passaggio da SHA-1 a PBKDF2 (Lab 7), ESC e RAC sono stati rieseguiti e i risultati aggiornati.
