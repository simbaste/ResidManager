# ResidManager

**ResidManager** est une solution complète de gestion immobilière multi-résidences conçue avec **Kotlin Multiplatform (KMP)** et **Compose Multiplatform**, ciblant Android, iOS, Web (Wasm/JS) et un backend **Ktor**.

L'application client suit une architecture **Clean Architecture Feature-First** combinée au patron réactif **MVI (Model-View-Intent)**, injectée via **Koin**, et respecte une politique de décomposition modulaire (fichiers Composables de moins de 250 lignes).

---

## 🏛️ Architecture Globale

```text
ResidManager/
├── core/                                # Modèles partagés, DTOs et contrats communs
├── app/
│   ├── shared/                          # Logique métier partagée & UI Compose Multiplatform
│   │   ├── src/commonMain/kotlin/com/resid/manager/
│   │   │   ├── base/                    # MviViewModel & interfaces MVI génériques
│   │   │   ├── di/                      # Configuration de l'injection Koin (DiConfig.kt)
│   │   │   ├── navigation/              # Jetpack Navigation 3 (AppNavKey, AdaptiveModalSceneStrategy)
│   │   │   ├── network/                 # Client Ktor mutualisé, intercepteurs & gestion des tokens JWT
│   │   │   ├── repository/              # StorageRepository (Upload direct Cloudflare R2 via presigned URLs)
│   │   │   ├── features/                # Modules applicatifs Feature-First
│   │   │   │   ├── auth/                # Authentification, Inscription & gestion de session
│   │   │   │   ├── dashboard/           # Tableau de bord KPIs & statistiques financières
│   │   │   │   ├── residences/          # Gestion CRUD & annuaire des résidences
│   │   │   │   ├── units/               # Logements & unités locatives
│   │   │   │   ├── leases/              # Contrats de bail, paiements & wizard 4 étapes
│   │   │   │   ├── members/             # Membres, rôles & habilitations
│   │   │   │   ├── electricity/         # Relevés de compteurs & facturation électricité
│   │   │   │   ├── finances/            # Grand livre comptable & saisie de dépenses
│   │   │   │   ├── tickets/             # Maintenance, incidents & suivi des coûts
│   │   │   │   └── profile/             # Fiche utilisateur & paramétrage de résidence
│   │   │   └── ui/                      # AppShell, thèmes (Emerald Estate) & composants partagés
│   │   └── src/jvmTest/kotlin/com/resid/manager/
│   │       ├── features/                # Tests sémantiques Compose UI Test (JVM Skiko AWT)
│   │       ├── integration/             # Tests d'intégration connectés au backend Ktor réel
│   │       └── visual/                  # LiveDemoRunner interactif & export screenshots PNG
│   ├── androidApp/                      # Point d'entrée spécifique Android
│   ├── iosApp/                          # Point d'entrée SwiftUI pour iOS
│   └── webApp/                          # Point d'entrée Web (Wasm & JS)
│       └── e2e/                         # Tests Playwright E2E navigateurs (Chromium, Mobile Chrome)
└── server/                              # Backend Ktor (PostgreSQL, Exposed, JWT, Flyway, REST API)
    ├── src/main/kotlin/com/resid/manager/
    │   ├── storage/                     # R2StorageService (AWS SDK S3 presigned URLs pour Cloudflare R2)
    │   ├── routes/                      # Endpoints HTTP REST (Auth, Residences, Units, Leases, etc.)
    │   └── service/                     # Services métier & transactions Exposed
    └── postman/                         # Collection Postman & Newman (58 requêtes, assertions & teardown)
```

---

## 🧩 Structure d'une Feature (Feature-First + MVI)

Chaque fonctionnalité est isolée dans un package dédié au sein de `app/shared/.../features/<feature>/` :

