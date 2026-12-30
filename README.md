# INFINITY SIDE Auth System (Paper 1.21.11)

مشروع نظام تسجيل الدخول والتسجيل الكامل باستخدام **Java + Maven + Argon2id + SQLite + Discord Webhook**.

## طريقة بناء ملف الـ JAR:
1. افتح الطرفية (Terminal) داخل مجلد المشروع.
2. نفّذ الأمر:
   ```bash
   mvn clean package
   ```
3. خذ الملف الناتج من المسار:
   `target/InfinityAuth-1.0.0.jar`
4. ضعه داخل مجلد `plugins/` في سيرفر Paper 1.21.11 وأعد تشغيل السيرفر.
