# Sprint 4 — REST API

_Sistem de Management al Sălii de Fitness — servicii REST peste depozitele și workflow-urile din sprinturile anterioare_

| | |
|---|---|
| **Adresa de bază** | `http://localhost:8088/sala-fitness` |
| **Stack** | Spring Boot 3.3, Spring MVC, Spring Data REST, Spring Security 6, Jackson |
| **Baza de date** | PostgreSQL — `sala_fitness` (teste: H2 în modul PostgreSQL) |
| **Echipa** | Acununei Marius Petrișor, Crăciun Andreea-Rebeca |

## 1. Corespondența cerințe → implementare

| Cerință Sprint 4 | Implementare |
|---|---|
| Clasa principală, `application.properties` | `SalaFitnessApplication`; `server.port`, `server.servlet.context-path`, `spring.data.rest.*` |
| DTO-uri cu `@JsonRootName`, `@JsonProperty`, `@JsonIgnoreProperties` | `application/dtos` (răspunsuri), `application/dtos/cereri` (cereri); conversia în `DTOFactory` |
| `@JsonManagedReference` / `@JsonBackReference` | toate agregatele: `Client`, `Angajat`, `ClasaFitness` → `ProgramClasa`, `Vanzare`, `Echipament` și componentele lor |
| `@RestController` + `@RequestMapping`, cu depozitele `@Autowired` | 7 controllere în `application/rest/data` |
| **(Opțional)** REST-RPC, cu serviciile de workflow `@Autowired` | 9 servicii în `application/rest/service` |
| **(Opțional)** `@RepositoryRestResource` | `ProdusRepository`, `TipAbonamentRepository`, `TipAngajatRepository`, sub `/data` |
| **(Opțional)** Security: `@EnableWebSecurity`, `UserDetails`, `UserDetailsService` | `security/SecurityConfig`, `UtilizatorAutentificat`, `UtilizatorDetailsService` |
| Teste JUnit cu client HTTP `RestTemplate` | 5 clase de teste prin HTTP, plus `EntitatiJsonTest` (vezi 6) |

`WebSecurityConfigurerAdapter` din materialul de curs a fost eliminat în Spring Security 6. Înlocuitorul oficial este un bean `SecurityFilterChain`.

## 2. Resurse: `/rest/data`

`GET` pe colecție și pe `/{id}`, `POST` (201 + antetul `Location`), `PUT /{id}`, `DELETE /{id}` (204).

| Resursă | Citire | Creare | Modificare | Ștergere |
|---|---|---|---|---|
| `/clienti` (`?cauta=`) | Recepționer, Manager, Antrenor; clientul doar profilul propriu | Recepționer | Recepționer, Manager, clientul însuși | Manager |
| `/produse` | orice utilizator autentificat | Manager, Recepționer | Manager | Manager |
| `/tipuri-abonament` | orice utilizator autentificat | Manager | Manager | Manager |
| `/clase` | orice utilizator autentificat | Manager | Manager | Manager |
| `/echipamente` | Manager, Tehnic | Manager, Tehnic | Manager, Tehnic | Manager |
| `/angajati` | Manager | Manager | Manager | Manager |
| `/vanzari` (`?idClient=`) | Recepționer, Manager | prin `/rest/service/vanzari` | – | – |

Controllerele citesc direct din depozite. Modificările trec prin serviciile de workflow, ca regulile de business și auditul să se aplice și pentru cererile HTTP. Vânzările nu se modifică și nu se șterg: sunt istoric financiar (RB01).

## 3. Workflow-uri: `/rest/service`

| Cerere | Caz de utilizare | Rol |
|---|---|---|
| `POST /autentificare` | UC02 | public |
| `POST /clienti/{id}/abonamente` | UC03, UC04 | Recepționer |
| `POST /clienti/inregistrare-cu-abonament` | UC03 (1a) | Recepționer |
| `GET /clienti/{id}/situatie` | UC05 | Recepționer, Manager, clientul însuși |
| `POST /clienti/feedback` | UC13 | Client |
| `POST /acces/intrare`, `POST /acces/{idAcces}/iesire` | UC06 | Recepționer sau persoana însăși |
| `GET /sesiuni?de=&pana=` | UC08 | orice utilizator autentificat |
| `POST /clase/{idClasa}/sesiuni` | UC22 | Manager |
| `POST`, `DELETE /sesiuni/{idProgram}/rezervare` | UC09, UC11 | Client |
| `GET /sesiuni/{idProgram}/rezervari` | UC15 | Antrenor, Manager, Recepționer |
| `POST /sesiuni/{idProgram}/prezenta/{idClient}` | UC15 | Antrenor |
| `GET`, `POST /sedinte-pt` | UC12 | Client, Antrenor (doar ședințele proprii) |
| `POST /sedinte-pt/{id}/finalizare` | UC16 | Antrenor |
| `POST /sedinte-pt/{id}/anulare` | RV17 | participanții la ședință |
| `POST /vanzari` | UC14 | Recepționer |
| `POST /angajati/check-in`, `/check-out` | UC17 | orice angajat, pentru sine |
| `GET /angajati/{id}/ore-lucrate?luna=2026-10` | UC18 | Manager, angajatul însuși |
| `PUT /angajati/{id}/salariu` | UC19 | Manager |
| `POST /angajati/salarii?luna=`, `POST /angajati/{id}/salarii/{idPlata}/confirmare` | UC20 | Manager |
| `POST /produse/{id}/stoc` | UC23 | Manager, Recepționer |
| `POST /echipamente/{id}/mentenanta` | UC25 | Tehnic |
| `GET /rapoarte/{abonamente-active, ocupare-clase, venituri-lunare, ore-lucrate, cost-mentenanta, feedback}` | view-urile calculate | Manager |

