// Shared file · Owner: Almaha Alwadie (ask her before changing)
package com.bizconnect.data.local

/**
 * Demo content written into Room the first time the app opens (see DatabaseSeeder).
 * It is the same content the screens showed from SampleData, so the app looks the same,
 * but now it is real data that can be added to, changed and deleted, and it survives a restart.
 *
 * Id plan (kept fixed so screens, CompanyDataStore and SampleData agree):
 *  users 1–4 companies · 10–17 providers · 30–33 seekers
 *  providers 1–3 offer service packages (Seeker screens) · 4–7 are candidates (Company screens)
 *  provider 8 = سامي الحربي, the demo Service Provider account
 */
internal class SeedData(private val now: Long) {

    private fun hoursAgo(h: Long) = now - h * HOUR
    private fun daysAgo(d: Long) = now - d * DAY
    private fun daysFromNow(d: Long) = now + d * DAY

    private val demoHash = PasswordHasher.hash(DemoAccounts.PASSWORD)

    private fun user(id: Long, name: String, email: String, type: String, city: String, phone: String? = null) =
        UserEntity(id = id, fullName = name, email = email, passwordHash = demoHash, accountType = type,
            phone = phone, city = city, createdAt = daysAgo(60))

    val users = listOf(
        user(1, "رِواء للعطور", DemoAccounts.COMPANY_EMAIL, "COMPANY", "الخبر"),
        user(2, "متجر نَسج", "info@nasj.sa", "COMPANY", "الدمام"),
        user(3, "نواة الرقمية", "hello@nawah.sa", "COMPANY", "الرياض"),
        user(4, "مدار للتقنية", "jobs@madar.sa", "COMPANY", "الرياض"),
        user(10, "نورة السالم", "noura@bizconnect.sa", "PROVIDER", "الخبر"),
        user(11, "أحمد الزهراني", "ahmed@bizconnect.sa", "PROVIDER", "الرياض"),
        user(12, "سارة الدوسري", "sara.d@bizconnect.sa", "PROVIDER", "الدمام"),
        user(13, "سارة العتيبي", "sara.o@bizconnect.sa", "PROVIDER", "الخبر"),
        user(14, "ريم القحطاني", "reem.q@bizconnect.sa", "PROVIDER", "الرياض"),
        user(15, "ناصر الشهري", "nasser@bizconnect.sa", "PROVIDER", "الدمام"),
        user(16, "ليان محمد", "layan@bizconnect.sa", "PROVIDER", "الرياض"),
        user(17, "سامي الحربي", DemoAccounts.PROVIDER_EMAIL, "PROVIDER", "الدمام", "0550000017"),
        user(30, "محمد العتيبي", DemoAccounts.SEEKER_EMAIL, "SEEKER", "الدمام", "0550000030"),
        user(31, "ريم الحربي", "reem.h@bizconnect.sa", "SEEKER", "الخبر"),
        user(32, "عبدالله السالم", "abdullah@bizconnect.sa", "SEEKER", "الرياض"),
        user(33, "نوف القحطاني", "nouf@bizconnect.sa", "SEEKER", "الدمام")
    )

    val companies = listOf(
        CompanyEntity(1, 1, "رِواء للعطور", "الخبر، السعودية",
            "شركة ناشئة تقدم حلولًا رقمية للمنشآت الصغيرة والمتوسطة، وتتعاون مع المستقلين في التصميم والتطوير.", null, 4.8),
        CompanyEntity(2, 2, "متجر نَسج", "الدمام", "متجر أزياء محلي يبيع عبر الإنترنت.", null, 4.6),
        CompanyEntity(3, 3, "نواة الرقمية", "الرياض", "وكالة تسويق رقمي للعلامات الناشئة.", null, 4.7),
        CompanyEntity(4, 4, "مدار للتقنية", "الرياض", "شركة برمجيات تبني متاجر وتطبيقات.", null, 4.5)
    )

    val skills = listOf(
        SkillEntity(1, "التصميم الجرافيكي", "التصميم"),
        SkillEntity(2, "تصميم UI/UX", "التصميم"),
        SkillEntity(3, "التصوير", "التصوير"),
        SkillEntity(4, "التسويق الرقمي", "التسويق"),
        SkillEntity(5, "كتابة المحتوى", "التسويق"),
        SkillEntity(6, "تطوير الويب", "التقنية"),
        SkillEntity(7, "إدارة المشاريع", "الأعمال"),
        SkillEntity(8, "تحليل البيانات", "التقنية"),
        SkillEntity(9, "المحاسبة", "الأعمال"),
        SkillEntity(10, "خدمة العملاء", "الأعمال")
    )

