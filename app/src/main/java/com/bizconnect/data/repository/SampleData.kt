// Shared file · Owner: Almaha Alwadie (ask her before changing)
package com.bizconnect.data.repository

import com.bizconnect.domain.model.AppNotification
import com.bizconnect.domain.model.ApplicationStatus
import com.bizconnect.domain.model.Candidate
import com.bizconnect.domain.model.JobApplication
import com.bizconnect.domain.model.NotificationType
import com.bizconnect.domain.model.Opportunity
import com.bizconnect.domain.model.Order
import com.bizconnect.domain.model.RequestStatus
import com.bizconnect.domain.model.Review
import com.bizconnect.domain.model.ServicePackage
import com.bizconnect.domain.model.ServiceProvider

/**
 * Demo data copied from the Figma prototype. The same content is now in Room (data/local/SeedData.kt),
 * with the same ids. Screens still use this object until each one reads its ViewModel instead;
 * then this file can be deleted. Candidate ids = service_provider ids 4–8 in Room.
 */
object SampleData {

    val skills = listOf(
        "التصميم الجرافيكي", "تصميم UI/UX", "التصوير", "التسويق الرقمي", "كتابة المحتوى",
        "تطوير الويب", "إدارة المشاريع", "تحليل البيانات", "المحاسبة", "خدمة العملاء"
    )

    val categories = listOf("الكل", "التصميم", "التقنية", "التسويق", "التصوير")
    val cities = listOf("الدمام", "الرياض", "جدة", "الخبر")

    val opportunities = listOf(
        Opportunity(
            id = 1, title = "تصميم هوية بصرية لمتجر عطور", organization = "رِواء للعطور", category = "التصميم",
            matchPercent = 94, budget = "2,500 - 3,500 ر.س", place = "عن بُعد", postedAgo = "منذ ساعتين", deadline = "18 أكتوبر",
            tags = listOf("تصميم هوية", "Illustrator", "Branding"),
            description = "نبحث عن محترف لتطوير هوية بصرية متكاملة تعكس طابع العلامة الفاخر والبسيط. يشمل المشروع الشعار، لوحة الألوان، الخطوط، ونماذج تطبيقية للاستخدام الرقمي والمطبوع.",
            requirements = listOf("خبرة لا تقل عن سنتين في تصميم الهويات", "إجادة Illustrator و Photoshop", "ملف أعمال يوضح مشاريع مشابهة", "الالتزام بموعد التسليم والتواصل المستمر")
        ),
        Opportunity(
            id = 2, title = "تصوير منتجات لمجموعة شتوية", organization = "متجر نَسج", category = "التصوير",
            matchPercent = 88, budget = "1,800 ر.س", place = "الدمام", postedAgo = "منذ 5 ساعات", deadline = "22 أكتوبر",
            tags = listOf("تصوير منتجات", "تحرير صور"),
            description = "تصوير 30 قطعة من المجموعة الشتوية بخلفية بيضاء وصور لايف ستايل.",
            requirements = listOf("كاميرا احترافية وإضاءة", "تحرير الصور خلال 5 أيام")
        ),
        Opportunity(
            id = 3, title = "إدارة حملة إطلاق على منصات التواصل", organization = "نواة الرقمية", category = "التسويق",
            matchPercent = 81, budget = "4,000 ر.س", place = "هجين", postedAgo = "أمس", deadline = "30 أكتوبر",
            tags = listOf("تسويق رقمي", "محتوى"),
            description = "تخطيط وإدارة حملة إطلاق تطبيق لمدة شهر.",
            requirements = listOf("خبرة في الحملات المدفوعة", "تقارير أسبوعية")
        ),
        Opportunity(
            id = 4, title = "تطوير واجهة متجر إلكتروني", organization = "مدار للتقنية", category = "التقنية",
            matchPercent = 76, budget = "6,000 ر.س", place = "الرياض", postedAgo = "منذ يومين", deadline = "5 نوفمبر",
            tags = listOf("تطوير ويب", "UI"),
            description = "تطوير واجهة متجر متجاوبة وربطها بلوحة التحكم.",
            requirements = listOf("React أو Vue", "تجربة مستخدم ممتازة")
        )
    )

