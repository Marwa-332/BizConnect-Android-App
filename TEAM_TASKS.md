# BizConnect — Android team guide

The Android Studio project is in the root of this repository (`settings.gradle.kts`, `app/`).
All 38 screens from the Figma prototype already exist as Jetpack Compose files with sample data,
and they are all connected in `BizConnectNavHost`, so the whole app runs from the first day.
Each member **improves her own screen files** — nobody needs to touch the navigation to see her screens.

## 1. Open and run the app
1. Install **Android Studio** (Ladybug 2024.2 or newer) — it includes JDK 17 and the Android SDK.
2. **File → New → Project from Version Control** → paste `https://github.com/AlmahaIAU/BizConnectTeamProject.git` → Clone.
   (Or download the ZIP from GitHub, unzip, then **File → Open** the folder.)
3. Wait for **Gradle Sync** to finish (first time takes a few minutes; it downloads the libraries).
4. Create an emulator: **Device Manager → + → Pixel 7 → API 35** (or plug in an Android phone with USB debugging).
5. Press **Run ▶**. The app starts at Splash → Welcome.
   Tip: on the Login screen use the three **demo** buttons to jump straight to the Provider, Seeker or Company part.

## 2. Who owns which file
Every screen file starts with a comment like `// Screen 09 — Service Provider Home · Owner: Rania Alotaibi`.
Paths are under `app/src/main/java/com/bizconnect/`.


### Marwa Almethen — screens 01–05
| # | Screen | File |
|---|---|---|
| 01 | Splash | `ui/auth/SplashScreen.kt` |
| 02 | Welcome / Onboarding | `ui/auth/OnboardingScreen.kt` |
| 03 | Sign Up | `ui/auth/SignUpScreen.kt` |
| 04 | Login | `ui/auth/LoginScreen.kt` |
| 05 | Forgot Password | `ui/auth/ForgotPasswordScreen.kt` |

### Rania Alotaibi — screens 06–12
| # | Screen | File |
|---|---|---|
| 06 | Account Type Selection | `ui/auth/AccountTypeScreen.kt` |
| 07 | Service Provider Profile Setup | `ui/provider/ProviderSetupScreen.kt` |
| 08 | Skills & Interests | `ui/provider/SkillsScreen.kt` |
| 09 | Service Provider Home | `ui/provider/ProviderHomeScreen.kt` |
| 10 | Explore Opportunities | `ui/provider/ExploreScreen.kt` |
| 11 | Filters | `ui/provider/FiltersScreen.kt` |
| 12 | Opportunity Details | `ui/provider/OpportunityDetailsScreen.kt` |

### Lubna Alamri — screens 13–19
| # | Screen | File |
|---|---|---|
| 13 | Match Result | `ui/provider/MatchResultScreen.kt` |
| 14 | Apply for Opportunity | `ui/provider/ApplyScreen.kt` |
| 15 | Application Submitted | `ui/provider/ApplicationSubmittedScreen.kt` |
| 16 | My Applications | `ui/provider/ApplicationsScreen.kt` |
| 17 | Saved Opportunities | `ui/provider/SavedOpportunitiesScreen.kt` |
| 18 | Notifications | `ui/shared/NotificationsScreen.kt` |
| 19 | Service Provider Profile | `ui/provider/ProviderProfileScreen.kt` |

### Lena Aldossary — screens 20–26
| # | Screen | File |
|---|---|---|
| 20 | Portfolio | `ui/provider/PortfolioScreen.kt` |
| 21 | Change Password | `ui/shared/ChangePasswordScreen.kt` |
| 22 | Individual Home | `ui/seeker/SeekerHomeScreen.kt` |
| 23 | Service Providers | `ui/seeker/ServiceProvidersScreen.kt` |
| 23 | Service Providers (ViewModel) | `ui/seeker/ServiceProvidersViewModel.kt` |
| 24 | Provider Details | `ui/seeker/ProviderDetailsScreen.kt` |
| 25 | Booking / Request Service | `ui/seeker/BookingScreen.kt` |
| 26 | Checkout | `ui/seeker/CheckoutScreen.kt` |

