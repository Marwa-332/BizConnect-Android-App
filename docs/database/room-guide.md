# Room database — how to use it in your screens

The app now has a complete Room database (`BizConnectDatabase`, 14 tables from M3-A) that is
**filled with demo data automatically** the first time the app opens. Every repository returns the
same models your screens already use (`Opportunity`, `ServiceProvider`, `Order`, `Review`, …), so
moving a screen from `SampleData` to the database does not change how it looks.

## 1. What happens when the app starts

1. The first query opens `bizconnect.db`.
2. If the database is empty, `DatabaseSeeder` writes `SeedData` (same names, prices and texts as the
   Figma prototype).
3. From then on everything is saved on the phone and is still there after the app is closed.

> The database version is now **2** (same tables as version 1). On a phone that already has the old
> test database, Room deletes it once and creates the new one with the demo data.
> To start again from clean demo data: *Settings ▸ Apps ▸ BizConnect ▸ Clear storage*, or uninstall.

You can look inside the database while the app runs: **Android Studio ▸ View ▸ Tool Windows ▸ App Inspection ▸ Database Inspector**.

## 2. Demo accounts (password for all: `Demo@1234`)

| Account type | Email | Name | Ids |
|---|---|---|---|
| Service Provider | `provider@bizconnect.sa` | سامي الحربي | user 17, provider 8 |
| Service Seeker | `seeker@bizconnect.sa` | محمد العتيبي | user 30 |
| Company | `company@bizconnect.sa` | رِواء للعطور | user 1, company 1 |

The quick-login buttons on the Login screen open these accounts (`authRepository.useDemoAccount`).
`SessionManager` remembers the current account of each type, so repositories never need a user id from the screen.

## 3. Demo data

| Table | Rows | Notes |
|---|---|---|
| user | 16 | 4 companies, 8 providers, 4 seekers |
| company | 4 | رِواء للعطور, متجر نَسج, نواة الرقمية, مدار للتقنية |
| skill | 10 | the 10 skills of the Skills screen, each with a category |
| service_provider | 8 | 1–3 offer packages (Seeker screens), 4–7 are candidates (Company screens), 8 = سامي |
| provider_skill | 15 | |
| portfolio_item | 6 | 4 for سامي |
| service_package | 4 | basic package = cheapest one |
| opportunity | 7 | 1–5 active, 6 draft, 7 closed (1, 5, 6, 7 belong to رِواء) |
| application | 9 | 104, 108, 109 are سامي's (My Applications) |
| saved_opportunity / saved_provider | 1 / 2 | |
| project_request | 6 | BC-2048 (in progress) and BC-1975 (completed, not reviewed yet) are محمد's orders |
| review | 4 | every review belongs to one completed order |
| notification | 6 | for سامي, محمد and رِواء |

## 4. Repositories (get them from `AppContainer`)

| Repository | Main functions | Screens |
|---|---|---|
| `authRepository` | `login`, `signUp`, `setAccountType`, `useDemoAccount`, `changePassword`, `observeCurrentUser`, `updateProfile`, `logout` | 03, 04, 06, 21, 31 |
| `providerProfileRepository` | `observeMyProfile`, `updateMyProfile`, `observeAllSkills`, `observeMySkills`, `setMySkills`, `observeMyPortfolio`, `addPortfolioWork`, `deletePortfolioWork` | 07, 08, 19, 20 |
| `opportunityRepository` | `getOpportunities(category)`, `observeOpportunity(id)`, `observeSavedIds`, `observeSaved`, `toggleSaved` | 09–13, 17 |
| `applicationRepository` | `observeMyApplications`, `observeApplicationFor(opportunityId)`, `submit(...)` | 14–16 |
| `serviceProviderRepository` | `searchProviders`, `observeProvider`, `observePackages`, `observeReviews`, `addReview`, `observeSavedIds`, `observeSaved`, `toggleSaved`, `observeCandidate` | 22–24, 30, 32, 37 |
| `orderRepository` | `observeMyOrders`, `observeOrder(code)`, `placeOrder(...)` | 25–29 |
| `notificationRepository` | `observeNotifications`, `observeUnreadCount`, `markRead`, `markAllRead` | 18 |
| `CompanyDataStore` + `CompanyViewModel` | company screens (already on Room) | 33–38 |

