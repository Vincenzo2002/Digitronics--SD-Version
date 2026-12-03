# Microbenchmarking di Digitronics

## 1. Metodi misurati

**Benchmark JMH scritti a mano** (`src/jmh/java`), 19 combinazioni:

| Classe | Metodo misurato | Metodi `@Benchmark` | Casi (`@Param`) |
|---|---|---|---|
| `RicercaJsonBenchmark` | `ProdottoRicercaServlet.risultatiInJson` | `risultatiInJson` | 10 / 100 / 1000 risultati |
| `ContieneIndirizzoBenchmark` | `OpenStreetMapVerificaIndirizzoApiAdapterImpl.contieneIndirizzo` | `contieneIndirizzo` | 1 / 10 / 50 risultati × indirizzo presente o no |
| `ValidazioneCheckoutBenchmark` | `GestioneOrdineServlet.validaDatiCheckout` | `datiValidi`, `primoCampoErrato` | – |
| `ValidazioneRegistrazioneBenchmark` | `RegistrazioneServlet.datiRegistrazioneValidi` | `datiValidi`, `primoCampoErrato` | – |
| `MergeCarrelloBenchmark` | `AutenticazioneServlet.mergeCarrello` | `mergeCarrello`, `soloCopia` (riferimento) | 5 / 50 / 500 prodotti |

**Benchmark generati con JU2JMH** (`src/ju2jmh/java`), 11 test convertiti:

| Classe di test | Test convertiti |
|---|---|
| `ValidaDatiCheckoutTest` | `datiValidi_nessunaEccezione`, `cartaScaduta_lanciaEccezione` |
| `DatiRegistrazioneValidiTest` | `datiValidi_true`, `emailSenzaDominio_false` |
| `RisultatiInJsonTest` | `unProdotto_contieneTuttiICampi`, `centoProdotti_tuttiNelloStessoOrdine` |
| `MergeCarrelloTest` | `stessoProdotto_quantitaSommate`, `carrelliGrandi_metaInComune` |
| `OpenStreetMapVerificaIndirizzoApiAdapterImplTest` | `contieneIndirizzo_corrispondenzaEsatta_true`, `…_secondoRisultatoCorrisponde_true`, `…_nessunRisultato_false` |

I benchmark sono nel package della classe misurata perché i metodi, estratti dalle servlet senza cambi di comportamento, sono package-private. JU2JMH (modalità inlining) converte solo test `public`: lo sono i nuovi unit test dei metodi estratti.

## 2. Perché questi metodi

Un metodo è misurato solo se è **isolato** (niente rete, database, neanche H2, o mock), **deterministico**, su un percorso frequente o critico e con un costo che può pesare sul tempo di risposta:

- `risultatiInJson`: a ogni tasto premuto nella barra di ricerca;
- `contieneIndirizzo` e `validaDatiCheckout`: a ogni ordine (11 regex);
- `datiRegistrazioneValidi`: a ogni registrazione;
- `mergeCarrello`: a ogni login, per verificarne la scalabilità.

Esclusi: DAO su H2 (misurano pool, driver e H2, non MySQL), hash della password e operazioni sul carrello (costo trascurabile), servlet e chiamata a Nominatim (non isolati). L'accesso ai dati richiede un test di carico sull'intero sistema.

## 3. Configurazione di warmup e misura

- `@Fork(2)`, **`@Warmup(10 × 1 s)`**, `@Measurement(10 × 1 s)`, `Mode.AverageTime`; input in `@Setup(Level.Trial)`, risultati restituiti perché il JIT non elimini il calcolo.
- Tutto è nel profilo `benchmarks` del [`pom.xml`](../pom.xml): build normale, CI e Docker non cambiano. Esecuzione in locale: in CI, facoltativa, le misure sarebbero rumorose.

**Warmup ricavato da AMBER.** `@DynamicHalt(model = "oscnn")` è su tutti i benchmark, con iterazioni da 100 ms (`-w 100ms -r 100ms`); `-hmodel ""` lo disattiva. Il processor deve usare il `jmh-core` di AMBER, altrimenti il runner non legge i benchmark. AMBER ha giudicato stabile il warmup entro 10,7 s in 59 fork su 60 (uno a 12,2 s, stabile dalla terza iterazione); non può fermarsi prima di 10 s (finestra di 100 iterazioni), ma la curva è stabile entro 0,7 s. Il warmup fisso è stato portato da 5 a 10 s; con AMBER gli score differiscono in mediana dell'1,9%.

## 4. Risultati e analisi

Baseline in [`benchmarks/`](../benchmarks/):

| Benchmark | Baseline |
|---|---|
| `risultatiInJson` (10 / 100 / 1000) | 12,9 / 122 / **1191 µs** |
| `contieneIndirizzo` (1 / 10 / 50) | 0,9 / 4,8 / 23 µs |
| `validaDatiCheckout` (validi / errato) | 2,1 / 0,83 µs |
| `datiRegistrazioneValidi` (validi / errato) | 0,75 / 0,19 µs |
| `mergeCarrello` (5 / 50 / 500) | 0,08 / 0,94 / 9,6 µs |

**Collo di bottiglia:** il JSON della ricerca, fino a 1,2 ms a ogni tasto. Validazioni e `contieneIndirizzo` costano 1–2 µs per ordine o registrazione; `mergeCarrello` è lineare e scala bene.

**JU2JMH** misura il test intero: `centoProdotti_tuttiNelloStessoOrdine` costa 299 µs contro 122 µs della sola conversione, perché il test rilegge e verifica il JSON.

## 5. Miglioramenti

`risultatiInJson` usa ora il `JsonGenerator` di Jackson in streaming al posto di json-simple, senza una mappa per prodotto. Il JSON è equivalente e i test passano. Gli altri metodi non sono stati ottimizzati: il loro costo è trascurabile.

| Risultati | Prima | Dopo | Variazione |
|---|---|---|---|
| 10 | 12,93 µs | 2,33 µs | −82% |
| 100 | 122,3 µs | 25,0 µs | −80% |
| 1000 | 1190,8 µs | 236,2 µs | −80% |

Il benchmark generato conferma il risparmio (−109 µs con 100 prodotti). Sul codice non modificato le misure variano di pochi punti: gli intervalli di JMH descrivono una sola esecuzione, quindi è significativa solo una variazione chiaramente maggiore, ad esempio oltre il 10%.