## 4. Decizii de implementare

- **Actorul nu se trimite în cerere.** Id-ul managerului sau al recepționerului vine din contul autentificat, deci nimeni nu poate înregistra o plată în numele altcuiva (RB04).
- **Două niveluri de verificare.** `@PreAuthorize` decide cine poate apela operația (403). Serviciile verifică regulile de business (409).
- **Date confidențiale.** Parola nu apare în niciun răspuns. Antrenorul vede telefonul și contactul de urgență ale clientului mascate (RB07).
- **Spring Data REST este doar pentru citire.** Un `POST /data/produse` ar ocoli serviciile și regulile lor, deci scrierile răspund cu 405. Sunt expuse doar nomenclatoarele.
- **Valori JSON.** Enumerările folosesc valorile din baza de date (`"Card"`, `"Confirmat"`), iar `Bani`, `Email` și `Telefon` apar ca valori simple.

### Erori

`GlobalExceptionHandler` întoarce același format pentru erorile din controllere:

```json
{"status":409,"eroare":"Conflict","codRegula":"RA14","mesaj":"RA14: Stoc insuficient pentru Baton proteic (disponibil 97, cerut 9999)"}
```

| Status | Situație |
|---|---|
| 400 | date invalide (câmpurile greșite apar în `campuri`), parametru lipsă, JSON greșit |
| 401 | lipsesc credențialele sau sunt greșite (inclusiv UC02) |
| 403 | rolul nu permite operația |
| 404 | entitatea nu există |
| 409 | regulă de business încălcată (`codRegula`) sau constrângere a bazei de date |

## 5. Rulare

1. Se creează baza `sala_fitness` și se rulează `src/main/resources/db/01_sala_fitness.sql`.
2. Se setează, dacă diferă de valorile implicite, `DB_HOST`, `DB_PORT`, `DB_USER`, `DB_PASSWORD`, `SERVER_PORT`.
3. Se pornește `SalaFitnessApplication` din IDE sau cu `mvn spring-boot:run`.

Conturile din scriptul SQL sunt `manager@sala.ro`, `receptie@sala.ro`, `antrenor@sala.ro`, `tehnic@sala.ro` și `client@sala.ro`, toate cu parola de test `parola123`. Autentificarea este HTTP Basic.

Exemple (Git Bash):

```bash
B=http://localhost:8088/sala-fitness
curl -u client@sala.ro:parola123 $B/rest/data/produse
curl -u receptie@sala.ro:parola123 -H 'Content-Type: application/json' \
     -d '{"idTipAbonament":1,"metodaPlata":"Card"}' $B/rest/service/clienti/5/abonamente
curl -u receptie@sala.ro:parola123 -H 'Content-Type: application/json' \
     -d '{"idClient":5,"linii":[{"idProdus":2,"cantitate":3}]}' $B/rest/service/vanzari
curl -u manager@sala.ro:parola123 $B/rest/service/rapoarte/venituri-lunare
curl -u manager@sala.ro:parola123 $B/data/produse/2
```

## 6. Teste

| Clasă | Ce verifică |
|---|---|
| `ClientRestControllerTest` | CRUD, 400 / 403 / 404 / 409, mascarea datelor (RB07) |
| `NomenclatoareRestControllerTest` | CRUD pentru celelalte resurse, RB01, roluri |
| `WorkflowRestServiceTest` | serviciile REST-RPC, inclusiv anularea tranzacției la eroare (RA14, UC03) |
| `SecurityRestTest` | HTTP Basic, UC02, lipsa sesiunii |
| `DataRestTest` | doar nomenclatoarele sunt expuse, scrierile sunt dezactivate |
| `EntitatiJsonTest` | entitățile se serializează fără cicluri și fără date confidențiale |

Testele REST pornesc aplicația pe un port liber (`RANDOM_PORT`) și o apelează prin HTTP, pe o bază H2 separată de a celorlalte teste.

`SchemaPostgresTest` generează schema din entități pe un PostgreSQL real. Are nevoie de o bază separată, deoarece `create-drop` șterge tabelele la final:

```sql
CREATE DATABASE sala_fitness_test;
```

Dacă baza nu este disponibilă, testele acestei clase sunt sărite.

```bash
mvn test                                        # toate testele
mvn test -Dtest='*Rest*Test,EntitatiJsonTest'   # doar Sprint 4
mvn test -Dtest=SchemaPostgresTest              # doar schema pe PostgreSQL
```
