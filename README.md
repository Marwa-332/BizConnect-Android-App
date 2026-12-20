# BizConnect

**CSC 402 — Mobile Application Programming · Group 02**

BizConnect is an Android app (Kotlin + Jetpack Compose) that connects **service seekers** (small-business owners, founders, store owners), **local service providers** (designers, photographers, accountants, developers, couriers) and **companies** that post opportunities — in one place, with search, filters, portfolios, direct project requests, ratings and a map of nearby providers.

## Links
| | |
|---|---|
| Clickable prototype (Figma) | https://bizconnect.figma.site |
| Design & architecture docs | [`/docs`](docs/) |
| Milestone 2 submission (PDF) | [`docs/Team05_M2_Stage2.pdf`](docs/Team05_M2_Stage2.pdf) |
| Final release | [`v1.0-final`](https://github.com/AlmahaIAU/BizConnectTeamProject/releases/tag/v1.0-final) (commit `4df9bfb`) |
| Backup demo video (540 MB, IAU OneDrive) | [Watch the BizConnect demo video](https://udksa-my.sharepoint.com/:v:/g/personal/2240002597_iau_edu_sa/IQC6aqnWBNbITqx6aH3qeF4sAelu3XskS8TCoAyYa4uaw5A?e=Bggf9T) |

## Core features (MVP)
- **Account Creation & Profile Setup** — Sign up and choose an account type (Service Provider, Service Seeker or Company). Each type sets up contact info and can edit its profile later.
- **Provider Portfolio & Package Listing** — Providers build a profile with skills, past project pictures, service packages with prices, and their city.
- **Service Search & Custom Filters** — Search services or opportunities by keyword and narrow results by category, budget/price range, rating and location.
- **Direct Project Requests** — Seekers send a request (details, budget, target date) to a chosen provider; providers apply to company opportunities and track status.
- **Client Ratings & Reviews** — After a job, clients leave a star rating and a short review; ratings are shown on provider cards and details.
- **Map View for Nearby Providers** — Shows nearby providers on an interactive map so users can see who works close to them (Should-have).

## Screens
38 screens for three account types, each with its own colour theme: **Service Provider** (green #183A37 / lime #D8F14B), **Service Seeker** (blue #3156D3 / orange #FFB85C) and **Company** (brown #713F2C / gold #F4C96B). Arabic (RTL) by default with an EN switch.

| Welcome | Provider Home | Seeker Home | Reviews | Company Dashboard |
|---|---|---|---|---|
| ![](docs/wireframes/02-welcome-onboarding.jpg) | ![](docs/wireframes/09-service-provider-home.jpg) | ![](docs/wireframes/22-service-seeker-home.jpg) | ![](docs/wireframes/30-reviews.jpg) | ![](docs/wireframes/33-company-dashboard.jpg) |

All screens: [`docs/wireframes/`](docs/wireframes/README.md)

## Database (Milestone 3-A)
14 Room tables in `BizConnectDatabase` — see [`docs/database/schema.md`](docs/database/schema.md).

The database is filled with demo data on first launch. Demo accounts (password `Demo@1234`):
`provider@bizconnect.sa`, `seeker@bizconnect.sa`, `company@bizconnect.sa`.
How to use it in a screen: [`docs/database/room-guide.md`](docs/database/room-guide.md).

**Arabic / English:** the EN / عربي switch at the top of every screen changes the whole app (saved).
Screen texts live in `res/values/strings_<member>.xml` (Arabic) and `res/values-en/` (English) —
see [`docs/translations-guide.md`](docs/translations-guide.md).

![ER diagram](docs/database/erd.png)

## Android app (final, v1.0-final)
The Android Studio project is in the root of this repo (`settings.gradle.kts`, `app/`). All 38 screens read and write a
Room database (demo data is written on the first launch), connected through `BizConnectNavHost`, with the three role
themes, Arabic RTL by default and an EN / ع switch.

- **Open:** Android Studio → *File → New → Project from Version Control* → this repo URL → wait for Gradle sync → **Run ▶**.
- **If the build fails with "Incompatible Gradle JVM version"** (Android Studio versions that run Gradle on JDK 25):
  *Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK* → choose **jbr-21** (or any JDK 17/21) → sync again.
- **Demo accounts** (password `Demo@1234`): `provider@bizconnect.sa`, `seeker@bizconnect.sa`, `company@bizconnect.sa`.
- **Who works on which screen, rules and Git workflow:** [`TEAM_TASKS.md`](TEAM_TASKS.md)

## Tech stack
Kotlin · Jetpack Compose + Material 3 · Navigation Compose · ViewModel + StateFlow · Coroutines/Flow · Room (KSP) · SharedPreferences (session, language) · osmdroid (OpenStreetMap) · manual dependency injection (`AppContainer`)

## Architecture (summary)
Clean Architecture (UI → Domain ← Data) with MVVM and Unidirectional Data Flow — the M2 design is in [`docs/architecture.md`](docs/architecture.md).

![Architecture](docs/architecture.png)

- **UI** — each screen is a `Route` (gets the ViewModel, collects its `StateFlow<UiState>`) and a stateless `Screen`; one `BizConnectNavHost` with 38 destinations.
- **Domain** — pure Kotlin models, repository **interfaces** and helpers (`SearchProvidersUseCase`, `MatchCalculator`, `PriceCalculator`).
- **Data** — Room (`BizConnectDatabase`: 14 entities, 11 DAOs), the Room repositories and `SessionManager`; created once in `AppContainer` (manual DI, the M2 plan used Hilt).

## Documentation (`/docs`)
| File | Content |
|---|---|
| [`wireframes/`](docs/wireframes/README.md) | One image per core screen, exported from the Figma prototype |
| [`navigation-map.png`](docs/navigation-map.png) | Navigation map (all 38 screens and routes) |
| [`navigation.md`](docs/navigation.md) | Route table used by `BizConnectNavHost` |
| [`screen-inventory.md`](docs/screen-inventory.md) | Purpose, elements and feature of every screen |
| [`style-guide.md`](docs/style-guide.md) | Colors, typography, spacing, components, UI states |
| [`architecture.png`](docs/architecture.png) · [`architecture.md`](docs/architecture.md) | Layers, UDF example, feature walk-through |
| [`jetpack-components.md`](docs/jetpack-components.md) | Libraries and why we chose each one |
| [`ai-use-log.md`](docs/ai-use-log.md) | AI Use Log (kept in sync with Part C of the PDF) |
| [`database/`](docs/database/) | **Milestone 3-A:** ER diagram, schema / data dictionary, Room plan, submission PDF |

## Team
| # | Member | Student ID | Role |
|---|---|---|---|
| 1 | Almaha Alwadie | 2240002597 | Team Leader |
| 2 | Maha Alharbi | 2240000763 | Member |
| 3 | Haiat Bahawi | 2240001416 | Member |
| 4 | Lubna Alamri | 2240007041 | Member |
| 5 | Rania Alotaibi | 2240001545 | Member |
| 6 | Marwa Almethen | 2240000811 | Member |
| 7 | Lena Aldossary | 2240004067 | Member |

## Milestone tags
| Milestone | Tag |
|---|---|
| M2 Stage 1 — UI prototype | `milestone-2-stage-1` |
| M2 Stage 2 — Architecture & documentation | `milestone-2-stage-2`, `milestone-2` |
| M3-A — Database design | `milestone-3-stage-1` |
| Final submission | `v1.0-final` |
