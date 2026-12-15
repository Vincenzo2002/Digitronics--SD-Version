# Sicurezza del codice con GitHub

## 1. Code scanning (CodeQL)

Il workflow [`codeql-analysis.yml`](../.github/workflows/codeql-analysis.yml) analizza il codice **Java** e **JavaScript** con la suite `security-and-quality`. Il file [`codeql-config.yml`](../.github/codeql/codeql-config.yml) esclude la cartella `docs/`, che contiene il Javadoc generato. L'analisi parte dalla CI, ogni lunedì e su avvio manuale.

## 2. Secret scanning

Sono attivi il secret scanning e la **push protection**, che blocca i push contenenti segreti. Non sono stati definiti custom pattern perché Digitronics non usa segreti con un formato proprio da riconoscere: la password del database non è nel codice, ma arriva dai Docker secrets e il file `secrets/db_password.txt` è escluso da Git; i token di DockerHub, Codecov e degli strumenti descritti in [`08_Security_and_Quality.md`](08_Security_and_Quality.md) sono GitHub secrets.

## 3. Dependabot

Dalle impostazioni sono attivi gli alert e le security updates. Il file [`dependabot.yml`](../.github/dependabot.yml) aggiunge aggiornamenti **settimanali** per `maven` e `github-actions`, con al massimo 5 PR aperte per ecosistema e prefisso `deps` nei commit. Le revisioni delle PR sono richieste tramite [`CODEOWNERS`](../.github/CODEOWNERS), che sostituisce l'opzione `reviewers`.

Dopo l'attivazione dei version update Dependabot ha aperto 16 PR: 13 unite con la CI verde (MySQL Connector/J 26, aggiornamento maggiore, provato anche con MySQL in Docker). La PR su JSTL 3.0.1, con CI verde, rompeva le JSP perché non includeva più `jakarta.servlet.jsp.jstl-api`: è stata sostituita da una PR che aggiunge la dipendenza. Le PR su Tomcat 11 e Servlet API 6.1 sono state chiuse e le regole `ignore` le escludono: richiedono di migrare app e container a Jakarta EE 11, mentre Tomcat 10.1 è supportato e riceve le patch di sicurezza.

## 4. Integrazione nella CI

In [`ci.yml`](../.github/workflows/ci.yml), dopo build e test, partono due job:

- **Security checks**: esegue CodeQL;
- **Dependabot alerts gate**: richiama [`dependabot-alerts.yml`](../.github/workflows/dependabot-alerts.yml), avviabile anche a mano: fallisce con alert Dependabot aperti high o critical.

L'immagine Docker si pubblica solo se passano anche questi job. Il ruleset di `master` richiede i risultati di CodeQL e blocca le PR che introducono alert di sicurezza high o critical.

## 5. Security policy

- Le vulnerabilità **high e critical** si correggono prima del merge; le **medium** appena possibile; le **low** si valutano. Un alert si chiude senza correzione solo con una motivazione.
- Una PR di Dependabot si unisce dopo la revisione di un membro del gruppo e con la CI verde.
- Le credenziali non si scrivono nel codice: in CI sono GitHub secrets, in locale un file escluso da Git. Un segreto esposto va sostituito subito, perché resta nella cronologia.
- Ogni job della CI ha solo i permessi necessari.

## 6. Correzioni degli alert

Il primo scan, eseguito con la default setup di GitHub poi sostituita dal workflow `codeql-analysis.yml`, ha trovato 7 alert. I 6 medium riguardavano le regex di nome, cognome, città e intestatario della carta, che accettavano anche i simboli `×` e `÷`: le regex sono state corrette e coperte da 5 nuovi test. L'alert high era nel Javadoc generato in `docs/`, che è stato escluso dall'analisi.

Dopo il merge, la prima analisi di `master` con la suite `security-and-quality` ha trovato altri 56 alert:

- **37 risorse JDBC non chiuse** nei DAO: `PreparedStatement` e `ResultSet` ora sono gestiti con `try-with-resources`;
- **un possibile `null`** sul carrello in `GestioneOrdineServlet`: il controllo su `null` ora precede `isEmpty()`;
- **17 alert minori**: `@Override` mancanti, variabili inutilizzate, un controllo superfluo, un `Boolean` al posto di `boolean`, un `id` vuoto in una JSP e un parsing numerico senza gestione dell'eccezione;
- **1 high** sull'uso di SHA-1 per l'hash delle password: ora le password sono salvate con PBKDF2 (HMAC-SHA256, salt casuale, 600.000 iterazioni) e verificate in Java invece che con `SHA1()` in MySQL. Gli hash degli utenti di esempio sono stati rigenerati.

Le correzioni sono state verificate con i test e il mutation testing.

Dopo il merge Dependabot ha segnalato anche 45 alert su `tomcat-catalina`, `jackson-databind`, `json` e `mysql-connector-java`. I primi tre sono stati risolti unendo le PR di Dependabot, l'ultimo sostituendo la libreria con `com.mysql:mysql-connector-j`.

## 7. Metriche

| Metrica | Valore |
|---|---|
| Alert CodeQL rilevati | 63 (2 high, 6 medium, 41 warning, 14 note) |
| Alert CodeQL risolti | 63 |
| Alert CodeQL aperti | 0 |
| Alert di secret scanning | 0 |
| Alert Dependabot rilevati | 45 (8 critical, 19 high, 13 medium, 5 low) |
| Alert Dependabot aperti | 0 |
| Tempo di correzione degli alert | in giornata (3 e 4/12/2026); SHA-1 il 5/12/2026 |
