# SmartLibrary – Système de gestion de bibliothèque

## 1. Présentation du projet

SmartLibrary est une application de gestion de bibliothèque développée en Java. Elle permet de gérer les livres et les adhérents, d'effectuer des emprunts et des retours, et de consulter l'historique des emprunts.

## 2. Technologies utilisées

- Java 21
- Maven
- Base de données relationnelle H2
- Jakarta XML Web Services (SOAP)
- JAX-RS / Jersey (REST)
- JAXB (liaison entre objets Java et XML)
- XML, XSD et XPath
- HTML, CSS et JavaScript

## 3. Architecture de l'application

L'application utilise une base de données commune et une logique métier partagée.

- **Service SOAP :** permet de rechercher des livres, consulter les adhérents et gérer les emprunts.
- **Service REST :** permet d'effectuer les opérations CRUD sur les livres et les adhérents, ainsi que de gérer les emprunts.
- **Interface graphique :** permet aux utilisateurs d'interagir avec l'application à travers un tableau de bord web.
- **XML :** permet de stocker un catalogue de livres, de le valider avec un schéma XSD et d'effectuer des recherches avec XPath.

## 4. Installation et exécution

### Prérequis
- Java 21
- Maven

### Lancement

Ouvrir un terminal dans le dossier du projet et exécuter la commande suivante :

```bash
mvn clean compile "exec:java" "-Dexec.mainClass=com.smartlibrary.Main"
```

## 5. Adresses des services

- Interface web : http://localhost:8080/
- API REST des livres : http://localhost:8080/api/books
- API REST des adhérents : http://localhost:8080/api/members
- API REST des emprunts : http://localhost:8080/api/loans
- Fichier WSDL du service SOAP : http://localhost:8081/LibraryService?wsdl

## 6. Base de données

L'application utilise H2, une base de données relationnelle embarquée.

Les tables sont créées automatiquement au démarrage de l'application.

Les principales tables sont :
- `books` : informations sur les livres.
- `members` : informations sur les adhérents.
- `loans` : informations sur les emprunts.

## 7. Fonctionnalités principales

- Ajouter, modifier, supprimer et consulter des livres.
- Gérer les adhérents.
- Effectuer des emprunts et des retours.
- Consulter l'historique des emprunts.
- Accéder aux fonctionnalités à travers les services SOAP et REST.
- Valider des données XML avec XSD.
- Effectuer des requêtes XPath.