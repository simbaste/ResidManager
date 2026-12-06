# Règles Backend Ktor Server & Base de Données

Ce document décrit les règles architecturales et techniques régissant le module `:server` (Ktor 3, JetBrains Exposed, PostgreSQL).

---

## 1. Structure des Couches & Responsabilités

Le code backend est strictement découpé en 3 couches étanches :

```text
server/src/main/kotlin/com/resid/manager/
├── Application.kt             # Configuration Ktor, plugins, routing principal
├── auth/                      # Authentification JWT, Principal, hashing
├── data/                      # Tables Exposed, Enums de base, HttpError
├── routes/                    # Endpoints HTTP (Routing Ktor)
└── service/                   # Logique métier, transactions SQL, DTO mapping
```

### Règle d'or :
- **Les `routes` ne contiennent AUCUNE logique métier ni requête SQL directe.**
- **Les `services` contiennent toute la logique métier et encapsulent l'accès aux données.**

---

## 2. Couche Routes (`routes/`)

1. **Responsabilités des routes :**
   - Extraire et valider l'authentification (`call.principal<UserPrincipal>()` ou `call.getUserId()`).
   - Recevoir et valider le format du corps de requête (`call.receive<MyRequestDto>()`).
   - Déléguer immédiatement au Service métier.
   - Renvoyer un code HTTP sémantique :
     - `200 OK` : Lecture ou mise à jour réussie.
     - `201 Created` : Création de ressource réussie (ex. nouveau bail, nouvel utilisateur).
     - `204 No Content` : Suppression réussie sans corps de réponse.
2. **Gestion des exceptions dans les routes :**
   - Utiliser `StatusPages` ou capturer `HttpError` pour renvoyer le code et le message appropriés.
   - Ne jamais renvoyer une stack trace brute ou un `500 Internal Server Error` pour une erreur fonctionnelle (ex: fonds insuffisants, droits manquants, index invalide).

```kotlin
// Exemple canonique de Route Ktor
fun Route.leaseRoutes(leaseService: LeaseService) {
    route("/api/leases") {
        authenticate("auth-jwt") {
            post {
                val userId = call.getUserId()
                val request = call.receive<CreateLeaseRequest>()
                val newLease = leaseService.createLease(userId, request)
                call.respond(HttpStatusCode.Created, newLease)
            }
        }
    }
}
```

---

## 3. Couche Services & Transactions (`service/`)

1. **Transactions Exposed :**
   - Toutes les opérations de lecture et écriture en base de données doivent s'exécuter dans un bloc `dbQuery { ... }` (qui wrappe `newSuspendedTransaction(Dispatchers.IO)`).
2. **Levée d'erreurs métier (`HttpError`) :**
   - Utiliser la classe `com.resid.manager.data.HttpError` pour signaler une anomalie métier ou de validation :
     ```kotlin
     if (newIndex < previousIndex) {
         throw HttpError(HttpStatusCode.BadRequest, "Le nouvel index ($newIndex) ne peut pas être inférieur au précédent ($previousIndex)")
     }
     ```
3. **Sécurité et Permissions :**
   - Chaque service doit vérifier que l'utilisateur connecté (`userId`) dispose des droits nécessaires sur la résidence ou l'entité ciblée avant toute mutation.

---

## 4. Schémas de Base de Données & Migrations Flyway

1. **Exposed Tables & Typage strict (`data/DatabaseSchema.kt`) :**
   - Déclarer les colonnes avec leurs contraintes réelles (`varchar(length)`, `references`, `check`, `default`).
   - Utiliser les types Java/KotlinX Date/Time (`java.time.LocalDateTime`, `java.time.LocalDate`) pour les horodatages.
2. **Migrations Versionnées avec Flyway (`server/src/main/resources/db/migration/`) :**
   - Au démarrage de Ktor, la fonction `runFlywayMigrations(dbUrl, dbUser, dbPassword)` applique automatiquement les scripts SQL incrémentaux (`V...__description.sql`).
   - `flyway.repair()` est invoqué automatiquement pour réparer les checksums en cas d'ajustements mineurs en environnement de développement.
3. **RÈGLE CRITIQUE : ZÉRO PERTE DE DONNÉES EN PRODUCTION :**
   - **Interdiction absolue** d'utiliser `SchemaUtils.drop(...)` ou des recréations destructives de tables.
   - Toute modification de schéma (ajout de colonne, changement de type, nouvelle table) doit faire l'objet d'un script de migration Flyway versionné sans perte de données.

