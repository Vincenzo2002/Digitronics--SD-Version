# 🛒 Digitronics — SD Version

[![CI](https://github.com/Vincenzo2002/Digitronics--SD-Version/actions/workflows/ci.yml/badge.svg)](https://github.com/Vincenzo2002/Digitronics--SD-Version/actions/workflows/ci.yml)
[![Code coverage on master](https://codecov.io/gh/Vincenzo2002/Digitronics--SD-Version/branch/master/graph/badge.svg)](https://app.codecov.io/github/vincenzo2002/digitronics--sd-version)
[![PITest score measured for Lab 4](https://img.shields.io/badge/PITest_score_for_Lab_4-99%25-brightgreen)](report/04_mutation.md)

An e-commerce web application for consumer electronics, written in **Java 21** with **Jakarta Servlets**, **JSP**, **MySQL** and **Maven**, and deployed on **Apache Tomcat 10.1**.

## 📌 Overview

We developed Digitronics as a team project for the Software Engineering course at the **University of Salerno**, with a focus on the design, implementation and testing of a complete web application using a layered architecture.

In this repository we extend our project for the **Software Dependability (SD)** course. Each lab adds a practice that makes the application more dependable: a CI/CD pipeline, containers, automated tests, coverage and mutation testing, formal verification with JML, microbenchmarks, and security analysis. Each lab is documented in a report, listed below.

<a id="software-dependability-reports"></a>

## 📑 Software Dependability reports

All the lab reports are in the [`report/`](report/) folder.

| Lab | Topic | Tools | Report |
|---|---|---|---|
| 1 | CI/CD | GitHub Actions | [01_CICD.md](report/01_CICD.md) |
| 2a | Containerization | Docker, Docker Compose, DockerHub | [02_Docker.md](report/02_Docker.md) |
| 3 | Unit and integration testing | JUnit, Mockito, H2 | [03_testing.md](report/03_testing.md) |
| 4 | Code coverage | JaCoCo, Codecov | [04_coverage.md](report/04_coverage.md) |
| 4 | Mutation testing | PITest | [04_mutation.md](report/04_mutation.md) |
| 5 | Formal verification | JML, OpenJML (ESC and RAC) | [05_verification.md](report/05_verification.md) |
| 6 | Microbenchmarking | JMH, JU2JMH, AMBER | [06_benchmarking.md](report/06_benchmarking.md) |
| 7 | Code security on GitHub | CodeQL, secret scanning, Dependabot | [07_security.md](report/07_security.md) |
| 8 | Secret scanning and vulnerability management | GitGuardian, Snyk, SonarQube Cloud | [08_Security_and_Quality.md](report/08_Security_and_Quality.md) |

## ✨ Features

* User registration and authentication
* Product catalog, product details, search and category browsing
* Shopping cart management
* Checkout and order creation, order history
* Product reviews
* Administration area for product management

## 🏛️ Architecture

Digitronics follows a **three-tier architecture**, as described in the [System Design Document](projectDocs/SDD_Digitronics_2024-25.pdf):

| Tier | Responsibility | Implementation |
|---|---|---|
| Interface | Web pages shown to users | JSP / JSTL, HTML, CSS, JavaScript |
| Application logic | Control flow and business rules | Servlets (controllers) and services |
| Storage | Persistent data | DAOs with JDBC, MySQL |

The system is divided into subsystems, each in its own Java package: `registrazione`, `autenticazione`, `infoProdotto`, `gestioneProdotto`, `gestioneOrdine`, `gestioneCarrello` and `gestioneRecensione`. The whole application runs on a single Tomcat node.

## 🧰 Tech stack

| Area | Technologies |
|---|---|
| Backend | Java 21, Jakarta Servlet 6, JDBC, Tomcat JDBC pool |
| Frontend | JSP / JSTL, HTML, CSS, JavaScript |
| Database | MySQL 8 (H2 for integration tests) |
| Build | Maven (Maven Wrapper included) |
| Testing | JUnit Jupiter 6.1.3, Mockito 5.25.0, H2 |
| Runtime | Apache Tomcat 10.1, Docker, Docker Compose |
| CI | GitHub Actions |

## 🐳 Quick start (Docker)

The only requirement is [Docker](https://docs.docker.com/get-docker/) with Docker Compose v2.

```bash
git clone https://github.com/Vincenzo2002/Digitronics--SD-Version.git
cd Digitronics--SD-Version

# 1. Create the local secret only if it does not exist
cp -n secrets/db_password.txt.example secrets/db_password.txt
# Windows: copy secrets\db_password.txt.example secrets\db_password.txt (only if missing)

# 2. Set a dedicated password in secrets/db_password.txt, then build and start
docker compose up --build
```

Then open **<http://localhost:8080>**. On first start, MySQL creates the `digitronics` database and loads the sample data from [`sql/`](sql/). The password file must contain only the password, on one line, and is excluded from Git.

| Task | Command |
|---|---|
| Start in the background | `docker compose up -d --build` |
| Follow the web app logs | `docker compose logs -f web` |
| Stop | `docker compose down` |
| Stop and **delete the database** (re-runs the SQL scripts next time) | `docker compose down -v` |

> The SQL scripts run only when the `db_data` volume is empty. `docker compose down -v` permanently deletes the volume and its data: use it only for an intentional reset.

## 💻 Running without Docker

Requirements: JDK 21, MySQL 8, Apache Tomcat 10.1.

1. Create the database by running `sql/DigitronicsDB.sql`, `sql/AltriInserimenti.sql`, `sql/InserimentoProdotti.sql` and `sql/Utenti.sql`, in this order.
2. Set the database connection in the environment Tomcat runs in, if the defaults do not match your installation:

   | Variable | Default |
   |---|---|
   | `DB_URL` | `jdbc:mysql://localhost:3306/digitronics?serverTimezone=<JVM timezone>` |
   | `DB_USER` | `root` |
   | `DB_PASSWORD` | `root` |
   | `DB_PASSWORD_FILE` | – (file with the password; takes precedence over `DB_PASSWORD`) |

3. Build the WAR with `./mvnw clean package` (Windows: `mvnw.cmd clean package`).
4. Copy `target/digitronics.war` to Tomcat's `webapps/` directory as `ROOT.war`.

## 🧪 Testing

```bash
# Tests, JaCoCo coverage report and quality gate
./mvnw clean verify

# Mutation testing with PITest and its quality gate
./mvnw test-compile org.pitest:pitest-maven:mutationCoverage
```

Reports are written to `target/surefire-reports/`, `target/site/jacoco/` and `target/pit-reports/`.

### Testing approach

* **Unit tests** (JUnit 6.1.3, Mockito 5.25.0): services, servlets, the OpenStreetMap response parsing and password hashing with PBKDF2. DAOs, the Servlet API and the OpenStreetMap address API are replaced by mocks.
* **Integration tests** (JUnit 6.1.3, in-memory H2 in MySQL mode): services and controllers of the order, product and review modules. The address API is mocked here too, so no test needs network access.
* **System tests** (Selenium IDE): the test cases in [`projectDocs/testing/`](projectDocs/testing/).

Tests follow the FIRST principles and cover critical paths, boundary values, error conditions and business rules.

### Formal verification and microbenchmarks

```bash
# JML: static verification (ESC), with OpenJML 21.0.29 on PATH
./mvnw verify -P openjml

# JML: runtime assertion checking (RAC)
export OPENJML_HOME="$HOME/Tools/openjml-21.0.29"   # contains openjml and jmlruntime.jar
./mvnw verify -P openjml-rac

# JMH: install AMBER's extended jmh-core once, then build the benchmarks
./mvnw install:install-file -Dfile=libs/jmh-core-1.37-all.jar \
  -DgroupId=org.openjdk.jmh -DartifactId=jmh-core -Dversion=1.37-extended -Dpackaging=jar
./mvnw clean -Pbenchmarks package -DskipTests

# Run with the fixed warm-up, or with AMBER's dynamic warm-up (JPT service on localhost:5001)
java -jar target/benchmarks.jar -hmodel ""
java -jar target/benchmarks.jar -w 100ms -r 100ms
```

## 🔄 Continuous integration

[`ci.yml`](.github/workflows/ci.yml) runs on every push, on pull requests to `master` and manually. After build, tests and PITest, separate jobs:

* publish the coverage to [Codecov](https://app.codecov.io/github/vincenzo2002/digitronics--sd-version);
* run the security checks: CodeQL, the Dependabot alerts gate ([`dependabot-alerts.yml`](.github/workflows/dependabot-alerts.yml), which can also be run manually), GitGuardian, Snyk and SonarQube Cloud;
* validate the Docker build on pull requests and, on `master`, publish the image to [DockerHub](https://hub.docker.com/r/vincenzo200230/digitronics) only if all the checks pass.

The required tokens are GitHub repository secrets. Details are in the [Software Dependability reports](#software-dependability-reports).

## 📚 Project documentation

* [`projectDocs/`](projectDocs/): Software Engineering documentation (RAD, SDD, ODD, traceability matrix, testing material)
* [`report/`](report/): Software Dependability lab reports (see the [table](#software-dependability-reports))
* [`docs/`](docs/): generated Javadoc

> All users and other data in the SQL seed files are dummy data created for testing purposes only.

## 👥 Original project

The version of Digitronics we developed for the Software Engineering course is available at <https://github.com/Giop378/NC26_Digitronics>. This repository continues it for the Software Dependability course.
