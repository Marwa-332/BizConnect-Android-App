# BizConnect — Database Design (Milestone 3-A)

Room (SQLite) database `BizConnectDatabase` (version 1) with 14 tables. Session, selected role and language are kept in `UserPreferencesDataStore`, not in Room.

![ER diagram](erd.png)

Full submission: [Team02_M3A_Database.pdf](Team02_M3A_Database.pdf) · Vector diagram: [erd.svg](erd.svg)

## 1. Entities

| Entity (table) | What it stores | Related to |
|---|---|---|
| **User** | Every account (provider, seeker or company login): name, email, password hash, account type | ServiceProvider, Company, ProjectRequest, Review, SavedOpportunity, SavedProvider, Notification |
| **ServiceProvider** | Provider profile: title, bio, city, rating, stats, verified badge | User, Skill, PortfolioItem, ServicePackage, Application, ProjectRequest, Review, SavedProvider |
| **Company** | Company / organization profile that posts opportunities | User, Opportunity |
| **Skill** | Skill catalogue shown as chips (e.g. Graphic design, UI/UX, Photography) | ServiceProvider (via ProviderSkill) |
| **ProviderSkill** | Junction: which skills each provider selected | ServiceProvider, Skill |
| **PortfolioItem** | One past project (image + title) in a provider's portfolio | ServiceProvider |
| **ServicePackage** | A priced package a provider sells (title, price, delivery days, inclusions) | ServiceProvider, ProjectRequest |
| **Opportunity** | A project / job posted by a company (budget, work mode, deadline, status) | Company, Application, SavedOpportunity |
| **Application** | A provider's application to an opportunity (cover message, offer, status) | ServiceProvider, Opportunity |
| **SavedOpportunity** | Junction: opportunities a user bookmarked | User, Opportunity |
| **ProjectRequest** | A seeker's booking / order of a provider's package incl. payment and status | User, ServiceProvider, ServicePackage, Review |
| **Review** | Star rating + comment a seeker leaves on a completed request | ProjectRequest, User, ServiceProvider |
| **SavedProvider** | Junction: providers a service seeker saved for rehiring | User, ServiceProvider |
| **Notification** | In-app notification for a user (application accepted, new match, interview invite, order update) | User |

## 2. Relational schema & data dictionary

### User

| Field | Type | Key | Constraints | Description |
|---|---|---|---|---|
| `id` | Long | PK | auto-generate | Unique user number |
| `fullName` | String |  | NOT NULL | Name shown on profiles |
| `email` | String |  | NOT NULL, UNIQUE | Login email |
| `passwordHash` | String |  | NOT NULL | Hashed password (never plain text) |
| `accountType` | String (enum) |  | NOT NULL, CHECK IN ('PROVIDER','SEEKER','COMPANY') | Chosen on Account Type Selection; decides theme |
| `phone` | String? |  |  | Mobile number (optional) |
| `city` | String? |  |  | City, e.g. Dammam |
| `avatarUrl` | String? |  |  | Profile photo link |
| `createdAt` | Long |  | NOT NULL | Sign-up time (epoch millis) |

### ServiceProvider

| Field | Type | Key | Constraints | Description |
|---|---|---|---|---|
| `id` | Long | PK | auto-generate | Unique provider number |
| `userId` | Long | FK → User | NOT NULL, UNIQUE | Owner account (1:1) |
| `title` | String |  | NOT NULL | Professional title, e.g. Visual identity designer |
| `bio` | String? |  |  | Short 'about' text |
| `city` | String |  | NOT NULL | Where the provider works (used by filters / map) |
| `experienceYears` | Int |  | DEFAULT 0, CHECK >= 0 | Years of experience |
| `startingPrice` | Double |  | NOT NULL, CHECK >= 0 | 'Starts from' price in SAR |
| `rating` | Double |  | DEFAULT 0, CHECK 0–5 | Average of Review.rating |
| `reviewCount` | Int |  | DEFAULT 0 | Number of reviews |
| `completionRate` | Int |  | DEFAULT 0, CHECK 0–100 | % of requests completed |
| `coverUrl` | String? |  |  | Cover image on Provider Details |
| `isVerified` | Boolean |  | DEFAULT false | Verified badge |

### Company

| Field | Type | Key | Constraints | Description |
|---|---|---|---|---|
| `id` | Long | PK | auto-generate | Unique company number |
| `userId` | Long | FK → User | NOT NULL, UNIQUE | Owner account (1:1) |
| `name` | String |  | NOT NULL | Company name, e.g. Rewaa Perfumes |
| `city` | String |  | NOT NULL | Company city |
| `about` | String? |  |  | Company description |
| `logoUrl` | String? |  |  | Logo image |
| `rating` | Double |  | DEFAULT 0, CHECK 0–5 | Company rating shown on profile |

