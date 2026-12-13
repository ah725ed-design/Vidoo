package com.vidoo.tv.util

import androidx.compose.runtime.staticCompositionLocalOf

data class AppStrings(
    // معلومات التطبيق
    val appName: String,
    val appDescription: String,
    val versionLabel: String,
    val contactLabel: String,
    val contactWhatsAppSubtitle: String,

    // التنقل
    val navVideos: String,
    val navFolders: String,
    val navPlaylists: String,
    val navSettings: String,

    // شاشة الفيديوهات
    val searchVideosPlaceholder: String,
    val sortVideos: String,
    val toggleView: String,
    val folderPrefix: String,
    val noVideosFound: String,
    val noVideosFoundDesc: String,
    val noMatchingVideos: String,
    val noMatchingVideosDesc: String,
    val videoCountSingle: String,
    val videoCountPlural: String,
    val refreshVideos: String,

    // قائمة خيارات الفيديو
    val playVideo: String,
    val addToPlaylist: String,
    val videoDetails: String,

    // شاشة المجلدات
    val videoFoldersTitle: String,
    val foldersFoundCount: String,
    val noFoldersFound: String,

    // قوائم التشغيل
    val playlistsTitle: String,
    val createPlaylist: String,
    val newPlaylistTitle: String,
    val playlistNamePrompt: String,
    val playlistNameHint: String,
    val playlistNameEmptyError: String,
    val noPlaylistsYet: String,
    val noPlaylistsYetDesc: String,
    val playAll: String,
    val deletePlaylist: String,
    val deletePlaylistItem: String,
    val customPlaylistSubtitle: String,
    val emptyPlaylistDesc: String,

    // الحوارات والإجراءات
    val create: String,
    val cancel: String,
    val close: String,
    val clear: String,

    // تفاصيل الفيديو
    val detailsTitle: String,
    val fileNameLabel: String,
    val folderLabel: String,
    val durationLabel: String,
    val fileSizeLabel: String,
    val resolutionLabel: String,
    val mimeTypeLabel: String,

    // ترتيب الفيديوهات
    val sortDialogTitle: String,
    val sortNewest: String,
    val sortOldest: String,
    val sortNameAsc: String,
    val sortNameDesc: String,
    val sortSizeLargest: String,
    val sortSizeSmallest: String,

    // مشغل الفيديو
    val playbackSpeed: String,
    val aspectRatio: String,
    val lockScreen: String,
    val unlockScreen: String,
    val fullscreen: String,
    val exitFullscreen: String,
    val upNext: String,
    val aspectRatioFit: String,
    val aspectRatioFill: String,
    val aspectRatio16_9: String,
    val playerErrorDecoderReclaimed: String,
    val playerErrorGeneral: String,
    val retry: String,
    val goBack: String,
    val volumeLabel: String,
    val brightnessLabel: String,

    // عناوين الإعدادات
    val settingsTitle: String,
    val sectionPlayback: String,
    val sectionLibrary: String,
    val sectionStorage: String,
    val sectionAbout: String,

    // إعدادات التشغيل
    val resumePlaybackTitle: String,
    val resumePlaybackSubtitle: String,
    val clearHistoryTitle: String,
    val clearHistorySubtitle: String,
    val clearHistoryDialogTitle: String,
    val clearHistoryDialogDesc: String,
    val defaultSpeedTitle: String,
    val defaultSpeedSubtitle: String,
    val autoLockTitle: String,
    val autoLockSubtitle: String,
    val autoLockTimeoutTitle: String,

    // إعدادات المكتبة
    val sortOrderTitle: String,
    val sortOrderSubtitle: String,
    val hideShortVideosTitle: String,
    val hideShortVideosSubtitle: String,
    val shortDurationThresholdTitle: String,

    // إعدادات التخزين
    val storageUsageTitle: String,
    val storageFree: String,
    val storageUsed: String,
    val storageTotalVideosSizeTitle: String,

    // الأذونات
    val storageAccessRequired: String,
    val permissionRationale: String,
    val openSettings: String,
    val retryRequest: String
) {
    companion object {
        val Arabic = AppStrings(
            appName = "Vidoo",
            appDescription = "مشغل فيديو محلي بدون إنترنت 100%",
            versionLabel = "الإصدار",
            contactLabel = "التواصل مع المطور",
            contactWhatsAppSubtitle = "مراسلة مباشرة عبر واتساب",

            navVideos = "الفيديوهات",
            navFolders = "المجلدات",
            navPlaylists = "القوائم",
            navSettings = "الإعدادات",

            searchVideosPlaceholder = "ابحث عن فيديو…",
            sortVideos = "ترتيب الفيديوهات",
            toggleView = "تبديل العرض",
            folderPrefix = "مجلد",
            noVideosFound = "لا توجد فيديوهات",
            noVideosFoundDesc = "أضف ملفات فيديو إلى جهازك لعرضها هنا.",
            noMatchingVideos = "لا توجد نتائج مطابقة",
            noMatchingVideosDesc = "جرّب البحث بكلمة أخرى",
            videoCountSingle = "فيديو",
            videoCountPlural = "فيديوهات",
            refreshVideos = "تحديث الفيديوهات",

            playVideo = "تشغيل الفيديو",
            addToPlaylist = "إضافة إلى قائمة",
            videoDetails = "تفاصيل الفيديو",

            videoFoldersTitle = "المجلدات",
            foldersFoundCount = "مجلدات",
            noFoldersFound = "لا توجد مجلدات تحتوي على فيديوهات",

            playlistsTitle = "قوائم التشغيل",
            createPlaylist = "قائمة جديدة",
            newPlaylistTitle = "قائمة تشغيل جديدة",
            playlistNamePrompt = "أدخل اسماً لقائمة التشغيل الخاصة بك:",
            playlistNameHint = "مثال: المفضلة، المشاهدة لاحقاً",
            playlistNameEmptyError = "لا يمكن أن يكون اسم القائمة فارغاً",
            noPlaylistsYet = "لا توجد قوائم تشغيل",
            noPlaylistsYetDesc = "أنشئ قوائم لتجميع وتشغيل مقاطعك المفضلة بسلاسة.",
            playAll = "تشغيل الكل",
            deletePlaylist = "حذف القائمة",
            deletePlaylistItem = "حذف العنصر",
            customPlaylistSubtitle = "قائمة مخصصة",
            emptyPlaylistDesc = "لم تتم إضافة أي فيديوهات لهذه القائمة بعد.",

            create = "إنشاء",
            cancel = "إلغاء",
            close = "إغلاق",
            clear = "مسح",

            detailsTitle = "تفاصيل الفيديو",
            fileNameLabel = "اسم الملف",
            folderLabel = "المجلد",
            durationLabel = "المدة",
            fileSizeLabel = "الحجم",
            resolutionLabel = "الدقة",
            mimeTypeLabel = "الصيغة",

            sortDialogTitle = "ترتيب الفيديوهات",
            sortNewest = "الأحدث أولاً",
            sortOldest = "الأقدم أولاً",
            sortNameAsc = "الاسم (أ–ي)",
            sortNameDesc = "الاسم (ي–أ)",
            sortSizeLargest = "الحجم (الأكبر)",
            sortSizeSmallest = "الحجم (الأصغر)",

            playbackSpeed = "السرعة",
            aspectRatio = "الأبعاد",
            lockScreen = "قفل الشاشة",
            unlockScreen = "إلغاء القفل",
            fullscreen = "ملء الشاشة",
            exitFullscreen = "تصغير الشاشة",
            upNext = "التالي",
            aspectRatioFit = "ملاءمة",
            aspectRatioFill = "ملء",
            aspectRatio16_9 = "تمديد",
            playerErrorDecoderReclaimed = "استعاد النظام موارد المشغل. اضغط إعادة المحاولة للتشغيل.",
            playerErrorGeneral = "تعذر تشغيل الفيديو",
            retry = "إعادة المحاولة",
            goBack = "رجوع",
            volumeLabel = "الصوت",
            brightnessLabel = "السطوع",

            settingsTitle = "الإعدادات",
            sectionPlayback = "التشغيل",
            sectionLibrary = "المكتبة",
            sectionStorage = "التخزين",
            sectionAbout = "حول التطبيق",

            resumePlaybackTitle = "استئناف التشغيل",
            resumePlaybackSubtitle = "حفظ واستعادة موضع آخر مشاهدة لكل فيديو",
            clearHistoryTitle = "مسح سجل التشغيل",
            clearHistorySubtitle = "إعادة ضبط التقدم المحفوظ لجميع المقاطع",
            clearHistoryDialogTitle = "تأكيد مسح السجل",
            clearHistoryDialogDesc = "سيؤدي هذا إلى إزالة جميع نقاط الاستئناف المحفوظة. هل أنت متأكد؟",
            defaultSpeedTitle = "سرعة التشغيل الافتراضية",
            defaultSpeedSubtitle = "السرعة المطبقة تلقائياً عند فتح أي فيديو",
            autoLockTitle = "القفل التلقائي أثناء التشغيل",
            autoLockSubtitle = "قفل عناصر التحكم تلقائياً عند عدم اللمس",
            autoLockTimeoutTitle = "مدة القفل التلقائي",

            sortOrderTitle = "ترتيب الفيديوهات",
            sortOrderSubtitle = "الترتيب الافتراضي للمكتبة",
            hideShortVideosTitle = "إخفاء المقاطع القصيرة",
            hideShortVideosSubtitle = "استبعاد المقاطع الأقصر من المدة المحددة",
            shortDurationThresholdTitle = "الحد الأدنى للمدة",

            storageUsageTitle = "مساحة الجهاز",
            storageFree = "متاح",
            storageUsed = "مستخدم",
            storageTotalVideosSizeTitle = "حجم مكتبة الفيديو",

            storageAccessRequired = "مطلوب إذن الوصول للتخزين",
            permissionRationale = "يقوم Vidoo بفحص تخزين جهازك لتنظيم وتشغيل فيديوهاتك محلياً بخصوصية تامة.",
            openSettings = "فتح الإعدادات",
            retryRequest = "منح الإذن"
        )
    }
}

val LocalAppStrings = staticCompositionLocalOf { AppStrings.Arabic }
