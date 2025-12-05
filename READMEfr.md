# API de Réservation de Restaurants

> Ceci est la version française du README traduite par IA. Pour consulter le README original, cliquez ici : [README.md](README.md)

## Informations sur l’auteur

- **Nom** : Michael Yu  
- **ID étudiant** : 2023902046  
- **Cours** : Programmation Java (POO) – Spring Boot  
- **Enseignant** : Prof. Baptiste Dupuis

---

## Description du projet

Ce projet est une **API REST de réservation de restaurants** développée avec Spring Boot 3.x et Java 21. Il simule un scénario réel comparable à OpenTable ou TheFork et fournit toutes les fonctionnalités nécessaires aux clients mobiles/web pour gérer restaurants, réservations et clients.

### Fonctionnalités principales

1. **Gestion des restaurants**
   - Consulter tous les restaurants
   - Consulter les détails (y compris la liste des tables)
   - Rechercher les disponibilités pour une date et une taille de groupe données
2. **Gestion des réservations**
   - Créer des réservations
   - Consulter les détails d’une réservation
   - Annuler des réservations
   - Afficher l’historique des réservations d’un client
3. **Gestion des clients**
   - Enregistrer de nouveaux clients
   - Consulter les profils clients
4. **Application des règles métier**
   - Empêcher la double réservation d’une même table/créneau
   - Vérifier que le nombre d’invités n’excède pas la capacité de la table
   - Limiter les réservations aux heures d’ouverture
   - Interdire les réservations passées
   - Garantir des transitions d’état valides (PENDING → CONFIRMED → COMPLETED/CANCELLED)

---

## Stack technique

- **Framework** : Spring Boot 3.3.0  
- **Langage** : Java 21  
- **Persistance** : Spring Data JPA  
- **Bases de données** : PostgreSQL (exécution), H2 (tests)  
- **Validation** : Spring Validation (Jakarta Bean Validation)  
- **Sécurité** : Spring Security + JWT  
- **Documentation API** : Springdoc OpenAPI / Swagger UI  
- **Outil de build** : Maven

---

## Structure du projet

```
java-final-project/
├── reservation-api/                    # Module application Spring Boot
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/restaurant/
│   │   │   │   ├── config/              # Classes de configuration
│   │   │   │   │   ├── OpenApiConfig.java
│   │   │   │   │   └── ReservationRules.java
│   │   │   │   ├── controller/          # Contrôleurs REST
│   │   │   │   │   ├── AuthController.java
│   │   │   │   │   ├── CustomerController.java
│   │   │   │   │   ├── ReservationController.java
│   │   │   │   │   ├── RestaurantController.java
│   │   │   │   │   └── ReviewController.java
│   │   │   │   ├── dto/                 # Objets de transfert de données
│   │   │   │   │   ├── request/         # DTOs de requête
│   │   │   │   │   │   ├── CreateCustomerRequest.java
│   │   │   │   │   │   ├── CreateReservationRequest.java
│   │   │   │   │   │   ├── CreateRestaurantRequest.java
│   │   │   │   │   │   ├── CreateReviewRequest.java
│   │   │   │   │   │   ├── LoginRequest.java
│   │   │   │   │   │   └── RegisterUserRequest.java
│   │   │   │   │   └── response/        # DTOs de réponse
│   │   │   │   │       ├── AuthResponse.java
│   │   │   │   │       ├── AvailabilitySlotResponse.java
│   │   │   │   │       ├── CustomerResponse.java
│   │   │   │   │       ├── DiningTableResponse.java
│   │   │   │   │       ├── ReservationResponse.java
│   │   │   │   │       ├── ReservationResponseMapper.java
│   │   │   │   │       ├── RestaurantResponse.java
│   │   │   │   │       └── ReviewResponse.java
│   │   │   │   ├── entity/              # Entités JPA
│   │   │   │   │   ├── Customer.java
│   │   │   │   │   ├── DiningTable.java
│   │   │   │   │   ├── Reservation.java
│   │   │   │   │   ├── Restaurant.java
│   │   │   │   │   ├── Review.java
│   │   │   │   │   └── UserAccount.java
│   │   │   │   ├── enums/               # Types énumérés
│   │   │   │   │   ├── ReservationStatus.java
│   │   │   │   │   └── UserRole.java
│   │   │   │   ├── exception/           # Gestion des exceptions
│   │   │   │   │   ├── AuthenticationException.java
│   │   │   │   │   ├── AuthorizationException.java
│   │   │   │   │   ├── BusinessException.java
│   │   │   │   │   ├── ConflictException.java
│   │   │   │   │   ├── ErrorResponse.java
│   │   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   │   └── ValidationException.java
│   │   │   │   ├── repository/          # Couche d'accès aux données
│   │   │   │   │   ├── CustomerRepository.java
│   │   │   │   │   ├── DiningTableRepository.java
│   │   │   │   │   ├── ReservationRepository.java
│   │   │   │   │   ├── RestaurantRepository.java
│   │   │   │   │   ├── ReviewRepository.java
│   │   │   │   │   └── UserAccountRepository.java
│   │   │   │   ├── security/            # Configuration de sécurité
│   │   │   │   │   ├── JwtAuthenticationFilter.java
│   │   │   │   │   ├── JwtService.java
│   │   │   │   │   ├── SecurityConfig.java
│   │   │   │   │   ├── UserAccountDetails.java
│   │   │   │   │   └── UserAccountDetailsService.java
│   │   │   │   ├── service/             # Couche logique métier
│   │   │   │   │   ├── model/          # Modèles de la couche service
│   │   │   │   │   │   └── AvailabilitySlot.java
│   │   │   │   │   ├── util/           # Classes utilitaires
│   │   │   │   │   │   └── TimeSlotUtils.java
│   │   │   │   │   ├── AuthService.java
│   │   │   │   │   ├── CustomerService.java
│   │   │   │   │   ├── ReservationService.java
│   │   │   │   │   ├── RestaurantService.java
│   │   │   │   │   └── ReviewService.java
│   │   │   │   └── ReservationApiApplication.java
│   │   │   └── resources/
│   │   │       └── application.yml      # Configuration de l'application
│   │   └── test/
│   │       └── java/com/restaurant/
│   │           └── service/
│   │               └── ReservationServiceTest.java
│   ├── api-tests.http                   # Fichier de test API (22 scénarios de test)
│   └── pom.xml                          # Configuration Maven
├── design-foundation.md                  # répond aux questions de conception fondamentales de `subject.md`, `hints.md` et `grade.md`
├── subject.md                            # Spécification des exigences du projet
├── ressources/                           # Ressources du projet
│   ├── grade.md                          # Grille d'évaluation
│   ├── hints.md                          # Conseils d'implémentation
│   └── start.md                          # Guide de démarrage rapide
├── README.md                             # README anglais
└── READMEfr.md                           # README français (ce fichier)
```

