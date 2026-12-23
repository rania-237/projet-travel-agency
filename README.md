# Travel Agency - API REST (Spring Boot)

Mini-projet ESCT / ISAMM 2026-2027 - **Rania Chorbene**

API REST de gestion d'une agence de voyages : destinations, voyages, clients, reservations, paiements.

## Lancer
```
mvn spring-boot:run
```
API : http://localhost:8080 - Console H2 : http://localhost:8080/h2-console (voir `application.properties`).

## Donnees de demonstration
`mvn spring-boot:run -Dspring-boot.run.profiles=demo` charge `src/main/resources/data-demo.sql` (5 destinations, 5 clients, 6 voyages, 7 reservations, 7 paiements). Sans le profil, la base demarre vide : c'est le mode a utiliser pour la collection Postman T01 -> T83.

## Interface web
Une fois l'application lancee, ouvrir http://localhost:8080/ : tableau de bord, destinations, voyages (filtres par destination et par prix), clients, reservations (annulation, paiement) et paiements. Fichiers : `src/main/resources/static/` (HTML, CSS, JavaScript, sans framework).

## Architecture
`model` -> `repository` (JpaRepository + requetes derivees) -> `service` (regles metier) -> `controller` (REST) ; `dto` (Request/Response) ; `exception` (gestion globale des erreurs).

## Codes HTTP
200 / 201 / 204 succes - 400 donnee invalide ou parametre manquant - 404 introuvable - 409 conflit (doublon, places insuffisantes, reservation annulee, suppression d'un element encore utilise, paiement superieur au total).

## Tests Postman
Importer `postman/TravelAgency.postman_collection.json` et executer les requetes **dans l'ordre T01 -> T83** sur une base H2 fraichement demarree (redemarrer l'application avant une nouvelle serie). Les identifiants sont memorises automatiquement dans des variables de collection.

## Documents
`docs/Compte_Rendu_Travel_Agency.pdf` (compte rendu), `docs/Schema_ERD.md` (schema Mermaid).
`docs/report_build/` : captures Postman (T01 a T83) et script `build_report.py` qui regenere les pages de captures du compte rendu.
