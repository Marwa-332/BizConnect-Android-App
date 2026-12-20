# Arabic / English — how to finish your screens

The language switch now works on **every screen** (the **EN / عربي** button in the strip at the top,
and on the login screens). It is one setting for the whole app and it is saved.

What already changes language: the switch, the role strip, the bottom bar, shared components
(`BizTopBar`, `MatchBadge`, cards), the layout direction (RTL ↔ LTR), dates and "منذ…" texts from
the database, and the login screens' English texts.

What each member does now: replace the Arabic text in **her own screens** with `stringResource(...)`.
All texts are **already translated** in your own file, so no merge conflicts:

| Member | Screens | Arabic | English |
|---|---|---|---|

| Marwa | 01–05 | `res/values/strings_marwa.xml` | `res/values-en/strings_marwa.xml` |
| Rania | 06–12 | `res/values/strings_rania.xml` | `res/values-en/strings_rania.xml` |
| Lubna | 13–19 | `res/values/strings_lubna.xml` | `res/values-en/strings_lubna.xml` |
| Lena | 20–26 | `res/values/strings_lena.xml` | `res/values-en/strings_lena.xml` |
| Maha | 27–32 | `res/values/strings_maha.xml` | `res/values-en/strings_maha.xml` |
| Haiat | 33–38 | `res/values/strings_haiat.xml` | `res/values-en/strings_haiat.xml` |

This is also what the rubric asks for: *"User-visible text is in strings.xml"* (Final Submission checklist and F7).

## How to replace a text

```kotlin
import androidx.compose.ui.res.stringResource
import com.bizconnect.R

Text("طلباتي")                       →  Text(stringResource(R.string.applications_my_applications))
Text("آخر تحديث: ${a.updated}")      →  Text(stringResource(R.string.applications_last_update, a.updated))
contentDescription = "حفظ"           →  contentDescription = stringResource(R.string.common_save)
```

- `%1$s`, `%2$s` in a string = the values you pass after the id, in that order (the table shows them).
- Inside a click lambda, a ViewModel or a Toast (not a composable): read the text first
  (`val msg = stringResource(R.string.x)` above the lambda) or use `context.getString(R.string.x)`.
- Status, category, skill, city and work mode: use the shared helpers instead of `.label` /
  the Arabic value: `status.displayName()`, `categoryLabel(c)`, `skillLabel(s)`, `cityLabel(c)`,
  `mode.displayName()` (file `ui/components/Labels.kt`). Keep the Arabic value for filtering and comparing.
- Remove any `CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl)` from your
  screen: the app sets the direction for you, and a forced RTL keeps English screens right-to-left.
- Strings marked **logic** below are compared in code (`== "نشطة"`, `when`): keep them as they are
  and translate only what is shown, e.g. `if (status == "نشطة") stringResource(R.string.company_opportunities_active)`.
- Names, titles and descriptions that come from the database (people, companies, opportunities)
  stay as they were written; only the app's own texts are translated.
- Run the app, press **EN**, and check your screens; then press **عربي** again.

Keys start with the screen name (for example `apply_…`, `my_orders_…`), so you can find them fast.


## Marwa — screens 01–05

| File : line | Text now | Use |
|---|---|---|
| `AuthCommon.kt:105` | مقدم خدمة | `R.string.auth_common_provider` |
| `AuthCommon.kt:106` | طالب خدمة | `R.string.auth_common_seeker` |
| `AuthCommon.kt:107` | شركة | `R.string.auth_common_company` |
| `AuthCommon.kt:258` | رجوع | `R.string.auth_common_back` |
| `AuthCommon.kt:362` | إخفاء | `R.string.auth_common_hide` |
| `AuthCommon.kt:362` | إظهار | `R.string.auth_common_show` |
| `ForgotPasswordScreen.kt:113` | استعادة كلمة المرور | `R.string.forgot_password_reset_password` |
| `ForgotPasswordScreen.kt:141` | اكتب بريدًا إلكترونيًا صحيحًا | `R.string.forgot_password_enter_valid_email_address` |
| `ForgotPasswordScreen.kt:174` | نسيت كلمة المرور؟ | `R.string.forgot_password_forgot_password` |
| `ForgotPasswordScreen.kt:183` | أدخل بريدك وسنرسل لك رابطًا آمنًا لاستعادة حسابك. | `R.string.forgot_password_enter_email_send_secure` |
| `ForgotPasswordScreen.kt:194` | البريد الإلكتروني | `R.string.forgot_password_email` |
| `ForgotPasswordScreen.kt:206` | إرسال رابط الاستعادة | `R.string.forgot_password_send_reset_link` |
| `ForgotPasswordScreen.kt:246` | تفقّد بريدك | `R.string.forgot_password_check_inbox` |
| `ForgotPasswordScreen.kt:254` | أرسلنا رابط الاستعادة إلى | `R.string.forgot_password_sent_reset_link` |
| `ForgotPasswordScreen.kt:269` | إذا ما وصلك، شيّك على الرسائل غير المرغوبة. | `R.string.forgot_password_if_doesn_arrive_check` |
| `ForgotPasswordScreen.kt:277` | العودة لتسجيل الدخول | `R.string.forgot_password_back_log` |
| `ForgotPasswordScreen.kt:284` | إعادة الإرسال بعد $seconds ثانية | `R.string.forgot_password_resend` + `seconds` |
| `ForgotPasswordScreen.kt:291` | إعادة إرسال الرابط | `R.string.forgot_password_resend_link` |
| `ForgotPasswordScreen.kt:302` | تغيير البريد الإلكتروني | `R.string.forgot_password_use_different_email` |
| `LoginScreen.kt:93` | مرحبًا بعودتك | `R.string.login_welcome_back` |
| `LoginScreen.kt:100` | سجّل الدخول لمتابعة فرصك وطلباتك. | `R.string.login_log_follow_opportunities_requests` |
| `LoginScreen.kt:109` | البريد الإلكتروني | `R.string.login_email` |
| `LoginScreen.kt:115` | اكتب بريدًا إلكترونيًا صحيحًا | `R.string.login_enter_valid_email_address` |
| `LoginScreen.kt:120` | كلمة المرور | `R.string.login_password` |
| `LoginScreen.kt:123` | اكتب كلمة المرور | `R.string.login_enter_password` |
| `LoginScreen.kt:128` | اكتب كلمة المرور | `R.string.login_enter_password` |
| `LoginScreen.kt:133` | نسيت كلمة المرور؟ | `R.string.login_forgot_password` |
| `LoginScreen.kt:147` | تسجيل الدخول | `R.string.login_log` |
| `LoginScreen.kt:171` | ليس لديك حساب؟  | `R.string.login_don_have_account` |
| `LoginScreen.kt:172` | إنشاء حساب | `R.string.login_sign_up` |
| `LoginScreen.kt:204` | الدخول السريع للمعاينة | `R.string.login_quick_preview_access` |
| `OnboardingScreen.kt:76` | مهاراتك تستحق | `R.string.onboarding_skills_deserve` |
| `OnboardingScreen.kt:77` | الفرصة المناسبة | `R.string.onboarding_right_opportunity` |
| `OnboardingScreen.kt:79` | نربطك بفرص ومشاريع محلية تناسب خبراتك واهتماماتك، دون بحث… | `R.string.onboarding_connect_local_opportunities_projects` |
| `OnboardingScreen.kt:82` | فرصة جديدة  | `R.string.onboarding_new_opportunity` |
| `OnboardingScreen.kt:83` | توافق  | `R.string.onboarding_match` |
| `OnboardingScreen.kt:87` | اعثر على | `R.string.onboarding_find` |
| `OnboardingScreen.kt:88` | الخبير المناسب | `R.string.onboarding_right_expert` |
| `OnboardingScreen.kt:90` | تصفّح مقدمي الخدمة القريبين منك، وقارن أعمالهم وتقييماتهم… | `R.string.onboarding_browse_nearby_service_providers` |
| `OnboardingScreen.kt:93` | تقييم  | `R.string.onboarding_rating` |
| `OnboardingScreen.kt:94` | على بعد  | `R.string.onboarding_away` |
| `OnboardingScreen.kt:94` | 2 كم | `R.string.onboarding_2_km` |
| `OnboardingScreen.kt:98` | انشر فرصتك | `R.string.onboarding_post_opportunity` |
| `OnboardingScreen.kt:99` | واستقبل العروض | `R.string.onboarding_receive_offers` |
| `OnboardingScreen.kt:101` | للشركات: انشر فرصك واستقبل عروض مقدمي الخدمة المناسبين في… | `R.string.onboarding_companies_post_opportunities_receive` |
| `OnboardingScreen.kt:104` | عرض جديد  | `R.string.onboarding_new_offer` |
| `OnboardingScreen.kt:105` | رد خلال  | `R.string.onboarding_reply_within` |
| `OnboardingScreen.kt:105` | ساعتين | `R.string.onboarding_2_hours` |
| `OnboardingScreen.kt:137` | تخطي | `R.string.onboarding_skip` |
| `OnboardingScreen.kt:162` | ابدأ الآن | `R.string.onboarding_get_started` |
| `OnboardingScreen.kt:162` | التالي | `R.string.onboarding_next` |
| `OnboardingScreen.kt:170` | لديك حساب؟  | `R.string.onboarding_already_have_account` |
| `OnboardingScreen.kt:171` | تسجيل الدخول | `R.string.onboarding_log` |
| `SignUpScreen.kt:94` | أنشئ حسابك | `R.string.sign_up_create_account` |
| `SignUpScreen.kt:101` | خطوات بسيطة تفصلك عن فرص تناسبك. | `R.string.sign_up_few_simple_steps_opportunities` |
| `SignUpScreen.kt:110` | الاسم الكامل | `R.string.sign_up_full_name` |
| `SignUpScreen.kt:113` | اكتب اسمك الكامل | `R.string.sign_up_enter_full_name` |
| `SignUpScreen.kt:115` | اكتب اسمك الكامل (حرفان على الأقل) | `R.string.sign_up_enter_full_name_2` |
| `SignUpScreen.kt:120` | البريد الإلكتروني | `R.string.sign_up_email` |
| `SignUpScreen.kt:126` | اكتب بريدًا إلكترونيًا صحيحًا | `R.string.sign_up_enter_valid_email_address` |
| `SignUpScreen.kt:132` | كلمة المرور | `R.string.sign_up_password` |
| `SignUpScreen.kt:135` | 8 أحرف على الأقل | `R.string.sign_up_at_least_8_characters` |
| `SignUpScreen.kt:140` | كلمة المرور لازم تكون 8 أحرف على الأقل | `R.string.sign_up_password_must_at_least` |
| `SignUpScreen.kt:159` | أوافق على شروط الاستخدام وسياسة الخصوصية. | `R.string.sign_up_i_agree_terms_use` |
| `SignUpScreen.kt:167` | لازم توافق على الشروط للمتابعة | `R.string.sign_up_accept_terms_continue` |
| `SignUpScreen.kt:177` | إنشاء الحساب | `R.string.sign_up_create_account_2` |
| `SignUpScreen.kt:184` | لديك حساب؟  | `R.string.sign_up_already_have_account` |
| `SignUpScreen.kt:185` | تسجيل الدخول | `R.string.sign_up_log` |
| `SignUpScreen.kt:209` | ضعيفة | `R.string.sign_up_weak` |
| `SignUpScreen.kt:210` | متوسطة | `R.string.sign_up_fair` |
| `SignUpScreen.kt:211` | قوية | `R.string.sign_up_strong` |
| `SplashScreen.kt:139` | فرصتك الأقرب تبدأ من هنا | `R.string.splash_nearest_opportunity_starts_here` |