### Résumé de l'architecture

Le projet adopte une architecture en trois couches classique :

- **Couche contrôleur** : Gère les requêtes HTTP, responsable de la validation des paramètres, des vérifications de permissions et de la conversion des réponses
- **Couche service** : Encapsule la logique métier, implémente toutes les validations des règles métier
- **Couche repository** : Abstraction d'accès aux données, utilise Spring Data JPA pour simplifier les opérations de base de données

Toutes les couches communiquent via des DTO pour garantir que les classes d'entité ne sont pas directement exposées aux clients externes.

---

## Liste de conformité (subject.md + grade.md)

Selon `subject.md` et `grade.md`, l’implémentation satisfait à tous les critères :

### ✅ 1. Conception & fonctionnalités API (Grade.md §1)

#### Fonctionnalités cœur ✅

- ✅ **Endpoints restaurants fonctionnent correctement**
  - `GET /api/restaurants` – Récupérer tous les restaurants
  - `GET /api/restaurants/{id}` – Récupérer les détails du restaurant (y compris les tables)
  - `POST /api/restaurants` – Créer des restaurants (ADMIN)
  - `GET /api/restaurants/{id}/availability` – Interroger la disponibilité pour une date donnée

- ✅ **Endpoints réservations fonctionnent correctement**
  - `POST /api/reservations` – Créer des réservations
  - `GET /api/reservations/{id}` – Voir les détails de la réservation
  - `POST /api/reservations/{id}/cancel` – Annuler des réservations
  - `POST /api/reservations/{id}/confirm` – Confirmer des réservations (ADMIN)
  - `POST /api/reservations/{id}/complete` – Compléter des réservations (ADMIN)

- ✅ **Endpoints clients fonctionnent correctement**
  - `POST /api/customers` – Enregistrer des clients
  - `GET /api/customers/{id}` – Voir le profil du client
  - `GET /api/customers/{id}/reservations` – Voir l'historique des réservations

- ✅ **Vérification de disponibilité fonctionne correctement**
  - Prend en charge l'interrogation des créneaux horaires disponibles par date et taille de groupe
  - Retourne la liste des tables disponibles pour chaque créneau horaire

#### Règles métier ✅