    private val basicPackage = ServicePackage(
        title = "تصميم هويات بصرية", price = 450, deliveryDays = 5,
        inclusions = listOf("جلسة لفهم المتطلبات", "تنفيذ الخدمة كاملة", "تعديلان بعد التسليم")
    )

    val providers = listOf(
        ServiceProvider(1, "نورة السالم", "تصميم هويات بصرية", "التصميم", 4.9, 124, 450, "الخبر", "design", 4, 96,
            "متخصصة في تقديم حلول احترافية للأفراد والمشاريع، مع اهتمام بالتفاصيل والتواصل الواضح والتسليم في الموعد.", basicPackage),
        ServiceProvider(2, "أحمد الزهراني", "تطوير متاجر إلكترونية", "التقنية", 4.8, 89, 900, "الرياض", "desk", 6, 94,
            "أبني متاجر إلكترونية سريعة وسهلة الإدارة.", basicPackage.copy(title = "متجر إلكتروني أساسي", price = 900, deliveryDays = 10)),
        ServiceProvider(3, "سارة الدوسري", "تصوير منتجات", "التصوير", 4.8, 76, 380, "الدمام", "product", 3, 92,
            "تصوير منتجات بخلفيات احترافية وتحرير كامل.", basicPackage.copy(title = "تصوير 10 منتجات", price = 380, deliveryDays = 3))
    )

    val reviews = listOf(
        Review("محمد العتيبي", 5, "تواصل احترافي وتسليم منظم قبل الموعد.", "منذ أسبوعين"),
        Review("ريم الحربي", 5, "فهمت الاحتياج سريعًا وكانت النتيجة دقيقة وجميلة.", "منذ أسبوعين"),
        Review("عبدالله السالم", 4, "تجربة ممتازة، والتعديلات نُفذت بسرعة.", "منذ شهر")
    )

    val applications = listOf(
        JobApplication(opportunities[0], ApplicationStatus.UNDER_REVIEW, "اليوم"),
        JobApplication(opportunities[2], ApplicationStatus.INTERVIEW, "اليوم"),
        JobApplication(opportunities[3], ApplicationStatus.ACCEPTED, "اليوم")
    )

    val orders = listOf(
        Order("BC-2048", "تصميم هويات بصرية", "نورة السالم", RequestStatus.IN_PROGRESS, paid = true, price = 450, deliveryDate = "18 أكتوبر"),
        Order("BC-1975", "تطوير متاجر إلكترونية", "أحمد الزهراني", RequestStatus.COMPLETED, paid = true, price = 900, deliveryDate = "2 أكتوبر")
    )

    val candidates = listOf(
        Candidate(4, "سارة العتيبي", "مصممة هويات", 4, 96, "خبرة في بناء الهويات البصرية للمتاجر المحلية والعلامات الناشئة، مع سجل قوي في التسليم والالتزام."),
        Candidate(5, "ريم القحطاني", "مصممة جرافيك", 3, 91, "تصميم مطبوعات وهويات لعلامات تجارية محلية."),
        Candidate(6, "ناصر الشهري", "مصمم UI/UX", 5, 87, "تصميم تجارب استخدام لتطبيقات الجوال."),
        Candidate(7, "ليان محمد", "مصممة علامات", 2, 84, "تصميم شعارات وأدلة هوية."),
        Candidate(8, "سامي الحربي", "مصمم هويات بصرية", 5, 85, "مصمم هويات بصرية أساعد المتاجر الناشئة على الظهور بشكل احترافي، من الشعار حتى التغليف.")
    )

    val notifications = listOf(
        AppNotification("تم قبول طلبك", "تهانينا! قبلت مدار للتقنية طلبك.", "منذ 5 دقائق", NotificationType.APPLICATION),
        AppNotification("فرصة جديدة تناسبك", "فرصة تصميم هوية بنسبة توافق 94%.", "منذ ساعة", NotificationType.MATCH),
        AppNotification("دعوة لمقابلة", "أرسلت نواة الرقمية موعدًا مقترحًا.", "أمس", NotificationType.INTERVIEW)
    )

    fun opportunity(id: Long): Opportunity = opportunities.firstOrNull { it.id == id } ?: opportunities.first()
    fun provider(id: Long): ServiceProvider = providers.firstOrNull { it.id == id } ?: providers.first()
    fun candidate(id: Long): Candidate = candidates.firstOrNull { it.id == id } ?: candidates.first()
}
