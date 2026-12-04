[Read the documentation in English](readme.md)

# API Réseau Social Interne (R3.03)

Une API RESTful Spring Boot utilisant Java 21, Maven et PostgreSQL. Ce projet implémente le backend d'un réseau social interne d'entreprise permettant aux employés (`User`) de s'inscrire, de s'authentifier par JWT, de publier, lire, modifier et supprimer des publications (`Post`), ainsi que d'enrichir leurs messages avec des emojis récupérés depuis une API externe (`EmojiHub`).

## Membres de l'équipe

- **Blouin Alexis**
- **Goddefroy François**
- **Duriez Théo**

## Prérequis

- Docker Engine ou Docker Desktop
- Docker Compose (`docker compose` / `docker-compose`)
- Java 21 (en cas d'exécution locale hors Docker)
- Client API Bruno (optionnel, pour exécuter la collection de tests versionnée)

## Architecture et modèle de données

Le projet suit une architecture en couches Spring Boot :

- `security` : configuration Spring Security (`STATELESS`), `JwtService` (HMAC-SHA256), `JwtAuthenticationFilter` (`OncePerRequestFilter`), `CustomUserDetailsService` et hachage des mots de passe avec BCrypt.
- `controller` : contrôleurs REST (`@RestController`) gérant les requêtes HTTP, la validation (`@Valid`), les annotations Swagger (`@Tag`, `@Operation`) et les réponses (`AuthController`, `UserController`, `PostController`, `EmojiController`).
- `service` : logique métier, règles de validation et consommation d'API externe via Spring `RestClient` (`EmojiService` avec mécanisme de secours local).
- `repository` : couche d'accès aux données via Spring Data JPA (`JpaRepository`).
- `entity` : modèles persistés (`User` et `Post`) reliés par une relation `@ManyToOne`.
- `dto` : objets de transfert de données (`RegisterRequest`, `LoginRequest`, `AuthResponse`, `UserResponseDto`, `PostDto`, `EmojiResponseDto`) pour valider les entrées et formater les sorties.
- `exception` : gestion centralisée des erreurs (`@RestControllerAdvice`) renvoyant des réponses JSON structurées (`400`, `401`, `403`, `404`, `409`).
- `config` : configuration OpenAPI / Swagger (`OpenApiConfig` avec schéma `bearerAuth`) et initialisation automatique des données (`DataSeederConfig`).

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

### Initialisation automatique des données (`DataSeederConfig`)

Au démarrage de l'application, si la table `users` est vide, `DataSeederConfig` insère automatiquement deux employés de démonstration (`alice@company.com` et `bob@company.com`) ainsi que deux publications initiales.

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
- **Routes protégées** (`/api/users/**`, `/api/posts/**`, `/api/emojis/**`) : exigent l'en-tête `Authorization: Bearer <token>`.

Dans Swagger UI, clique sur **Authorize**, colle ton token JWT, puis exécute les routes protégées.

## Documentation API et tests (Swagger UI & Bruno)

### Swagger UI

Une fois l'application démarrée, la documentation interactive est disponible :

- **Swagger UI** : `http://localhost:8080/swagger-ui/index.html`
- **OpenAPI JSON** : `http://localhost:8080/v3/api-docs`

### Collection Bruno

Une collection **Bruno** prête à l'emploi (`Mini Réseau Social Interne API`) est incluse dans le dépôt :

1. Ouvre la collection dans Bruno et sélectionne l'environnement local (`baseUrl`).
2. Exécute `Auth > POST register` ou `Auth > POST login` : un script *Post-Response* enregistre automatiquement le token JWT dans la variable d'environnement `{{token}}`.
3. Toutes les requêtes des dossiers `Users`, `Posts` et `Emojis` héritent automatiquement du Bearer token.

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

### 3. API Externe Emojis (`/api/emojis`) — Nécessite `Authorization: Bearer <token>`

Intègre l'API externe **EmojiHub** (`https://emojihub.yurace.pro/api`) via Spring `RestClient`, convertit les codes Unicode en caractères emoji prêts à l'emploi et inclut une liste locale de secours en cas d'indisponibilité du service externe.

| Méthode | Endpoint | Description | Code succès |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/emojis/random` | Récupérer un emoji aléatoire depuis EmojiHub | `200 OK` |
| `GET` | `/api/emojis/category/{category}` | Lister les emojis d'une catégorie (ex. `smileys-and-people`) | `200 OK` |
| `POST` | `/api/emojis/post` | Créer un post en ajoutant automatiquement un emoji aléatoire à la fin du contenu | `201 Created` |

**Exemple de requête (`POST /api/emojis/post`) :**

```json
{
  "content": "Bon vendredi à tous",
  "userId": 1
}
```