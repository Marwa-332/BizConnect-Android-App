// Shared file · Owner: Almaha Alwadie (ask her before changing)
package com.bizconnect.ui.navigation

import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.bizconnect.BizConnectApp
import com.bizconnect.domain.model.AccountType
import com.bizconnect.ui.auth.AccountTypeScreen
import com.bizconnect.ui.auth.ForgotPasswordRoute
import com.bizconnect.ui.auth.LoginRoute
import com.bizconnect.ui.auth.OnboardingScreen
import com.bizconnect.ui.auth.SignUpRoute
import com.bizconnect.ui.auth.SplashScreen
import com.bizconnect.ui.company.CandidateProfileRoute
import com.bizconnect.ui.company.CandidatesRoute
import com.bizconnect.ui.company.CompanyDashboardRoute
import com.bizconnect.ui.company.CompanyOpportunitiesRoute
import com.bizconnect.ui.company.CompanyProfileRoute
import com.bizconnect.ui.company.PostOpportunityRoute
import com.bizconnect.ui.components.RoleRibbon
import com.bizconnect.ui.provider.ApplicationSubmittedRoute
import com.bizconnect.ui.provider.ApplicationSubmittedScreen
import com.bizconnect.ui.provider.ApplicationsRoute
import com.bizconnect.ui.provider.ApplicationsScreen
import com.bizconnect.ui.provider.ApplyRoute
import com.bizconnect.ui.provider.ApplyScreen
import com.bizconnect.ui.provider.ExploreFilters
import com.bizconnect.ui.provider.ExploreScreen
import com.bizconnect.ui.provider.FiltersScreen
import com.bizconnect.ui.provider.MatchResultRoute
import com.bizconnect.ui.provider.MatchResultScreen
import com.bizconnect.ui.provider.OpportunityDetailsScreen
import com.bizconnect.ui.provider.PortfolioScreen
import com.bizconnect.ui.provider.ProviderHomeScreen
import com.bizconnect.ui.provider.ProviderProfileRoute
import com.bizconnect.ui.provider.ProviderProfileScreen
import com.bizconnect.ui.provider.ProviderSetupScreen
import com.bizconnect.ui.provider.SavedOpportunitiesRoute
import com.bizconnect.ui.provider.SavedOpportunitiesScreen
import com.bizconnect.ui.provider.SkillsScreen
import com.bizconnect.ui.seeker.BookingContactMethod
import com.bizconnect.ui.seeker.BookingDraft
import com.bizconnect.ui.seeker.BookingScreen
import com.bizconnect.ui.seeker.CheckoutScreen
import com.bizconnect.ui.seeker.MyOrdersScreen
import com.bizconnect.ui.seeker.OrderDetailsScreen
import com.bizconnect.ui.seeker.ProviderDetailsScreen
import com.bizconnect.ui.seeker.RequestConfirmedScreen
import com.bizconnect.ui.seeker.ReviewsRoute
import com.bizconnect.ui.seeker.ReviewsScreen
import com.bizconnect.ui.seeker.SavedProvidersScreen
import com.bizconnect.ui.seeker.SeekerHomeScreen
import com.bizconnect.ui.seeker.SeekerProfileScreen
import com.bizconnect.ui.seeker.ServiceProvidersScreen
import com.bizconnect.ui.shared.ChangePasswordScreen
import com.bizconnect.ui.shared.NotificationsRoute
import com.bizconnect.ui.theme.BizConnectTheme
import com.bizconnect.ui.theme.Role

/**
 * One NavHost for the whole app. Each screen is registered with its role, so it gets
 * the right colour theme, the role ribbon and (for tabs) the bottom navigation bar.
 * Screens themselves only receive lambdas — they never touch the NavController.
 */