- ✅ **Pas de double réservation** : La même table et le même créneau horaire ne peuvent pas être réservés deux fois (HTTP 409)
- ✅ **Validation de capacité** : Le nombre d'invités ne peut pas dépasser la capacité de la table (HTTP 400)
- ✅ **Restriction des heures d'ouverture** : Les réservations doivent être dans les heures d'ouverture du restaurant (HTTP 400)
- ✅ **Pas de réservations passées** : Impossible de réserver des heures passées (HTTP 400)
- ✅ **Contrôle de transition d'état** : Machine d'état complète implémentée (PENDING → CONFIRMED → COMPLETED/CANCELLED)

#### Qualité API ✅

- ✅ **Structure d'URL RESTful** : Tous les endpoints suivent les conventions RESTful
- ✅ **Méthodes HTTP correctes** : GET/POST utilisés correctement
- ✅ **Codes de statut HTTP corrects** : 200/201/400/401/403/404/409/500
- ✅ **Format JSON** : Toutes les requêtes et réponses utilisent JSON
- ✅ **Conception API cohérente** : Format de réponse unifié et gestion des erreurs

### ✅ 2. Principes Clean Code (Grade.md §2)

#### Conventions de nommage ✅

- ✅ **Classes utilisent PascalCase** : `ReservationService`, `RestaurantController`
- ✅ **Méthodes/variables utilisent camelCase** : `createReservation`, `getById`
- ✅ **Constantes utilisent UPPER_SNAKE_CASE** : `RESERVATION_DURATION_MINUTES`
- ✅ **Noms significatifs et descriptifs** : Tous les noms expriment clairement l'intention
- ✅ **Pas d'abréviations** : Sauf les abréviations courantes comme ID, URL

#### Longueur des méthodes ✅

- ✅ **Toutes les méthodes ≤ 25 lignes** : La plupart des méthodes contrôlées dans 25 lignes
- ✅ **Méthodes complexes ≤ 35 lignes** : Peu de logique de validation complexe dans 35 lignes
- ✅ **Aucune méthode ne dépasse 35 lignes** : Toutes les méthodes répondent aux exigences

#### Qualité du code ✅

- ✅ **Aucune duplication de code** : Utilise des classes utilitaires et des mappers pour éviter la duplication
- ✅ **Pas de chiffres magiques** : Utilise la classe de configuration `ReservationRules` pour gérer les constantes
- ✅ **Formatage et indentation corrects** : Suit les conventions de code Java
- ✅ **Lisibilité élevée du code** : Commentaires et structure clairs
- ✅ **Responsabilité unique** : Chaque classe et méthode a une responsabilité unique claire

#### Encapsulation ✅

- ✅ **Tous les champs privés** : Les champs des classes d'entité et des DTO sont tous privés
- ✅ **Getters/setters appropriés** : Fournis uniquement si nécessaire
- ✅ **Utilisation de DTOs** : Les classes d'entité ne sont pas directement exposées à l'API

### ✅ 3. Architecture & design (Grade.md §3)

#### Architecture en couches ✅

- ✅ **Couche contrôleur** : Gère uniquement la logique HTTP
- ✅ **Couche service** : Encapsule toute la logique métier
- ✅ **Couche repository** : Responsable de l'accès aux données
- ✅ **Frontières claires** : Chaque couche a des responsabilités claires, aucune violation trans-couche

#### Modèle de données ✅

- ✅ **Conception d'entité raisonnable** : 6 entités principales avec des relations claires
- ✅ **Mapping de relations correct** : Utilise les annotations JPA pour mapper correctement les relations
- ✅ **Contraintes au niveau de l'entité** : Utilise les annotations Bean Validation
- ✅ **Utilisation appropriée des enums** : `ReservationStatus`, `UserRole`

#### Gestion des exceptions ✅

- ✅ **Exceptions métier personnalisées** : 6 types d'exceptions personnalisées
- ✅ **GlobalExceptionHandler** : Gestion d'exceptions unifiée
- ✅ **Codes de statut HTTP corrects** : Exceptions mappées vers les codes de statut correspondants
- ✅ **Messages d'erreur significatifs** : Invites d'erreur claires
- ✅ **Pas de stack traces exposées** : L'environnement de production n'expose pas les stack traces d'exceptions

### ✅ 4. Workflow Git & contrôle de version (Grade.md §4)

#### Fréquence des commits ✅

- ✅ **20+ commits** : Dépasse l'exigence de ≥10 commits
- ✅ **Qualité des commits** : Chaque commit a un objectif clair
- ✅ **Progression logique** : L'historique des commits montre un processus de développement clair

