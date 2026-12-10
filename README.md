# PublisherController

# Game Publisher Operations — Spring Boot & MySQL

A full-stack **Game Publisher Management System** built with **Spring Boot**, **Spring Data JPA (Hibernate)**, **MySQL**, and a responsive vanilla **HTML/CSS/JavaScript** dashboard.

This application models how a video game publishing company oversees developer studios, manages game titles and their 1:1 publishing contracts, tracks software build releases (`ALPHA`, `BETA`, `RELEASED`), and distributes games across digital storefronts (`Steam`, `Epic Games`, `App Store`, `Google Play Store`, `PlayStation`, `Xbox Console`) with store-specific pricing and release metadata.

## Tech Stack

* **Backend:** Java 17+, Spring Boot, Spring Web (REST), Spring Data JPA / Hibernate
* **Database:** MySQL (`game_publisher_db`)
* **API Documentation:** Springdoc OpenAPI / Swagger UI
* **Frontend:** HTML5, CSS3 (Grid/Flexbox), Vanilla JavaScript (`fetch` API)

## Project Architecture

```text
publisher/
├── screenshots/
│   ├── StoreDistribution.png
│   ├── Publisher&Studios.png
│   └── BuildReleases.png
├── src/main/java/com/example/publisher/
│   ├── PublisherApplication.java
│   ├── controller/
│   │   ├── PublisherController.java
│   │   ├── DeveloperStudioController.java
│   │   ├── GameController.java
│   │   ├── BuildReleaseController.java
│   │   ├── DigitalStoreController.java
│   │   └── StoreListingController.java
│   ├── entity/
│   │   ├── Publisher.java
│   │   ├── DeveloperStudio.java
│   │   ├── Game.java
│   │   ├── PublishingContract.java
│   │   ├── BuildRelease.java
│   │   ├── DigitalStore.java
│   │   └── StoreListing.java
│   ├── repository/
│   │   ├── PublisherRepository.java
│   │   ├── DeveloperStudioRepository.java
│   │   ├── GameRepository.java
│   │   ├── PublishingContractRepository.java
│   │   ├── BuildReleaseRepository.java
│   │   ├── DigitalStoreRepository.java
│   │   └── StoreListingRepository.java
│   └── service/
│       ├── PublisherService.java
│       ├── DeveloperStudioService.java
│       ├── GameService.java
│       ├── BuildReleaseService.java
│       ├── DigitalStoreService.java
│       └── StoreListingService.java
└── src/main/resources/
    ├── application.properties
    └── static/
        ├── index.html
        ├── style.css
        ├── app.js
        └── favicon.png
```

## Database Schema & Entity Relationships

```mermaid
erDiagram
    PUBLISHER {
        bigint id PK
        varchar name
        varchar headquarters
        varchar website
    }

    DEVELOPER_STUDIO {
        bigint id PK
        varchar studio_name
        varchar country
        int team_size
        bigint publisher_id FK
    }

    GAME {
        bigint id PK
        varchar title
        varchar genre
        varchar target_platform
        bigint studio_id FK
    }

    PUBLISHING_CONTRACT {
        bigint id PK
        varchar contract_code
        double developer_share_percent
        double advance_budget
        boolean exclusive
        bigint game_id FK
    }

    BUILD_RELEASE {
        bigint id PK
        varchar version_tag
        varchar status
        double file_size_mb
        varchar changelog
        bigint game_id FK
    }

    DIGITAL_STORE {
        bigint id PK
        varchar store_name
        varchar platform_type
        double commission_percent
    }

    STORE_LISTING {
        bigint id PK
        double price
        date release_date
        varchar store_url
        bigint game_id FK
        bigint digital_store_id FK
    }

    PUBLISHER ||--o{ DEVELOPER_STUDIO : "manages (1:N)"
    DEVELOPER_STUDIO ||--o{ GAME : "develops (1:N)"
    GAME ||--|| PUBLISHING_CONTRACT : "governed by (1:1)"
    GAME ||--o{ BUILD_RELEASE : "ships (1:N)"
    GAME ||--o{ STORE_LISTING : "distributed via (1:N)"
    DIGITAL_STORE ||--o{ STORE_LISTING : "hosts (1:N)"
```

### Key Domain & Validation Rules

