# TeamBoard

A small server-rendered issue tracker for a single team, built to relearn Jakarta EE 11 (Web Profile) on Open Liberty with Java 21, Jakarta Faces and PostgreSQL.

## Run everything with Docker Compose

```
cp .env.example .env      # optional: change the database credentials
docker compose up --build
```

Open http://localhost:9080. The dashboard shows "Database connected" when the app reaches PostgreSQL.

## Develop with hot reload

Start only the database, then run Liberty in dev mode:

```
docker compose up -d db
./mvnw liberty:dev
```

The database listens on port 5433 on your machine (not 5432), so it does not clash with a PostgreSQL you may have installed locally.

Dev mode recompiles and redeploys when you save a file. Press Enter in the terminal to run tests, `q` to quit.

## Configuration

The server reads these environment variables (defaults in `src/main/liberty/config/server.xml` are for local use only):

| Variable | Default |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5433/teamboard` |
| `DB_USER` | `teamboard` |
| `DB_PASSWORD` | `teamboard` |
| `HTTP_PORT` / `HTTPS_PORT` | `9080` / `9443` |

## Project layout

```
src/main/java/dream/tech/learn/teamboard/
  domain/      entities and enums
  repository/  Jakarta Data repositories
  service/     business logic and transactions
  web/         Faces backing beans and converters
  security/    identity store and authentication config
  event/       CDI events and observers
src/main/webapp/
  WEB-INF/templates/main.xhtml   shared Facelets template
  resources/css/app.css          styles
src/main/liberty/config/server.xml
```

The full brief and user stories are in the TeamBoard project.
