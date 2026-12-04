# Lab 10 — Frontend, Backend, Database and Docker Integration

A small event management application. Java Spring Boot serves a plain HTML/CSS/JavaScript
frontend and a REST API. PostgreSQL 16 runs in a Docker container with a persistent volume.
Events are not attendee registrations.

## Requirements

- JDK 17 or 21 (IntelliJ IDEA Project SDK and Gradle JVM)
- Docker Desktop running in Linux containers mode
- Internet access for the first Gradle and PostgreSQL image downloads
- Browser and optionally pgAdmin

## 1. Create the database

Open the extracted **Lab_10** folder in IntelliJ IDEA. Open its Terminal.
The following commands use Windows CMD (not PowerShell).

    copy docker.local.env.example docker.local.env
    notepad docker.local.env

Choose a new local password and replace CHANGE_ME in Notepad. Save.
The file is ignored by Git. Do not photograph or upload its credentials.

    docker ps -a
    docker volume ls

If event-postgres and event_pgdata do NOT already exist, run:

    docker volume create event_pgdata
    docker run -d --name event-postgres --env-file docker.local.env -p 127.0.0.1:5433:5432 -v event_pgdata:/var/lib/postgresql/data postgres:16

If event-postgres already exists, inspect it and use docker start event-postgres if it is
your own Lab 10 container with the expected configuration; do not delete other containers.
An existing volume retains its original PostgreSQL user and password. Do not reuse an unrelated volume.
If port 5433 is occupied, choose another host port in both docker run and application.properties.

    docker ps
    docker logs event-postgres
    docker exec event-postgres pg_isready -U event_user -d event_db

Wait until PostgreSQL is accepting connections. If you chose another username, replace event_user in commands below.

## 2. Start Spring Boot

In IntelliJ, open src/main/java/com/example/events/Lab10Application.java.
Run > Edit Configurations > create an Application configuration for Lab10Application.
Set Java SDK to 17 or 21 and add these environment variables (values must match docker.local.env):

- DB_USER: your local PostgreSQL username
- DB_PASSWORD: your local PostgreSQL password

Then press Run. The first Gradle sync can take time.

Alternatively in Windows CMD in the project folder, set the variables locally
and run the Gradle wrapper (replace placeholders with your actual values):

    set "DB_USER=your_local_user"
    set "DB_PASSWORD=your_local_password"
    gradlew.bat bootRun

Do not share terminal screenshots showing the password.

JDBC URL: jdbc:postgresql://localhost:5433/event_db

Host port 5433 maps to PostgreSQL port 5432 inside the container.
Hibernate creates the events table with ddl-auto=update. The database is separate from earlier labs.

Open:
- http://localhost:8080/api/events — JSON response
- http://localhost:8080/index.html — frontend

Do not open index.html directly from the filesystem. The frontend uses the same Spring Boot origin.

## 3. API

| Method | Endpoint | Result |
| --- | --- | --- |
| GET | /api/events | 200, list |
| GET | /api/events/{id} | 200, event or 404 |
| POST | /api/events | 201, new event |
| PUT | /api/events/{id} | 200, updated event or 404 |
| DELETE | /api/events/{id} | 204, no body or 404 |

POST and PUT JSON example:

    {"title":"Web Design Workshop","location":"Almaty"}

The backend generates IDs. Blank title or location returns 400.

## 4. Test the workflow

1. Open the page and browser DevTools (F12) > Network. Refresh and inspect GET /api/events.
2. Add an event named "Lab 10 Test" in Almaty. Inspect POST and its JSON request body.
3. Open the database using:

       docker exec -it event-postgres psql -U event_user -d event_db

   In psql execute:

       SELECT id, title, location FROM events ORDER BY id;

   Exit psql with \q.
   Or connect pgAdmin to localhost:5433, database event_db, with your own credentials.
4. Edit the event, change the location to Astana, confirm both frontend and database update.
5. Delete it and confirm it is removed from the page and database.
6. Add a different event. Stop and restart Spring Boot. Reload the page; the event remains.
7. Stop and start the database container, then restart backend if necessary:

       docker stop event-postgres
       docker start event-postgres
       docker exec event-postgres pg_isready -U event_user -d event_db
       docker ps

   Confirm the same event remains on the page and in PostgreSQL.
8. Submit an empty title. Confirm error message and no database row.
9. With the page open, stop Spring Boot and press Refresh. Confirm the connection-error message.
   Restart Spring Boot and refresh again.
10. Check the total count and location list after each create, edit and delete.

Do not delete the volume: it stores PostgreSQL data independently of container restart.

## 5. Automated tests

    gradlew.bat test

The controller tests use a mocked repository; they do not require PostgreSQL.
Actual persistence must be tested using the running database as described above.

## 6. GitHub and report

Commit the source, Gradle wrapper, configuration example and this README.
Never commit docker.local.env, credentials, IDE settings or build output.
Use REPORT_TEMPLATE.md for your own 4–6 real screenshots and name/group.

## Project layout

    src/main/java/com/example/events/
        Lab10Application.java
        Event.java
        EventRequest.java
        EventRepository.java
        EventService.java
        EventController.java
    src/main/resources/
        application.properties
        static/index.html
        static/style.css
        static/app.js

The page uses fetch with async/await, checks response.ok, handles network errors
and skips JSON parsing for DELETE 204. User-provided values are rendered using textContent.
