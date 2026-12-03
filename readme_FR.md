[Read the documentation in English](readme.md)

# API Réseau Social Interne (R3.03)

Une API RESTful Spring Boot utilisant Java 21, Maven et PostgreSQL. Ce projet implémente le backend d'un réseau social interne d'entreprise permettant aux employés (`User`) de s'inscrire, de s'authentifier par JWT, ainsi que de publier, lire, modifier et supprimer des publications (`Post`).

## Membres de l'équipe

- **Blouin Alexis**
- **Goddefroy François**
- **Duriez Théo**

## Prérequis

- Docker Engine ou Docker Desktop
- Docker Compose (`docker compose` / `docker-compose`)
- Java 21 (en cas d'exécution locale hors Docker)

## Architecture et modèle de données

Le projet suit une architecture en couches Spring Boot :

- `security` : configuration Spring Security (`STATELESS`), `JwtService` (HMAC-SHA256), `JwtAuthenticationFilter` (`OncePerRequestFilter`), `CustomUserDetailsService` et hachage des mots de passe avec BCrypt.
- `controller` : contrôleurs REST (`@RestController`) gérant les requêtes HTTP, la validation (`@Valid`) et les réponses.
- `service` : logique métier et règles de validation.
- `repository` : couche d'accès aux données via Spring Data JPA (`JpaRepository`).
- `entity` : modèles persistés (`User` et `Post`) reliés par une relation `@ManyToOne`.
- `dto` : objets de transfert de données (`RegisterRequest`, `LoginRequest`, `AuthResponse`, `UserResponseDto`, etc.) pour valider les entrées et formater les sorties.
- `exception` : gestion centralisée des erreurs (`@RestControllerAdvice`) renvoyant des réponses JSON structurées (`400`, `401`, `403`, `404`, `409`).
- `config` : configuration OpenAPI / Swagger (`OpenApiConfig`) incluant le schéma d'authentification `bearerAuth`.

## Lancement

### Option 1 : Docker Compose complet (Application + Base de données)

Depuis la racine du projet, exécute :

```bash
docker compose up
```

Docker Compose construit l'image de l'application, démarre PostgreSQL, attend que la base soit prête puis lance l'API. Au premier lancement, la construction de l'image peut prendre quelques minutes.

Une fois l'application démarrée, l'API est accessible sur `http://localhost:8080`. PostgreSQL est exposé sur `localhost:5433`.

Pour lancer les conteneurs en arrière-plan, utilise `docker compose up -d`. Pour les arrêter, exécute `docker compose down` depuis la racine du projet.

### Option 2 : Développement local (Base dans Docker + Application en IDE/Maven)

Démarre PostgreSQL et Adminer dans Docker :

```bash
docker compose up -d postgres adminer
```

Lance ensuite `BaseSpringBootApplication.java` depuis VS Code ou avec `./mvnw spring-boot:run`, en renseignant les propriétés de base de données et JWT (`jwt.secret`, `jwt.expiration`, `SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/base_db`, `SPRING_DATASOURCE_USERNAME=postgres`, `SPRING_DATASOURCE_PASSWORD=postgrespassword`). En local, l'API est disponible sur `http://localhost:8080`.

## Gestion de la base de données (Adminer)

La configuration Compose utilise un volume nommé (`postgres_data`) afin de conserver les données lorsque les conteneurs sont arrêtés.

Adminer est accessible à l'adresse `http://localhost:8081/?pgsql=postgres&username=postgres&db=base_db` pour administrer PostgreSQL via une interface web (Mot de passe : `postgrespassword`).

## Réinitialiser la base de données

Si la base est dans un état incohérent et que tu souhaites repartir de zéro :

```bash
docker compose down -v
docker compose up -d
```

L'option `-v` supprime le volume de données : **toutes les données enregistrées en base seront définitivement effacées**. La seconde commande recrée les conteneurs en arrière-plan.

## Sécurité et authentification (JWT)

L'API utilise **Spring Security** en mode **sans état (`STATELESS`)** avec des jetons **JWT (HMAC-SHA256)** et le hachage **BCrypt** :

- **Routes publiques** : `/api/auth/register`, `/api/auth/login`, `/swagger-ui/**`, `/v3/api-docs/**`
- **Routes protégées** (`/api/users/**`, `/api/posts/**`) : exigent l'en-tête `Authorization: Bearer <token>`.

Dans Swagger UI, clique sur **Authorize**, colle ton token JWT, puis exécute les routes protégées.

## Documentation API (Swagger UI)

Une fois l'application démarrée, la documentation interactive est disponible :

- **Swagger UI** : `http://localhost:8080/swagger-ui/index.html`
- **OpenAPI JSON** : `http://localhost:8080/v3/api-docs`

## Endpoints de l'API

URL de base : `http://localhost:8080`

### 0. Authentification (`/api/auth`)

| Méthode | Endpoint | Description | Code succès |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Inscrire un utilisateur, hacher le mot de passe (BCrypt) et renvoyer un token JWT | `201 Created` |
| `POST` | `/api/auth/login` | Authentifier l'utilisateur et renvoyer un token JWT | `200 OK` |

**Exemple de requête (`POST /api/auth/register`) :**

```json
{
  "username": "theo.duriez",
  "email": "theo.duriez@company.com",
  "password": "password123",
  "department": "IT"
}
```

**Exemple de requête (`POST /api/auth/login`) :**

```json
{
  "email": "theo.duriez@company.com",
  "password": "password123"
}
```

### 1. Utilisateurs (`/api/users`) — Nécessite `Authorization: Bearer <token>`

| Méthode | Endpoint | Description | Code succès |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/users` | Créer un profil employé | `201 Created` |
| `GET` | `/api/users` | Récupérer la liste des utilisateurs | `200 OK` |
| `GET` | `/api/users/{id}` | Récupérer un utilisateur par son ID | `200 OK` |
| `PUT` | `/api/users/{id}` | Mettre à jour un utilisateur existant | `200 OK` |
| `DELETE` | `/api/users/{id}` | Supprimer un utilisateur | `204 No Content` |

**Exemple de requête (`POST /api/users`) :**

```json
{
  "username": "theo.duriez",
  "email": "theo.duriez@company.com",
  "department": "IT"
}
```

### 2. Publications (`/api/posts`) — Nécessite `Authorization: Bearer <token>`

| Méthode | Endpoint | Description | Code succès |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/posts` | Publier un nouveau post (nécessite un `userId` existant) | `201 Created` |
| `GET` | `/api/posts` | Récupérer tous les posts | `200 OK` |
| `GET` | `/api/posts/{id}` | Récupérer un post par son ID | `200 OK` |
| `PUT` | `/api/posts/{id}` | Modifier le contenu d'un post | `200 OK` |
| `DELETE` | `/api/posts/{id}` | Supprimer un post | `204 No Content` |

**Exemple de requête (`POST /api/posts`) :**

```json
{
  "content": "Bonjour l'équipe ! Bienvenue sur notre nouveau réseau social interne.",
  "userId": 1
}
```