### Skill

| Field | Type | Key | Constraints | Description |
|---|---|---|---|---|
| `id` | Long | PK | auto-generate | Unique skill number |
| `name` | String |  | NOT NULL, UNIQUE | Skill name, e.g. UI/UX design |
| `category` | String |  | NOT NULL | Design, Tech, Photography, Marketing … |

### ProviderSkill

| Field | Type | Key | Constraints | Description |
|---|---|---|---|---|
| `providerId` | Long | PK, FK → ServiceProvider | NOT NULL | Provider (part of composite PK) |
| `skillId` | Long | PK, FK → Skill | NOT NULL | Skill (part of composite PK) |

### PortfolioItem

| Field | Type | Key | Constraints | Description |
|---|---|---|---|---|
| `id` | Long | PK | auto-generate | Unique item number |
| `providerId` | Long | FK → ServiceProvider | NOT NULL | Whose portfolio |
| `title` | String |  | NOT NULL | Project title |
| `imageUrl` | String |  | NOT NULL | Project image |
| `createdAt` | Long |  | NOT NULL | When it was added |

### ServicePackage

| Field | Type | Key | Constraints | Description |
|---|---|---|---|---|
| `id` | Long | PK | auto-generate | Unique package number |
| `providerId` | Long | FK → ServiceProvider | NOT NULL | Provider selling the package |
| `title` | String |  | NOT NULL | e.g. Visual identity design |
| `price` | Double |  | NOT NULL, CHECK > 0 | Price in SAR |
| `deliveryDays` | Int |  | NOT NULL, CHECK > 0 | Delivery time in days |
| `inclusions` | List<String> |  | TypeConverter (JSON) | What is included (sessions, revisions…) |

### Opportunity

| Field | Type | Key | Constraints | Description |
|---|---|---|---|---|
| `id` | Long | PK | auto-generate | Unique opportunity number |
| `companyId` | Long | FK → Company | NOT NULL | Company that posted it |
| `title` | String |  | NOT NULL | Opportunity title |
| `category` | String |  | NOT NULL | Field: Design, Tech, Marketing, Photography |
| `description` | String |  | NOT NULL | Scope of work |
| `requirements` | String? |  |  | Required experience / tasks |
| `requiredSkills` | List<String> |  | TypeConverter (JSON) | Skill tags used for match % |
| `workMode` | String (enum) |  | NOT NULL, CHECK IN ('REMOTE','ONSITE','HYBRID') | How the work is done |
| `city` | String? |  |  | City if on-site / hybrid |
| `budgetMin` | Double |  | NOT NULL, CHECK >= 0 | Lowest budget (SAR) |
| `budgetMax` | Double |  | NOT NULL, CHECK >= budgetMin | Highest budget (SAR) |
| `deadline` | Long |  | NOT NULL | Application closing date |
| `status` | String (enum) |  | DEFAULT 'ACTIVE', CHECK IN ('ACTIVE','DRAFT','CLOSED') | Publish now / Save as draft / closed |
| `createdAt` | Long |  | NOT NULL | Posted time |

### Application

| Field | Type | Key | Constraints | Description |
|---|---|---|---|---|
| `id` | Long | PK | auto-generate | Unique application number |
| `opportunityId` | Long | FK → Opportunity | NOT NULL, UNIQUE (opportunityId, providerId) | Which opportunity |
| `providerId` | Long | FK → ServiceProvider | NOT NULL | Who applied (once per opportunity) |
| `coverMessage` | String |  | NOT NULL | Application message |
| `priceOffer` | Double |  | NOT NULL, CHECK > 0 | Financial offer (SAR) |
| `durationDays` | Int |  | NOT NULL | Expected duration: 7, 10 or 14 days |
| `matchScore` | Int |  | CHECK 0–100 | Match % shown to provider and company |
| `status` | String (enum) |  | DEFAULT 'UNDER_REVIEW', CHECK IN ('UNDER_REVIEW','INTERVIEW','ACCEPTED','REJECTED') | Status label |
| `updatedAt` | Long |  | NOT NULL | Last update |

### SavedOpportunity

| Field | Type | Key | Constraints | Description |
|---|---|---|---|---|
| `userId` | Long | PK, FK → User | NOT NULL | Who saved (composite PK) |
| `opportunityId` | Long | PK, FK → Opportunity | NOT NULL | What was saved (composite PK) |
| `savedAt` | Long |  | NOT NULL | When it was bookmarked |

