# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

Docket is a single-user personal to-do app (a Todoist replacement). The requirements are in `Docket requirements.md`; read it before designing features. Key constraints:

- Storage is plain Markdown files, no database: one folder per project plus `Inbox` and `Archive`, one `.md` file per item, attachments in a subfolder next to the item. Files may be edited by hand, so parsing must be tolerant and the backend must reload external changes.
- No authentication; everything runs inside a private VPN.
- The Android app must work offline and sync later; the latest change wins and the user gets a warning.
- The backend exposes a clean HTTP API for the Android app, so the web front end can be replaced without touching the rest.

## Layout

One Gradle build (Kotlin DSL, version catalog in `gradle/libs.versions.toml`) with two modules:

- `backend/`: Kotlin, Spring Boot 4, Thymeleaf + htmx web front end (server-rendered). Package `app.docket`. Deployed with Docker.
- `android/`: Kotlin, Jetpack Compose. Package `app.docket.android`.

## Commands

```bash
./gradlew build                      # build and test everything
./gradlew :backend:bootRun           # run the backend on http://localhost:8470 (storage in ./data, a separate dev folder)
./gradlew :backend:test              # backend tests
./gradlew :backend:test --tests 'app.docket.SomeTest'   # a single test class
./gradlew :android:assembleDebug     # build the debug APK
./gradlew :android:installDebug      # install on a connected device or emulator

# Docker (build the jar first)
./gradlew :backend:bootJar && docker compose up --build
# Same, with a remote debugger on port 8475
./gradlew :backend:bootJar && docker compose -f docker-compose.yml -f docker-compose.debug.yml up --build
```

## Toolchain

- JDK 21 (`/usr/lib/jvm/java-21-openjdk-amd64`); Gradle comes from the wrapper.
- Android SDK in `~/Android/Sdk`; `local.properties` (git-ignored) holds `sdk.dir`.
- The `android` CLI (`~/Android/Sdk/cmdline-tools/latest/bin/android`) replaces `sdkmanager`; the `android-cli` skill documents it.
- The user also develops and debugs in IntelliJ IDEA with the Android plugin, so keep the project importable as a plain Gradle build.

## Version notes

These versions are newer than much of the documentation online; check the API for the version in use before writing code.

- Spring Boot 4: the web starter is `spring-boot-starter-webmvc` (not `-web`), and Jackson 3 uses the `tools.jackson` packages.
- htmx 4 (served from a WebJar at `/webjars/htmx.org/dist/htmx.min.js`) differs from htmx 1 and 2.
- AGP 9 has built-in Kotlin support, so the Android module applies no Kotlin Android plugin. Compose needs `compileSdk` 37.1 or higher; the module uses 37.2.

## Ports

Docket owns host ports 8470-8479; other projects on this machine use 8080, 5005 and most of the 8000/9000 ranges. The app listens on 8470 (`SERVER_PORT` overrides it) and the remote debugger on 8475. Put any new Docket service in this range.

## Storage folders

- Docker: the real data lives on the host in `DOCKET_DATA_DIR` (set in `.env`, git-ignored; template in `.env.example`), normally `/home/peter/share/docket`. That folder is backed up and shared over SMB (Samba share `shared-data`, `force user = peter`), so files are edited both by the backend and by hand.
- The container runs as UID/GID 1000 (`DOCKET_UID`/`DOCKET_GID`), so files it writes belong to the host user and stay editable over SMB.
- `./gradlew :backend:bootRun` uses `./data` in the repository root, a git-ignored dev folder; it never touches the real data unless `DOCKET_STORAGE_ROOT` points there.

## Local files

- `tmp/` is git-ignored; one-off helper scripts go in `tmp/scripts/`.
