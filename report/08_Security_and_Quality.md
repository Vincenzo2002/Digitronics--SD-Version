# Secret scanning e gestione delle vulnerabilità

## 1. Integrazione degli strumenti

Tre strumenti di altri fornitori affiancano quelli di GitHub descritti in [`07_security.md`](07_security.md), per non dipendere da un solo vendor: **GitGuardian** (alternativa al secret scanning), **Snyk** (a Dependabot) e **SonarQube Cloud** (a CodeQL). Il repository è collegato alle tre piattaforme; i token sono i GitHub secrets `GITGUARDIAN_API_KEY`, `SNYK_TOKEN` e `SONAR_TOKEN`, inseriti anche tra i secret di Dependabot perché i controlli girino sulle sue PR.

In [`ci.yml`](../.github/workflows/ci.yml) ogni strumento ha un job che parte dopo `build-and-test`:

- **Secret scanning (GitGuardian)**: `ggshield` cerca segreti nei commit di ogni push e pull request;
- **Dependency scan (Snyk)**: `snyk test` sulle dipendenze Maven; fallisce con vulnerabilità high o critical (`--severity-threshold=high`);
- **Code analysis (SonarQube Cloud)**: compila e invia l'analisi con `sonar-maven-plugin`, che trova da solo classi e librerie; organizzazione e progetto sono nel [`pom.xml`](../pom.xml).

I job sono separati perché l'errore di un servizio esterno non faccia fallire build, test e CodeQL. Sono **automated security gates**: l'immagine Docker si pubblica solo se passano tutti.

## 2. Segnalazioni di sicurezza

Oltre all'esito della CI sono state lette le dashboard, che analizzano tutto `master` e ogni gravità.

| Strumento | Critical | High | Medium | Low | Totale | Corrette | Falsi positivi | Aperte |
|---|---|---|---|---|---|---|---|---|
| GitGuardian | 0 | 2 | 0 | 0 | 2 | 0 | 2 | 0 |
| Snyk | 4 | 1 | 37 | 19 | 61 | 12 | 15 | 34 |
| SonarQube | 0 | 3 | 0 | 117 | 120 | 4 | 116 | 0 |
| **Totale** | 4 | 6 | 37 | 136 | **183** | **16** | **133** | **34** |

Nessuna segnalazione critical o high resta aperta.

### Vulnerabilità corrette

| Strumento | Segnalazione | Correzione |
|---|---|---|
| Snyk | `jackson-databind` 2.18.11: 1 critical (deserializzazione) | aggiornata a 2.18.12 |
| Snyk | Tomcat 10.1.59 (`tomcat-catalina`, `tomcat-coyote`): 3 critical, 7 medium | aggiornato a 10.1.62 |
| Snyk | `junit` 4.10, portata da `json-simple`: 1 low, senza versione corretta | esclusa: JUnit e Hamcrest non entrano più nel WAR |
| SonarQube | 3 action di terze parti non fissate a un commit (`githubactions:S7637`, high nel code scanning) | fissate allo SHA, con la versione in commento |
| SonarQube | `printStackTrace()` in una servlet (`java:S4507`, low) | sostituito da un logger |

Le 4 critical facevano fallire il job di Snyk, che ora passa.

### Falsi positivi ed esclusioni

- **GitGuardian, 2 "Generic Password" (high)** nella cronologia, in `ConPoolTest`: valori finti con cui il test simula la variabile `DB_PASSWORD`. Ignorati come *test credential*.
- **Snyk Code, 14 "Use of Hardcoded Passwords"** (1 medium, 13 low): password di prova in test e benchmark (`RegistrazioneServletTest`, `DatabaseDiTest`, `ValidazioneRegistrazioneBenchmark`). Ignorate come *not vulnerable*.
- **Snyk Code, 1 DOM XSS (high)** in `docs/search-page.js`: è il Javadoc generato, che non fa parte dell'applicazione né del WAR. `docs/` è esclusa con il file [`.snyk`](../.snyk), come per CodeQL.
- **SonarQube, 116 `java:S1989` (low)** in 19 servlet: eccezioni che escono dai metodi delle servlet. Il rischio indicato è la pagina d'errore del server con dettagli interni, ma [`web.xml`](../src/main/webapp/WEB-INF/web.xml) invia ogni eccezione alla pagina d'errore dell'applicazione: 15 richieste errate sull'applicazione avviata non hanno mostrato stack trace. Chiuse come *false positive*, senza disattivare la regola.

### Lasciate aperte

**Snyk Container, 34 segnalazioni (29 medium, 5 low)** sui pacchetti di sistema dell'immagine base `tomcat:10.1-jdk21-temurin`: nessuna ha una correzione disponibile e Snyk indica l'immagine come aggiornata.

## 3. Metriche di SonarQube

Di SonarQube si usa solo l'analisi di sicurezza: code smell, duplicazioni e coverage non sono considerati.

| Metrica | Prima | Dopo |
|---|---|---|
| Vulnerabilità aperte | 117 | 0 |
| Security rating | B | A |
| Security hotspot | 0 | 0 |
| Security review rating | A | A |

Sulla pull request il quality gate, fallito per le 3 action, ora passa.

## 4. Lezioni apprese

- **Due fonti vedono cose diverse**: Snyk ha trovato 4 critical mentre Dependabot non segnalava nulla. Il secondo strumento non è un doppione.
- **CI e dashboard si completano**: la CI controlla i commit nuovi e le gravità più alte; la dashboard tutta la cronologia e ogni gravità. I 2 incidenti di GitGuardian e 57 delle 61 segnalazioni di Snyk si vedevano solo lì.
- **Una segnalazione va valutata**: tre su quattro erano falsi positivi. Chiuderle con una motivazione, invece di spegnere la regola, lascia il controllo attivo.
- **Le vulnerabilità delle librerie compaiono a codice fermo**: per questo la CI si rilancia su `master` prima della consegna e Dependabot aggiorna anche le action fissate allo SHA.
