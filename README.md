<div align="center">

<img src="src/main/resources/static/images/logo.png" alt="BookifyMe logo" width="96" height="96">

# BookifyMe

**Find the book you won't put down.**

Search millions of titles, keep your shelves in one place, and pick up right where you left off.

[![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Neon-4169E1?logo=postgresql&logoColor=white)](https://neon.com)
[![Deployed on Render](https://img.shields.io/badge/Deployed%20on-Render-46E3B7?logo=render&logoColor=white)](https://render.com)
[![License: MIT](https://img.shields.io/badge/License-MIT-5B3DF5.svg)](LICENSE)

[**Live demo**](https://YOUR-APP.onrender.com) · [Report a bug](https://github.com/Sharmahoney201/bookifyme/issues) · [Request a feature](https://github.com/Sharmahoney201/bookifyme/issues)

</div>

<!-- Add a screenshot: save one as docs/screenshot.png, then uncomment the next line -->
<!-- <p align="center"><img src="docs/screenshot.png" alt="BookifyMe home page" width="900"></p> -->

> [!NOTE]
> The live demo runs on free hosting. If nobody has visited for a while, the first page load can take about a minute while the server wakes up.

---

## Contents

- [About](#about)
- [Features](#features)
- [Tech stack](#tech-stack)
- [How it works](#how-it-works)
- [Project structure](#project-structure)
- [Run it locally](#run-it-locally)
- [Configuration reference](#configuration-reference)
- [Branching workflow](#branching-workflow)
- [Deploy for free](#deploy-for-free)
- [API reference](#api-reference)
- [Security](#security)
- [Troubleshooting](#troubleshooting)
- [Roadmap](#roadmap)
- [Acknowledgements](#acknowledgements)
- [License](#license)

---

## About

BookifyMe is a full-stack reading companion built with **Spring Boot** and a hand-crafted **vanilla JavaScript** frontend. It uses the Google Books API to search millions of titles, lets readers sort books onto personal shelves, and keeps simple stats about their reading, in a responsive interface with light and dark themes.

## Features

| | |
|---|---|
| 🔍 **Search** | Find books by title, author or subject, with sort, print-type and language filters, plus live suggestions as you type |
| 🗂️ **Browse by genre** | One-tap categories, plus Trending and New releases rows on the home page |
| 📚 **Personal shelves** | *Currently reading*, *Want to read* and *Reading history* |
| 📈 **Reading stats** | Books read, pages read and genres explored |
| 🔐 **Accounts** | Register and sign in, secured with JWT |
| 🌗 **Light & dark themes** | Follows the device setting on first visit and remembers the reader's choice |
| 📱 **Responsive** | Designed for phones, tablets and desktops, with swipeable book rows and bottom-sheet dialogs on mobile |
| ♿ **Accessible** | Keyboard focus styles, screen-reader labels, and reduced-motion support |

## Tech stack

| Layer | Technology |
|---|---|
| **Backend** | Java 17 · Spring Boot 4 · Spring Security (JWT) · Spring Data JPA / Hibernate |
| **Database** | SQLite for local development · PostgreSQL on [Neon](https://neon.com) in production |
| **Frontend** | HTML · CSS · vanilla JavaScript (served by Spring Boot) · Fraunces & Manrope fonts · Font Awesome |
| **Book data** | [Google Books API](https://developers.google.com/books) |
| **Hosting** | [Render](https://render.com) (Docker) + Neon, both on free plans |

## How it works

```mermaid
flowchart LR
    U["Browser<br/>(index.html)"] -->|"/api/* requests"| S["Spring Boot API"]
    S -->|"JPA / Hibernate"| D[("PostgreSQL (prod)<br/>SQLite (local)")]
    S -->|"HTTPS + API key"| G["Google Books API"]
```

- The browser only ever talks to **your own backend**. The Google API key lives on the server and is never sent to visitors.
- Search results are cached in the database, so books that are added to shelves can be looked up quickly later.

## Project structure

```
BookifyMe/
├── src/main/java/com/example/BookifyMe/
│   ├── controller/          REST endpoints
│   ├── model/               JPA entities
│   ├── repository/          Spring Data repositories
│   ├── security/            JWT filter and token service
│   └── service/             Business logic and the Google Books client
├── src/main/resources/
│   ├── static/
│   │   ├── index.html                 The whole frontend
│   │   └── images/                    Logo and other images
│   ├── application.properties         Shared settings (no secrets)
│   └── application-prod.properties    Production database settings
├── secrets.example.properties         Template for your local secrets
├── Dockerfile                         Used by Render to build the app
├── .dockerignore
└── pom.xml
```

---

## Run it locally

### Prerequisites

| Tool | Version | Check with |
|---|---|---|
| JDK | 17 or newer | `java -version` |
| Maven | 3.9+ (or the included `./mvnw` wrapper) | `mvn -v` |
| Git | any recent version | `git --version` |

You'll also need a free **Google account** for the Books API key.

### 1. Clone the repository

```bash
git clone https://github.com/Sharmahoney201/bookifyme.git
cd bookifyme
```

### 2. Get a Google Books API key

The API key is **required**: Google refuses anonymous Books API requests.

1. Open the [Google Cloud Console](https://console.cloud.google.com/) and sign in.
2. Click the **project picker → New project**, name it (for example `BookifyMe`), and create it. Make sure it's selected at the top.
3. Go to **APIs & Services → Library**, search for **Books API**, and click **Enable**.
4. Go to **APIs & Services → Credentials → Create credentials → API key**, and copy the key.
5. Click the key to edit it:
   - **Application restrictions:** `None` (the key is used by the server, not a browser)
   - **API restrictions:** `Restrict key` → tick **Books API** only
   - Click **Save**.
6. Check your quota under **APIs & Services → Books API → Quotas & System Limits**. *Queries per day* should be above 0 (new projects usually get 1,000).

> [!TIP]
> **It's free.** The Books API costs nothing, and you don't need a billing account. If you ever reach the daily limit, Google simply rejects searches until the next day. Nothing is charged. Keep billing **off** on this project to guarantee it.

### 3. Create a JWT secret

This is a long random value that signs login tokens. You don't look it up anywhere; you generate it:

<details>
<summary><b>Windows (PowerShell)</b></summary>

```powershell
[Convert]::ToBase64String((1..64 | ForEach-Object { Get-Random -Maximum 256 }))
```
</details>

<details>
<summary><b>macOS / Linux</b></summary>

```bash
openssl rand -base64 64
```
</details>

### 4. Create your secrets file

Copy the template:

<details>
<summary><b>Windows (PowerShell)</b></summary>

```powershell
Copy-Item secrets.example.properties secrets.properties
```
</details>

<details>
<summary><b>macOS / Linux</b></summary>

```bash
cp secrets.example.properties secrets.properties
```
</details>

Open `secrets.properties` and fill it in:

```properties
google.books.api.key=PASTE_YOUR_GOOGLE_KEY
jwt.secret.key=PASTE_YOUR_GENERATED_SECRET
```

> [!IMPORTANT]
> `secrets.properties` is listed in `.gitignore`, so it is never committed. Never put real keys in `application.properties` or any other committed file.

### 5. Start the app

```bash
mvn spring-boot:run
```

Then open **http://localhost:8081** 🎉

On first start, a local SQLite database (`bookifyme.db`) is created in the project folder and all tables are created automatically. No database setup is needed.

<details>
<summary><b>Optional: run against PostgreSQL locally</b></summary>

To test the production database setup on your machine, set these variables **in the same terminal** before starting:

**Windows (PowerShell)**
```powershell
$env:SPRING_PROFILES_ACTIVE="prod"
$env:DB_URL="jdbc:postgresql://YOUR-HOST/neondb?sslmode=require"
$env:DB_USERNAME="YOUR-USER"
$env:DB_PASSWORD="YOUR-PASSWORD"
mvn spring-boot:run
```

**macOS / Linux**
```bash
export SPRING_PROFILES_ACTIVE=prod
export DB_URL="jdbc:postgresql://YOUR-HOST/neondb?sslmode=require"
export DB_USERNAME="YOUR-USER"
export DB_PASSWORD="YOUR-PASSWORD"
mvn spring-boot:run
```

These variables last only for that terminal window. A new window goes back to SQLite.
</details>

---

## Configuration reference

Every setting can be supplied as an **environment variable** (production) or, locally, in **`secrets.properties`**.

| Environment variable | Property | Required | Description |
|---|---|:---:|---|
| `GOOGLE_BOOKS_API_KEY` | `google.books.api.key` | ✅ | Google Books API key |
| `JWT_SECRET` | `jwt.secret.key` | ✅ | Long random value used to sign login tokens |
| `JWT_EXPIRATION_MS` | `jwt.expiration.ms` | | How long a login lasts, in milliseconds. Default `86400000` (24 hours) |
| `PORT` | `server.port` | | Web server port. Default `8081`. Render sets this automatically |
| `SPRING_PROFILES_ACTIVE` | n/a | Prod | Set to `prod` to use PostgreSQL instead of SQLite |
| `DB_URL` | `spring.datasource.url` | Prod | JDBC URL, e.g. `jdbc:postgresql://host/neondb?sslmode=require` |
| `DB_USERNAME` | `spring.datasource.username` | Prod | Database user |
| `DB_PASSWORD` | `spring.datasource.password` | Prod | Database password |

---

## Branching workflow

| Branch | Purpose |
|---|---|
| `dev` | Day-to-day development and testing |
| `main` | Stable, tested code |
| `prod` | What's live. Render deploys **only** this branch |

```mermaid
flowchart LR
    A["dev<br/>daily work"] -->|"merge when tested"| B["main<br/>stable"]
    B -->|"merge to release"| C["prod<br/>live"]
    C -->|"auto-deploy"| R(("Render"))
```

**Daily work:**

```bash
git switch dev
# make changes, test locally
git add .
git commit -m "Describe the change"
git push
```

**Releasing to the live site:**

```bash
git switch main
git merge dev
git push

git switch prod
git merge main
git push          # Render redeploys automatically

git switch dev    # back to development
```

Pushing to `dev` or `main` never changes the live site. Only `prod` does.

---

## Deploy for free

The app runs on **Render's** free web service, and the data lives in a free **Neon** PostgreSQL database.

> [!NOTE]
> Render's free plan wipes its disk on every restart, so SQLite can't be used there. That's why production uses Neon.

### 1. Create the database on Neon

1. Sign up at [neon.com](https://neon.com) and create a project. Pick the region closest to your users, for example **AWS Asia Pacific 1 (Singapore)**.
2. Leave only **Postgres database** enabled.
3. Open **Connect**, keep **Connection pooling off**, and copy the connection string:
   ```
   postgresql://USER:PASSWORD@HOST/neondb?sslmode=require&channel_binding=require
   ```
4. Split it into three values:

   | Variable | Value |
   |---|---|
   | `DB_URL` | `jdbc:postgresql://HOST/neondb?sslmode=require`. Add `jdbc:` at the start, and remove `USER:PASSWORD@` and `&channel_binding=require` |
   | `DB_USERNAME` | `USER` |
   | `DB_PASSWORD` | `PASSWORD` |

### 2. Deploy the `prod` branch on Render

1. Sign in at [render.com](https://render.com) with GitHub → **New → Web Service** → select this repository.
2. Settings:

   | Setting | Value |
   |---|---|
   | **Branch** | `prod` |
   | **Language** | Docker |
   | **Region** | Same as your Neon database (e.g. Singapore) |
   | **Instance type** | Free |

3. Add **Environment Variables**:

   | Key | Value |
   |---|---|
   | `SPRING_PROFILES_ACTIVE` | `prod` |
   | `DB_URL` | from step 1 |
   | `DB_USERNAME` | from step 1 |
   | `DB_PASSWORD` | from step 1 |
   | `GOOGLE_BOOKS_API_KEY` | your Google key |
   | `JWT_SECRET` | a **newly generated** secret (don't reuse your local one) |

4. Click **Create Web Service**. The first build takes 5–10 minutes. It's live when the log shows `Started BookifyMeApplication`.

From then on, every push to `prod` redeploys the site automatically.

### Free plan behaviour

| Service | What to expect |
|---|---|
| **Render** | Sleeps after 15 minutes without visitors; the next visit wakes it in about a minute |
| **Neon** | Pauses after 5 minutes of inactivity and wakes in a few seconds. 1 GB storage per project |
| **Google Books** | Daily request quota (usually 1,000/day). Resets every day, never billed |

---

## API reference

| Method | Endpoint | Auth | Description |
|---|---|:---:|---|
| `POST` | `/api/auth/register` | | Create an account: `{ "name", "email", "password" }` |
| `POST` | `/api/auth/login` | | Sign in: `{ "email", "password" }`. Returns a JWT |
| `GET` | `/api/books/search?q=…&limit=…` | | Search books. Optional: `orderBy`, `printType`, `langRestrict` |
| `GET` | `/api/bookshelf` | 🔒 | The signed-in user's shelves |
| `POST` | `/api/bookshelf/add` | 🔒 | Add or move a book: `{ "book_id", "shelf_type" }` |
| `GET` | `/api/bookshelf/stats` | 🔒 | Reading stats |
| `GET` | `/api/config` | | Frontend configuration |

🔒 Send the header `Authorization: Bearer <token>`.

---

## Security

- **Secrets stay out of Git.** Real values live only in `secrets.properties` (git-ignored) locally, and in Render's private environment variables in production.
- **The Google key stays on the server.** The browser calls this app's own `/api/books/search`; only the backend talks to Google. API error logs mask the key.
- **The key is locked down.** It's restricted to the Books API, and the Google Cloud project has no billing, so even a leaked key can't cost money.
- **Passwords and tokens.** Users sign in with JWTs signed by `jwt.secret.key`. Use a separate, long, random secret for each environment.

> [!WARNING]
> If a key or password is ever committed or shared publicly, **replace it**: create a new Google key and delete the old one, generate a new JWT secret, and reset the Neon password. Git history keeps old versions of files.

---

## Troubleshooting

| Problem | Fix |
|---|---|
| `Port 8081 was already in use` | Stop the other process, or start on another port: `$env:PORT=8090` (PowerShell) or `export PORT=8090`, then run again |
| `Could not resolve placeholder '…'` at startup | A required setting is missing. Check `secrets.properties` and the [configuration reference](#configuration-reference) |
| "Couldn't load books" + `429 Too Many Requests` in the log | Check the API key in `secrets.properties`. If the log shows `quota_limit_value: "0"`, that project has no Books API quota; check **Quotas & System Limits** or create a key in a new project |
| `value too long for type character varying` on PostgreSQL | An older database still has length limits. In Neon's **SQL Editor** run:<br>`ALTER TABLE books ALTER COLUMN title TYPE TEXT;`<br>`ALTER TABLE books ALTER COLUMN description TYPE TEXT;`<br>`ALTER TABLE books ALTER COLUMN thumbnail TYPE TEXT;` |
| Code changes don't seem to apply | Rebuild from scratch: `mvn clean spring-boot:run` |
| Sign-in fails | Make sure `jwt.secret.key` is set and long (64+ characters) |
| Old logo, icon or covers still showing | Hard refresh with `Ctrl + Shift + R`, or open the site in a private window |

---

## Roadmap

- [ ] Save reading-group membership to the database (currently stored only in the browser session)
- [ ] Book detail page with description, ratings and preview
- [ ] Reading goals and progress tracking
- [ ] Server-side caching of popular searches to save API quota

## Acknowledgements

- Book data and cover images: [Google Books API](https://developers.google.com/books)
- Icons: [Font Awesome](https://fontawesome.com)
- Fonts: [Fraunces](https://fonts.google.com/specimen/Fraunces) and [Manrope](https://fonts.google.com/specimen/Manrope)

## License

This project is licensed under the [MIT License](LICENSE).

<div align="center">
<sub>Built with ☕ and 📚</sub>
</div>