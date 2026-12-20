# BizConnect — Navigation

![Navigation map](navigation-map.png)

`BizConnectNavHost` has four nested graphs: `authGraph`, `providerGraph`, `seekerGraph`, `companyGraph`. After account-type selection we navigate to the role's home with `popUpTo(authGraph) { inclusive = true }` so Back exits the app instead of returning to login. Bottom-navigation tabs use `launchSingleTop = true` and `restoreState = true`.

| Route | Screen | Arguments | Reached from | Back behavior |
|---|---|---|---|---|
| `splash` | Splash | — | App launch (start destination) | Exits app; auto-navigates to onboarding (popUpTo splash inclusive) |
| `onboarding` | Welcome / Onboarding | — | Splash | Exits app |
| `signup` | Sign Up | — | Onboarding (Get Started), Login (Sign up link) | Previous screen |
| `login` | Login | — | Onboarding (Log in), Sign Up (Log in link) | Previous screen |
| `forgot_password` | Forgot Password | — | Login (Forgot password?) | Login |
| `account_type` | Account Type Selection | — | Sign Up (Create account), Login (Log in) | Previous auth screen |
| `provider_setup` | Service Provider Profile Setup | — | Account Type Selection (Service provider) | Account Type Selection |
| `skills` | Skills & Interests | — | Provider Profile Setup (Continue) | Provider Profile Setup |
| `provider_home` | Service Provider Home (tab) | — | Skills & Interests (popUpTo authGraph), bottom nav | Exits app (start of providerGraph) |
| `explore` | Explore Opportunities (tab) | — | Bottom nav, search bar on Service Provider Home | Service Provider Home |
| `filters` | Filters | — | Explore Opportunities (filter button) | Explore Opportunities (filters returned via savedStateHandle) |
| `opportunity/{opportunityId}` | Opportunity Details | opportunityId: String | Provider Home, Explore, Applications, Saved Opportunities | Previous screen |
| `match/{opportunityId}` | Match Result | opportunityId: String | Opportunity Details (Apply) | Opportunity Details |
| `apply/{opportunityId}` | Apply to Opportunity | opportunityId: String | Match Result (Continue) | Match Result |
| `application_submitted/{applicationId}` | Application Submitted | applicationId: String | Apply to Opportunity (Submit) | Service Provider Home (popUpTo provider_home) |
| `applications` | Applications (tab) | — | Bottom nav, Application Submitted | Service Provider Home |
| `saved` | Saved Opportunities (tab) | — | Bottom nav | Service Provider Home |
| `notifications` | Notifications | — | Bell icon on Provider Home / Seeker Home / Company Dashboard | Previous screen |
| `provider_profile` | Service Provider Profile (tab) | — | Bottom nav | Service Provider Home |
| `portfolio` | Portfolio | — | Service Provider Profile, Apply to Opportunity (Edit portfolio) | Previous screen |
| `change_password` | Change Password | — | Provider / Individual / Company Profile | Previous screen |
| `seeker_home` | Service Seeker Home (tab) | — | Account Type Selection (popUpTo authGraph), bottom nav | Exits app (start of seekerGraph) |
| `providers` | Service Providers (tab) | category: String? (optional query argument) | Bottom nav, category shortcut / banner on Seeker Home | Service Seeker Home |
| `provider_details/{providerId}` | Provider Details | providerId: String | Seeker Home, Service Providers, Saved Providers | Previous screen |
| `booking/{providerId}` | Project Request (Booking) | providerId: String | Provider Details (Book now) | Provider Details |
| `checkout/{requestId}` | Checkout | requestId: String | Project Request (Continue to payment) | Project Request |
| `request_confirmed/{requestId}` | Request Confirmed | requestId: String | Checkout (Pay & confirm) | Service Seeker Home (popUpTo seeker_home) |
| `seeker_orders` | My Orders (tab) | — | Bottom nav, Request Confirmed (Track my orders) | Service Seeker Home |
| `order_details/{orderId}` | Order Details | orderId: String | My Orders (tap order) | My Orders |
| `reviews/{providerId}?orderId={orderId}` | Reviews | providerId: String, orderId: String? (set when rating an order) | Provider Details (See all reviews), Order Details (Rate after delivery) | Previous screen |
| `seeker_profile` | Individual Profile (tab) | — | Bottom nav | Service Seeker Home |
| `saved_providers` | Saved Providers | — | Individual Profile | Individual Profile |
| `company_home` | Company Dashboard (tab) | — | Account Type Selection (popUpTo authGraph), bottom nav | Exits app (start of companyGraph) |
| `company_opportunities` | Company Opportunities (tab) | — | Bottom nav, Post an Opportunity (Publish / Save draft) | Company Dashboard |
| `post_opportunity` | Post an Opportunity | — | Company Dashboard, Company Opportunities (+) | Previous screen |
| `candidates` | Candidates (tab) | — | Bottom nav, Company Dashboard (View all applicants) | Company Dashboard |
| `opportunity_candidates/{opportunityId}` | Opportunity Candidates | opportunityId: Long | Company Dashboard or Company Opportunities (View applicants) | Previous screen |
| `candidate_profile/{candidateId}?applicationId={applicationId}` | Candidate Profile | `candidateId: Long` (required), `applicationId: Long` (optional query parameter) | Candidates (Review files), Company Dashboard (latest applicant) | Previous screen |
| `company_profile` | Company Profile (tab) | — | Bottom nav | Company Dashboard |
