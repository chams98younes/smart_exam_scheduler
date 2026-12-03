# Smart Exam Scheduler

Mini-projet **Architecture SOA et services web** (LSI3, FSS 2026-2027) : planification des examens
d'une faculte sans conflit de salle, de surveillant ou de groupe.

| Module | Role | Technologies |
|---|---|---|
| `exam-core` | modele JPA, DAO, **couche metier** (detection de conflits) partagee | JPA / Hibernate 6, MySQL |
| `exam-xml` | `timetable.xml`, `timetable.xsd`, validation et XPath | JAXP (JDK uniquement) |
| `exam-soap` | service SOAP + client de demonstration | Jakarta XML Web Services, JAXB |
| `exam-rest` | service REST CRUD (WAR) | Jersey 3 (JAX-RS), Tomcat 10 |
| `exam-gui` | interface graphique | JavaFX 21 |

Architecture : voir `docs/architecture.png` et le rapport `docs/Rapport_Smart_Exam_Scheduler.pdf`.

## Prerequis
Java 17+, Maven 3.9+, MySQL 8, Tomcat 10.1, (optionnel) SoapUI et Postman.

## Installation
1. **Base de donnees** (schema + jeu de test) :
   `mysql -u root -p < sql/schema.sql`
2. **Connexion** : par defaut `root` sans mot de passe sur `localhost:3306`. Pour changer, definir
   `DB_URL`, `DB_USER`, `DB_PASSWORD` avant de lancer les services
   (ex : `export DB_PASSWORD=monmotdepasse`).
3. **Compilation** : `mvn clean package` a la racine.

## Lancement
1. **Service SOAP** (port 8081) :
   `java -jar exam-soap/target/exam-soap-1.0.0-jar-with-dependencies.jar`
   - WSDL : <http://localhost:8081/exam/scheduling?wsdl>
2. **Service REST** : copier `exam-rest/target/exam-rest.war` dans `TOMCAT/webapps/` et demarrer Tomcat 10.
   - API : <http://localhost:8080/exam-rest/api/rooms>
3. **Interface** : `mvn -pl exam-gui javafx:run`
   (adresses modifiables : `-Drest.url=...` et `-Dsoap.wsdl=...`).

## Demonstrations
- **XML / XSD / XPath** : `mvn -pl exam-xml compile` puis
  `java -cp exam-xml/target/classes tn.fss.exam.xml.XmlDemo`
- **Client SOAP en console** (proxy cree a partir du WSDL) :
  `java -cp exam-soap/target/exam-soap-1.0.0-jar-with-dependencies.jar tn.fss.exam.soap.client.SoapClientDemo`
- **SoapUI** : creer un projet depuis le WSDL, puis utiliser les requetes de `docs/soapui-requests.xml`
  (cas nominal et 4 SOAP Faults).
- **Generer un proxy client avec wsimport** (serveur SOAP lance) :
  `wsimport -keep -p tn.fss.exam.generated http://localhost:8081/exam/scheduling?wsdl`

## API REST
| Ressource | Verbes | Statuts |
|---|---|---|
| `/api/rooms` `/api/teachers` `/api/groups` `/api/subjects` | GET, GET /{id}, POST, PUT /{id}, DELETE /{id} | 200, 201 + `Location`, 204, 400, 404, 409 |
| `/api/rooms/available?date=&start=&end=&groupSize=` | GET | 200, 400 |
| `/api/sessions` (`?groupId=&date=`) | GET, GET /{id}, POST, PUT /{id}, DELETE /{id} | idem, 409 si conflit |
| `/api/sessions/check` | POST | 200 + liste des conflits |

Exemple :
```
curl -i -X POST http://localhost:8080/exam-rest/api/rooms -H "Content-Type: application/json" \
     -d '{"name":"Salle 201","capacity":45}'
curl -i -X POST http://localhost:8080/exam-rest/api/sessions -H "Content-Type: application/json" \
     -d '{"examDate":"2027-01-15","startTime":"10:00","endTime":"12:00","roomId":3,"teacherId":5,"groupId":4,"subjectId":4}'
# -> 409 : salle 101 deja occupee
```
Toutes les erreurs ont le meme corps : `{"status":409,"error":"Conflict","message":"...","conflicts":[...]}`.

## Remarque sur le XSD
XSD 1.0 ne permet pas d'exprimer « heure de debut < heure de fin ». Cette regle est controlee par la
couche metier, par la contrainte `CHECK` de MySQL et par le service (SOAP Fault `InvalidRequestFault`).