### ProjectRequest

| Field | Type | Key | Constraints | Description |
|---|---|---|---|---|
| `id` | Long | PK | auto-generate | Order number, e.g. BC-2048 |
| `seekerId` | Long | FK → User | NOT NULL | Service seeker who booked |
| `providerId` | Long | FK → ServiceProvider | NOT NULL | Booked provider |
| `packageId` | Long | FK → ServicePackage | NOT NULL | Booked package |
| `details` | String |  | NOT NULL | 'What do you need?' text |
| `preferredDate` | Long |  | NOT NULL | Preferred delivery date |
| `contactMethod` | String (enum) |  | CHECK IN ('CHAT','CALL','VIDEO') | In-app chat, voice call, video meeting |
| `totalAmount` | Double |  | NOT NULL, CHECK > 0 | Price + platform fee + VAT (SAR) |
| `paymentMethod` | String |  | NOT NULL | mada / Apple Pay / Visa (last 4 digits only) |
| `paymentStatus` | String (enum) |  | DEFAULT 'PENDING', CHECK IN ('PENDING','PAID','REFUNDED') | Payment state |
| `status` | String (enum) |  | DEFAULT 'RECEIVED', CHECK IN ('RECEIVED','IN_PROGRESS','DELIVERED','COMPLETED','CANCELLED') | Order timeline step |
| `createdAt` | Long |  | NOT NULL | When the request was sent |

### Review

| Field | Type | Key | Constraints | Description |
|---|---|---|---|---|
| `id` | Long | PK | auto-generate | Unique review number |
| `requestId` | Long | FK → ProjectRequest | NOT NULL, UNIQUE | Reviewed order (one review per order) |
| `reviewerId` | Long | FK → User | NOT NULL | Seeker who wrote it |
| `providerId` | Long | FK → ServiceProvider | NOT NULL | Provider being rated |
| `rating` | Int |  | NOT NULL, CHECK 1–5 | Stars |
| `comment` | String? |  |  | Review text |
| `createdAt` | Long |  | NOT NULL | When it was posted |

### SavedProvider

| Field | Type | Key | Constraints | Description |
|---|---|---|---|---|
| `userId` | Long | PK, FK → User | NOT NULL | Seeker who saved (composite PK) |
| `providerId` | Long | PK, FK → ServiceProvider | NOT NULL | Saved provider (composite PK) |
| `savedAt` | Long |  | NOT NULL | When it was saved |

### Notification

| Field | Type | Key | Constraints | Description |
|---|---|---|---|---|
| `id` | Long | PK | auto-generate | Unique notification number |
| `userId` | Long | FK → User | NOT NULL | Who receives it |
| `type` | String (enum) |  | NOT NULL, CHECK IN ('APPLICATION','MATCH','INTERVIEW','ORDER','SYSTEM') | Decides the icon |
| `title` | String |  | NOT NULL | e.g. Your application was accepted |
| `body` | String |  | NOT NULL | Preview text |
| `relatedId` | Long? |  |  | Opportunity / application / order to open when tapped |
| `isRead` | Boolean |  | DEFAULT false | Read / unread (Mark all as read) |
| `createdAt` | Long |  | NOT NULL | Time shown on the card |

## 3. Relationships

| Relationship | Type | Implemented by | On delete |
|---|---|---|---|
| User has one ServiceProvider profile | 1:1 | ServiceProvider.userId → User.id (UNIQUE) | CASCADE |
| User has one Company profile | 1:1 | Company.userId → User.id (UNIQUE) | CASCADE |
| ServiceProvider has many Skills / Skill belongs to many providers | M:N | Junction ProviderSkill (providerId, skillId) | CASCADE |
| ServiceProvider has many PortfolioItems | 1:N | PortfolioItem.providerId → ServiceProvider.id | CASCADE |
| ServiceProvider offers many ServicePackages | 1:N | ServicePackage.providerId → ServiceProvider.id | CASCADE |
| Company posts many Opportunities | 1:N | Opportunity.companyId → Company.id | CASCADE |
| Opportunity receives many Applications | 1:N | Application.opportunityId → Opportunity.id | CASCADE |
| ServiceProvider submits many Applications (provider M:N opportunity) | 1:N | Application.providerId → ServiceProvider.id | CASCADE |
| User saves many Opportunities / Opportunity saved by many users | M:N | Junction SavedOpportunity (userId, opportunityId) | CASCADE |
| User (seeker) sends many ProjectRequests | 1:N | ProjectRequest.seekerId → User.id | CASCADE |
| ServiceProvider receives many ProjectRequests | 1:N | ProjectRequest.providerId → ServiceProvider.id | RESTRICT |
| ServicePackage is booked in many ProjectRequests | 1:N | ProjectRequest.packageId → ServicePackage.id | RESTRICT |
| ProjectRequest has at most one Review | 1:1 | Review.requestId → ProjectRequest.id (UNIQUE) | CASCADE |
| ServiceProvider has many Reviews | 1:N | Review.providerId → ServiceProvider.id | CASCADE |
| User writes many Reviews | 1:N | Review.reviewerId → User.id | CASCADE |
| User saves many ServiceProviders / provider saved by many seekers | M:N | Junction SavedProvider (userId, providerId) | CASCADE |
| User receives many Notifications | 1:N | Notification.userId → User.id | CASCADE |

