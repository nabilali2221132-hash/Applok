# 🔒 AppLocker Pro (قفل التطبيقات المتكامل)

تطبيق متكامل لقفل التطبيقات لنظام أندرويد مبني بلغة **Kotlin**، يدعم فتح التطبيقات عبر **البصمة (Biometric)**، **النمط (Pattern Lock)**، و**رمز الدخول (PIN)**، بالإضافة إلى نسخة محاكاة ويب تفاعلية.

---

## ✨ المميزات الرئيسية
- **دعم البصمة والتعرف الحيوي:** استخدام مكتبة `androidx.biometric:biometric` الرسمية.
- **قفل النمط (Pattern Lock):** مكون مخصص (Custom View) يدعم رسم النمط والتحقق منه بسلاسة.
- **قفل الرمز (PIN Lock):** لوحة أرقام آمنة مع تشفير الرموز وحفظها باستخدام `EncryptedSharedPreferences`.
- **مراقبة التطبيقات في الخلفية:** استخدام `UsageStatsManager` وخدمة Foreground Service للكشف الفوري عن فتح التطبيقات المقفلة.
- **شاشة قفل علوية (Overlay):** عرض شاشة القفل فوق التطبيقات المحمية باستخدام إذن `SYSTEM_ALERT_WINDOW`.
- **محاكاة ويب جاهزة:** ملف `web-demo/index.html` لتجربة الواجهة مباشرة في المتصفح.

---

## 📂 هيكل المشروع
```text
.
├── app/
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/applocker/
│       │   ├── MainActivity.kt
│       │   ├── LockScreenActivity.kt
│       │   ├── AppMonitorService.kt
│       │   ├── SecurityManager.kt
│       │   └── ui/PatternLockView.kt
│       └── res/
│           ├── layout/
│           │   ├── activity_main.xml
│           │   └── activity_lock_screen.xml
│           └── values/strings.xml
├── web-demo/
│   └── index.html
├── build.gradle.kts
├── settings.gradle.kts
└── .github/workflows/android.yml
```

---

## 🚀 طريقة التشغيل وبناء ملف APK
1. افتح المشروع باستخدام **Android Studio (Ladybug أو أحدث)**.
2. انتظر حتى ينتهي Gradle من تحميل التبعيات.
3. اضغط على **Build > Build Bundle(s) / APK(s) > Build APK(s)** لاستخراج ملف التثبيت `.apk`.
4. *(اختياري)* سيقوم **GitHub Actions** بالبناء تلقائياً عند رفع الكود، ويمكن تنزيل ملف APK من تبويب **Actions** بعد نجاح التشغيل.

---

## 🔐 الأذونات المطلوبة في أندرويد
- `PACKAGE_USAGE_STATS`: لمعرفة التطبيق المفتوح حالياً.
- `SYSTEM_ALERT_WINDOW`: لإظهار شاشة القفل فوق التطبيقات الأخرى.
- `USE_BIOMETRIC`: للتحقق من بصمة الإصبع أو الوجه.
- `FOREGROUND_SERVICE`: لضمان استمرار عمل الحماية في الخلفية.