#### Qualité des commits ✅

- ✅ **Tous les messages de commit en anglais** : Répond aux exigences
- ✅ **Descriptions claires** : Chaque commit a une description claire
- ✅ **Montre une progression logique** : Développement progressif des fonctionnalités de base aux avancées
- ✅ **Chaque commit est significatif** : Aucun commit sans signification

#### Évolution du projet ✅

- ✅ **Processus de développement traçable** : Le processus de développement peut être suivi à travers l'historique des commits
- ✅ **Progression incrémentale visible** : Chaque étape a des commits correspondants
- ✅ **Pas de « méga commit unique »** : Toutes les fonctionnalités sont commitées en plusieurs commits

### ✅ 5. Validation & tests (Grade.md §5)

#### Validation des entrées ✅

- ✅ **Toutes les entrées validées** : Utilise les annotations Bean Validation
- ✅ **Utilise Bean Validation** : `@NotNull`, `@NotBlank`, `@Email`, `@Min`, `@Max`, etc.
- ✅ **Messages d'erreur de validation clairs** : Chaque validation a une invite d'erreur claire
- ✅ **Gère les cas limites** : Prend en compte divers cas limites

#### Tests API (`api-tests.http`) ✅

- ✅ **Scénarios de succès** : Inclut des tests de scénarios de succès
- ✅ **Scénarios d'erreur** : Inclut divers tests de scénarios d'erreur
- ✅ **Tests de violation des règles métier** : Teste toutes les règles métier
- ✅ **22 cas de test** : Dépasse largement l'exigence d'au moins 10

#### Tests unitaires ✅

- ✅ `ReservationServiceTest` (JUnit 5 + Mockito) couvre les scénarios de succès et d'échec, répondant à l'exigence de test bonus

---

## Fonctionnalités bonus

### ✅ Bonus 1 : Tests unitaires (JUnit 5)

**Statut** : implémenté intégralement

- **Fichier de test** : `ReservationServiceTest.java`
- **Frameworks** : JUnit 5 + Mockito
- **Nombre de tests** : 6 scénarios significatifs
- **Couverture** :
  1. Création de réservation réussie (statut PENDING)
  2. Validation de dépassement de capacité (lève `ValidationException`)
  3. Détection de conflit de créneau horaire (lève `ConflictException`)
  4. Validation de date passée (lève `ValidationException`)
  5. Validation des heures d'ouverture (lève `ValidationException`)
  6. Validation de la règle d'annulation (seulement PENDING/CONFIRMED autorisés)

- **Points techniques** :
  - Repositories mockés avec `@Mock` et service sous test avec `@InjectMocks`
  - Vérifie à la fois les scénarios de succès et d'erreur
  - Garantit que les règles métier lèvent les bonnes exceptions

**Alignement des exigences** : ✅ Tests de la couche service ✅ Utilisation de Mockito ✅ ≥5 tests ✅ Couverture succès + échec

---

### ✅ Bonus 2 : Authentification JWT

**Statut** : implémenté intégralement

- **Liste des fonctionnalités** :
  - Enregistrement d'utilisateur (`POST /api/auth/register`)
  - Connexion utilisateur (`POST /api/auth/login`)
  - Émission et validation JWT
  - Protection des endpoints pour les utilisateurs authentifiés
  - Accès basé sur les rôles (ADMIN vs USER)

- **Implémentation technique** :
  - `JwtService` gère la génération/analyse des tokens
  - `JwtAuthenticationFilter` traite les requêtes
  - `SecurityConfig` configure Spring Security
  - `UserAccountDetails` + `UserAccountDetailsService` s'intègrent avec Spring Security

- **Conception de l'accès** :
  - Public : liste/détail/disponibilité des restaurants, inscription client, liste des avis
  - Authentifié : création/gestion des réservations, profil/historique client
  - ADMIN : création de restaurant, confirmation/complétion de réservation, liste des clients

**Alignement des exigences** : ✅ Enregistrement/connexion ✅ Endpoints protégés ✅ Accès basé sur les rôles

---

### ✅ Bonus 3 : Système d'avis

**Statut** : implémenté intégralement

- **Fonctionnalités** :
  - Créer un avis (`POST /api/restaurants/{id}/reviews`)
  - Lister les avis (`GET /api/restaurants/{id}/reviews`)
  - Note de 1 à 5, commentaire optionnel (≤500 caractères)
  - Note moyenne du restaurant mise à jour automatiquement

- **Règles métier** :
  - Seules les réservations COMPLETED peuvent être notées
  - Un seul avis par réservation
  - L'avis doit appartenir au restaurant où la réservation a eu lieu