## 4. Screen-to-data map (all 38 screens)

| Screen | Reads | Writes |
|---|---|---|
| Splash | UserPreferencesDataStore (session, accountType, language) | — |
| Welcome / Onboarding | UserPreferencesDataStore (has the user seen onboarding?) | UPDATE DataStore onboardingSeen |
| Sign Up | User.email (is it taken?) | INSERT User |
| Login | User (email, passwordHash, accountType) | UPDATE DataStore session |
| Forgot Password | User.email (does the account exist?) | — (sends reset link; no table change) |
| Account Type Selection | — | UPDATE User.accountType; INSERT Company (company accounts) |
| Service Provider Profile Setup | User.city | INSERT ServiceProvider (title, city, bio) |
| Skills & Interests | Skill (all chips) | INSERT ProviderSkill (≥ 3 rows) |
| Service Provider Home | ServiceProvider (profile %), Opportunity + Company (recommended), SavedOpportunity, Notification (unread dot) | INSERT / DELETE SavedOpportunity (bookmark) |
| Explore Opportunities | Opportunity, Company (name), SavedOpportunity; filter by category / workMode / city / budget | INSERT / DELETE SavedOpportunity |
| Filters | Skill.category (chips), Opportunity.city (cities) | — (filter kept in ViewModel) |
| Opportunity Details | Opportunity, Company, SavedOpportunity | INSERT / DELETE SavedOpportunity |
| Match Result | Opportunity.requiredSkills, ProviderSkill + Skill, ServiceProvider (experience, city, price) | — (match % computed by the use case) |
| Apply to Opportunity | Opportunity, PortfolioItem | INSERT Application |
| Application Submitted | Application (id, status) + Opportunity | — |
| Applications | Application (status) + Opportunity + Company | — |
| Saved Opportunities | SavedOpportunity + Opportunity + Company | DELETE SavedOpportunity |
| Notifications | Notification (by userId, newest first) | UPDATE Notification.isRead (Mark all as read) |
| Service Provider Profile | User, ServiceProvider (rating, stats), ProviderSkill + Skill | UPDATE User / ServiceProvider (edit profile) |
| Portfolio | PortfolioItem | INSERT / DELETE PortfolioItem |
| Change Password | User.passwordHash (check current password) | UPDATE User.passwordHash |
| Service Seeker Home | User.fullName, Skill.category, ServiceProvider (recommended) | — |
| Service Providers | ServiceProvider + User + ProviderSkill/Skill; filter by query, category, price, rating | — |
| Provider Details | ServiceProvider, ServicePackage, Review (latest), SavedProvider | INSERT / DELETE SavedProvider |
| Project Request (Booking) | ServiceProvider, ServicePackage | INSERT ProjectRequest (status RECEIVED) |
| Checkout | ProjectRequest (amounts), ServicePackage | UPDATE ProjectRequest.paymentMethod, totalAmount, paymentStatus = PAID |
| Request Confirmed | ProjectRequest (id, totalAmount, status) | INSERT Notification (order update) |
| My Orders | ProjectRequest + ServiceProvider + ServicePackage | — |
| Order Details | ProjectRequest (status timeline, total, paymentMethod), ServiceProvider | UPDATE ProjectRequest.status (confirm delivery) |
| Reviews | Review + User (reviewer), ServiceProvider (rating, reviewCount) | INSERT Review; UPDATE ServiceProvider.rating / reviewCount |
| Individual Profile | User (name, city) | UPDATE User (edit personal info) |
| Saved Providers | SavedProvider + ServiceProvider + User | DELETE SavedProvider |
| Company Dashboard | Company, Opportunity (active count), Application (applicants, interviews) | — |
| Company Opportunities | Opportunity (by companyId, status) + Application count | UPDATE Opportunity.status (close / publish draft) |
| Post an Opportunity | Company, Skill | INSERT Opportunity (status ACTIVE or DRAFT) |
| Candidates | Application + ServiceProvider + User (by opportunityId) | UPDATE Application.status (INTERVIEW / REJECTED) |
| Candidate Profile | Application (offer, duration, matchScore) + ServiceProvider + User + ProviderSkill/Skill + PortfolioItem | UPDATE Application.status; INSERT Notification (interview invite) |
| Company Profile | Company (name, city, rating), Opportunity count | UPDATE Company (edit profile) |