    val providers = listOf(
        ServiceProviderEntity(1, 10, "تصميم هويات بصرية",
            "متخصصة في تقديم حلول احترافية للأفراد والمشاريع، مع اهتمام بالتفاصيل والتواصل الواضح والتسليم في الموعد.",
            "الخبر", 4, 450.0, 4.9, 124, 96, "design", true),
        ServiceProviderEntity(2, 11, "تطوير متاجر إلكترونية", "أبني متاجر إلكترونية سريعة وسهلة الإدارة.",
            "الرياض", 6, 900.0, 4.8, 89, 94, "desk", true),
        ServiceProviderEntity(3, 12, "تصوير منتجات", "تصوير منتجات بخلفيات احترافية وتحرير كامل.",
            "الدمام", 3, 380.0, 4.8, 76, 92, "product", true),
        ServiceProviderEntity(4, 13, "مصممة هويات",
            "خبرة في بناء الهويات البصرية للمتاجر المحلية والعلامات الناشئة، مع سجل قوي في التسليم والالتزام.",
            "الخبر", 4, 500.0, 4.9, 40, 95, "brand", false),
        ServiceProviderEntity(5, 14, "مصممة جرافيك", "تصميم مطبوعات وهويات لعلامات تجارية محلية.",
            "الرياض", 3, 400.0, 4.7, 28, 93, "design", false),
        ServiceProviderEntity(6, 15, "مصمم UI/UX", "تصميم تجارب استخدام لتطبيقات الجوال.",
            "الدمام", 5, 700.0, 4.8, 35, 94, "desk", false),
        ServiceProviderEntity(7, 16, "مصممة علامات", "تصميم شعارات وأدلة هوية.",
            "الرياض", 2, 300.0, 4.6, 12, 90, "brand", false),
        ServiceProviderEntity(8, 17, "مصمم هويات بصرية",
            "مصمم هويات بصرية أساعد المتاجر الناشئة على الظهور بشكل احترافي، من الشعار حتى التغليف.",
            "الدمام", 5, 400.0, 4.9, 18, 100, "brand", true)
    )

    val providerSkills = listOf(
        1L to 1L, 2L to 6L, 2L to 8L, 3L to 3L, 4L to 1L, 4L to 2L, 5L to 1L, 5L to 5L,
        6L to 2L, 6L to 6L, 7L to 1L, 8L to 1L, 8L to 2L, 8L to 3L, 8L to 5L
    ).map { (provider, skill) -> ProviderSkillCrossRef(provider, skill) }

    val portfolio = listOf(
        PortfolioItemEntity(1, 8, "هوية مقهى بن", "brand", daysAgo(40)),
        PortfolioItemEntity(2, 8, "تصميم تطبيق توصيل", "design", daysAgo(30)),
        PortfolioItemEntity(3, 8, "تغليف منتج عناية", "product", daysAgo(20)),
        PortfolioItemEntity(4, 8, "مساحة عمل نواة", "desk", daysAgo(10)),
        PortfolioItemEntity(5, 1, "هوية متجر ورد", "design", daysAgo(25)),
        PortfolioItemEntity(6, 3, "تصوير مجموعة عطور", "product", daysAgo(15))
    )

    private val basicInclusions = listOf("جلسة لفهم المتطلبات", "تنفيذ الخدمة كاملة", "تعديلان بعد التسليم")

    val packages = listOf(
        ServicePackageEntity(1, 1, "تصميم هويات بصرية", 450.0, 5, basicInclusions),
        ServicePackageEntity(2, 1, "هوية بصرية متكاملة", 1200.0, 10, basicInclusions + "دليل استخدام الهوية"),
        ServicePackageEntity(3, 2, "متجر إلكتروني أساسي", 900.0, 10, basicInclusions),
        ServicePackageEntity(4, 3, "تصوير 10 منتجات", 380.0, 3, basicInclusions)
    )