`PriceCalculator.quote(price)` gives fee, VAT and total. Use it in Checkout and Request Confirmed instead of repeating the formula.

## 5. Connecting a screen: `<Name>Route` + ViewModel + stateless `<Name>Screen`

This is what the Final Submission rubric checks (F2, F3, F7). Example for **My Orders (28)**:

```kotlin
// MyOrdersViewModel.kt
class MyOrdersViewModel(orders: OrderRepository) : ViewModel() {
    val uiState: StateFlow<List<Order>> = orders.observeMyOrders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    companion object {
        val Factory = viewModelFactory {
            initializer { MyOrdersViewModel(bizConnectContainer().orderRepository) }
        }
    }
}

// MyOrdersScreen.kt
@Composable
fun MyOrdersRoute(onOrder: (String) -> Unit, viewModel: MyOrdersViewModel = viewModel(factory = MyOrdersViewModel.Factory)) {
    val orders by viewModel.uiState.collectAsStateWithLifecycle()
    MyOrdersScreen(orders = orders, onOrder = onOrder)      // state down, events up
}

@Composable
fun MyOrdersScreen(orders: List<Order>, onOrder: (String) -> Unit) {
    // the same layout as now, but read `orders` instead of SampleData.orders
}
```

Then in `BizConnectNavHost` the leader changes `MyOrdersScreen(...)` to `MyOrdersRoute(...)`.
Imports: `androidx.lifecycle.viewmodel.compose.viewModel`, `androidx.lifecycle.viewmodel.initializer`,
`androidx.lifecycle.viewmodel.viewModelFactory`, `androidx.lifecycle.compose.collectAsStateWithLifecycle`,
`com.bizconnect.bizConnectContainer`.

For an action (save, submit, pay) add a function to the ViewModel and call the repository inside
`viewModelScope.launch { … }`, for example `fun toggleSaved(id: Long) = viewModelScope.launch { opportunities.toggleSaved(id) }`.

## 6. Who connects what

| Member | Screens | Use |
|---|---|---|
| Marwa | 01–05 | `authRepository.login / signUp / useDemoAccount` (show an error for `AuthResult.InvalidCredentials` and `EmailAlreadyUsed`) |
| Rania | 06–12 | `authRepository.setAccountType`, `providerProfileRepository` (setup, skills), `opportunityRepository` (home, explore, details, saved icon) |
| Lubna | 13–19 | `opportunityRepository.observeOpportunity`, `applicationRepository` (replace `ProviderApplicationsState`), `notificationRepository`, `providerProfileRepository.observeMyProfile` |
| Lena | 20–26 | `providerProfileRepository` (portfolio), `authRepository.changePassword`, `serviceProviderRepository` (home, list, details), `PriceCalculator` |
| Maha | 27–32 | `orderRepository`, `serviceProviderRepository.observeReviews / addReview / observeSaved`, `authRepository.observeCurrentUser / updateProfile` |
| Haiat | 33–38 | already on Room through `CompanyDataStore`; `serviceProviderRepository.observeCandidate(id)` can replace `SampleData.candidate(id)` |

When every screen reads its ViewModel, `SampleData.kt` can be deleted.

## 7. Changes since M3-A (for the Final Submission form, section 6)

| Area | What changed | Why |
|---|---|---|
| Tables | No change: the 14 tables and their columns are the M3-A design | — |
| DAOs | Added queries for every screen (joins with names, saved items, orders, reviews, notifications) and three DAOs: `SkillDao`, `ServicePackageDao`, `PortfolioDao` | The screens need the provider/company names and the skills, packages and portfolio |
| Version | 1 → 2, with demo data written when the database is empty | So phones with the old empty test database get the demo data |
| Opportunity status | Added `PAUSED` to the existing status field | Companies can temporarily pause and resume opportunities. Only `ACTIVE` opportunities accept applications. |
| Match % | Calculated by `MatchCalculator` (skills 60%, location 25%, category 15%), not stored | It depends on the provider's current skills |
| Passwords | Stored as SHA-256 hashes (`PasswordHasher`) | Never store plain passwords |