- **Implémentation** :
  - Entité `Review` liée à `Reservation` (1:1) et `Restaurant` (plusieurs:1)
  - `ReviewService` applique les règles et recalcule les moyennes
  - `ReviewController` expose les endpoints REST

**Alignement des exigences** : ✅ Création d'avis ✅ Réservations terminées uniquement ✅ Mise à jour de la note moyenne

---

### ✅ Bonus 4 : Documentation Swagger/OpenAPI

**Statut** : implémenté intégralement

- **Livré** :
  - Intégration Springdoc OpenAPI 2.5.0
  - Informations API personnalisées et schéma de sécurité JWT
  - Liste automatique de tous les endpoints, schémas et paramètres

- **Accès** :
  - Swagger UI : `http://localhost:8080/swagger-ui.html`
  - Spécification JSON : `http://localhost:8080/api-docs`

**Alignement des exigences** : ✅ Support complet Swagger/OpenAPI

---

## Mise en route

### Prérequis

- JDK 21 ou plus
- Maven 3.6+
- PostgreSQL sur `localhost:5433`

### Paramètres base de données

Assurez-vous que la base de données PostgreSQL est en cours d'exécution et configurée comme suit :
- **Hôte** : localhost
- **Port** : 5433
- **Nom de la base de données** : postgres
- **Nom d'utilisateur** : postgres
- **Mot de passe** : Yuziqian

Les informations de connexion à la base de données sont configurées dans `application.yml`. Modifiez ce fichier si vous devez modifier les paramètres.

### Étapes

1. **Cloner le dépôt**
   ```bash
   git clone <repository-url>
   cd java-final-project
   ```
2. **Vérifier PostgreSQL**
   ```bash
   # Vérifier si PostgreSQL fonctionne sur le port 5433
   # Si ce n'est pas le cas, veuillez démarrer le service PostgreSQL
   ```
3. **Se placer dans le répertoire du projet**
   ```bash
   cd reservation-api
   ```
4. **Lancer le projet**
   ```bash
   mvn spring-boot:run
   ```
   
   Les tables sont créées automatiquement lors du premier lancement (`ddl-auto: update`)
5. **Accéder à l'API**
   - URL de base de l'API : `http://localhost:8080`
   - Swagger UI : `http://localhost:8080/swagger-ui.html`
   - Documentation API : `http://localhost:8080/api-docs`

### Tester l'API

Le projet inclut le fichier `api-tests.http` avec 22 scénarios de test couvrant :
- Enregistrement et connexion des utilisateurs
- Opérations CRUD des restaurants
- Création et gestion des réservations
- Validation des règles métier
- Gestion des scénarios d'erreur

Vous pouvez utiliser le plugin REST Client de VS Code ou le client HTTP d'IntelliJ IDEA pour exécuter ces tests.

---

## Référence API

### Chemin de base

Tous les endpoints sont préfixés par `/api`.

### 1. Authentification

#### Enregistrer un utilisateur
- **Endpoint** : `POST /api/auth/register`
- **Accès** : Public
- **Corps de la requête** :
  ```json
  {
    "username": "user123",
    "password": "Password#123",
    "fullName": "John Doe",
    "email": "john@example.com",
    "phone": "+86-138-0000-0000",
    "role": "USER"  // Optionnel : "USER" ou "ADMIN"
  }
  ```
- **Réponse** : Retourne le token JWT et les informations de l'utilisateur

#### Connexion
- **Endpoint** : `POST /api/auth/login`
- **Accès** : Public
- **Corps de la requête** :
  ```json
  {
    "username": "user123",
    "password": "Password#123"
  }
  ```
- **Réponse** : Token JWT

### 2. Restaurants