```text
features/<feature>/
├── data/                                # Accès aux données & endpoints REST
│   └── <Feature>Repository.kt           # Interface & Implémentation isolée
├── usecase/                             # Cas d'usage métier (Single Responsibility Principle)
│   ├── Fetch<Feature>UseCase.kt
│   └── Create<Feature>UseCase.kt
├── mvi/                                 # Contrat strict de l'écran
│   └── <Feature>Contract.kt             # UiState (état immuable), Intent (actions) & Effect (effets de bord)
├── <Feature>ViewModel.kt                # Hérite de MviViewModel<State, Intent, Effect>
├── di/                                  # Module d'injection de dépendances Koin
│   └── <Feature>Module.kt               # Déclaration du Repository, UseCases et ViewModel
└── ui/                                  # Couche de présentation Compose
    ├── <Feature>Screen.kt               # Écran principal Stateful / Stateless (< 250 lignes)
    └── components/                      # Composants spécialisés réutilisables (< 250 lignes)
        ├── <Feature>Header.kt
        ├── <Feature>Table.kt
        └── <Feature>Dialog.kt
```

---

## ☁️ Stockage Médias & Fichiers (Cloudflare R2 via Presigned URLs)

Pour la gestion des photos (avatars d'utilisateurs, galeries de résidences et de logements), le projet utilise **Cloudflare R2** (stockage d'objets compatible S3 sans frais d'egress) avec une architecture haute performance :
- **Zéro transit binaire lourd par Ktor** : Le serveur Ktor ne reçoit jamais de fichiers volumineux. Il utilise le service `R2StorageService` (`aws-sdk-kotlin`) pour générer une **URL d'upload pré-signée S3** temporaire.
- **Upload direct depuis le Client** : Le client frontend (`StorageRepository`) effectue un `HTTP PUT` direct du fichier binaire vers Cloudflare R2 via cette URL pré-signée.
- **Diffusion via CDN public** : Les fichiers uploadés sont servis au client via le domaine public dédié Cloudflare R2 (ex: `https://media.residmanager.com` ou `https://test-media.residmanager.com`).
- **Nettoyage automatique (Orphan Clean-up)** : Lors de la modification ou suppression d'un avatar, d'un logement ou d'une résidence, les fichiers correspondants sont automatiquement supprimés du bucket R2 en arrière-plan.

---

## 🧭 Navigation Adaptative (Jetpack Navigation 3)

La navigation multiplateforme dans `:app:shared` s'appuie sur **Jetpack Navigation 3 (`androidx.navigation3`)** :
- **Typage strict des Destinations (`AppNavKey`)** : Chaque écran navigable implémente `NavKey` sous forme d'énumération scellée sérialisable (`sealed interface AppNavKey : NavKey`), assurant une sécurité absolue au typage.
- **Support des fenêtres modales adaptatives (`AdaptiveModalSceneStrategy`)** : Les formulaires de création (Résidence, Logement, etc.) s'affichent automatiquement en plein écran sur smartphone et sous forme de dialogue modal centré sur écran large / bureau.
- **Gestion du retour natif (`PlatformBackHandler`)** : Interconnecté avec l'historique du navigateur web (événement `popstate`), le bouton retour physique Android et le geste de glissement iOS.

---

## 🎨 Charte Graphique & UI (Emerald Estate)

L'interface est construite avec **Compose Material 3** :
- **Couleur Primaire** : Vert Émeraude (`#006948` / `#059669` / `#34D399`)
- **Fonds & Surfaces** : Sombre raffiné (`#031427` / `#0F172A`), cartes claires contrastées
- **Typographie** : Famille de polices Inter avec hiérarchie Material 3
- **Ergonomie** : Respect d'un rythme de grille de 8dp, réactivité multi-écrans (Mobile, Tablette, Desktop).

### 🧩 Composants d'Interface Communs (`ui/components/`)
Pour assurer la cohérence et l'accessibilité dans tous les écrans et formulaires :
- **`AppTextField`** : Enrobage standardisé d'OutlinedTextField avec scroll automatique au focus (`bringIntoViewRequester`), gestion intuitive des touches Entrée / Suivant (`imeAction` et `onImeAction`).
- **`AmountTextField`** : Composant de saisie monétaire avec formatage automatique des milliers à la volée (ex: `60 000`) et affichage de la devise, tout en préservant une valeur numérique propre pour les calculs.
- **`AppDatePickerField`** : Sélecteur de date Material 3 universel supportant le mode date unique (`DatePickerMode.SINGLE`) et le mode plage de dates (`DatePickerMode.RANGE`) avec calendrier interactif et bascule vers la saisie manuelle.
- **`PhoneTextField` & `RawPhoneTextField`** : Saisie internationale de numéro de téléphone avec sélecteur de préfixe de pays (`CI`, `FR`, etc.) et formateur automatique espacé par paires de chiffres.
- **`formatAmount(...)` / `.toFormattedAmount(...)`** : Utilitaire impératif de formatage pour afficher tous les montants financiers sous une forme lisible pour l'humain.

---

## 🐳 Bases de Données & Environnements Docker

Le projet propose un fichier `docker-compose.yml` préconfiguré avec deux instances PostgreSQL isolées (`postgres:17-alpine`) pour séparer les données selon la branche de travail.

| Service | Container Name | Port Externe | Base de données | Utilisateur / Mot de passe | Usage |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **`postgres-dev`** | `residmanager_db_dev` | `5433` | `residmanager_db` | `postgres` / `postgres` | Développement, nouvelles migrations Flyway & tests |
| **`postgres-main`** | `residmanager_db_main` | `5434` | `residmanager_db` | `postgres` / `postgres` | Reproduction fidèle de l'environnement de production |

### Démarrage des conteneurs

```bash
# Démarrer les deux conteneurs en arrière-plan
docker compose up -d

# Démarrer uniquement la base de données de développement
docker compose up -d postgres-dev

# Démarrer uniquement la base de reproduction main
docker compose up -d postgres-main
```

### Arrêt et gestion

```bash
# Arrêter les conteneurs (conserve les volumes et les données)
docker compose down

# Arrêter et purger les données pour repartir de zéro
docker compose down -v
```

### Connexion et inspection avec `psql`

```bash
# Accéder au terminal psql sur l'instance Develop (port 5433)
docker exec -it residmanager_db_dev psql -U postgres -d residmanager_db

# Accéder au terminal psql sur l'instance Main (port 5434)
docker exec -it residmanager_db_main psql -U postgres -d residmanager_db
```

---

## 🚀 Lancement des Applications

### 1. Démarrer le Serveur Backend (Ktor)

Le serveur supporte plusieurs environnements d'exécution selon la base de données cible :

```bash
# Lancement standard (par défaut)
./gradlew :server:run

# Environnement de développement (Base de données locale Develop, port 5433)
./gradlew :server:runDevelop

# Environnement réplique Main (Base de données locale Main, port 5434)
./gradlew :server:runMain
```

> **Note Android Studio / IntelliJ** : Les configurations d'exécution `:server:runDevelop` et `:server:runMain` sont également disponibles directement dans le menu déroulant des configurations de lancement de l'IDE.

### 2. Démarrer le Client Android
```bash
./gradlew :app:androidApp:assembleDebug
# Ou exécutez la configuration 'androidApp' directement depuis Android Studio
```

### 3. Démarrer le Client Web
```bash
# Cible Wasm (navigateurs modernes)
./gradlew :app:webApp:wasmJsBrowserDevelopmentRun

# Cible JS standard
./gradlew :app:webApp:jsBrowserDevelopmentRun
```

### 4. Démarrer le Client iOS
Ouvrez le dossier `app/iosApp` dans **Xcode** et lancez l'application sur simulateur ou appareil physique.

---

---

## 🧪 Stratégie de Tests & Assurance Qualité Globale

Le projet implémente une pyramide de tests complète à **5 niveaux**, assurant la non-régression de l'API backend, de l'intégration client-serveur, de l'interface Compose et du rendu Web Wasm :

```mermaid
flowchart TD
    N5[Niveau 5 : Tests Web E2E Playwright Headless CI/CD]
    N4[Niveau 4 : Démonstration Visuelle Interactive Live - runLiveDemo]
    N3[Niveau 3 : Tests Sémantiques Compose UI & Export Screenshots PNG]
    N2[Niveau 2 : Tests d'Intégration Frontend <-> Backend Réel Ktor]
    N1[Niveau 1 : Tests d'API Backend Newman/Postman avec Teardown]

    N1 --> N2
    N2 --> N3
    N3 --> N4
    N4 --> N5
```

### 1. Tests d'API Backend E2E (Newman & Postman)
Une collection Postman complète (`server/postman/ResidManager.postman_collection.json`) valide l'ensemble des 58 endpoints REST (Auth, Résidences, Unités, Baux, Électricité, Tickets, Finances, Membres, Dashboard) avec assertions strictes et Teardown automatisé :
```bash
# Lancement local (port 8081)
newman run server/postman/ResidManager.postman_collection.json --env-var url="http://localhost:8081"

# Lancement avec rapport HTML interactif
newman run server/postman/ResidManager.postman_collection.json \
  --env-var url="http://localhost:8081" \
  --reporters cli,htmlextra \
  --reporter-htmlextra-export test-report.html
```

### 2. Tests d'Intégration Frontend ↔ Backend Réel (JVM)
Valide que les vrais UseCases, Repositories et le client HTTP Ktor communiquent avec l'API réelle sur `localhost:8081` et la base PostgreSQL locale, vérifie la création et la persistance de 100% des entités et nettoie automatiquement la base en cascade :
```bash
./gradlew :app:shared:jvmTest --tests "com.resid.manager.integration.FrontendBackendLiveIntegrationTest"
```

### 3. Tests Sémantiques Compose UI & Export Visuel PNG (JVM)
Utilise `compose.ui.test` et le runtime natif Skiko AWT pour tester les formulaires et générer automatiquement des captures d'écran haute fidélité dans `app/shared/build/visual-screenshots/` :
```bash
# Lancer les tests Compose UI et générer la galerie PNG
./gradlew :app:shared:jvmTest

# Ouvrir la galerie de captures d'écran sur macOS
open app/shared/build/visual-screenshots
```

### 4. Démonstration Visuelle Interactive en Condition Réelle (`runLiveDemo`)
Ouvre une vraie fenêtre de bureau macOS avec **toute l'application (`App.kt`) en plein écran** et un bandeau de pilotage automatique synchronisé qui déroule le scénario complet en direct (création de compte, ouverture des dialogues de résidence et de logement, saisie de bail, relevé d'électricité, ticket et finance) avec rafraîchissement des vues et nettoyage automatique :
```bash
./gradlew :app:shared:runLiveDemo
```

### 5. Tests E2E Navigateur Web (Playwright)
Exécute des tests automatisés en mode headless sur les navigateurs Chromium et Mobile Chrome pour vérifier le chargement du bundle Web Wasm/JS, l'initialisation du `<canvas id="ComposeTarget">`, la résilience responsive et l'absence d'erreurs WebGL ou console :
```bash
# Lancer les tests Playwright Web en headless
cd app/webApp/e2e && npx playwright test

# Ouvrir le rapport HTML Playwright interactif
cd app/webApp/e2e && npx playwright show-report
```

---

## 📱 Autres Commandes de Tests Unitaires & Multiplateforme

- **Tests Serveur Ktor** : `./gradlew :server:test`
- **Tests Android** : `./gradlew :app:shared:testAndroidHostTest`
- **Tests Web (Wasm)** : `./gradlew :app:shared:wasmJsTest`
- **Tests Web (JS)** : `./gradlew :app:shared:jsTest`
- **Tests Simulateur iOS** : `./gradlew :app:shared:iosSimulatorArm64Test`