### Maha Alharbi — screens 27–32
| # | Screen | File |
|---|---|---|
| 27 | Request Confirmed | `ui/seeker/RequestConfirmedScreen.kt` |
| 28 | My Orders | `ui/seeker/MyOrdersScreen.kt` |
| 29 | Order Details | `ui/seeker/OrderDetailsScreen.kt` |
| 30 | Reviews | `ui/seeker/ReviewsScreen.kt` |
| 31 | Individual Profile | `ui/seeker/SeekerProfileScreen.kt` |
| 32 | Saved Providers | `ui/seeker/SavedProvidersScreen.kt` |

### Haiat Bahawi — screens 33–38
| # | Screen | File |
|---|---|---|
| 33 | Company Dashboard | `ui/company/CompanyDashboardScreen.kt` |
| 34 | Company Opportunities | `ui/company/CompanyOpportunitiesScreen.kt` |
| 35 | Post Opportunity | `ui/company/PostOpportunityScreen.kt` |
| 36 | Candidates | `ui/company/CandidatesScreen.kt` |
| 37 | Candidate Profile | `ui/company/CandidateProfileScreen.kt` |
| 38 | Company Profile | `ui/company/CompanyProfileScreen.kt` |
| — | Shared candidate card (used by 33 & 36) | `ui/company/CandidateRow.kt` |

### Almaha Alwadie — shared files, theme and data layer
Other members ask Almaha (or post in the group) before changing these files.

| Area | File |
|---|---|
| Navigation & routes | `ui/navigation/BizConnectNavHost.kt`, `Routes.kt`, `BottomBars.kt` |
| Common components (buttons, cards, chips, top bar) | `ui/components/Common.kt`, `Cards.kt` |
| Theme (role colours, fonts) | `ui/theme/` |
| Domain models, repositories, use cases | `domain/` |
| Room database (14 tables from M3-A), sample data | `data/` |

Almaha also reviews pull requests that touch these files, so changes to the theme or components stay consistent across all 38 screens.

## 3. Rules so we don't break each other's work
- Work **only in your own screen files**. If you need a new shared component, add it in your own file first
  (as `private`), or ask Almaha before editing `Common.kt`.
- **Don't rename** a screen function or change its parameters — `BizConnectNavHost` calls them.
  If you really need a new parameter, give it a default value, or tell the team leader.
- Screens receive **lambdas** (`onBack`, `onContinue` …) and never use `NavController` directly.
- Use `SampleData` for now; later each screen will read from its ViewModel / repository
  (see `ui/seeker/ServiceProvidersViewModel.kt` — the UDF example from M2).
- Arabic text, RTL and role colours are already handled by the theme — use `MaterialTheme.colorScheme.primary`
  instead of hard-coded colours so your screen follows its role theme.

## 4. Git workflow (one branch per member)
1. Before you start: **Git → Pull** (or `git pull origin main`).
2. Create your branch: **Git → New Branch** → `screens-<name>` (for example `screens-rania`).
3. Edit your files → **Run ▶** to check → **Commit** (message like `Screen 09: add progress card`) → **Push**.
4. On GitHub open a **Pull Request** from your branch to `main`. The team leader reviews and merges.
5. After a merge, everyone does **Pull** on `main` again.

## 5. Project structure
```
app/src/main/java/com/bizconnect/
├── BizConnectApp.kt        # Application + AppContainer (manual DI for now)
├── MainActivity.kt
├── data/                   # Room entities, DAOs, database, fake repositories, SampleData
├── domain/                 # models, repository interfaces, SearchProvidersUseCase
└── ui/
    ├── auth/               # screens 01–06
    ├── provider/           # screens 07–17, 19–20
    ├── shared/             # screens 18, 21
    ├── seeker/             # screens 22–32
    ├── company/            # screens 33–38
    ├── components/         # shared UI pieces
    ├── navigation/         # NavHost, routes, bottom bars
    └── theme/              # colours per role, typography
```
Versions: Kotlin 2.0.21 · AGP 8.7.3 · Compose BOM 2024.12.01 · Navigation 2.8.5 · Room 2.6.1 · minSdk 26 · targetSdk 35.
