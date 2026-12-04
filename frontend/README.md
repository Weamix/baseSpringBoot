# CINÉVERSE — Front-end React

## Installation (Windows)
Remplacer uniquement le dossier frontend par celui du ZIP, conserver le back-end et le dépôt Git. Depuis frontend : `npm.cmd install`, puis `npm.cmd run dev`. Ouvrir http://localhost:5173 (ou port indiqué).

L’API Spring Boot doit être accessible sur http://localhost:8086. Le proxy Vite transmet `/api/films`, `/api/series`, `/api/genres` aux routes existantes sans changement de CORS côté Java. Pour une mise en production, prévoir un reverse proxy équivalent.

## Fonctionnalités
Accueil animé, navigation responsive, catalogue réel, recherche, tri, filtre par genre, détail par identifiant, ajout/modification/suppression des trois ressources, confirmation de suppression, erreurs serveur, états de chargement, illustrations abstraites intégrées sans clé API.

Le studio est accessible en développement. Les pages de compte sont une interface d’attente désactivée : aucune authentification simulée. Après intégration du JWT, adapter src/services/api.js aux endpoints et règles réels. La sécurité doit être imposée par Spring Security et non le navigateur. Les affiches sont décoratives, pas des affiches officielles.

## Vérification
`npm.cmd run build` puis vérifier les trois catalogues et créer/modifier/supprimer des données de test depuis Gestion. En cas d’erreur 409 sur un genre, vérifier ses associations. Ne pas supprimer les données de collègues.