    val opportunities = listOf(
        OpportunityEntity(1, 1, "تصميم هوية بصرية لمتجر عطور", "التصميم",
            "نبحث عن محترف لتطوير هوية بصرية متكاملة تعكس طابع العلامة الفاخر والبسيط. يشمل المشروع الشعار، لوحة الألوان، الخطوط، ونماذج تطبيقية للاستخدام الرقمي والمطبوع.",
            "خبرة لا تقل عن سنتين في تصميم الهويات\nإجادة Illustrator و Photoshop\nملف أعمال يوضح مشاريع مشابهة\nالالتزام بموعد التسليم والتواصل المستمر",
            listOf("التصميم الجرافيكي", "تصميم UI/UX", "كتابة المحتوى", "إدارة المشاريع"),
            "REMOTE", "الخبر", 2500.0, 3500.0, daysFromNow(30), "ACTIVE", hoursAgo(2)),
        OpportunityEntity(2, 2, "تصوير منتجات لمجموعة شتوية", "التصوير",
            "تصوير 30 قطعة من المجموعة الشتوية بخلفية بيضاء وصور لايف ستايل.",
            "كاميرا احترافية وإضاءة\nتحرير الصور خلال 5 أيام",
            listOf("التصوير", "التسويق الرقمي"),
            "ONSITE", "الدمام", 1800.0, 1800.0, daysFromNow(20), "ACTIVE", hoursAgo(5)),
        OpportunityEntity(3, 3, "إدارة حملة إطلاق على منصات التواصل", "التسويق",
            "تخطيط وإدارة حملة إطلاق تطبيق لمدة شهر.",
            "خبرة في الحملات المدفوعة\nتقارير أسبوعية",
            listOf("التسويق الرقمي", "كتابة المحتوى"),
            "HYBRID", "الرياض", 4000.0, 4000.0, daysFromNow(25), "ACTIVE", daysAgo(1)),
        OpportunityEntity(4, 4, "تطوير واجهة متجر إلكتروني", "التقنية",
            "تطوير واجهة متجر متجاوبة وربطها بلوحة التحكم.",
            "React أو Vue\nتجربة مستخدم ممتازة",
            listOf("تطوير الويب", "تصميم UI/UX"),
            "ONSITE", "الرياض", 6000.0, 6000.0, daysFromNow(35), "ACTIVE", daysAgo(2)),
        OpportunityEntity(5, 1, "تصوير منتجات لمجموعة عطور الشتاء", "التصوير",
            "تصوير 20 منتجًا من مجموعة العطور الجديدة بخلفيات فاخرة.",
            "خبرة في تصوير المنتجات\nتسليم الصور خلال أسبوع",
            listOf("التصوير"),
            "ONSITE", "الخبر", 2000.0, 2500.0, daysFromNow(15), "ACTIVE", daysAgo(3)),
        OpportunityEntity(6, 1, "إدارة حملة إطلاق عطر جديد", "التسويق",
            "تخطيط حملة إطلاق على منصات التواصل لمدة أسبوعين.",
            "خبرة في الحملات المدفوعة",
            listOf("التسويق الرقمي", "كتابة المحتوى"),
            "HYBRID", "الخبر", 3000.0, 4000.0, daysFromNow(40), "DRAFT", daysAgo(1)),
        OpportunityEntity(7, 1, "تصميم عبوات هدايا رمضان", "التصميم",
            "تصميم ثلاث عبوات هدايا بطابع رمضاني.",
            "خبرة في تصميم التغليف",
            listOf("التصميم الجرافيكي"),
            "REMOTE", "الخبر", 1500.0, 2000.0, daysAgo(5), "CLOSED", daysAgo(30))
    )

    val applications = listOf(
        // Applicants on رِواء للعطور's opportunities (Company screens)
        ApplicationEntity(101, 1, 4, "اطلعت على مشروعكم وأرى أن خبرتي في هويات المتاجر تناسبه.", 2800.0, 7, 96, "UNDER_REVIEW", hoursAgo(1)),
        ApplicationEntity(102, 1, 5, "خبرة في المطبوعات والهويات لعلامات محلية.", 3000.0, 5, 91, "UNDER_REVIEW", hoursAgo(3)),
        ApplicationEntity(103, 1, 6, "أصمم واجهات وهويات رقمية متناسقة.", 3500.0, 10, 87, "UNDER_REVIEW", hoursAgo(6)),
        ApplicationEntity(104, 1, 8, "صممت هويات لمتاجر عطور ومقاهٍ، وأرفقت أقرب أعمالي.", 3200.0, 14, 85, "UNDER_REVIEW", daysAgo(1)),
        ApplicationEntity(105, 5, 7, "تصوير منتجات احترافي بإضاءة استوديو.", 2200.0, 4, 84, "UNDER_REVIEW", daysAgo(2)),
        ApplicationEntity(106, 5, 4, "أصور المنتجات وأعدل الصور بنفسي.", 2400.0, 5, 90, "INTERVIEW", daysAgo(2)),
        ApplicationEntity(107, 7, 5, "صممت عبوات لمواسم سابقة.", 1800.0, 6, 88, "ACCEPTED", daysAgo(20)),
        // Other applications of the demo provider سامي الحربي (My Applications)
        ApplicationEntity(108, 3, 8, "أكتب محتوى الحملات وأصمم موادها.", 4000.0, 30, 63, "INTERVIEW", daysAgo(1)),
        ApplicationEntity(109, 4, 8, "أصمم الواجهة وأسلمها جاهزة للتطوير.", 6000.0, 21, 46, "ACCEPTED", daysAgo(2))
    )

