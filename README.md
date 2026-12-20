# VibeCheck API

**Live demo** · [Render API](https://vibecheck-api-n4ya.onrender.com/) · [Events JSON](https://vibecheck-api-n4ya.onrender.com/events) · [Explore events on Vercel](https://vibecheck-web-omega.vercel.app/events)

The live API runs on [Render](#deploy-on-render). It uses the existing `flyio,postgres` Spring profiles. The Fly.io instructions below describe an alternative deployment.

Backend REST service for the VibeCheck platform, built with Spring Boot.

[![Open Issues](https://img.shields.io/github/issues-raw/UdL-EPS-SoftArch/vibecheck-api?logo=github)](https://github.com/orgs/UdL-EPS-SoftArch/projects/12)
[![CI/CD](https://github.com/UdL-EPS-SoftArch/vibecheck-api/actions/workflows/ci-cd.yml/badge.svg)](https://github.com/UdL-EPS-SoftArch/vibecheck-api/actions)

## Local review

Use Java 21 and Maven. Run these commands from the repository root.

```sh
mvn -B package
mvn spring-boot:run
```

The first command runs the tests. The second keeps the API running. Open [the events collection](http://127.0.0.1:8080/events) and check `page.totalElements` on a fresh checkout. Start [vibecheck-web](https://github.com/UdL-EPS-SoftArch/vibecheck-web#getting-started) in a second terminal. For full browser tests, see [Admin account](#admin-account) before first startup.

## Community profiles

The web registration form requires a home city and country. The API accepts older accounts without either field. A supplied pair uses a two-letter ISO country code and a home city. Sharing defaults to off.

Signed-in users can read `GET /users/search/community?page=0&size=100`. The directory includes consenting, active students and excludes admins. The member fields are `username`, `fullName`, `originCountry` and `homeCity`. The web client groups these records into city pins. Withdrawing consent removes the entry on the next request while preserving the student's saved origin.

### Regression checks

- [Association privacy](src/test/resources/features/AssociationPrivacy.feature) covers anonymous reads, ownership and association changes.
- [Community origin](src/test/resources/features/CommunityOrigin.feature) covers private registration, validation and consent changes.
- [Community map](src/test/resources/features/CommunityMap.feature) covers directory access, field visibility, withdrawal and suspension.

## Local development database

Running the application without an explicitly selected profile uses the `local` profile. It stores data in the file-backed H2 database at `data/vibecheck.mv.db`, creates the demo user and categories, and adds ten sample events across four categories. Existing sample titles are reused on upgrade. A local seed history entry prevents later restarts from restoring renamed or deleted samples. Events created or edited afterward remain in this local database across restarts. Database files under `data/` are ignored by Git.

To see the local database in a read-only desktop window, start the backend from the repository root with Java 21 and Maven:

```powershell
mvn.cmd spring-boot:run "-Dspring-boot.run.profiles=local" "-Dspring-boot.run.jvmArguments=-Djava.awt.headless=false -Dvibecheck.viewer=true"
```

Open a tab or click **Refresh** to reload users, events, participants, comments, reports or categories. The window shows local account emails, so keep it private. Closing it leaves the API running. The regular `mvn spring-boot:run` command starts without a window. Each checkout has its own data. No database or accounts are shared through Git.

The `test` profile uses a separate in-memory H2 database. The local database configuration does not change the deployment profile.

## Fly.io and Neon PostgreSQL

The API runs with `flyio,postgres` in `fly.toml`. Only the backend connects to PostgreSQL. The local desktop viewer stays disabled.

### Before merging or deploying

1. For a Fly.io deployment, ask the app owner to stage `DATABASE_URL` for `vibecheck-api-udl` before manually running the publish workflow on `main`. Use the direct PostgreSQL connection URI from the Neon production branch, including the database name and URL-encoded credentials. Keep this value out of Git, Vercel, screenshots and logs.
2. Keep the existing `DEFAULT_PASSWORD`, `ALLOWED_ORIGINS` and optional `ADMIN_PASSWORD` settings. The database role needs permission to create and update tables in its schema. Use a dedicated database and back up any existing data before schema changes.
3. Deploy the API. A missing or invalid connection stops startup. The driver uses port 5432 by default, verifies the server certificate and hostname with the Java trust store, and honors Neon's `channel_binding=require`. Hibernate uses `ddl-auto=validate` for the `postgres` profile, so startup fails if the schema does not match the entities. Review schema changes before each release.
4. `validate` does not create tables. For a brand-new empty database, first start once with `SPRING_JPA_HIBERNATE_DDL_AUTO=update` to create the schema, then unset that variable so the `validate` default applies again.

### Sample data and verification

Fly sets `SEED_DEMO_EVENTS=true`. PostgreSQL defaults to no samples when this variable is omitted. The first enabled startup inserts missing samples from the same ten-event list used locally. Existing titles are matched case-insensitively. The marker in `local_seed_history` is committed together with the inserts. Later starts keep edits and deletions. Turning off the flag leaves existing data intact.

On a new database, check that `/events` lists ten samples. Register a test account through the web app, create an event and add a comment. After restarting the Fly machine, sign in again and check that the event and comment remain and no samples were duplicated. Data from the previous in-memory instance and local H2 files is not imported.

## Deploy on Render

The Dockerfile builds the jar and starts it with `JAVA_OPTS` and `SPRING_PROFILES_ACTIVE`. The server listens on `PORT` when the host sets it, and on 8080 otherwise. Fly.io keeps working unchanged.

Create a Docker web service from this repository and set these environment variable names. Values are configured in the Render dashboard and are never stored in the repository.

| Name | Required | Purpose |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | yes | Set to `flyio,postgres` |
| `DATABASE_URL` | yes | PostgreSQL connection URI |
| `ALLOWED_ORIGINS` | yes | Comma-separated origins allowed by CORS |
| `DEFAULT_PASSWORD` | yes | Demo password; startup fails when empty |
| `ADMIN_PASSWORD` | no | Creates the admin account when set |
| `SEED_DEMO_EVENTS` | no | `true` inserts the sample events once |
| `SERVER_FORWARD_HEADERS_STRATEGY` | recommended | Set to `NATIVE`, as on Fly.io |
| `JAVA_OPTS` | no | Optional JVM flags, for example `-Xmx256m -Xms64m -XX:TieredStopAtLevel=1 -XX:+UseSerialGC` |

`PORT` is set by Render and must not be configured manually.

Keep-alive: the free tier stops a service after 15 minutes without incoming traffic, and the next request waits while it starts. Point an external uptime monitor at `GET /`. That path is public, returns the API root and does not query the database. Any HTTP response wakes the service.

Known limit: the free tier spins down after 15 minutes without traffic. The first request after that can take a long time. Startup also depends on the database connection.

## Vision

**For** Erasmus students **who want to** easily find and organize local activities, **the VibeCheck project is an** event management and social discovery platform **that allows** users to explore, create, and join student events on an interactive map. **Unlike other** general social media platforms or scattered messaging groups, VibeCheck provides a single centralized hub specifically tailored for the international student community.

## Features per Stakeholder

| ERASMUS USER | ADMIN | ANONYMOUS |
| :--- | :--- | :--- |
| Register | Login | View public events |
| Login | Logout | View event locations |
| Logout | List flagged content | Search public events |
| Edit profile | Remove inappropriate event | Filter events by category |
| View profile | Suspend user | Redirect to Register |
| Create event | | |
| Edit event | | |
| Delete event | | |
| Join event (RSVP) | | |
| Leave event | | |
| Search and filter events | | |
| Post comments / event discussion | | |
| Report content / event | | |

## Admin account

No admin exists unless a password is configured. Set the `ADMIN_PASSWORD` environment variable (or the `admin-password` property), at least 8 characters, to create the `admin` user at startup. Never commit the value. An account that already exists is not promoted or changed.

## Custom controller and filters

`AGENTS.md` asks for Spring Data REST repositories instead of manual controllers. These classes are deliberate exceptions, each covering something the repositories and event handlers do not.

| Class | Why it exists | Covered by |
| :--- | :--- | :--- |
| `UserSuspensionController` | `suspended` is read-only in the JSON, so a user cannot change it by editing their own profile. Suspension is therefore a separate admin-only resource, `PUT` and `DELETE /users/{id}/suspension`. | `SuspendUser.feature` |
| `ParticipationTransactionFilter` | Spring Data REST does not open a transaction around association updates. The filter runs the request in one, which keeps the row lock until commit so that simultaneous joins cannot exceed `maxParticipants`. | `JoinEvent.feature` |
| `UsernameImmutabilityFilter` | The username is the primary key. The filter compares the request body with the URL and answers 400 when an update tries to change it, before the body is bound to the entity. | `EditProfile.feature` |

## Deleting data that is in use

Deleting a user who still owns events or comments, or a subcategory still used by an event, is rejected with 409 and nothing is removed. The related content has to be deleted first.

## Entities Model

```mermaid
classDiagram
    class UriEntity {
        <<abstract>>
        uri : String
        version : Long
    }

    class UserDetails {
        <<interface>>
    }

    class User {
        username : String
        fullName : String
        email : String
        password : String
        admin : boolean
        suspended : boolean
        originCountry : String
        homeCity : String
        showOnCommunityMap : Boolean
    }

    class Category {
        id : Long
        name : String
    }

    class Subcategory {
        id : Long
        name : String
    }

    class Event {
        id : Long
        title : String
        description : String
        address : String
        dateTime : Instant
        maxParticipants : Integer
        estimatedCost : BigDecimal
        created : Instant
        modified : Instant
    }

    class Comment {
        id : Long
        content : String
        created : Instant
    }

    class Report {
        id : Long
        created : Instant
    }


    UriEntity <|-- User
    UriEntity <|-- Category
    UriEntity <|-- Subcategory
    UriEntity <|-- Event
    UriEntity <|-- Comment
    UriEntity <|-- Report
    UserDetails <|.. User

    Subcategory "0..*" --> "1" Category : category
    Event "0..*" --> "1" Subcategory : subcategory
    Event "0..*" --> "1" User : creator
    Event "0..*" --> "0..*" User : participants
    Comment "0..*" --> "1" Event : event
    Comment "0..*" --> "1" User : author
    Report "0..*" --> "1" User : reporter
    Report "0..*" --> "0..1" Event : event
    Report "0..*" --> "0..1" Comment : comment
```

A `Report` targets exactly one event or one comment; deleting the target also deletes its reports.
