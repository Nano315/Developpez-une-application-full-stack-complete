# MDD (Monde de Dév)

MDD est un réseau social pour développeurs, réalisé pour ORION. On s'abonne à des thèmes, on lit leurs articles dans un fil d'actualité, on publie les siens et on commente ceux des autres.

Pour l'instant, le dépôt contient l'environnement de travail et la base de données. Les fonctionnalités et les écrans viendront ensuite.

- `back/` : l'API REST (Java 21, Spring Boot 3.5, Spring Data JPA, MySQL)
- `front/` : l'application web (Angular 21, Angular Material, SCSS)

## Installation

Il faut [Java 21](https://adoptium.net/temurin/releases/?version=21), [Node.js 24](https://nodejs.org/) et un serveur [MySQL](https://dev.mysql.com/downloads/mysql/) 8 ou plus récent, démarré sur le port 3306. Pas besoin d'installer Maven, `mvnw` s'en charge.

```bash
git clone https://github.com/Nano315/Developpez-une-application-full-stack-complete.git mdd
cd mdd
git switch develop
cd front
npm install
```

Copier ensuite `back/.env.example` en `back/.env`, puis y écrire l'identifiant et le mot de passe de son compte MySQL. Git ignore ce fichier.

## Lancement

L'API, dans un premier terminal :

```bash
cd back
./mvnw spring-boot:run
```

L'application web, dans un second :

```bash
cd front
npm start
```

Le site est sur http://localhost:4200. Le serveur Angular transmet les appels `/api` à l'API, qui écoute sur le port 9000.

Dans VS Code, ouvrir le dossier du dépôt, accepter les extensions proposées, puis lancer « API + front » depuis le panneau « Exécuter et déboguer ».

### L'API ne démarre pas

Le message final, « Unable to determine Dialect », veut dire que la connexion à MySQL a échoué. La cause est écrite un peu plus haut :

- « Access denied » : le compte indiqué dans `back/.env` est faux, ou le fichier n'existe pas ;
- « Communications link failure » : le serveur MySQL n'est pas démarré.

## Base de données

Au premier démarrage, l'API crée la base `mdd` et ses tables à partir des entités JPA, puis ajoute les thèmes (`back/src/main/resources/data.sql`).

En développement, elle ajoute aussi trois comptes de test, des articles et des commentaires. Tout est dans `data-dev.sql`, y compris le mot de passe des comptes. L'application lancée avec `java -jar` ne les crée pas.

Redémarrer l'API n'efface rien. Pour repartir de zéro, exécuter `DROP DATABASE mdd;` dans MySQL et relancer l'API.

## Tests

| Dossier | Commande | Rapport de couverture |
| --- | --- | --- |
| `back/` | `./mvnw verify` | `target/site/jacoco/index.html` |
| `front/` | `npm test -- --coverage` | `coverage/lcov-report/index.html` |

Les tests du back-end tournent sur une base H2 en mémoire, sans MySQL.

## Branches et commits

Le dépôt suit Gitflow. Le travail en cours est sur `develop`, les versions livrées sur `main`. Chaque fonctionnalité part de `develop` dans sa propre branche `feature/...` et y revient par une pull request. Les livraisons se préparent dans une branche `release/...`.

Un commit commence par son type et la partie touchée : `feat(back): ...`, `fix(front): ...`.

## Maquettes

Les maquettes sont sur [Figma](https://www.figma.com/design/Rflr3TVBog35BNMnn0DF09/Maquettes-MDD--desktop-et-mobile-?node-id=0-1&p=f). L'extension Figma de VS Code permet de les ouvrir à côté du code.
