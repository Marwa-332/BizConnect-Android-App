# BizConnect — System Architecture

![Architecture diagram](architecture.png)

**Proposed architecture** (planned design for Milestone 3+, not yet implemented in code). BizConnect follows **Clean Architecture + MVVM** with **Unidirectional Data Flow (UDF)**. Dependencies point inward: `ui → domain ← data`. The domain layer is pure Kotlin (no Android imports).

## Layer responsibilities
| Layer | Responsibility | Key classes | Rule |
|---|---|---|---|
| **UI** | Proposed: Compose screens display the UiState they receive from ViewModels and send user actions up as events; navigation and theme live here. | BizConnectNavHost, BottomNavBar, BizConnectTheme, ServiceProvidersScreen, ProviderDetailsScreen, ExploreScreen, CompanyDashboardScreen, ServiceProvidersViewModel, ExploreViewModel, AuthViewModel | No business logic in screens and no direct DAO, Retrofit API or DataStore calls; ViewModels only call use cases. |
| **Domain** | Proposed: holds the business rules as use cases, the repository interfaces (contracts) and the domain models. | Use cases: SearchProvidersUseCase, GetNearbyProvidersUseCase, SendProjectRequestUseCase, SubmitReviewUseCase · Interfaces: ServiceProviderRepository, OpportunityRepository, ProjectRequestRepository, ReviewRepository · Models: ServiceProvider, ProviderFilter, Opportunity, ProjectRequest, Review | Pure Kotlin: no Android, Compose, Room or Retrofit imports. Use cases depend only on repository interfaces. |
| **Data** | Proposed: implements the repository interfaces, talks to the data sources (Room first, API when needed) and maps Entities / DTOs to domain models. | ServiceProviderRepositoryImpl, OpportunityRepositoryImpl, ProjectRequestRepositoryImpl, BizConnectDatabase, ServiceProviderDao, OpportunityDao, ServiceProviderEntity, BizConnectApi, FakeBizConnectApi, UserPreferencesDataStore, Mappers.kt, RepositoryModule (Hilt) | Never returns Entity or DTO classes to upper layers; runs I/O on Dispatchers.IO; implementations bound to interfaces with @Binds in RepositoryModule. |

## Planned package structure
```
com.bizconnect
├── BizConnectApp.kt            (@HiltAndroidApp)
├── MainActivity.kt
├── ui/
│   ├── navigation/  BizConnectNavHost.kt, Routes.kt, BottomNavBar.kt
│   ├── theme/       BizConnectTheme.kt, Color.kt, Type.kt
│   ├── auth/        OnboardingScreen, LoginScreen, SignUpScreen, AccountTypeScreen, AuthViewModel
│   ├── provider/    ProviderHomeScreen, ExploreScreen, OpportunityDetailsScreen, ApplicationsScreen, PortfolioScreen
│   ├── seeker/      SeekerHomeScreen, ServiceProvidersScreen, ServiceProvidersViewModel, ProviderDetailsScreen, ProjectRequestScreen
│   └── company/     CompanyDashboardScreen, PostOpportunityScreen, CandidatesScreen
├── domain/
│   ├── model/       ServiceProvider, ProviderFilter, Opportunity, ProjectRequest, Review, UserProfile
│   ├── repository/  ServiceProviderRepository, OpportunityRepository, ProjectRequestRepository, ReviewRepository
│   └── usecase/     SearchProvidersUseCase, GetNearbyProvidersUseCase, SendProjectRequestUseCase, SubmitReviewUseCase
├── data/
│   ├── local/       BizConnectDatabase, ServiceProviderDao, ServiceProviderEntity, ...
│   ├── remote/      BizConnectApi, FakeBizConnectApi, ProviderDto
│   ├── prefs/       UserPreferencesDataStore
│   ├── mapper/      Mappers.kt
│   └── repository/  ServiceProviderRepositoryImpl, ...
└── di/              DatabaseModule, NetworkModule, RepositoryModule
```

## Unidirectional Data Flow — example: `ServiceProvidersScreen`
**UiState**
```kotlin
data class ServiceProvidersUiState(
  val query: String = "",
  val selectedCategory: Category? = null,
  val filter: ProviderFilter = ProviderFilter(),   // minPrice, maxPrice, minRating, city
  val providers: List<ServiceProvider> = emptyList(),
  val isLoading: Boolean = false,
  val errorMessage: String? = null
) { val isEmpty get() = !isLoading && providers.isEmpty() }
Loading → isLoading = true; Success → providers filled; Empty → isEmpty; Error → errorMessage shown with Retry.
```
**Events (UI → ViewModel)**
```kotlin
sealed interface ServiceProvidersEvent:
QueryChanged(query) · CategorySelected(category) · FiltersApplied(filter) · ProviderClicked(providerId) · ToggleSaved(providerId) · Retry
```
ServiceProvidersViewModel keeps a private MutableStateFlow and exposes it read-only as uiState: StateFlow<ServiceProvidersUiState>. ServiceProvidersScreen reads it with collectAsStateWithLifecycle() and only draws what the state says (state flows down). When the user types, taps a category chip or applies filters, the screen never edits the list itself; it calls viewModel.onEvent(...) (events flow up). The ViewModel calls SearchProvidersUseCase, and every result becomes a new immutable copy of the UiState, so Compose recomposes automatically. ProviderClicked is passed to the NavHost as onProviderClick(providerId), which navigates to provider_details/{providerId}.

```kotlin
@HiltViewModel
class ServiceProvidersViewModel @Inject constructor(
    private val searchProviders: SearchProvidersUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(ServiceProvidersUiState())
    val uiState: StateFlow<ServiceProvidersUiState> = _uiState.asStateFlow()

    fun onEvent(event: ServiceProvidersEvent) { /* update state, call the use case */ }
}
```

## Walk-through: Service Search & Custom Filters
| Step | Layer | What happens |
|---|---|---|
| 1 | UI | On ServiceProvidersScreen the user types “photography” and taps the “Under 500 SAR, 4★+” filter. The search field calls onEvent(ServiceProvidersEvent.QueryChanged("photography")) and FiltersScreen returns FiltersApplied(ProviderFilter(maxPrice = 500, minRating = 4.0)). |
| 2 | UI | ServiceProvidersViewModel.onEvent() updates the query/filter StateFlows, sets isLoading = true, and (after debounce(300 ms) with flatMapLatest) calls searchProvidersUseCase(query, filter) inside viewModelScope. |
| 3 | Domain | SearchProvidersUseCase.invoke() trims the query, checks minPrice ≤ maxPrice, and returns serviceProviderRepository.searchProviders(query, filter) mapped to a list sorted by rating — it only knows the ServiceProviderRepository interface. |
| 4 | Data | ServiceProviderRepositoryImpl.searchProviders() calls serviceProviderDao.search("%photography%", category, 0.0, 500.0, 4.0) on Room (BizConnectDatabase). If the cache is empty it refreshes once from BizConnectApi.getProviders() and upserts the entities. |
| 5 | Data | Room emits Flow<List<ServiceProviderEntity>>; the repository maps each row with ServiceProviderEntity.toDomain() and returns Flow<List<ServiceProvider>> (no entities leave the Data layer). |
| 6 | UI | The ViewModel collects the flow and emits uiState.copy(providers = result, isLoading = false). ServiceProvidersScreen recomposes its LazyColumn of ProviderCard items; tapping a card sends ProviderClicked → navigate("provider_details/{providerId}"). |
