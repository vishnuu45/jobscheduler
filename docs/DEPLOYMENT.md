# Deployment Guide (Docker & Render)

This document explains how to run the application in Docker and deploy it on Render.

## Environment & Configuration

Key settings in `src/main/resources/application.properties`:

- `server.port=${PORT:10000}` — honors Render's injected `PORT` environment variable, defaulting to `10000`.
- `server.address=0.0.0.0` — binds to all container network interfaces.
- `server.forward-headers-strategy=framework` — correctly handles `X-Forwarded-*` headers behind Render's TLS proxy.
- `spring.thymeleaf.cache=${THYMELEAF_CACHE:true}` — caches compiled templates in production.

## Docker Build & Run

The repository uses a two-stage `Dockerfile`:
1. **Build Stage (`maven:3.9-eclipse-temurin-11`):** Copies `pom.xml`, warms dependencies (`mvn dependency:go-offline -B`), copies `src/`, and runs `mvn clean package -DskipTests -B`.
2. **Runtime Stage (`eclipse-temurin:11-jre`):** Copies `target/jobscheduler-1.0.0.jar` to `/app/app.jar`, exposes `10000`, and starts the JVM with container-aware heap limits (`-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0`).

### Local Docker Commands

From the repository root:

```bash
docker build -t jobscheduler:1.0.0 .
docker run -p 10000:10000 -e PORT=10000 jobscheduler:1.0.0
```

Then open `http://localhost:10000` (or check `http://localhost:10000/health`).

## Render Deployment

1. **Service Type:** Web Service
2. **Repository:** `https://github.com/vishnuu45/jobscheduler`
3. **Branch:** `main`
4. **Language / Runtime:** `Docker`
5. **Root Directory:** *(leave blank — repository root)*
6. **Dockerfile Path:** `./Dockerfile`
7. **Health Check Path:** `/health`

> **Note on Render Free Tier:** Free instances spin down after periods of inactivity. The first request after an idle period may experience a cold-start delay (typically 30–60 seconds) while the container wakes up.

### Verifying a Deployment

- Check `GET https://jobscheduler-1.onrender.com/health` returns `200 OK` with `{"status":"UP","service":"jobscheduler"}`.
- Check `GET https://jobscheduler-1.onrender.com/` renders the landing page.
- Submit a blank run on `/input` and verify `/comparison`, `/paper-comparison`, `/gantt`, and `/theory` load cleanly.