* **1:N Hierarchy & Cascade Deletion:** A `Publisher` manages multiple `DeveloperStudio` entities, each developing multiple `Game` titles. Deleting a `Publisher` cascades down to its studios, games, contracts, builds, and store listings.
* **1:1 Contract Enforcement:** Each `Game` is paired with a unique `PublishingContract` defining revenue share, advance budget, and exclusivity. Builds marked `RELEASED` require an active contract.
* **Bridge Entity (`StoreListing`) & Duplicate Prevention:** `StoreListing` links `Game` and `DigitalStore` (`@ManyToOne` on both sides) while storing `price`, `releaseDate`, and `storeUrl`. `StoreListingService` validates `price >= 0` and checks `existsByGameIdAndDigitalStoreId(gameId, storeId)` to reject duplicate game-to-store listings with HTTP `409 Conflict`.
* **Budget Aggregation:** Dynamically calculates total committed advance budgets across all studios and games under a publisher.

## Getting Started

### Prerequisites

* **Java 17** or higher
* **Maven** (or Maven Wrapper `./mvnw`)
* **MySQL Server** running on default port `3306` (e.g., via XAMPP / WampServer / standalone MySQL)

### 1. Configure `application.properties`

The project is pre-configured to connect to MySQL on port `3306` and automatically create `game_publisher_db` if it does not already exist. Update `src/main/resources/application.properties` only if your local MySQL port or password differs:

```properties
spring.application.name=publisher
spring.datasource.url=jdbc:mysql://localhost:3306/game_publisher_db?serverTimezone=UTC&createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

### 2. Run the Application

Run `PublisherApplication.java` from your IDE (Eclipse / IntelliJ) or via terminal:

```bash
./mvnw spring-boot:run
```

### 3. Access the Application

* **Web Dashboard:** `http://localhost:8080/`
* **Swagger UI (API Docs):** `http://localhost:8080/swagger-ui/index.html`

## REST API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` / `GET` | `/api/publishers` | Create a publisher or list all publishers with their full hierarchy |
| `GET` | `/api/publishers/{publisherId}` | Retrieve a single publisher's nested studios, games, contracts, and builds |
| `GET` | `/api/publishers/{publisherId}/total-budget` | Calculate total `advanceBudget` across all studios and games |
| `DELETE` | `/api/publishers/{publisherId}` | Delete a publisher and cascade-delete dependent records |
| `POST` | `/api/publishers/{publisherId}/studios` | Register a developer studio under a publisher (`1:N`) |
| `POST` | `/api/studios/{studioId}/games` | Create a game together with its `1:1` `PublishingContract` |
| `PUT` | `/api/games/{gameId}/contract` | Update an existing game's publishing contract terms |
| `POST` | `/api/games/{gameId}/builds` | Submit a build (`ALPHA`, `BETA`, `RELEASED`) with contract validation |
| `GET` | `/api/games/{gameId}/builds/released` | Filter and return only `RELEASED` builds for a specific game |
| `DELETE` | `/api/builds/{buildId}` | Delete a build release by ID |
| `GET` / `POST` | `/api/stores` | List all registered digital storefronts or add a new store |
| `GET` | `/api/listings` | Retrieve all active game-to-store listings |
| `GET` | `/api/games/{gameId}/listings` | Filter active listings for a specific game |
| `GET` | `/api/stores/{storeId}/listings` | Filter active listings hosted on a specific digital store |
| `POST` | `/api/games/{gameId}/stores/{storeId}/listings` | Publish a game to a digital store (rejects duplicates with `409 Conflict`) |
| `DELETE` | `/api/listings/{listingId}` | Remove an individual store listing |

## Web Dashboard Preview

* **KPI Summary Strip:** Live counters for Publishers, Games & Contracts, Digital Stores, Active Store Listings, and Total Committed Budget.

### Store Distribution
Register storefronts, publish games to stores, filter listings by clicking store pills or searching by game title, visit store pages, and remove listings.

![Store Distribution Tab](screenshots/StoreDistribution.png)

### Publishers & Studios
Create publishers, studios, and games with contracts; inspect the full nested portfolio hierarchy and store pricing badges; delete publishers with cascade cleanup.

![Publishers and Studios Tab](screenshots/Publisher%26Studios.png)

### Build Releases
Upload versioned game builds (`ALPHA`, `BETA`, `RELEASED`), search builds by game title, and delete old build entries.

![Build Releases Tab](screenshots/BuildReleases.png)