---

## 5. Stockage Médias & Fichiers avec Cloudflare R2 (`storage/`)

Pour les images (avatars, photos de résidences, photos de logements/units), le projet utilise **Cloudflare R2** via l'API compatible S3 (AWS SDK for Kotlin) :

1. **Pattern Presigned Upload Tickets (Zéro transit binaire par Ktor) :**
   - Le serveur Ktor ne reçoit jamais de fichiers volumineux en multipart.
   - Le client mobile/web demande un ticket d'upload via l'API Ktor :
     - Avatars : `POST /api/auth/register/avatar-ticket`
     - Photos de résidence : `POST /api/residences/{id}/photo-ticket`
     - Photos de logement : `POST /api/units/{unitId}/photo-ticket?residenceId=...`
   - Le service `R2StorageService` génère une URL pré-signée S3 (`presignPutObject`) avec expiration à 300 secondes.
   - Le serveur renvoie un `AvatarUploadTicketResponse` contenant :
     - `uploadUrl` : URL pré-signée pour l'envoi direct HTTP PUT vers Cloudflare R2.
     - `publicUrl` : URL publique finale de consultation du média via le domaine public R2 (`config.publicDomain`).
2. **Validation stricte des types MIME :**
   - Types autorisés : `image/jpeg` (`.jpg`, `.jpeg`), `image/png` (`.png`), `image/webp` (`.webp`).
   - Toute tentative d'upload d'un type non autorisé est rejetée avec un `400 Bad Request`.
3. **Configuration & Variables d'environnement :**
   - `R2_ACCESS_KEY` : Clé d'accès API R2.
   - `R2_SECRET_KEY` : Clé secrète R2.
   - `R2_ENDPOINT` : Endpoint S3 Cloudflare (ex: `https://<account_id>.r2.cloudflarestorage.com`).
   - `R2_BUCKET_NAME` : Nom du bucket (ex: `residmanager-media-test`).
   - `R2_PUBLIC_DOMAIN` : Domaine public de diffusion CDN (ex: `https://test-media.residmanager.com`).

---

## 6. DTOs & Sérialisation

- Tous les objets échangés avec les clients doivent être des DTOs annotés avec `@Serializable` (KotlinX Serialization).
- Les entités Exposed (DAO / ResultRow) ne doivent **JAMAIS** être exposées directement aux clients HTTP. Toujours les mapper explicitement vers des DTOs partagés (`toDto()`).

---

## 7. Tests E2E Automatisés, Collection Postman & Newman (`server/postman/`)

1. **Emplacement de référence :**
   - La suite de tests d'intégration E2E du serveur réside dans `server/postman/ResidManager.postman_collection.json`.
2. **Maintenance continue obligatoire :**
   - Dès qu'un endpoint ou un DTO backend évolue (ajout de champ, modification de route, changement de code de statut HTTP), la collection Postman **DOIT impérativement être mise à jour** pour refléter fidèlement le contrat de l'API.
3. **Règle du Teardown systématique :**
   - Toutes les entités créées lors des scénarios de test doivent être supprimées dans le dossier `99 - Teardown & Clean Up` dans l'ordre inverse des contraintes de clés étrangères, laissant la base de données propre.
4. **Commandes d'exécution Newman :**
   - **Exécution en local (port 8081) :**
     ```bash
     newman run server/postman/ResidManager.postman_collection.json --env-var url="http://localhost:8081"
     ```
   - **Exécution avec rapport HTML (`htmlextra`) :**
     ```bash
     newman run server/postman/ResidManager.postman_collection.json \
       --env-var url="http://localhost:8081" \
       --reporters cli,htmlextra \
       --reporter-htmlextra-export test-report.html
     ```
   - **Exécution sur l'environnement de test (Cloud Run) :**
     ```bash
     newman run server/postman/ResidManager.postman_collection.json \
       --env-var url="https://residmanager-api-test-1043005566320.europe-west1.run.app"
     ```
5. **Intégration CI/CD GitHub Actions (`deploy-develop.yml`) :**
   - Le job `test-api` attend la disponibilité de l'API déployée via un healthcheck sur `/api/equipements`.
   - Lance la suite Newman et archive le rapport HTML.
   - Envoie immédiatement un email d'alerte en cas d'échec de test avec le rapport en pièce jointe.