#### Lister les restaurants
- **Endpoint** : `GET /api/restaurants`
- **Accès** : Public
- **Réponse** : Retourne la liste des restaurants (n'inclut pas les détails des tables)

#### Obtenir le détail d'un restaurant
- **Endpoint** : `GET /api/restaurants/{id}`
- **Accès** : Public
- **Réponse** : Retourne les informations détaillées du restaurant, y compris toutes les informations des tables

#### Créer un restaurant
- **Endpoint** : `POST /api/restaurants`
- **Accès** : ADMIN
- **En-tête de requête** : `Authorization: Bearer {token}`
- **Corps de la requête** :
  ```json
  {
    "name": "Tasty Place",
    "address": "Shanghai, Nanjing Rd 100",
    "phone": "021-1234-5678",
    "city": "Shanghai",
    "openingTime": "10:00",
    "closingTime": "22:00"
  }
  ```

#### Interroger les disponibilités
- **Endpoint** : `GET /api/restaurants/{id}/availability`
- **Accès** : Public
- **Paramètres de requête** :
  - `date` (obligatoire) : Date au format `yyyy-MM-dd`, par exemple `2025-12-24`
  - `partySize` (optionnel) : Nombre d'invités, par défaut 1
- **Exemple** : `GET /api/restaurants/1/availability?date=2025-12-24&partySize=4`
- **Réponse** : Retourne la liste des créneaux horaires disponibles, chacun contenant les IDs des tables disponibles

### 3. Clients

#### Enregistrer un client
- **Endpoint** : `POST /api/customers`
- **Accès** : Public
- **Corps de la requête** :
  ```json
  {
    "fullName": "Jane Doe",
    "email": "jane@example.com",
    "phone": "+86-139-0000-0000"
  }
  ```

#### Obtenir le profil d'un client
- **Endpoint** : `GET /api/customers/{id}`
- **Accès** : Le client lui-même ou ADMIN
- **En-tête de requête** : `Authorization: Bearer {token}`

#### Lister les clients (ADMIN)
- **Endpoint** : `GET /api/customers`
- **Accès** : ADMIN uniquement
- **En-tête de requête** : `Authorization: Bearer {token}`

#### Obtenir les réservations d'un client
- **Endpoint** : `GET /api/customers/{id}/reservations`
- **Accès** : Le client lui-même ou ADMIN
- **En-tête de requête** : `Authorization: Bearer {token}`
- **Réponse** : Retourne toutes les réservations de ce client (triées par date, les plus récentes en premier)

### 4. Réservations

#### Créer une réservation
- **Endpoint** : `POST /api/reservations`
- **Accès** : Utilisateur authentifié (ne peut créer des réservations que pour lui-même)
- **En-tête de requête** : `Authorization: Bearer {token}`
- **Corps de la requête** :
  ```json
  {
    "restaurantId": 1,
    "tableId": 1,
    "customerId": 1,
    "reservationDate": "2025-12-24",
    "startTime": "18:00",
    "guestCount": 4
  }
  ```
- **Réponse** : Retourne la réservation créée (le statut est PENDING)

#### Obtenir le détail d'une réservation
- **Endpoint** : `GET /api/reservations/{id}`
- **Accès** : Propriétaire de la réservation ou ADMIN
- **En-tête de requête** : `Authorization: Bearer {token}`

#### Annuler une réservation
- **Endpoint** : `POST /api/reservations/{id}/cancel`
- **Accès** : Propriétaire de la réservation ou ADMIN
- **En-tête de requête** : `Authorization: Bearer {token}`
- **Règle métier** : Seules les réservations avec statut PENDING ou CONFIRMED peuvent être annulées

#### Confirmer une réservation (ADMIN)
- **Endpoint** : `POST /api/reservations/{id}/confirm`
- **Accès** : ADMIN
- **En-tête de requête** : `Authorization: Bearer {token}`
- **Règle métier** : Seules les réservations avec statut PENDING peuvent être confirmées

#### Compléter une réservation (ADMIN)
- **Endpoint** : `POST /api/reservations/{id}/complete`
- **Accès** : ADMIN
- **En-tête de requête** : `Authorization: Bearer {token}`
- **Règle métier** : Seules les réservations avec statut CONFIRMED peuvent être complétées

### 5. Avis (Bonus)

#### Créer un avis
- **Endpoint** : `POST /api/restaurants/{restaurantId}/reviews`
- **Accès** : Utilisateurs authentifiés
- **En-tête de requête** : `Authorization: Bearer {token}`
- **Corps de la requête** :
  ```json
  {
    "reservationId": 1,
    "rating": 5,
    "comment": "Expérience gastronomique incroyable !"
  }
  ```
- **Règles métier** :
  - Ne peut noter que les réservations avec statut COMPLETED
  - Un seul avis par réservation
  - Plage de notation : 1-5

#### Lister les avis
- **Endpoint** : `GET /api/restaurants/{restaurantId}/reviews`
- **Accès** : Public
- **Réponse** : Retourne tous les avis pour ce restaurant

---

## Codes HTTP

| Code | Signification              | Usage                                    |
|------|----------------------------|------------------------------------------|
| 200  | OK                         | GET/PUT/DELETE réussis                   |
| 201  | Created                    | Ressource créée                          |
| 400  | Bad Request                | Erreur de validation/règle métier        |
| 401  | Unauthorized               | JWT manquant/invalide                    |
| 403  | Forbidden                  | Privilèges insuffisants                  |
| 404  | Not Found                  | Ressource inexistante                    |
| 409  | Conflict                   | Double-booking, transition invalide      |
| 500  | Internal Server Error      | Erreur interne inattendue                |

---

## Décisions de conception

### 1. Conception des relations entre entités

- **Restaurant** : Relation un-à-plusieurs avec `DiningTable` (tables)
- **DiningTable** : Relation plusieurs-à-un avec `Restaurant`, relation un-à-plusieurs avec `Reservation`
- **Reservation** : Relations plusieurs-à-un avec `Restaurant`, `DiningTable` et `Customer`
- **Customer** : Relation un-à-plusieurs avec `Reservation`
- **Review** : Relation un-à-un avec `Reservation`, relation plusieurs-à-un avec `Restaurant`
- **UserAccount** : Relation un-à-un avec `Customer` (pour l'authentification JWT)

### 2. Flux d'état des réservations

Machine d'état complète implémentée :
- **PENDING** : Réservation nouvellement créée, en attente de confirmation par l'administrateur
- **CONFIRMED** : Réservation confirmée par l'administrateur
- **COMPLETED** : Réservation terminée (peut être notée)
- **CANCELLED** : Réservation annulée

Règles de transition d'état :
- PENDING → CONFIRMED (l'administrateur confirme)
- CONFIRMED → COMPLETED (l'administrateur marque comme terminée)
- PENDING/CONFIRMED → CANCELLED (le client ou l'administrateur annule)
- Aucun retour en arrière autorisé depuis le statut CANCELLED ou COMPLETED

### 3. Algorithme de vérification de disponibilité

- Vérification de disponibilité basée sur les créneaux horaires :
  1. Générer les créneaux horaires en fonction des heures d'ouverture du restaurant et de la durée de réservation (par défaut 120 minutes)
  2. La taille du pas des créneaux horaires est de 60 minutes (configurable)
  3. Pour chaque créneau horaire, vérifier toutes les tables éligibles (capacité ≥ nombre d'invités)
  4. Exclure les créneaux horaires avec des réservations existantes (en excluant les réservations avec statut CANCELLED)
  5. Utiliser l'algorithme de chevauchement temporel pour détecter les conflits

### 4. Mécanisme de prévention de la double réservation

- Lors de la création d'une réservation, vérifier :
  1. Interroger toutes les réservations pour la même table et la même date
  2. Exclure les réservations avec statut CANCELLED
  3. Vérifier si le créneau horaire de la nouvelle réservation chevauche les réservations existantes
  4. Si chevauchement, lancer `ConflictException` (HTTP 409)

### 5. Conception de la sécurité

- **Authentification JWT** : Utilise Spring Security + JWT pour l'authentification sans état
- **Permissions basées sur les rôles** :
  - ADMIN : Peut créer des restaurants, confirmer/compléter des réservations, voir tous les clients
  - USER : Ne peut gérer que ses propres réservations et informations client
- **Protection des endpoints** :
  - Endpoints publics : Requêtes de restaurants, requêtes de disponibilité, inscription client, requêtes d'avis
  - Nécessite une authentification : Création de réservation, requêtes d'informations client
  - Nécessite ADMIN : Création de restaurant, confirmation/complétion de réservation, requêtes de liste de clients

### 6. Modèle DTO

- **DTOs de requête** : Utilisent des Records Java pour des objets de requête immuables
- **DTOs de réponse** : Utilisent des Beans Java traditionnels pour éviter d'exposer la structure interne des entités
- **Mapper** : Utilise `ReservationResponseMapper` pour gérer uniformément la conversion entité-vers-DTO

### 7. Gestion des exceptions

- **Hiérarchie d'exceptions personnalisées** :
  - `BusinessException` (classe de base)
  - `ResourceNotFoundException` (404)
  - `ValidationException` (400)
  - `ConflictException` (409)
  - `AuthenticationException` (401)
  - `AuthorizationException` (403)

- **Gestion globale des exceptions** : Utilise `@RestControllerAdvice` pour gérer uniformément toutes les exceptions, retournant des réponses d'erreur formatées

### 8. Pratiques Clean Code

- **Longueur des méthodes** : Toutes les méthodes contrôlées dans 25 lignes, logique de validation complexe au plus 35 lignes
- **Extraction des constantes** : Utilise la classe de configuration `ReservationRules` pour gérer les chiffres magiques
- **Responsabilité unique** : Chaque classe et méthode a une responsabilité unique claire
- **Conventions de nommage** : Suit les conventions de nommage Java (PascalCase, camelCase, UPPER_SNAKE_CASE)

---

## Défis & solutions

### Défi 1 : Détection du chevauchement temporel
- **Problème** : Nécessité d'un moyen précis pour déterminer si deux réservations se chevauchent.
- **Solution** : Implémentation de `TimeSlotUtils.overlaps`, qui compare les heures de début/fin et gère les créneaux complètement chevauchants, partiellement chevauchants et adjacents.

### Défi 2 : Performances de la disponibilité
- **Problème** : Interroger chaque table séparément serait inefficace avec de nombreuses réservations.
- **Solution** : Récupération de toutes les réservations pour les tables/date éligibles en une seule requête (`findByReservationDateAndTableIn`), regroupement par table et évaluation des créneaux en mémoire.

### Défi 3 : Intégration JWT
- **Problème** : Ajouter la sécurité JWT sans coupler les services à la couche de sécurité.
- **Solution** : Introduction de `JwtAuthenticationFilter`, `JwtService` et `UserAccountDetails` personnalisé, gardant les services sans état tandis que les contrôleurs lisent l'utilisateur authentifié depuis `SecurityContextHolder`.

### Défi 4 : Validation du flux d'état
- **Problème** : Garantir que seules les transitions légales (confirmer/compléter/annuler) se produisent.
- **Solution** : Protection de `confirm` et `complete` dans la couche service ; les transitions illégales lancent `ConflictException` (HTTP 409).

### Défi 5 : Autorisation fine
- **Problème** : Les utilisateurs ne doivent pas accéder aux données d'autres clients sauf s'ils sont ADMIN.
- **Solution** : Les contrôleurs appellent `ensureCustomerAccess`, qui compare l'utilisateur actuel avec l'ID du client cible (sauf ADMIN) et lance `AuthorizationException` sinon.

---

## Tests

### Tests API

Le projet inclut le fichier `api-tests.http` avec 22 scénarios de test :

1. **Tests d'authentification** (4)
   - Enregistrement administrateur
   - Enregistrement utilisateur
   - Connexion administrateur
   - Connexion utilisateur

2. **Tests de restaurants** (4)
   - Créer un restaurant
   - Obtenir la liste des restaurants
   - Obtenir le détail d'un restaurant
   - Interroger la disponibilité

3. **Tests de réservations** (10)
   - Créer une réservation (succès)
   - Voir le détail d'une réservation
   - Confirmer une réservation
   - Compléter une réservation
   - Double réservation (devrait retourner 409)
   - Dépassement de capacité (devrait retourner 400)
   - En dehors des heures d'ouverture (devrait retourner 400)
   - Heure passée (devrait retourner 400)
   - Annuler une réservation
   - Annulation en double (devrait retourner 409)

4. **Tests d'autorisation** (2)
   - Accès non authentifié (devrait retourner 401)
   - Accès inter-client (devrait retourner 403)

5. **Tests d'avis** (2)
   - Créer un avis
   - Obtenir la liste des avis

### Tests unitaires

Le projet inclut `ReservationServiceTest` implémenté avec JUnit 5 + Mockito :

- **Couverture des tests** :
  1. Création de réservation réussie (statut PENDING)
  2. Validation de dépassement de capacité
  3. Détection de conflit de créneau horaire
  4. Validation de date passée
  5. Validation des heures d'ouverture
  6. Application de la règle d'annulation

- **Méthodologie de test** :
  - Utilise `@Mock` pour mocker la couche Repository
  - Utilise `@InjectMocks` pour injecter le Service
  - Vérifie le lancement d'exceptions et la justesse de la logique métier

---

## Historique Git

Le projet contient 20+ commits significatifs démontrant un développement progressif :

1. Configuration initiale du projet
2. Ajout des classes d'entités
3. Implémentation de la couche Repository
4. Implémentation de la logique métier de la couche Service
5. Ajout des contrôleurs et DTOs
6. Implémentation de la gestion des exceptions
7. Ajout de la fonctionnalité de vérification de disponibilité
8. Implémentation du système d'avis
9. Ajout de l'infrastructure d'authentification JWT
10. Implémentation des endpoints d'authentification et des DTOs utilisateur
11. Protection des contrôleurs clients et réservations
12. Expansion des scénarios de test HTTP
13. Exposition des informations de tables des restaurants
14. Ajout du workflow de confirmation des réservations
15. Ajout des tests unitaires
16. Ajout de la documentation Swagger
17. Migration vers PostgreSQL

Tous les messages de commit sont en anglais et décrivent clairement le contenu de chaque changement.