## Rania — screens 06–12

| File : line | Text now | Use |
|---|---|---|
| `AccountTypeScreen.kt:36` | اختر نوع حسابك | `R.string.account_type_choose_account_type` |
| `AccountTypeScreen.kt:37` | اختر التجربة التي تناسب احتياجك. | `R.string.account_type_choose_experience_that_fits` |
| `AccountTypeScreen.kt:38` | مقدم خدمة | `R.string.account_type_service_provider` |
| `AccountTypeScreen.kt:38` | أبحث عن مشاريع وفرص تناسب مهاراتي | `R.string.account_type_i_m_looking_projects` |
| `AccountTypeScreen.kt:39` | فرد يبحث عن خدمة | `R.string.account_type_individual_looking_service` |
| `AccountTypeScreen.kt:39` | أريد العثور على محترف وحجز خدمته | `R.string.account_type_i_want_find_professional` |
| `AccountTypeScreen.kt:40` | شركة أو منظمة | `R.string.account_type_company_or_organization` |
| `AccountTypeScreen.kt:40` | أنشر الفرص وأبحث عن المواهب المناسبة | `R.string.account_type_i_post_opportunities_look` |
| `ExploreScreen.kt:40` | الكل | `R.string.explore_all` |
| `ExploreScreen.kt:43` | الكل | **logic** — keep |
| `ExploreScreen.kt:47` | استكشاف الفرص | `R.string.explore_explore_opportunities` |
| `ExploreScreen.kt:48` | فرص مختارة تناسب خبراتك | `R.string.explore_hand_picked_opportunities_that` |
| `ExploreScreen.kt:50` | مسمى الفرصة أو الجهة | `R.string.explore_opportunity_title_or_organization` |
| `ExploreScreen.kt:55` | الفلاتر | `R.string.explore_filters` |
| `ExploreScreen.kt:61` | ${results.size} فرص متاحة | `R.string.explore_opportunities_available` + `results.size` |
| `ExploreScreen.kt:62` | الأحدث أولًا | `R.string.explore_newest_first` |
| `FiltersScreen.kt:32` | التصميم | `R.string.filters_design` |
| `FiltersScreen.kt:34` | الدمام | `R.string.filters_dammam` |
| `FiltersScreen.kt:39` | البحث والتصفية | `R.string.filters_search_filter` |
| `FiltersScreen.kt:41` | مجال الفرصة | `R.string.filters_opportunity_field` |
| `FiltersScreen.kt:45` | طريقة العمل | `R.string.filters_work_mode` |
| `FiltersScreen.kt:49` | المدينة | `R.string.filters_city` |
| `FiltersScreen.kt:53` | الميزانية: ${budget.start.toInt()} - ${budget.endInclusiv… | `R.string.filters_budget_sar` + `budget.start.toInt(), budget.endInclusive.toInt()` |
| `FiltersScreen.kt:55` | نسبة التوافق | `R.string.filters_match_percentage` |
| `FiltersScreen.kt:59` | سيتم حفظ الفلاتر في ViewModel وإرجاعها لشاشة الاستكشاف. | `R.string.filters_filters_will_saved_viewmodel` |
| `FiltersScreen.kt:61` | عرض النتائج | `R.string.filters_show_results` |
| `FiltersScreen.kt:62` | إعادة تعيين | `R.string.filters_reset` |
| `FiltersScreen.kt:63` | التصميم | `R.string.filters_design` |
| `FiltersScreen.kt:63` | الدمام | `R.string.filters_dammam` |
| `OpportunityDetailsScreen.kt:52` | تفاصيل الفرصة | `R.string.opportunity_details_opportunity_details` |
| `OpportunityDetailsScreen.kt:54` | حفظ | `R.string.opportunity_details_save` |
| `OpportunityDetailsScreen.kt:69` | مشروع مؤقت | `R.string.opportunity_details_short_term_project` |
| `OpportunityDetailsScreen.kt:73` | عن الفرصة | `R.string.opportunity_details_about_opportunity` |
| `OpportunityDetailsScreen.kt:75` | المهام والمتطلبات | `R.string.opportunity_details_tasks_requirements` |
| `OpportunityDetailsScreen.kt:83` | المهارات المطلوبة | `R.string.opportunity_details_required_skills` |
| `OpportunityDetailsScreen.kt:86` | التقديم على الفرصة | `R.string.opportunity_details_apply_opportunity` |
| `ProviderHomeScreen.kt:46` | صباح الخير | `R.string.provider_home_good_morning` |
| `ProviderHomeScreen.kt:47` | سامي الحربي | `R.string.provider_home_sami_alharbi` |
| `ProviderHomeScreen.kt:49` | الإشعارات | `R.string.provider_home_notifications` |
| `ProviderHomeScreen.kt:55` | ملفك مكتمل بنسبة 80% | `R.string.provider_home_profile_80_complete` |
| `ProviderHomeScreen.kt:56` | أكمل ملفك لتظهر لجهات أكثر | `R.string.provider_home_complete_profile_reach_more` |
| `ProviderHomeScreen.kt:61` | إكمال الملف | `R.string.provider_home_complete_profile` |
| `ProviderHomeScreen.kt:70` | ابحث عن فرصة أو جهة | `R.string.provider_home_search_opportunity_or_organization` |
| `ProviderHomeScreen.kt:72` | فرص موصى بها لك | `R.string.provider_home_recommended` |
| `ProviderHomeScreen.kt:72` | عرض الكل | `R.string.provider_home_view_all` |
| `ProviderSetupScreen.kt:34` | الدمام | `R.string.provider_setup_dammam` |
| `ProviderSetupScreen.kt:38` | إعداد ملفك | `R.string.provider_setup_set_up_profile` |
| `ProviderSetupScreen.kt:41` | عرّفنا بنفسك | `R.string.provider_setup_tell_us_about_yourself` |
| `ProviderSetupScreen.kt:42` | هذه المعلومات تساعدنا في اقتراح فرص أدق. | `R.string.provider_setup_information_helps_us_suggest` |
| `ProviderSetupScreen.kt:44` | المسمى المهني | `R.string.provider_setup_job_title` |
| `ProviderSetupScreen.kt:44` | مثال: مصمم جرافيك | `R.string.provider_setup_e_g_graphic_designer` |
| `ProviderSetupScreen.kt:45` | المدينة | `R.string.provider_setup_city` |
| `ProviderSetupScreen.kt:49` | نبذة قصيرة | `R.string.provider_setup_short_bio` |
| `ProviderSetupScreen.kt:49` | اكتب عن خبرتك وما الذي يميزك… | `R.string.provider_setup_write_about_experience_what` |
| `ProviderSetupScreen.kt:50` | متابعة | `R.string.provider_setup_continue` |
| `SkillsScreen.kt:32` | التصميم الجرافيكي | `R.string.skills_graphic_design` |
| `SkillsScreen.kt:32` | تصميم UI/UX | `R.string.skills_ui_ux_design` |
| `SkillsScreen.kt:35` | مهاراتك واهتماماتك | `R.string.skills_skills_interests` |
| `SkillsScreen.kt:38` | ما المهارات التي تتقنها؟ | `R.string.skills_which_skills_do_master` |
| `SkillsScreen.kt:39` | اختر 3 مهارات أو أكثر لنخصص الفرص المناسبة لك. | `R.string.skills_choose_3_or_more` |
| `SkillsScreen.kt:47` | يمكنك تعديل مهاراتك واهتماماتك لاحقًا من الملف الشخصي. | `R.string.skills_can_change_skills_interests` |
| `SkillsScreen.kt:51` | استكشاف الفرص | `R.string.skills_explore_opportunities` |

## Lubna — screens 13–19

| File : line | Text now | Use |
|---|---|---|
| `ApplicationSubmittedScreen.kt:58` | تم إرسال طلبك بنجاح | `R.string.application_submitted_application_was_sent_successfully` |
| `ApplicationSubmittedScreen.kt:60` | وصل طلبك إلى ${o.organization}. سنرسل لك إشعارًا فور تحدي… | `R.string.application_submitted_application_reached_notify_as` + `o.organization` |
| `ApplicationSubmittedScreen.kt:67` | رقم الطلب #${application?.reference ?: "BC-2048"} | `R.string.application_submitted_application_no` + `application?.reference ?: "BC-2048"` |
| `ApplicationSubmittedScreen.kt:71` | الحالة | `R.string.application_submitted_status` |
| `ApplicationSubmittedScreen.kt:77` | متابعة طلباتي | `R.string.application_submitted_track_my_applications` |
| `ApplicationSubmittedScreen.kt:79` | العودة للرئيسية | `R.string.application_submitted_back_home` |
| `ApplicationsScreen.kt:58` | الكل | `R.string.applications_all` |
| `ApplicationsScreen.kt:59` | قيد المراجعة | `R.string.applications_under_review` |
| `ApplicationsScreen.kt:60` | مكتملة | `R.string.applications_completed` |
| `ApplicationsScreen.kt:72` | طلباتي | `R.string.applications_my_applications` |
| `ApplicationsScreen.kt:73` | تابع حالة الفرص التي تقدمت لها | `R.string.applications_track_status_opportunities_applied` |
| `ApplicationsScreen.kt:84` | لا توجد طلبات بعد | `R.string.applications_no_applications_yet` |
| `ApplicationsScreen.kt:85` | قدّم على فرصة تناسب مهاراتك وتابع حالتها من هنا. | `R.string.applications_apply_opportunity_that_fits` |
| `ApplicationsScreen.kt:89` | لا توجد طلبات بهذه الحالة | `R.string.applications_no_applications_status` |
| `ApplicationsScreen.kt:90` | جرّب اختيار حالة أخرى من الأعلى. | `R.string.applications_try_choosing_another_status` |
| `ApplicationsScreen.kt:107` | آخر تحديث: ${a.updated} | `R.string.applications_last_update` + `a.updated` |
| `ApplyScreen.kt:75` | التقديم على الفرصة | `R.string.apply_apply_opportunity` |
| `ApplyScreen.kt:96` | سبق وقدّمت على هذه الفرصة، والطلب الجديد يحل محل القديم. | `R.string.apply_already_applied_opportunity_new` |
| `ApplyScreen.kt:102` | رسالة التقديم | `R.string.apply_cover_letter` |
| `ApplyScreen.kt:103` | عرّف بنفسك واشرح لماذا أنت مناسب لهذه الفرصة… | `R.string.apply_introduce_yourself_explain_why` |
| `ApplyScreen.kt:105` | اكتب رسالة لا تقل عن $MIN_LETTER_LENGTH حرفًا | `R.string.apply_write_message_at_least` + `MIN_LETTER_LENGTH` |
| `ApplyScreen.kt:110` | عرضك المالي (ر.س) | `R.string.apply_price_offer_sar` |
| `ApplyScreen.kt:114` | أدخل مبلغًا أكبر من صفر | `R.string.apply_enter_amount_greater_than` |
| `ApplyScreen.kt:115` | ميزانية الفرصة: ${o.budget} | `R.string.apply_opportunity_budget` + `o.budget` |
| `ApplyScreen.kt:123` | معرض الأعمال | `R.string.apply_portfolio` |
| `ApplyScreen.kt:124` | تعديل | `R.string.apply_edit` |
| `ApplyScreen.kt:159` | أؤكد صحة المعلومات واستعدادي للبدء خلال المدة المحددة. | `R.string.apply_i_confirm_information_correct` |
| `ApplyScreen.kt:165` | إرسال الطلب | `R.string.apply_send_application` |
| `ApplyScreen.kt:187` | المدة المتوقعة للتنفيذ | `R.string.apply_expected_delivery_time` |
| `ApplyScreen.kt:219` | $d أيام | `R.string.apply_days` + `d` |
| `ApplyScreen.kt:219` | $d يومًا | `R.string.apply_days_2` + `d` |
| `MatchResultScreen.kt:46` | فرصة مناسبة جدًا لك | `R.string.match_result_great_opportunity` |
| `MatchResultScreen.kt:46` | تتطابق مهاراتك وخبرتك مع معظم متطلبات هذه الفرصة. | `R.string.match_result_skills_experience_match_most` |
| `MatchResultScreen.kt:47` | فرصة مناسبة لك | `R.string.match_result_good_opportunity` |
| `MatchResultScreen.kt:47` | تتطابق مهاراتك مع جزء كبير من متطلبات هذه الفرصة. | `R.string.match_result_skills_match_large_part` |
| `MatchResultScreen.kt:48` | فرصة تحتاج بعض التطوير | `R.string.match_result_opportunity_that_needs_some` |
| `MatchResultScreen.kt:48` | راجع المتطلبات قبل التقديم لترفع فرص قبولك. | `R.string.match_result_review_requirements_before_applying` |
| `MatchResultScreen.kt:52` | مدى توافقك | `R.string.match_result_match` |
| `MatchResultScreen.kt:80` | نصيحة لطلب أقوى | `R.string.match_result_tip_stronger_application` |
| `MatchResultScreen.kt:82` | اذكر في رسالتك خبرتك في ${o.tags.firstOrNull() ?: o.categ… | `R.string.match_result_mention_experience_message_attach` + `o.tags.firstOrNull() ?: o.category` |
| `MatchResultScreen.kt:88` | متابعة للتقديم | `R.string.match_result_continue_apply` |
| `MatchResultScreen.kt:107` | نسبة التوافق | `R.string.match_result_match_percentage` |
| `MatchResultScreen.kt:138` | عن بُعد | `R.string.match_result_remote` |
| `MatchResultScreen.kt:138` | هجين | `R.string.match_result_hybrid` |
| `MatchResultScreen.kt:138` | الدمام | `R.string.match_result_dammam` |
| `MatchResultScreen.kt:141` | المهارات المطلوبة | `R.string.match_result_required_skills` |
| `MatchResultScreen.kt:142` | مستوى الخبرة | `R.string.match_result_experience_level` |
| `MatchResultScreen.kt:143` | الموقع وطريقة العمل | `R.string.match_result_location_work_mode` |
| `MatchResultScreen.kt:143` | متوافق | `R.string.match_result_matches` |
| `MatchResultScreen.kt:143` | بعيد عن مدينتك | `R.string.match_result_far_from_city` |
| `MatchResultScreen.kt:144` | الميزانية المفضلة | `R.string.match_result_preferred_budget` |
| `MatchResultScreen.kt:144` | ضمن تفضيلاتك | `R.string.match_result_within_preferences` |
| `MatchResultScreen.kt:144` | قريبة من تفضيلاتك | `R.string.match_result_close_preferences` |
| `MatchResultScreen.kt:144` | أقل من تفضيلاتك | `R.string.match_result_below_preferences` |
| `MatchResultScreen.kt:149` | توافق كامل | `R.string.match_result_full_match` |
| `MatchResultScreen.kt:150` | توافق ممتاز | `R.string.match_result_excellent_match` |
| `MatchResultScreen.kt:151` | توافق جيد | `R.string.match_result_good_match` |
| `MatchResultScreen.kt:152` | توافق جزئي | `R.string.match_result_partial_match` |
| `ProviderApplicationsState.kt:62` | اليوم | `R.string.provider_applications_today` |
| `ProviderApplicationsState.kt:73` | تم إرسال طلبك | `R.string.provider_applications_application_sent` |
| `ProviderApplicationsState.kt:74` | وصل طلبك إلى ${opportunity.organization} وهو الآن قيد الم… | `R.string.provider_applications_application_reached_now_under` + `opportunity.organization` |
| `ProviderApplicationsState.kt:75` | الآن | `R.string.provider_applications_now` |
| `ProviderProfileScreen.kt:51` | سامي الحربي | `R.string.provider_profile_sami_alharbi` |
| `ProviderProfileScreen.kt:52` | مصمم هويات بصرية | `R.string.provider_profile_brand_identity_designer` |
| `ProviderProfileScreen.kt:53` | الدمام، السعودية | `R.string.provider_profile_dammam_saudi_arabia` |
| `ProviderProfileScreen.kt:94` | ملفي الشخصي | `R.string.provider_profile_my_profile` |
| `ProviderProfileScreen.kt:98` | تعديل | `R.string.provider_profile_edit` |
| `ProviderProfileScreen.kt:108` | اكتمال الملف | `R.string.provider_profile_profile_completion` |
| `ProviderProfileScreen.kt:126` | أضف صورة شخصية ونبذة لتظهر لك فرص أنسب. | `R.string.provider_profile_add_photo_short_bio` |
| `ProviderProfileScreen.kt:129` | تعديل الملف الشخصي | `R.string.provider_profile_edit_profile` |
| `ProviderProfileScreen.kt:130` | مهاراتي وتفضيلاتي | `R.string.provider_profile_my_skills_preferences` |
| `ProviderProfileScreen.kt:131` | معرض الأعمال | `R.string.provider_profile_portfolio` |
| `ProviderProfileScreen.kt:132` | تغيير كلمة المرور | `R.string.provider_profile_change_password` |
| `ProviderProfileScreen.kt:133` | تسجيل الخروج | `R.string.provider_profile_log_out` |
| `ProviderProfileScreen.kt:142` | تسجيل الخروج؟ | `R.string.provider_profile_log_out_2` |
| `ProviderProfileScreen.kt:143` | سيتم تسجيل خروجك من الحساب على هذا الجهاز. | `R.string.provider_profile_will_logged_out_account` |
| `ProviderProfileScreen.kt:148` | تسجيل الخروج | `R.string.provider_profile_log_out` |
| `ProviderProfileScreen.kt:151` | إلغاء | `R.string.provider_profile_cancel` |
| `ProviderProfileScreen.kt:189` | مشاريع | `R.string.provider_profile_projects` |
| `ProviderProfileScreen.kt:190` | التقييم | `R.string.provider_profile_rating` |
| `ProviderProfileScreen.kt:191` | طلبات | `R.string.provider_profile_applications` |
| `SavedOpportunitiesScreen.kt:37` | الفرص المحفوظة | `R.string.saved_opportunities_saved_opportunities` |
| `SavedOpportunitiesScreen.kt:38` | عد إليها وقدّم في الوقت المناسب | `R.string.saved_opportunities_come_back_apply_at` |
| `SavedOpportunitiesScreen.kt:48` | أُزيلت الفرصة من المحفوظة | `R.string.saved_opportunities_opportunity_removed_from_saved` |
| `SavedOpportunitiesScreen.kt:52` | تراجع | `R.string.saved_opportunities_undo` |
| `SavedOpportunitiesScreen.kt:59` | لا توجد فرص محفوظة | `R.string.saved_opportunities_no_saved_opportunities` |
| `SavedOpportunitiesScreen.kt:60` | اضغط على علامة الحفظ في أي فرصة لترجع لها لاحقًا. | `R.string.saved_opportunities_tap_bookmark_any_opportunity` |
| `NotificationsScreen.kt:53` | الإشعارات | `R.string.notifications_notifications` |
| `NotificationsScreen.kt:57` | تحديد الكل كمقروء | `R.string.notifications_mark_all_as_read` |
| `NotificationsScreen.kt:63` | لا توجد إشعارات | `R.string.notifications_no_notifications` |
| `NotificationsScreen.kt:63` | ستظهر هنا تحديثات طلباتك والفرص الجديدة المناسبة لك. | `R.string.notifications_updates_about_applications_new` |

## Lena — screens 20–26

| File : line | Text now | Use |
|---|---|---|
| `PortfolioScreen.kt:36` | مشروع هوية بصرية 1 | `R.string.portfolio_brand_identity_project_1` |
| `PortfolioScreen.kt:37` | مشروع هوية بصرية 2 | `R.string.portfolio_brand_identity_project_2` |
| `PortfolioScreen.kt:38` | مشروع هوية بصرية 3 | `R.string.portfolio_brand_identity_project_3` |
| `PortfolioScreen.kt:50` | معرض الأعمال | `R.string.portfolio_portfolio` |
| `PortfolioScreen.kt:61` | + إضافة | `R.string.portfolio_add` |
| `PortfolioScreen.kt:75` | اعرض أفضل مشاريعك حتى تتمكن الجهات من تقييم خبرتك. | `R.string.portfolio_show_best_projects_so` |
| `PortfolioScreen.kt:112` | إضافة عمل جديد | `R.string.portfolio_add_new_work` |
| `PortfolioScreen.kt:119` | اسم المشروع | `R.string.portfolio_project_name` |
| `PortfolioScreen.kt:120` | اكتب اسم المشروع | `R.string.portfolio_enter_project_name` |
| `PortfolioScreen.kt:137` | إضافة | `R.string.portfolio_add_2` |
| `PortfolioScreen.kt:148` | إلغاء | `R.string.portfolio_cancel` |
| `BookingScreen.kt:56` | محادثة داخل التطبيق | `R.string.booking_app_chat` |
| `BookingScreen.kt:64` | محادثة داخل التطبيق | `R.string.booking_app_chat` |
| `BookingScreen.kt:65` | مكالمة هاتفية | `R.string.booking_phone_call` |
| `BookingScreen.kt:66` | البريد الإلكتروني | `R.string.booking_email` |
| `BookingScreen.kt:81` | تفاصيل طلب الخدمة | `R.string.booking_service_request_details` |
| `BookingScreen.kt:117` | مقدم الخدمة | `R.string.booking_service_provider` |
| `BookingScreen.kt:148` | ما الذي تحتاجه؟ | `R.string.booking_what_do_need` |
| `BookingScreen.kt:160` | اشرح تفاصيل طلبك والنتيجة المطلوبة... | `R.string.booking_describe_request_result_want` |
| `BookingScreen.kt:186` | موعد التسليم المفضل | `R.string.booking_preferred_delivery_date` |
| `BookingScreen.kt:238` | اختيار التاريخ | `R.string.booking_choose_date` |
| `BookingScreen.kt:257` | طريقة التواصل | `R.string.booking_contact_method` |
| `BookingScreen.kt:295` | طريقة التواصل | `R.string.booking_contact_method` |
| `BookingScreen.kt:343` | لن يتم تحويل المبلغ لمقدم الخدمة إلا بعد تأكيد إتمام الطلب. | `R.string.booking_amount_only_transferred_provider` |
| `BookingScreen.kt:375` | متابعة إلى الدفع | `R.string.booking_continue_payment` |
| `CheckoutScreen.kt:46` | بطاقة مدى | `R.string.checkout_mada_card` |
| `CheckoutScreen.kt:47` | بطاقة ائتمانية | `R.string.checkout_credit_card` |
| `CheckoutScreen.kt:49` | تحويل بنكي | `R.string.checkout_bank_transfer` |
| `CheckoutScreen.kt:69` | مراجعة ودفع | `R.string.checkout_review_pay` |
| `CheckoutScreen.kt:120` | الخدمة المختارة | `R.string.checkout_selected_service` |
| `CheckoutScreen.kt:150` | طريقة الدفع | `R.string.checkout_payment_method` |
| `CheckoutScreen.kt:158` | تغيير | `R.string.checkout_change` |
| `CheckoutScreen.kt:196` | بطاقة مدى | **logic** — keep |
| `CheckoutScreen.kt:196` | مدى | `R.string.checkout_mada` |
| `CheckoutScreen.kt:197` | بطاقة ائتمانية | **logic** — keep |
| `CheckoutScreen.kt:199` | بنك | `R.string.checkout_bank` |
| `CheckoutScreen.kt:220` | بطاقة مدى | **logic** — keep |
| `CheckoutScreen.kt:221` | تنتهي بـ 4242 | `R.string.checkout_ending_4242` |
| `CheckoutScreen.kt:223` | طريقة الدفع المختارة | `R.string.checkout_selected_payment_method` |
| `CheckoutScreen.kt:231` | مختارة | `R.string.checkout_selected` |
| `CheckoutScreen.kt:251` | ملخص الدفع | `R.string.checkout_payment_summary` |
| `CheckoutScreen.kt:258` | سعر الخدمة | `R.string.checkout_service_price` |
| `CheckoutScreen.kt:263` | رسوم المنصة | `R.string.checkout_platform_fee` |
| `CheckoutScreen.kt:268` | ضريبة القيمة المضافة | `R.string.checkout_vat` |
| `CheckoutScreen.kt:282` | الإجمالي | `R.string.checkout_total` |
| `CheckoutScreen.kt:290` | $total ر.س | `R.string.checkout_sar` + `total` |
| `CheckoutScreen.kt:313` | في نموذج الدفع، يحتفظ BizConnect بالمبلغ حتى اكتمال الخدمة. | `R.string.checkout_payment_model_bizconnect_holds` |
| `CheckoutScreen.kt:338` | دفع وتأكيد الطلب | `R.string.checkout_pay_confirm_order` |
| `CheckoutScreen.kt:356` | اختيار طريقة الدفع | `R.string.checkout_choose_payment_method` |
| `CheckoutScreen.kt:400` | إغلاق | `R.string.checkout_close` |
| `CheckoutScreen.kt:428` | $value ر.س | `R.string.checkout_sar` + `value` |
| `ProviderDetailsScreen.kt:47` | ساعة | `R.string.provider_details_hour` |
| `ProviderDetailsScreen.kt:142` | توثيق تجريبي | `R.string.provider_details_test_verification` |
| `ProviderDetailsScreen.kt:176` | ${p.rating} (${p.reviewCount} تقييمًا) | `R.string.provider_details_reviews` + `p.rating, p.reviewCount` |
| `ProviderDetailsScreen.kt:203` | ${p.experienceYears}+ سنوات | `R.string.provider_details_years` + `p.experienceYears` |
| `ProviderDetailsScreen.kt:204` | الخبرة | `R.string.provider_details_experience` |
| `ProviderDetailsScreen.kt:209` | إكمال الطلبات | `R.string.provider_details_orders_completed` |
| `ProviderDetailsScreen.kt:214` | سرعة الرد | `R.string.provider_details_response_time` |
| `ProviderDetailsScreen.kt:245` | مقدم الخدمة | `R.string.provider_details_service_provider` |
| `ProviderDetailsScreen.kt:262` | عن مقدم الخدمة | `R.string.provider_details_about_provider` |
| `ProviderDetailsScreen.kt:281` | الباقة الأساسية | `R.string.provider_details_basic_package` |
| `ProviderDetailsScreen.kt:320` | تسليم خلال ${p.basicPackage.deliveryDays} أيام | `R.string.provider_details_delivery_days` + `p.basicPackage.deliveryDays` |
| `ProviderDetailsScreen.kt:327` | ${p.basicPackage.price} ر.س | `R.string.provider_details_sar` + `p.basicPackage.price` |
| `ProviderDetailsScreen.kt:372` | التقييمات | `R.string.provider_details_reviews_2` |
| `ProviderDetailsScreen.kt:379` | عرض الكل | `R.string.provider_details_view_all` |
| `ProviderDetailsScreen.kt:458` | احجز الخدمة الآن | `R.string.provider_details_book_service_now` |
| `SeekerHomeScreen.kt:37` | التصميم | `R.string.seeker_home_design` |
| `SeekerHomeScreen.kt:38` | التقنية | `R.string.seeker_home_tech` |
| `SeekerHomeScreen.kt:39` | التصوير | `R.string.seeker_home_photography` |
| `SeekerHomeScreen.kt:40` | التسويق | `R.string.seeker_home_marketing` |
| `SeekerHomeScreen.kt:65` | مرحبًا بك | `R.string.seeker_home_welcome` |
| `SeekerHomeScreen.kt:73` | محمد العتيبي | `R.string.seeker_home_mohammed_alotaibi` |
| `SeekerHomeScreen.kt:97` | الإشعارات | `R.string.seeker_home_notifications` |
| `SeekerHomeScreen.kt:117` | خدمات موثوقة عند الطلب | `R.string.seeker_home_trusted_services_demand` |
| `SeekerHomeScreen.kt:125` | ابحث عن المحترف المناسب وأنجز ما تحتاجه | `R.string.seeker_home_find_right_professional_get` |
| `SeekerHomeScreen.kt:147` | استكشف مقدمي الخدمات | `R.string.seeker_home_explore_service_providers` |
| `SeekerHomeScreen.kt:176` | البحث | `R.string.seeker_home_search` |
| `SeekerHomeScreen.kt:183` | ابحث عن خدمة أو مقدم خدمة | `R.string.seeker_home_search_service_or_provider` |
| `SeekerHomeScreen.kt:192` | ماذا تحتاج؟ | `R.string.seeker_home_what_do_need` |
| `SeekerHomeScreen.kt:253` | مقدمو خدمات موصى بهم | `R.string.seeker_home_recommended_service_providers` |
| `SeekerHomeScreen.kt:260` | عرض الكل | `R.string.seeker_home_view_all` |
| `ServiceProvidersScreen.kt:86` | مقدمو الخدمات | `R.string.service_providers_service_providers` |
| `ServiceProvidersScreen.kt:95` | اختر محترفًا موثوقًا لإنجاز طلبك | `R.string.service_providers_choose_trusted_professional_request` |
| `ServiceProvidersScreen.kt:119` | ابحث عن خدمة أو مهارة | `R.string.service_providers_search_service_or_skill` |
| `ServiceProvidersScreen.kt:127` | البحث | `R.string.service_providers_search` |
| `ServiceProvidersScreen.kt:160` | الفلترة | `R.string.service_providers_filter` |
| `ServiceProvidersScreen.kt:252` | إعادة المحاولة | `R.string.service_providers_try_again` |
| `ServiceProvidersScreen.kt:264` | لا يوجد مزودون مطابقون لبحثك. | `R.string.service_providers_no_providers_match_search` |
| `ServiceProvidersScreen.kt:306` | فلترة الخدمات | `R.string.service_providers_filter_services` |
| `ServiceProvidersScreen.kt:352` | إغلاق | `R.string.service_providers_close` |
| `ServiceProvidersViewModel.kt:21` | الكل | `R.string.service_providers_all` |
| `ServiceProvidersViewModel.kt:62` | الكل | **logic** — keep |
| `ServiceProvidersViewModel.kt:67` | حدث خطأ | `R.string.service_providers_something_went_wrong` |
| `ChangePasswordScreen.kt:57` | تغيير كلمة المرور | `R.string.change_password_change_password` |
| `ChangePasswordScreen.kt:96` | حماية حسابك | `R.string.change_password_protect_account` |
| `ChangePasswordScreen.kt:105` | استخدم كلمة مرور قوية لا تقل عن 8 أحرف وتحتوي على رقم ورمز. | `R.string.change_password_use_strong_password_at` |
| `ChangePasswordScreen.kt:115` | كلمة المرور الحالية | `R.string.change_password_current_password` |
| `ChangePasswordScreen.kt:116` | أدخل كلمة المرور الحالية | `R.string.change_password_enter_current_password` |
| `ChangePasswordScreen.kt:127` | كلمة المرور الجديدة | `R.string.change_password_new_password` |
| `ChangePasswordScreen.kt:128` | 8 أحرف على الأقل | `R.string.change_password_at_least_8_characters` |
| `ChangePasswordScreen.kt:139` | تأكيد كلمة المرور الجديدة | `R.string.change_password_confirm_new_password` |
| `ChangePasswordScreen.kt:140` | أعد إدخال كلمة المرور | `R.string.change_password_enter_password` |
| `ChangePasswordScreen.kt:156` | ✓  8 أحرف أو أكثر | `R.string.change_password_8_characters_or_more` |
| `ChangePasswordScreen.kt:165` | ✓  رقم ورمز خاص | `R.string.change_password_number_symbol` |
| `ChangePasswordScreen.kt:178` | كلمتا المرور غير متطابقتين | `R.string.change_password_passwords_don_match` |
| `ChangePasswordScreen.kt:188` | تم التحقق من كلمة المرور الجديدة | `R.string.change_password_new_password_verified` |
| `ChangePasswordScreen.kt:214` | حفظ كلمة المرور الجديدة | `R.string.change_password_save_new_password` |

## Maha — screens 27–32

| File : line | Text now | Use |
|---|---|---|
| `MyOrdersScreen.kt:49` | طلباتي | `R.string.my_orders_my_applications` |
| `MyOrdersScreen.kt:55` | تابع الخدمات التي حجزتها وحالة الدفع | `R.string.my_orders_follow_services_booked_their` |
| `MyOrdersScreen.kt:64` | لا توجد طلبات هنا. | `R.string.my_orders_no_orders_here` |
| `MyOrdersScreen.kt:100` | مقدم الخدمة | `R.string.my_orders_service_provider` |
| `MyOrdersScreen.kt:148` | الدفع: | `R.string.my_orders_payment` |
| `MyOrdersScreen.kt:154` | مكتمل | `R.string.my_orders_paid` |
| `MyOrdersScreen.kt:154` | غير مدفوع | `R.string.my_orders_unpaid` |
| `MyOrdersScreen.kt:161` | ${o.price} ر.س | `R.string.my_orders_sar` + `o.price` |
| `MyOrdersScreen.kt:170` | تفاصيل الطلب | `R.string.my_orders_order_details` |
| `OrderDetailsScreen.kt:73` | تفاصيل الطلب | `R.string.order_details_order_details` |
| `OrderDetailsScreen.kt:102` | مقدم الخدمة | `R.string.order_details_service_provider` |
| `OrderDetailsScreen.kt:113` | طلب #${order.code} | `R.string.order_details_order` + `order.code` |
| `OrderDetailsScreen.kt:148` | قيمة الطلب | `R.string.order_details_order_amount` |
| `OrderDetailsScreen.kt:156` | ${order.price} ر.س | `R.string.order_details_sar` + `order.price` |
| `OrderDetailsScreen.kt:164` | موعد التسليم | `R.string.order_details_delivery_date` |
| `OrderDetailsScreen.kt:184` | حالة الطلب | `R.string.order_details_order_status` |
| `OrderDetailsScreen.kt:194` | تم استلام الطلب | `R.string.order_details_order_received` |
| `OrderDetailsScreen.kt:195` | تم تسجيل طلب الخدمة | `R.string.order_details_service_request_was_registered` |
| `OrderDetailsScreen.kt:202` | تم تأكيد الدفع | `R.string.order_details_payment_confirmed` |
| `OrderDetailsScreen.kt:204` | بانتظار الدفع | `R.string.order_details_waiting_payment` |
| `OrderDetailsScreen.kt:206` | تم الدفع بنجاح | `R.string.order_details_paid_successfully` |
| `OrderDetailsScreen.kt:208` | لم يتم تأكيد الدفع | `R.string.order_details_payment_not_confirmed` |
| `OrderDetailsScreen.kt:214` | قيد التنفيذ | `R.string.order_details_progress` |
| `OrderDetailsScreen.kt:216` | بدأ مقدم الخدمة تنفيذ طلبك | `R.string.order_details_provider_has_started_working` |
| `OrderDetailsScreen.kt:218` | بانتظار بدء التنفيذ | `R.string.order_details_waiting_start` |
| `OrderDetailsScreen.kt:224` | التسليم والمراجعة | `R.string.order_details_delivery_review` |
| `OrderDetailsScreen.kt:225` | الموعد المتوقع: ${order.deliveryDate} | `R.string.order_details_expected` + `order.deliveryDate` |
| `OrderDetailsScreen.kt:249` | مراسلة مقدم الخدمة | `R.string.order_details_message_provider` |
| `OrderDetailsScreen.kt:264` | التقييم بعد التسليم | `R.string.order_details_rate_after_delivery` |
| `OrderDetailsScreen.kt:272` | يمكنك تقييم الخدمة بعد تسليم الطلب. | `R.string.order_details_can_rate_service_after` |
| `OrderDetailsScreen.kt:284` | مراسلة مقدم الخدمة | `R.string.order_details_message_provider` |
| `OrderDetailsScreen.kt:287` | خاصية المراسلة ستتوفر في المرحلة القادمة. | `R.string.order_details_messaging_will_available_next` |
| `OrderDetailsScreen.kt:293` | حسنًا | `R.string.order_details_ok` |
| `OrderDetailsScreen.kt:337` | تم | `R.string.order_details_done` |
| `RequestConfirmedScreen.kt:57` | تم الدفع وتأكيد الطلب | `R.string.request_confirmed_payment_done_order_confirmed` |
| `RequestConfirmedScreen.kt:64` | تم إرسال تفاصيل طلبك إلى ${p.name}. يمكنك متابعة التنفيذ … | `R.string.request_confirmed_order_details_were_sent` + `p.name` |
| `RequestConfirmedScreen.kt:79` | رقم العملية #PAY-2048 | `R.string.request_confirmed_transaction_no_pay_2048` |
| `RequestConfirmedScreen.kt:90` | المبلغ المدفوع | `R.string.request_confirmed_amount_paid` |
| `RequestConfirmedScreen.kt:95` | $total ر.س | `R.string.request_confirmed_sar` + `total` |
| `RequestConfirmedScreen.kt:111` | حالة الطلب | `R.string.request_confirmed_order_status` |
| `RequestConfirmedScreen.kt:116` | بانتظار بدء التنفيذ | `R.string.request_confirmed_waiting_start` |
| `RequestConfirmedScreen.kt:126` | متابعة طلباتي | `R.string.request_confirmed_track_my_applications` |
| `RequestConfirmedScreen.kt:132` | العودة للرئيسية | `R.string.request_confirmed_back_home` |
| `ReviewsScreen.kt:53` | التقييمات والمراجعات | `R.string.reviews_ratings_reviews` |
| `ReviewsScreen.kt:124` | ${p.reviewCount} تقييمًا موثقًا | `R.string.reviews_verified_reviews` + `p.reviewCount` |
| `ReviewsScreen.kt:146` | أضف تقييمك | `R.string.reviews_add_review` |
| `ReviewsScreen.kt:167` | $i نجوم | `R.string.reviews_stars` + `i` |
| `ReviewsScreen.kt:179` | اكتب تجربتك مع مقدم الخدمة... | `R.string.reviews_write_about_experience_provider` |
| `ReviewsScreen.kt:186` | نشر التقييم | `R.string.reviews_post_review` |
| `ReviewsScreen.kt:192` | أنت | `R.string.reviews_text` |
| `ReviewsScreen.kt:195` | الآن | `R.string.reviews_now` |
| `ReviewsScreen.kt:208` | آراء العملاء | `R.string.reviews_customer_reviews` |
| `SavedProvidersScreen.kt:31` | مقدمو الخدمة المحفوظون | `R.string.saved_providers_saved_service_providers` |
| `SavedProvidersScreen.kt:38` | لا يوجد مقدمو خدمة محفوظون. | `R.string.saved_providers_no_saved_service_providers` |
| `SeekerProfileScreen.kt:37` | محمد العتيبي | `R.string.seeker_profile_mohammed_alotaibi` |
| `SeekerProfileScreen.kt:38` | الدمام، السعودية | `R.string.seeker_profile_dammam_saudi_arabia` |
| `SeekerProfileScreen.kt:68` | حساب طالب الخدمة | `R.string.seeker_profile_service_seeker_account` |
| `SeekerProfileScreen.kt:85` | تعديل | `R.string.seeker_profile_edit` |
| `SeekerProfileScreen.kt:119` | الحساب الشخصي | `R.string.seeker_profile_personal_account` |
| `SeekerProfileScreen.kt:128` | حساب فردي | `R.string.seeker_profile_individual_account` |
| `SeekerProfileScreen.kt:153` | طلباتي | `R.string.seeker_profile_my_applications` |
| `SeekerProfileScreen.kt:159` | مقدمو الخدمة المحفوظون | `R.string.seeker_profile_saved_service_providers` |
| `SeekerProfileScreen.kt:165` | طرق الدفع | `R.string.seeker_profile_payment_methods` |
| `SeekerProfileScreen.kt:166` | طرق الدفع | `R.string.seeker_profile_payment_methods` |
| `SeekerProfileScreen.kt:171` | العناوين | `R.string.seeker_profile_addresses` |
| `SeekerProfileScreen.kt:172` | العناوين | `R.string.seeker_profile_addresses` |
| `SeekerProfileScreen.kt:177` | تغيير كلمة المرور | `R.string.seeker_profile_change_password` |
| `SeekerProfileScreen.kt:183` | تسجيل الخروج | `R.string.seeker_profile_log_out` |
| `SeekerProfileScreen.kt:196` | تعديل الملف الشخصي | `R.string.seeker_profile_edit_profile` |
| `SeekerProfileScreen.kt:204` | الاسم | `R.string.seeker_profile_name` |
| `SeekerProfileScreen.kt:211` | المدينة | `R.string.seeker_profile_city` |
| `SeekerProfileScreen.kt:226` | حفظ | `R.string.seeker_profile_save` |
| `SeekerProfileScreen.kt:231` | إلغاء | `R.string.seeker_profile_cancel` |
| `SeekerProfileScreen.kt:243` | العناوين | **logic** — keep |
| `SeekerProfileScreen.kt:244` | لا توجد طرق دفع محفوظة. | `R.string.seeker_profile_no_saved_payment_methods` |
| `SeekerProfileScreen.kt:249` | إغلاق | `R.string.seeker_profile_close` |

## Haiat — screens 33–38

| File : line | Text now | Use |
|---|---|---|
| `CandidateProfileScreen.kt:101` | $amount ر.س | `R.string.candidate_profile_sar` + `amount` |
| `CandidateProfileScreen.kt:106` | يوم واحد | `R.string.candidate_profile_1_day` |
| `CandidateProfileScreen.kt:107` | يومان | `R.string.candidate_profile_2_days` |
| `CandidateProfileScreen.kt:108` | ${it.durationDays} أيام | `R.string.candidate_profile_days` + `it.durationDays` |
| `CandidateProfileScreen.kt:109` | ${it.durationDays} يومًا | `R.string.candidate_profile_days_2` + `it.durationDays` |
| `CandidateProfileScreen.kt:145` | تعذّر حفظ حالة الطلب. يُرجى المحاولة مرة أخرى. | `R.string.candidate_profile_couldn_save_application_status` |
| `CandidateProfileScreen.kt:157` | ملف المتقدم | `R.string.candidate_profile_applicant_profile` |
| `CandidateProfileScreen.kt:189` | ${candidate.title} • ${candidate.experienceYears} سنوات خبرة | `R.string.candidate_profile_years_experience` + `candidate.title, candidate.experienceYears` |
| `CandidateProfileScreen.kt:197` | تمت الدعوة لمقابلة | **logic** — keep |
| `CandidateProfileScreen.kt:197` | تمت الدعوة لمقابلة | `R.string.candidate_profile_invited_interview` |
| `CandidateProfileScreen.kt:198` | مرفوض | **logic** — keep |
| `CandidateProfileScreen.kt:198` | مرفوض | `R.string.candidate_profile_rejected` |
| `CandidateProfileScreen.kt:230` | نبذة مهنية | `R.string.candidate_profile_professional_summary` |
| `CandidateProfileScreen.kt:242` | ملخص التقديم | `R.string.candidate_profile_application_summary` |
| `CandidateProfileScreen.kt:255` | العرض المالي | `R.string.candidate_profile_price_offer` |
| `CandidateProfileScreen.kt:266` | مدة التنفيذ | `R.string.candidate_profile_delivery_time` |
| `CandidateProfileScreen.kt:274` | المهارات والخبرة | `R.string.candidate_profile_skills_experience` |
| `CandidateProfileScreen.kt:282` | تصميم الهوية | `R.string.candidate_profile_brand_identity_design` |
| `CandidateProfileScreen.kt:300` | رسالة المتقدم | `R.string.candidate_profile_applicant_message` |
| `CandidateProfileScreen.kt:321` | تمت الدعوة لمقابلة | **logic** — keep |
| `CandidateProfileScreen.kt:322` | تمت الدعوة للمقابلة | `R.string.candidate_profile_invited_interview_2` |
| `CandidateProfileScreen.kt:324` | دعوة لمقابلة | `R.string.candidate_profile_invite_interview` |
| `CandidateProfileScreen.kt:328` | تمت الدعوة لمقابلة | `R.string.candidate_profile_invited_interview` |
| `CandidateProfileScreen.kt:329` | تمت دعوة ${candidate.name} للمقابلة. | `R.string.candidate_profile_was_invited_interview` + `candidate.name` |
| `CandidateProfileScreen.kt:332` | تمت الدعوة لمقابلة | **logic** — keep |
| `CandidateProfileScreen.kt:337` | مرفوض | **logic** — keep |
| `CandidateProfileScreen.kt:337` | تم الرفض | `R.string.candidate_profile_rejected_2` |
| `CandidateProfileScreen.kt:337` | رفض | `R.string.candidate_profile_reject` |
| `CandidateProfileScreen.kt:339` | مرفوض | **logic** — keep |
| `CandidateProfileScreen.kt:355` | تأكيد رفض الطلب | `R.string.candidate_profile_confirm_rejection` |
| `CandidateProfileScreen.kt:356` | هل تريد رفض طلب ${candidate.name}؟ | `R.string.candidate_profile_do_want_reject_application` + `candidate.name` |
| `CandidateProfileScreen.kt:362` | مرفوض | `R.string.candidate_profile_rejected` |
| `CandidateProfileScreen.kt:363` | تم رفض طلب ${candidate.name}. | `R.string.candidate_profile_application_was_rejected` + `candidate.name` |
| `CandidateProfileScreen.kt:369` | جارٍ الحفظ… | `R.string.candidate_profile_saving` |
| `CandidateProfileScreen.kt:369` | تأكيد الرفض | `R.string.candidate_profile_confirm_rejection_2` |
| `CandidateProfileScreen.kt:380` | إلغاء | `R.string.candidate_profile_cancel` |
| `CandidateRow.kt:43` | قيد المراجعة | `R.string.candidate_row_under_review` |
| `CandidateRow.kt:74` | ${c.title} • ${c.experienceYears} سنوات خبرة | `R.string.candidate_row_years_experience` + `c.title, c.experienceYears` |
| `CandidateRow.kt:82` | الفرصة: $opportunityTitle | `R.string.candidate_row_opportunity` + `opportunityTitle` |
| `CandidateRow.kt:90` | تمت الدعوة لمقابلة | **logic** — keep |
| `CandidateRow.kt:90` | تمت الدعوة | `R.string.candidate_row_invited` |
| `CandidateRow.kt:91` | مرفوض | **logic** — keep |
| `CandidateRow.kt:91` | مرفوض | `R.string.candidate_row_rejected` |
| `CandidateRow.kt:109` | مراجعة الملفات | `R.string.candidate_row_review_files` |
| `CandidateRow.kt:116` | قيد المراجعة | **logic** — keep |
| `CandidateRow.kt:126` | دعوة لمقابلة | `R.string.candidate_row_invite_interview` |
| `CandidateRow.kt:142` | رفض | `R.string.candidate_row_reject` |
| `CandidatesScreen.kt:91` | تعذّر حفظ حالة الطلب. يُرجى المحاولة مرة أخرى. | `R.string.candidates_couldn_save_application_status` |
| `CandidatesScreen.kt:105` | المتقدمون لفرصة: $it | `R.string.candidates_applicants` + `it` |
| `CandidatesScreen.kt:106` | جميع المتقدمين على فرصك | `R.string.candidates_all_applicants_opportunities` |
| `CandidatesScreen.kt:106` | المتقدمون لهذه الفرصة | `R.string.candidates_applicants_opportunity` |
| `CandidatesScreen.kt:124` | المتقدمون | `R.string.candidates_applicants_2` |
| `CandidatesScreen.kt:134` | المتقدمون | `R.string.candidates_applicants_2` |
| `CandidatesScreen.kt:148` | ابحث في المتقدمين | `R.string.candidates_search_applicants` |
| `CandidatesScreen.kt:151` | بحث | `R.string.candidates_search` |
| `CandidatesScreen.kt:200` | لا توجد نتائج مطابقة للبحث. | `R.string.candidates_no_results_match_search` |
| `CandidatesScreen.kt:202` | لا يوجد متقدمون على هذه الفرصة حتى الآن. | `R.string.candidates_no_applicants_opportunity_yet` |
| `CandidatesScreen.kt:203` | لا يوجد متقدمون حتى الآن. | `R.string.candidates_no_applicants_yet` |
| `CandidatesScreen.kt:222` | تمت الدعوة لمقابلة | `R.string.candidates_invited_interview` |
| `CandidatesScreen.kt:223` | تمت دعوة ${candidate.name} للمقابلة. | `R.string.candidates_was_invited_interview` + `candidate.name` |
| `CandidatesScreen.kt:240` | المتقدم | `R.string.candidates_applicant` |
| `CandidatesScreen.kt:248` | تأكيد رفض الطلب | `R.string.candidates_confirm_rejection` |
| `CandidatesScreen.kt:249` | هل تريد رفض طلب $candidateName؟ | `R.string.candidates_do_want_reject_application` + `candidateName` |
| `CandidatesScreen.kt:256` | مرفوض | `R.string.candidates_rejected` |
| `CandidatesScreen.kt:257` | تم رفض طلب $candidateName. | `R.string.candidates_application_was_rejected` + `candidateName` |
| `CandidatesScreen.kt:263` | جارٍ الحفظ… | `R.string.candidates_saving` |
| `CandidatesScreen.kt:263` | تأكيد الرفض | `R.string.candidates_confirm_rejection_2` |
| `CandidatesScreen.kt:274` | إلغاء | `R.string.candidates_cancel` |
| `CompanyDashboardScreen.kt:61` | نشطة | **logic** — keep |
| `CompanyDashboardScreen.kt:67` | تمت الدعوة لمقابلة | **logic** — keep |
| `CompanyDashboardScreen.kt:92` | الإشعارات | `R.string.company_dashboard_notifications` |
| `CompanyDashboardScreen.kt:102` | لوحة الشركة | `R.string.company_dashboard_company_dashboard` |
| `CompanyDashboardScreen.kt:107` | مرحبًا، ${profile.name} | `R.string.company_dashboard_hello` + `profile.name` |
| `CompanyDashboardScreen.kt:119` | إدارة الفرص والمتقدمين من مكان واحد | `R.string.company_dashboard_manage_opportunities_applicants_one` |
| `CompanyDashboardScreen.kt:130` | الفرص النشطة | `R.string.company_dashboard_active_opportunities` |
| `CompanyDashboardScreen.kt:133` | إجمالي طلبات التقديم | `R.string.company_dashboard_total_applications` |
| `CompanyDashboardScreen.kt:138` | دعوات المقابلة | `R.string.company_dashboard_interview_invitations` |
| `CompanyDashboardScreen.kt:153` | ابحث عن الموهبة المناسبة لمشروعك القادم | `R.string.company_dashboard_find_right_talent_next` |
| `CompanyDashboardScreen.kt:166` | + نشر فرصة جديدة | `R.string.company_dashboard_post_new_opportunity` |
| `CompanyDashboardScreen.kt:170` | طلبات التقديم | `R.string.company_dashboard_applications` |
| `CompanyDashboardScreen.kt:170` | عرض الكل | `R.string.company_dashboard_view_all` |
| `CompanyDashboardScreen.kt:187` | الفرص النشطة | `R.string.company_dashboard_active_opportunities` |
| `CompanyDashboardScreen.kt:187` | إدارة الفرص | `R.string.company_dashboard_manage_opportunities` |
| `CompanyDashboardScreen.kt:196` | نشطة | `R.string.company_dashboard_active` |
| `CompanyDashboardScreen.kt:206` | أُنشئت ${opportunity.postedAgo} | `R.string.company_dashboard_created` + `opportunity.postedAgo` |
| `CompanyDashboardScreen.kt:231` | عرض المتقدمين | `R.string.company_dashboard_view_applicants` |
| `CompanyDashboardScreen.kt:248` | $applicantCount متقدمًا | `R.string.company_dashboard_applicants` + `applicantCount` |
| `CompanyOpportunitiesScreen.kt:94` | نشطة | **logic** — keep |
| `CompanyOpportunitiesScreen.kt:95` | مسودة | **logic** — keep |
| `CompanyOpportunitiesScreen.kt:96` | مغلقة | **logic** — keep |
| `CompanyOpportunitiesScreen.kt:110` | إغلاق الفرصة | `R.string.company_opportunities_close_opportunity` |
| `CompanyOpportunitiesScreen.kt:114` | هل تريد إغلاق فرصة «${opportunity.title}»؟ ستظل طلبات الت… | `R.string.company_opportunities_close_opportunity_applications_will` + `opportunity.title` |
| `CompanyOpportunitiesScreen.kt:135` | تعذّر الإغلاق. يُرجى التحقق من أن الفرصة ما زالت نشطة. | `R.string.company_opportunities_couldn_close_please_check` |
| `CompanyOpportunitiesScreen.kt:138` | تعذّر حفظ التغيير. يُرجى المحاولة مرة أخرى. | `R.string.company_opportunities_couldn_save_change_please` |
| `CompanyOpportunitiesScreen.kt:145` | جارٍ الإغلاق… | `R.string.company_opportunities_closing` |
| `CompanyOpportunitiesScreen.kt:145` | تأكيد الإغلاق | `R.string.company_opportunities_confirm_closing` |
| `CompanyOpportunitiesScreen.kt:153` | إلغاء | `R.string.company_opportunities_cancel` |
| `CompanyOpportunitiesScreen.kt:174` | نشر فرصة جديدة | `R.string.company_opportunities_post_new_opportunity` |
| `CompanyOpportunitiesScreen.kt:184` | فرصي المنشورة | `R.string.company_opportunities_my_posted_opportunities` |
| `CompanyOpportunitiesScreen.kt:189` | إدارة الفرص ومتابعة أدائها | `R.string.company_opportunities_manage_opportunities_track_their` |
| `CompanyOpportunitiesScreen.kt:197` | البحث عن فرصة | `R.string.company_opportunities_search_opportunities` |
| `CompanyOpportunitiesScreen.kt:200` | ابحث بعنوان الفرصة | `R.string.company_opportunities_search_by_opportunity_title` |
| `CompanyOpportunitiesScreen.kt:209` | الكل | `R.string.company_opportunities_all` |
| `CompanyOpportunitiesScreen.kt:210` | الفرص النشطة | `R.string.company_opportunities_active_opportunities` |
| `CompanyOpportunitiesScreen.kt:211` | مسودة | `R.string.company_opportunities_draft` |
| `CompanyOpportunitiesScreen.kt:212` | مغلقة | `R.string.company_opportunities_closed` |
| `CompanyOpportunitiesScreen.kt:217` | لا توجد فرص مطابقة للبحث. | `R.string.company_opportunities_no_opportunities_match_search` |
| `CompanyOpportunitiesScreen.kt:225` | نشطة | **logic** — keep |
| `CompanyOpportunitiesScreen.kt:226` | مسودة | **logic** — keep |
| `CompanyOpportunitiesScreen.kt:245` | أُنشئت ${opportunity.postedAgo} | `R.string.company_opportunities_created` + `opportunity.postedAgo` |
| `CompanyOpportunitiesScreen.kt:274` | عرض المتقدمين | `R.string.company_opportunities_view_applicants` |
| `CompanyOpportunitiesScreen.kt:292` | $applicantCount متقدمًا | `R.string.company_opportunities_applicants` + `applicantCount` |
| `CompanyOpportunitiesScreen.kt:299` | نشطة | **logic** — keep |
| `CompanyOpportunitiesScreen.kt:307` | إغلاق الفرصة | `R.string.company_opportunities_close_opportunity` |
| `CompanyOpportunitiesScreen.kt:309` | مسودة | **logic** — keep |
| `CompanyOpportunitiesScreen.kt:316` | تعديل المسودة | `R.string.company_opportunities_edit_draft` |
| `CompanyOpportunitiesScreen.kt:325` | يلزم إدخال عنوان الفرصة ووصفها قبل النشر. | `R.string.company_opportunities_enter_opportunity_title_description` |
| `CompanyOpportunitiesScreen.kt:349` | تعذّر نشر المسودة. ربما نُشرت أو حُذفت. | `R.string.company_opportunities_couldn_publish_draft_may` |
| `CompanyOpportunitiesScreen.kt:351` | يلزم إدخال عنوان الفرصة ووصفها قبل النشر. | `R.string.company_opportunities_enter_opportunity_title_description` |
| `CompanyOpportunitiesScreen.kt:353` | تاريخ إغلاق التقديم مضى. يُرجى تعديل التاريخ قبل نشر المس… | `R.string.company_opportunities_application_deadline_has_passed` |
| `CompanyOpportunitiesScreen.kt:355` | تعذّر نشر المسودة. يُرجى المحاولة مرة أخرى. | `R.string.company_opportunities_couldn_publish_draft_please` |
| `CompanyOpportunitiesScreen.kt:363` | تعذّر حفظ التغيير. يُرجى المحاولة مرة أخرى. | `R.string.company_opportunities_couldn_save_change_please` |
| `CompanyOpportunitiesScreen.kt:372` | نشر المسودة | `R.string.company_opportunities_publish_draft` |
| `CompanyOpportunitiesScreen.kt:379` | حذف المسودة | `R.string.company_opportunities_delete_draft` |
| `CompanyOpportunitiesScreen.kt:387` | حذف المسودة | `R.string.company_opportunities_delete_draft` |
| `CompanyOpportunitiesScreen.kt:389` | هل تريد حذف مسودة «${opportunity.title}»؟ لا يمكن التراجع… | `R.string.company_opportunities_delete_draft_can_undone` + `opportunity.title` |
| `CompanyOpportunitiesScreen.kt:403` | تعذّر حذف المسودة. | `R.string.company_opportunities_couldn_delete_draft` |
| `CompanyOpportunitiesScreen.kt:410` | تعذّر حذف المسودة. يُرجى المحاولة مرة أخرى. | `R.string.company_opportunities_couldn_delete_draft_please` |
| `CompanyOpportunitiesScreen.kt:420` | تأكيد الحذف | `R.string.company_opportunities_confirm_deletion` |
| `CompanyOpportunitiesScreen.kt:430` | إلغاء | `R.string.company_opportunities_cancel` |
| `CompanyProfileScreen.kt:100` | رِواء للعطور | `R.string.company_profile_rawaa_perfumes` |
| `CompanyProfileScreen.kt:100` | مالك الحساب والرئيس التنفيذي | `R.string.company_profile_account_owner_ceo` |
| `CompanyProfileScreen.kt:100` | نشط | `R.string.company_profile_active` |
| `CompanyProfileScreen.kt:101` | سارة العتيبي | `R.string.company_profile_sara_alotaibi` |
| `CompanyProfileScreen.kt:101` | مديرة التوظيف والموارد البشرية | `R.string.company_profile_recruitment_hr_manager` |
| `CompanyProfileScreen.kt:101` | نشط | `R.string.company_profile_active` |
| `CompanyProfileScreen.kt:102` | أحمد السالم | `R.string.company_profile_ahmed_alsalem` |
| `CompanyProfileScreen.kt:102` | متابع المشاريع والعمليات | `R.string.company_profile_projects_operations_follow_up` |
| `CompanyProfileScreen.kt:102` | نشط | `R.string.company_profile_active` |
| `CompanyProfileScreen.kt:133` | تعديل | `R.string.company_profile_edit` |
| `CompanyProfileScreen.kt:144` | ملف الشركة | `R.string.company_profile_company_profile` |
| `CompanyProfileScreen.kt:178` | تعديل بيانات الشركة | `R.string.company_profile_edit_company_details` |
| `CompanyProfileScreen.kt:184` | اسم الشركة | `R.string.company_profile_company_name` |
| `CompanyProfileScreen.kt:185` | وصف/مجال الشركة | `R.string.company_profile_company_description_field` |
| `CompanyProfileScreen.kt:186` | الموقع | `R.string.company_profile_location` |
| `CompanyProfileScreen.kt:187` | عن الشركة | `R.string.company_profile_about_company` |
| `CompanyProfileScreen.kt:193` | حفظ التغييرات | `R.string.company_profile_save_changes` |
| `CompanyProfileScreen.kt:202` | إلغاء | `R.string.company_profile_cancel` |
| `CompanyProfileScreen.kt:234` | مسودة | **logic** — keep |
| `CompanyProfileScreen.kt:237` | فرصة | `R.string.company_profile_opportunities` |
| `CompanyProfileScreen.kt:238` | التقييم | `R.string.company_profile_rating` |
| `CompanyProfileScreen.kt:245` | عن الشركة | `R.string.company_profile_about_company` |
| `CompanyProfileScreen.kt:256` | بيانات الشركة | `R.string.company_profile_company_details` |
| `CompanyProfileScreen.kt:262` | أعضاء الفريق | `R.string.company_profile_team_members` |
| `CompanyProfileScreen.kt:268` | إعدادات الإشعارات | `R.string.company_profile_notification_settings` |
| `CompanyProfileScreen.kt:280` | المساعدة والدعم | `R.string.company_profile_help_support` |
| `CompanyProfileScreen.kt:284` | تغيير كلمة المرور | `R.string.company_profile_change_password` |
| `CompanyProfileScreen.kt:285` | تسجيل الخروج | `R.string.company_profile_log_out` |
| `CompanyProfileScreen.kt:294` | أعضاء الفريق | `R.string.company_profile_team_members` |
| `CompanyProfileScreen.kt:333` | إغلاق | `R.string.company_profile_close` |
| `CompanyProfileScreen.kt:344` | إعدادات الإشعارات | `R.string.company_profile_notification_settings` |
| `CompanyProfileScreen.kt:357` | إشعارات المتقدمين الجدد | `R.string.company_profile_new_applicant_notifications` |
| `CompanyProfileScreen.kt:358` | تنبيه عند تقديم مرشح جديد | `R.string.company_profile_alert_when_new_candidate` |
| `CompanyProfileScreen.kt:366` | تذكيرات المقابلات | `R.string.company_profile_interview_reminders` |
| `CompanyProfileScreen.kt:367` | تنبيهات بمواعيد المقابلات القادمة | `R.string.company_profile_alerts_upcoming_interviews` |
| `CompanyProfileScreen.kt:375` | الملخص عبر البريد الإلكتروني | `R.string.company_profile_email_summary` |
| `CompanyProfileScreen.kt:376` | إرسال تقرير أسبوعي بالفرص والطلبات | `R.string.company_profile_send_weekly_report_opportunities` |
| `CompanyProfileScreen.kt:384` | التحديثات والتوصيات | `R.string.company_profile_updates_tips` |
| `CompanyProfileScreen.kt:385` | نصائح لتحسين أداء الفرص المنشورة | `R.string.company_profile_tips_improve_posted_opportunities` |
| `CompanyProfileScreen.kt:400` | تم حفظ تفضيلات الإشعارات بنجاح! | `R.string.company_profile_notification_preferences_saved` |
| `CompanyProfileScreen.kt:404` | حفظ التغييرات | `R.string.company_profile_save_changes` |
| `CompanyProfileScreen.kt:409` | إلغاء | `R.string.company_profile_cancel` |
| `CompanyProfileScreen.kt:420` | المساعدة والدعم | `R.string.company_profile_help_support` |
| `CompanyProfileScreen.kt:433` | نشر فرصة أو حفظ مسودة | `R.string.company_profile_post_opportunity_or_save` |
| `CompanyProfileScreen.kt:434` | يمكن إضافة فرصة من تبويب «الفرص». بعد تعبئة البيانات، يمك… | `R.string.company_profile_can_add_opportunity_from` |
| `CompanyProfileScreen.kt:440` | عرض طلبات التقديم | `R.string.company_profile_view_applications` |
| `CompanyProfileScreen.kt:441` | يمكن فتح الطلبات من زر «عرض المتقدمين» في بطاقة الفرصة، ث… | `R.string.company_profile_open_applications_from_view` |
| `CompanyProfileScreen.kt:447` | تعديل بيانات الشركة | `R.string.company_profile_edit_company_details` |
| `CompanyProfileScreen.kt:448` | يمكن تعديل البيانات من زر «تعديل» في ملف الشركة، ثم حفظها… | `R.string.company_profile_can_edit_details_edit` |
| `CompanyProfileScreen.kt:454` | إغلاق | `R.string.company_profile_close` |
| `PostOpportunityScreen.kt:77` | تعذّر فتح المسودة. ربما نُشرت أو حُذفت. | `R.string.post_opportunity_couldn_open_draft_may` |
| `PostOpportunityScreen.kt:80` | تعذّر تحميل المسودة. يُرجى المحاولة مرة أخرى. | `R.string.post_opportunity_couldn_load_draft_please` |
| `PostOpportunityScreen.kt:87` | تعديل المسودة | `R.string.post_opportunity_edit_draft` |
| `PostOpportunityScreen.kt:90` | جارٍ تحميل المسودة… | `R.string.post_opportunity_loading_draft` |
| `PostOpportunityScreen.kt:121` | ${formatter.format(it.budgetMin)} - ${formatter.format(it… | `R.string.post_opportunity_sar` + `formatter.format(it.budgetMin), formatter.format(it.budgetMax)` |
| `PostOpportunityScreen.kt:135` | التصميم | `R.string.post_opportunity_design` |
| `PostOpportunityScreen.kt:141` | حضوري | `R.string.post_opportunity_site` |
| `PostOpportunityScreen.kt:142` | هجين | `R.string.post_opportunity_hybrid` |
| `PostOpportunityScreen.kt:143` | عن بُعد | `R.string.post_opportunity_remote` |
| `PostOpportunityScreen.kt:147` | 2,000 - 5,000 ر.س | `R.string.post_opportunity_sar_2_000_5` |
| `PostOpportunityScreen.kt:158` | يرجى كتابة عنوان الفرصة. | `R.string.post_opportunity_please_enter_opportunity_title` |
| `PostOpportunityScreen.kt:160` | يرجى كتابة وصف الفرصة قبل النشر. | `R.string.post_opportunity_please_write_opportunity_description` |
| `PostOpportunityScreen.kt:170` | يرجى إدخال تاريخ الإغلاق بهذا الشكل: \u20662026-12-15\u2069 | `R.string.post_opportunity_please_enter_closing_date` |
| `PostOpportunityScreen.kt:175` | تاريخ إغلاق التقديم المدخل مضى. يرجى اختيار تاريخ صالح. | `R.string.post_opportunity_application_deadline_entered_has` |
| `PostOpportunityScreen.kt:192` |  ر.س | `R.string.post_opportunity_sar_2` |
| `PostOpportunityScreen.kt:219` | حضوري | **logic** — keep |
| `PostOpportunityScreen.kt:220` | هجين | **logic** — keep |
| `PostOpportunityScreen.kt:243` | تعذّر حفظ التعديلات. ربما نُشرت المسودة أو حُذفت. | `R.string.post_opportunity_couldn_save_changes_draft` |
| `PostOpportunityScreen.kt:245` | تعذّر حفظ الفرصة. يُرجى المحاولة مرة أخرى. | `R.string.post_opportunity_couldn_save_opportunity_please` |
| `PostOpportunityScreen.kt:252` | تم حفظ تعديلات المسودة. | `R.string.post_opportunity_draft_changes_saved` |
| `PostOpportunityScreen.kt:254` | تم حفظ الفرصة كمسودة. | `R.string.post_opportunity_opportunity_saved_as_draft` |
| `PostOpportunityScreen.kt:262` | تعذّر حفظ الفرصة. يُرجى المحاولة مرة أخرى. | `R.string.post_opportunity_couldn_save_opportunity_please` |
| `PostOpportunityScreen.kt:271` | تعديل المسودة | `R.string.post_opportunity_edit_draft` |
| `PostOpportunityScreen.kt:271` | نشر فرصة | `R.string.post_opportunity_post_opportunity` |
| `PostOpportunityScreen.kt:277` | عنوان الفرصة | `R.string.post_opportunity_opportunity_title` |
| `PostOpportunityScreen.kt:283` | مثال: تصميم هوية بصرية | `R.string.post_opportunity_e_g_brand_identity` |
| `PostOpportunityScreen.kt:287` | مجال الفرصة | `R.string.post_opportunity_opportunity_field` |
| `PostOpportunityScreen.kt:294` | وصف الفرصة | `R.string.post_opportunity_opportunity_description` |
| `PostOpportunityScreen.kt:300` | اشرح نطاق العمل والنتائج المطلوبة... | `R.string.post_opportunity_explain_scope_work_expected` |
| `PostOpportunityScreen.kt:305` | المتطلبات | `R.string.post_opportunity_requirements` |
| `PostOpportunityScreen.kt:308` | المهارات والخبرة المطلوبة... | `R.string.post_opportunity_required_skills_experience` |
| `PostOpportunityScreen.kt:314` | نطاق الميزانية | `R.string.post_opportunity_budget_range` |
| `PostOpportunityScreen.kt:317` | 1,000 - 2,000 ر.س | `R.string.post_opportunity_sar_1_000_2` |
| `PostOpportunityScreen.kt:318` | 2,000 - 5,000 ر.س | `R.string.post_opportunity_sar_2_000_5` |
| `PostOpportunityScreen.kt:319` | 5,000 - 10,000 ر.س | `R.string.post_opportunity_sar_5_000_10` |
| `PostOpportunityScreen.kt:326` | طريقة العمل | `R.string.post_opportunity_work_mode` |
| `PostOpportunityScreen.kt:328` | عن بُعد | `R.string.post_opportunity_remote` |
| `PostOpportunityScreen.kt:328` | حضوري | `R.string.post_opportunity_site` |
| `PostOpportunityScreen.kt:328` | هجين | `R.string.post_opportunity_hybrid` |
| `PostOpportunityScreen.kt:335` | تاريخ إغلاق التقديم | `R.string.post_opportunity_application_deadline` |
| `PostOpportunityScreen.kt:357` | جارٍ الحفظ… | `R.string.post_opportunity_saving` |
| `PostOpportunityScreen.kt:357` | حفظ التعديلات | `R.string.post_opportunity_save_changes` |
| `PostOpportunityScreen.kt:364` | جارٍ النشر… | `R.string.post_opportunity_publishing` |
| `PostOpportunityScreen.kt:364` | نشر الفرصة | `R.string.post_opportunity_publish_opportunity` |
| `PostOpportunityScreen.kt:371` | جارٍ الحفظ… | `R.string.post_opportunity_saving` |
| `PostOpportunityScreen.kt:371` | حفظ كمسودة | `R.string.post_opportunity_save_as_draft` |