## 5. Room plan

| DAO | Key queries | Used by |
|---|---|---|
| `UserDao` | insert(user); getByEmail(email): User?; observe(id): Flow<User>; updateAccountType(id, type); updatePassword(id, hash) | AuthViewModel → SignUpUseCase, LoginUseCase; ChangePasswordViewModel |
| `ServiceProviderDao` | search(query, category, minPrice, maxPrice, minRating): Flow<List<ServiceProviderWithUser>>; getDetails(id): Flow<ProviderWithPackagesAndReviews>; insertSkills(refs); toggleSaved(userId, providerId); getSaved(userId) | ServiceProvidersViewModel → SearchProvidersUseCase; ProviderDetailsViewModel; SavedProvidersViewModel |
| `OpportunityDao` | getActive(category, workMode, city, minBudget, maxBudget): Flow<List<OpportunityWithCompany>>; getById(id); getByCompany(companyId, status); insert(o); updateStatus(id, status); toggleSaved(userId, oppId); getSaved(userId) | ExploreViewModel, ProviderHomeViewModel, PostOpportunityViewModel, CompanyOpportunitiesViewModel |
| `ApplicationDao` | insert(a) (ABORT on duplicate); getByProvider(providerId): Flow<List<ApplicationWithOpportunity>>; getByOpportunity(oppId); getCandidate(id); updateStatus(id, status) | ApplicationsViewModel, CandidatesViewModel → ApplyToOpportunityUseCase |
| `ProjectRequestDao` | insert(r): Long; getBySeeker(seekerId): Flow<List<RequestWithProvider>>; getById(id); updatePayment(id, method, total, status); updateStatus(id, status) | ProjectRequestViewModel, CheckoutViewModel, OrdersViewModel → SendProjectRequestUseCase |
| `ReviewDao` | @Transaction insertAndUpdateRating(review); getByProvider(providerId): Flow<List<ReviewWithUser>>; existsForRequest(requestId) | ReviewsViewModel → SubmitReviewUseCase |
| `PortfolioDao` | getByProvider(providerId): Flow<List<PortfolioItem>>; insert(item); delete(item) | ProfileViewModel, ApplyViewModel |
| `NotificationDao` | getForUser(userId): Flow<List<Notification>>; unreadCount(userId): Flow<Int>; insert(n); markAllRead(userId) | NotificationsViewModel, ProviderHomeViewModel (bell dot) |

**Entity classes (Kotlin names):** UserEntity, ServiceProviderEntity, CompanyEntity, SkillEntity, ProviderSkillCrossRef, PortfolioItemEntity, ServicePackageEntity, OpportunityEntity, ApplicationEntity, SavedOpportunityCrossRef, SavedProviderCrossRef, ProjectRequestEntity, ReviewEntity, NotificationEntity — all in BizConnectDatabase (version 1). Relation classes: ServiceProviderWithUser, ProviderWithPackagesAndReviews, OpportunityWithCompany, ApplicationWithOpportunity, RequestWithProvider, ReviewWithUser.

**Type converters / enums needed:** Converters.kt: List<String> ↔ JSON (requiredSkills, inclusions). Enums stored as String: AccountType, WorkMode, OpportunityStatus, ApplicationStatus, RequestStatus, PaymentStatus, ContactMethod, NotificationType. Dates stored as Long (epoch millis).

**Sample (seed) data: what and where from:** assets/seed.json loaded once by RoomDatabase.Callback.onCreate: the same demo data as the Figma prototype — 3 providers (Noura Al-Salem, Ahmed Al-Zahrani, Sara Al-Dossary) with packages and reviews, 4 opportunities from 3 companies (Rewaa Perfumes, Nawat Digital, Madar Tech), 10 skills, 3 applications and 2 orders.

**Remote source / mock API (if any):** FakeBizConnectApi (Milestone 3) returns the same JSON; BizConnectApi (Retrofit) planned for Milestone 4. ServiceProviderRepositoryImpl reads Room first and refreshes from the API when the cache is empty. Session, role and language stay in UserPreferencesDataStore, not Room.
