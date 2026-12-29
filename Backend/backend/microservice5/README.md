# Microservice 5 - Matching

## Technologies

- Node.js
- Express.js
- PostgreSQL
- Eureka Client
- OpenAPI

## Fonctionnalités

- Gestion des matchings
- Gestion des critères de matching
- Gestion des recommandations
- Enregistrement auprès du serveur Eureka
- Documentation Swagger centralisée

## Installation

npm install

## Exécution

npm start

## Configuration

Créer une base PostgreSQL nommée matching_db.
Configurer les paramètres dans le fichier .env.

Les tables sont créées automatiquement.

## URLs

- Microservice : http://localhost:8085
- Health : http://localhost:8085/health
- Eureka : http://localhost:8761
- Swagger : http://localhost:8090/swagger-ui.html