@Composable
fun BizConnectNavHost(navController: NavHostController = rememberNavController()) {
    val nav = navController
    fun go(route: String) = nav.navigate(route)
    fun back() { nav.popBackStack() }
    fun tab(role: Role, route: String) = nav.navigate(route) {
        popUpTo(tabsFor(role).first().route) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
    fun enterRole(home: String) = nav.navigate(home) { popUpTo(nav.graph.id) { inclusive = true } }
    val auth = (LocalContext.current.applicationContext as BizConnectApp).container.authRepository
    val scope = rememberCoroutineScope()
    // Explore filters (screens 10–11): kept here so Filters can hand them back to Explore.
    var providerFilters by rememberSaveable { mutableStateOf(ExploreFilters()) }
    fun logout() {
        auth.logout()
        nav.navigate(Routes.LOGIN) { popUpTo(nav.graph.id) { inclusive = true } }
    }

    val longArg: (String) -> NamedNavArgument = { name -> navArgument(name) { type = NavType.LongType } }
    val stringArg: (String) -> NamedNavArgument = { name -> navArgument(name) { type = NavType.StringType } }

    NavHost(navController = nav, startDestination = Routes.SPLASH) {

        // ---------- Auth & shared (screens 1–6) ----------
        screen(nav, Routes.SPLASH, Role.SHARED, languageToggle = false) {
            SplashScreen(onFinished = { nav.navigate(Routes.ONBOARDING) { popUpTo(Routes.SPLASH) { inclusive = true } } })
        }
        screen(nav, Routes.ONBOARDING, Role.SHARED, languageToggle = false) {
            OnboardingScreen(onStart = { go(Routes.SIGN_UP) }, onLogin = { go(Routes.LOGIN) })
        }
        screen(nav, Routes.SIGN_UP, Role.SHARED, languageToggle = false) {
            SignUpRoute(onBack = ::back, onAccountCreated = { go(Routes.ACCOUNT_TYPE) }, onLogin = { go(Routes.LOGIN) })
        }
        screen(nav, Routes.LOGIN, Role.SHARED, languageToggle = false) {
            LoginRoute(
                onBack = ::back,
                onLoggedIn = { type ->
                    enterRole(
                        when (type) {
                            AccountType.PROVIDER -> Routes.PROVIDER_HOME
                            AccountType.SEEKER -> Routes.SEEKER_HOME
                            AccountType.COMPANY -> Routes.COMPANY_HOME
                        }
                    )
                },
                onForgot = { go(Routes.FORGOT_PASSWORD) },
                onSignUp = { go(Routes.SIGN_UP) }
            )
        }
        screen(
            nav, Routes.FORGOT_PASSWORD_PATTERN, Role.SHARED,
            listOf(navArgument("fromProfile") { type = NavType.BoolType; defaultValue = false }),
            languageToggle = false
        ) { e ->
            val fromProfile = e.arguments?.getBoolean("fromProfile") ?: false
            ForgotPasswordRoute(
                onBack = ::back,
                // From a profile: after the new password is saved, log out and log in again with it.
                onBackToLogin = if (fromProfile) ::logout else ::back,
                fromProfile = fromProfile
            )
        }
        screen(nav, Routes.ACCOUNT_TYPE, Role.SHARED) {
            AccountTypeScreen(onBack = ::back, onSelect = { role ->
                // Save the chosen type first, so logging in again opens the same part of the app.
                scope.launch {
                    auth.setAccountType(
                        when (role) {
                            Role.SEEKER -> AccountType.SEEKER
                            Role.COMPANY -> AccountType.COMPANY
                            else -> AccountType.PROVIDER
                        }
                    )
                    when (role) {
                        Role.SEEKER -> enterRole(Routes.SEEKER_HOME)
                        Role.COMPANY -> enterRole(Routes.COMPANY_HOME)
                        else -> go(Routes.PROVIDER_SETUP)
                    }
                }
            })
        }
        screen(nav, Routes.NOTIFICATIONS, Role.SHARED) { NotificationsRoute(onBack = ::back) }
        screen(nav, Routes.CHANGE_PASSWORD, Role.SHARED) { ChangePasswordScreen(onBack = ::back) }

        // ---------- Service provider (screens 7–21) ----------
        screen(nav, Routes.PROVIDER_SETUP, Role.PROVIDER) {
            ProviderSetupScreen(onBack = ::back, onContinue = { go(Routes.SKILLS) })
        }
        screen(nav, Routes.SKILLS, Role.PROVIDER) {
            SkillsScreen(onBack = ::back, onContinue = { enterRole(Routes.PROVIDER_HOME) })
        }
        screen(nav, Routes.PROVIDER_HOME, Role.PROVIDER, isTab = true) {
            ProviderHomeScreen(
                onOpenOpportunity = { go(Routes.opportunity(it)) },
                onSearch = { tab(Role.PROVIDER, Routes.EXPLORE) },
                onNotifications = { go(Routes.NOTIFICATIONS) },
                onCompleteProfile = { go(Routes.PROVIDER_SETUP) }
            )
        }
        screen(nav, Routes.EXPLORE, Role.PROVIDER, isTab = true) {
            ExploreScreen(
                onOpenOpportunity = { go(Routes.opportunity(it)) },
                onFilters = { go(Routes.FILTERS) },
                filters = providerFilters,
                onCategoryChange = { providerFilters = providerFilters.copy(category = it) }
            )
        }
        screen(nav, Routes.FILTERS, Role.PROVIDER) {
            FiltersScreen(
                onBack = ::back,
                initialFilters = providerFilters,
                onApply = {
                    providerFilters = it
                    back()
                }
            )
        }
        screen(nav, Routes.OPPORTUNITY, Role.PROVIDER, listOf(longArg("opportunityId"))) { e ->
            val id = e.arguments?.getLong("opportunityId") ?: 1L
            OpportunityDetailsScreen(opportunityId = id, onBack = ::back, onApply = { go(Routes.match(id)) })
        }
        screen(nav, Routes.MATCH, Role.PROVIDER, listOf(longArg("opportunityId"))) { e ->
            val id = e.arguments?.getLong("opportunityId") ?: 1L
            MatchResultRoute(opportunityId = id, onBack = ::back, onContinue = { go(Routes.apply(id)) })
        }
        screen(nav, Routes.APPLY, Role.PROVIDER, listOf(longArg("opportunityId"))) { e ->
            val id = e.arguments?.getLong("opportunityId") ?: 1L
            ApplyRoute(
                opportunityId = id,
                onBack = ::back,
                onPortfolio = { go(Routes.PORTFOLIO) },
                onSubmit = { nav.navigate(Routes.applicationSubmitted(id)) { popUpTo(Routes.PROVIDER_HOME) } }
            )
        }
        screen(nav, Routes.APPLICATION_SUBMITTED, Role.PROVIDER, listOf(longArg("opportunityId"))) { e ->
            val id = e.arguments?.getLong("opportunityId") ?: 1L
            ApplicationSubmittedRoute(
                opportunityId = id,
                onApplications = { tab(Role.PROVIDER, Routes.APPLICATIONS) },
                onHome = { tab(Role.PROVIDER, Routes.PROVIDER_HOME) }
            )
        }
        screen(nav, Routes.APPLICATIONS, Role.PROVIDER, isTab = true) {
            ApplicationsRoute(onOpenOpportunity = { go(Routes.opportunity(it)) })
        }
        screen(nav, Routes.SAVED, Role.PROVIDER, isTab = true) {
            SavedOpportunitiesRoute(onOpenOpportunity = { go(Routes.opportunity(it)) })
        }
        screen(nav, Routes.PROVIDER_PROFILE, Role.PROVIDER, isTab = true) {
            ProviderProfileRoute(
                onPortfolio = { go(Routes.PORTFOLIO) },
                onChangePassword = { go(Routes.changePassword()) },
                onLogout = ::logout,
                onEditProfile = { go(Routes.PROVIDER_SETUP) },
                onSkills = { go(Routes.SKILLS) },
                onReviews = { providerId -> go(Routes.myReviews(providerId)) }
            )
        }
        screen(nav, Routes.PORTFOLIO, Role.PROVIDER) { PortfolioScreen(onBack = ::back) }
        // The provider sees who rated her, the stars and the comment (read-only, screen 30).
        screen(nav, Routes.MY_REVIEWS, Role.PROVIDER, listOf(longArg("providerId"))) { e ->
            val id = e.arguments?.getLong("providerId") ?: 1L
            ReviewsRoute(providerId = id, onBack = ::back, canReview = false)
        }

        // ---------- Service seeker (screens 22–32) ----------
        screen(nav, Routes.SEEKER_HOME, Role.SEEKER, isTab = true) {
            SeekerHomeScreen(
                onExplore = { tab(Role.SEEKER, Routes.PROVIDERS) },
                onProvider = { go(Routes.providerDetails(it)) },
                onNotifications = { go(Routes.NOTIFICATIONS) }
            )
        }
        screen(nav, Routes.PROVIDERS, Role.SEEKER, isTab = true) {
            ServiceProvidersScreen(onProviderClick = { go(Routes.providerDetails(it)) })
        }
        screen(nav, Routes.PROVIDER_DETAILS, Role.SEEKER, listOf(longArg("providerId"))) { e ->
            val id = e.arguments?.getLong("providerId") ?: 1L
            ProviderDetailsScreen(providerId = id, onBack = ::back, onBook = { go(Routes.booking(id)) }, onReviews = { go(Routes.reviews(id)) })
        }
        screen(nav, Routes.BOOKING, Role.SEEKER, listOf(longArg("providerId"))) { e ->
            val id = e.arguments?.getLong("providerId") ?: 1L
            BookingScreen(
                providerId = id,
                onBack = ::back,
                onContinue = { draft ->
                    // Checkout reads these from the previous back-stack entry (this one).
                    e.savedStateHandle.apply {
                        set("bookingDetails", draft.details)
                        set("bookingDate", draft.preferredDate)
                        set("bookingContact", draft.contactMethod.name)
                    }
                    nav.navigate(Routes.checkout(id))
                }
            )
        }
        screen(nav, Routes.CHECKOUT, Role.SEEKER, listOf(longArg("providerId"))) { e ->
            val id = e.arguments?.getLong("providerId") ?: 1L
            val bookingState = remember(e) { nav.previousBackStackEntry?.savedStateHandle }
            val details = bookingState?.get<String>("bookingDetails")
            val preferredDate = bookingState?.get<Long>("bookingDate")
            val contactMethod = bookingState?.get<String>("bookingContact")?.let {
                runCatching { BookingContactMethod.valueOf(it) }.getOrNull()
            }
            if (details.isNullOrBlank() || preferredDate == null || contactMethod == null) {
                // Opened without a booking (e.g. after process death): go back to the booking form.
                LaunchedEffect(e) { back() }
            } else {
                CheckoutScreen(
                    draft = BookingDraft(
                        providerId = id,
                        details = details,
                        preferredDate = preferredDate,
                        contactMethod = contactMethod
                    ),
                    onBack = ::back,
                    onPay = { orderCode ->
                        nav.navigate(Routes.requestConfirmed(id, orderCode)) { popUpTo(Routes.SEEKER_HOME) }
                    }
                )
            }
        }
        screen(
            nav,
            Routes.REQUEST_CONFIRMED,
            Role.SEEKER,
            listOf(
                longArg("providerId"),
                navArgument("orderCode") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { e ->
            val id = e.arguments?.getLong("providerId") ?: 1L
            val orderCode = e.arguments?.getString("orderCode")
            RequestConfirmedScreen(
                providerId = id,
                orderCode = orderCode,
                onOrders = { tab(Role.SEEKER, Routes.SEEKER_ORDERS) },
                onHome = { tab(Role.SEEKER, Routes.SEEKER_HOME) }
            )
        }
        screen(nav, Routes.SEEKER_ORDERS, Role.SEEKER, isTab = true) {
            MyOrdersScreen(onOrder = { go(Routes.orderDetails(it)) })
        }
        screen(nav, Routes.ORDER_DETAILS, Role.SEEKER, listOf(stringArg("orderId"))) { e ->
            val code = e.arguments?.getString("orderId") ?: "BC-2048"
            OrderDetailsScreen(orderCode = code, onBack = ::back, onRate = { providerId -> go(Routes.reviews(providerId)) })
        }
        screen(nav, Routes.REVIEWS, Role.SEEKER, listOf(longArg("providerId"))) { e ->
            val id = e.arguments?.getLong("providerId") ?: 1L
            ReviewsScreen(providerId = id, onBack = ::back)
        }
        screen(nav, Routes.SEEKER_PROFILE, Role.SEEKER, isTab = true) {
            SeekerProfileScreen(
                onOrders = { tab(Role.SEEKER, Routes.SEEKER_ORDERS) },
                onSavedProviders = { go(Routes.SAVED_PROVIDERS) },
                onChangePassword = { go(Routes.changePassword()) },
                onLogout = ::logout
            )
        }
        screen(nav, Routes.SAVED_PROVIDERS, Role.SEEKER) {
            SavedProvidersScreen(onBack = ::back, onProvider = { go(Routes.providerDetails(it)) })
        }

        // ---------- Company (screens 33–38) ----------
        screen(nav, Routes.COMPANY_HOME, Role.COMPANY, isTab = true) {
            CompanyDashboardRoute(
                onPostOpportunity = { go(Routes.POST_OPPORTUNITY) },
                onAllCandidates = { tab(Role.COMPANY, Routes.CANDIDATES) },
                onCandidate = { candidateId, appId -> go(Routes.candidateProfile(candidateId, appId)) },
                onNotifications = { go(Routes.NOTIFICATIONS) },
                onManageOpportunities = { tab(Role.COMPANY, Routes.COMPANY_OPPORTUNITIES) },
                onViewOpportunityCandidates = { oppId -> go(Routes.opportunityCandidates(oppId)) }
            )
        }
        screen(nav, Routes.COMPANY_OPPORTUNITIES, Role.COMPANY, isTab = true) {
            CompanyOpportunitiesRoute(
                onPostOpportunity = { go(Routes.POST_OPPORTUNITY) },
                onViewCandidates = { oppId -> go(Routes.opportunityCandidates(oppId)) }
            )
        }
        screen(nav, Routes.POST_OPPORTUNITY, Role.COMPANY) {
            PostOpportunityRoute(onBack = ::back, onPublish = { tab(Role.COMPANY, Routes.COMPANY_OPPORTUNITIES) })
        }
        screen(nav, Routes.CANDIDATES, Role.COMPANY, isTab = true) {
            CandidatesRoute(onCandidate = { candidateId, appId -> go(Routes.candidateProfile(candidateId, appId)) })
        }
        screen(nav, Routes.OPPORTUNITY_CANDIDATES, Role.COMPANY, listOf(longArg("opportunityId"))) { e ->
            val oppId = e.arguments?.getLong("opportunityId") ?: 1L
            CandidatesRoute(
                opportunityId = oppId,
                onBack = ::back,
                onCandidate = { candidateId, appId -> go(Routes.candidateProfile(candidateId, appId)) }
            )
        }
        screen(
            nav,
            Routes.CANDIDATE_PROFILE,
            Role.COMPANY,
            listOf(
                longArg("candidateId"),
                navArgument("applicationId") { type = NavType.LongType; defaultValue = -1L }
            )
        ) { e ->
            val candidateId = e.arguments?.getLong("candidateId") ?: 1L
            val appId = e.arguments?.getLong("applicationId")?.takeIf { it > 0 }
            CandidateProfileRoute(candidateId = candidateId, applicationId = appId, onBack = ::back)
        }
        screen(nav, Routes.COMPANY_PROFILE, Role.COMPANY, isTab = true) {
            CompanyProfileRoute(onChangePassword = { go(Routes.changePassword()) }, onLogout = ::logout)
        }
    }
}

/** Registers a route with its role theme, role ribbon and (optionally) the bottom bar. */
private fun NavGraphBuilder.screen(
    nav: NavHostController,
    route: String,
    role: Role,
    arguments: List<NamedNavArgument> = emptyList(),
    isTab: Boolean = false,
    languageToggle: Boolean = true, // auth screens draw their own switch (AuthScaffold)
    content: @Composable (NavBackStackEntry) -> Unit
) {
    composable(route = route, arguments = arguments) { entry ->
        BizConnectTheme(role) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    if (isTab) {
                        RoleBottomBar(role = role, currentRoute = route) { target ->
                            nav.navigate(target) {
                                popUpTo(tabsFor(role).first().route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                }
            ) { padding ->
                Column(Modifier.padding(padding)) {
                    RoleRibbon(showLanguageToggle = languageToggle)
                    content(entry)
                }
            }
        }
    }
}