    val savedOpportunities = listOf(SavedOpportunityCrossRef(DemoAccounts.PROVIDER_USER_ID, 2, hoursAgo(4)))

    val savedProviders = listOf(
        SavedProviderCrossRef(DemoAccounts.SEEKER_USER_ID, 1, daysAgo(3)),
        SavedProviderCrossRef(DemoAccounts.SEEKER_USER_ID, 2, daysAgo(5))
    )

    private fun total(packagePrice: Int) = com.bizconnect.domain.usecase.PriceCalculator.quote(packagePrice).total.toDouble()

    val requests = listOf(
        // Orders of the demo seeker محمد العتيبي (My Orders: BC-2048 and BC-1975)
        ProjectRequestEntity(2048, DemoAccounts.SEEKER_USER_ID, 1, 1, "هوية بصرية لمقهى صغير: شعار وألوان وبطاقة عمل.",
            daysFromNow(5), "CHAT", total(450), "CARD", "PAID", "IN_PROGRESS", daysAgo(2)),
        ProjectRequestEntity(1975, DemoAccounts.SEEKER_USER_ID, 2, 3, "متجر إلكتروني لبيع العطور مع بوابة دفع.",
            daysAgo(10), "CALL", total(900), "CARD", "PAID", "COMPLETED", daysAgo(20)),
        // Completed orders of other seekers (each review belongs to one completed order)
        ProjectRequestEntity(1801, 31, 1, 1, "شعار لمتجر حلويات.", daysAgo(14), "CHAT", total(450), "CARD", "PAID", "COMPLETED", daysAgo(20)),
        ProjectRequestEntity(1802, 32, 1, 2, "هوية كاملة لشركة استشارات.", daysAgo(30), "CALL", total(1200), "APPLE_PAY", "PAID", "COMPLETED", daysAgo(45)),
        ProjectRequestEntity(1803, 33, 3, 4, "تصوير 10 منتجات عناية.", daysAgo(7), "CHAT", total(380), "CARD", "PAID", "COMPLETED", daysAgo(12)),
        ProjectRequestEntity(1804, 31, 2, 3, "متجر لبيع الإكسسوارات.", daysAgo(25), "CHAT", total(900), "CARD", "PAID", "COMPLETED", daysAgo(40))
    )

    val reviews = listOf(
        ReviewEntity(1, 1801, 31, 1, 5, "فهمت الاحتياج سريعًا وكانت النتيجة دقيقة وجميلة.", daysAgo(14)),
        ReviewEntity(2, 1802, 32, 1, 4, "تجربة ممتازة، والتعديلات نُفذت بسرعة.", daysAgo(30)),
        ReviewEntity(3, 1803, 33, 3, 5, "صور نظيفة وتسليم قبل الموعد.", daysAgo(7)),
        ReviewEntity(4, 1804, 31, 2, 5, "تواصل احترافي وتسليم منظم قبل الموعد.", daysAgo(25))
    )

    val notifications = listOf(
        NotificationEntity(1, DemoAccounts.PROVIDER_USER_ID, "APPLICATION", "تم قبول طلبك", "تهانينا! قبلت مدار للتقنية طلبك.", 109, false, now - 5 * MINUTE),
        NotificationEntity(2, DemoAccounts.PROVIDER_USER_ID, "MATCH", "فرصة جديدة تناسبك", "فرصة تصوير منتجات في الخبر بنسبة توافق 85%.", 5, false, hoursAgo(1)),
        NotificationEntity(3, DemoAccounts.PROVIDER_USER_ID, "INTERVIEW", "دعوة لمقابلة", "أرسلت نواة الرقمية موعدًا مقترحًا.", 108, true, daysAgo(1)),
        NotificationEntity(4, DemoAccounts.SEEKER_USER_ID, "ORDER", "طلبك قيد التنفيذ", "بدأت نورة السالم العمل على طلب BC-2048.", 2048, false, hoursAgo(3)),
        NotificationEntity(5, DemoAccounts.SEEKER_USER_ID, "ORDER", "تم تسليم طلبك", "سلّم أحمد الزهراني طلب BC-1975، قيّم تجربتك.", 1975, true, daysAgo(10)),
        NotificationEntity(6, DemoAccounts.COMPANY_USER_ID, "APPLICATION", "متقدم جديد", "تقدم سامي الحربي على فرصة تصميم هوية بصرية لمتجر عطور.", 104, false, daysAgo(1))
    )

    companion object {
        const val MINUTE = 60_000L
        const val HOUR = 60 * MINUTE
        const val DAY = 24 * HOUR
    }
}
