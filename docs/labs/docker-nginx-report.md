# آزمایش پنجم، Docker و Nginx

## ۱. اجرای اولیه

شاخهٔ `experiment/docker-nginx` را از نسخهٔ `8fadadd` شاخهٔ `main` ساختم. در پوشهٔ `backend` با جاوای ۱۷ دستور `sh mvnw test` را اجرا کردم. دو آزمون پایه و ۲۹ آزمون رگرسیون گذشتند.

```text
[INFO] Tests run: 31, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

برنامه را با `sh mvnw -DskipTests package` بسته‌بندی کردم و فایل را بدون Docker با دستور زیر اجرا کردم.

```sh
SERVER_ADDRESS=127.0.0.1 SERVER_PORT=18085 java -jar target/selab-0.1.0.jar
```

در `frontend/src/api.js` مقدار `API_BASE` برابر `/api` است و تابع `request` مسیر هر درخواست را به آن اضافه می‌کند. مرورگر درخواست را به همان میزبان و درگاهی می‌فرستد که صفحه را از آن گرفته است. به همین دلیل می‌توان در Nginx فقط مسیرهای `/api/` را به سرور برنامه فرستاد و فایل‌های صفحه را بدون تغییر کد رابط کاربری یا تنظیم CORS از خود Nginx گرفت.

با کاربر استاد درس `LAB5` و یک تکلیف ساختم و هر دو را منتشر کردم. با کاربر دانشجو در درس ثبت‌نام کردم و پاسخ متنی فرستادم. استاد پاسخ را دید و نمرهٔ ۱۸ را ثبت کرد. در صفحهٔ نمرات دانشجو بازخورد «پاسخ درست است» نمایش داده شد. در گزارش درس هم از یک دانشجوی ثبت‌نامی یک نفر پاسخ داده بود.

```text
POST http://127.0.0.1:18085/api/courses/6/enrollments 200
POST http://127.0.0.1:18085/api/assignments/9/submissions 200
GET http://127.0.0.1:18085/api/assignments/9/submissions 200
PATCH http://127.0.0.1:18085/api/submissions/7/grade 200
GET http://127.0.0.1:18085/api/me/submissions 200
تمرین شبکه	2026-12-21 04:34	18 (الف)	پاسخ درست است
GET http://127.0.0.1:18085/api/reports/overview 200
تمرین شبکه	1	100٪
```

پس از توقف و اجرای دوبارهٔ برنامه، همان استاد فقط سه درس اولیه را دید.

```text
Database JDBC URL [jdbc:h2:mem:selab]
Courses ['CS101', 'CS201', 'CS501']
```

پایگاه دادهٔ پیش‌فرض H2 در حافظهٔ فرایند قرار دارد. گزینهٔ `DB_CLOSE_DELAY=-1` داده‌ها را پس از بسته شدن آخرین اتصال تا پایان عمر JVM نگه می‌دارد. با خروج از برنامه داده‌ها از بین رفتند و در اجرای بعدی `DemoDataSeeder` کاربران و درس‌های نمونه را دوباره ساخت.

## ۲. ساخت تصویر برنامه

هر دو تصویر را پیش از افزودن مسیر تشخیص نمونه از ریشهٔ مخزن ساختم و اندازهٔ محلی آن‌ها را بر حسب بایت از فیلد `Size` خواندم.

```sh
docker build --progress=plain -t selab5:single -f Dockerfile.single .
docker build --progress=plain -t selab5:multi .
docker image inspect -f '{{.Size}}' selab5:single selab5:multi
```

```text
single=510579302 multi=248308928 bytes reduction=51.37%
```

اختلاف دو اندازه را بر اندازهٔ تصویر اول تقسیم کردم. اندازهٔ تصویر ۵۱٫۳۷ درصد کمتر شد چون در ساخت تک‌مرحله‌ای JDK و Maven و مخزن محلی وابستگی‌ها در تصویر باقی می‌مانند. در ساخت چندمرحله‌ای فقط فایل اجرایی JAR را به تصویر JRE منتقل کردم. با فهرست مجاز در `.dockerignore` فایل‌های محلی مثل `.env` و پوشه‌های `.git` و `target` را از ورودی ساخت کنار گذاشتم.

برای آزمودن حافظهٔ نهان، در یک نسخهٔ موقت از پروژه یک خط خالی به انتهای `SelabApplication.java` اضافه کردم و ساخت را تکرار کردم. چون پیش از دریافت وابستگی‌ها فقط `pom.xml` را کپی کرده بودم، مرحلهٔ دریافت وابستگی‌ها از حافظهٔ نهان خوانده شد ولی کامپایل و بسته‌بندی دوباره انجام شدند.

```text
#10 [build 4/7] RUN mvn -B -ntp dependency:go-offline
#10 CACHED
#13 [build 7/7] RUN mvn -B -ntp -Dmaven.test.skip=true package
#13 1.459 [INFO] Recompiling the module because of changed source code.
```

در اجرای نهایی کاربر برنامه شناسهٔ ۱۰۰۰۱ دارد. بررسی سلامت از داخل کانتینر به `/actuator/health` درخواست می‌فرستد. برای حافظهٔ heap مقدار `MaxRAMPercentage` را ۵۵ گذاشتم تا در سقف ۵۱۲ مگابایت دودویی برای پشتهٔ نخ‌ها و حافظهٔ بومی هم جا بماند. مقدار `MaxHeapSize` در اجرا ۲۹۵۶۹۸۴۳۲ بایت شد.
