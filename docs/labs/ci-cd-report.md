# آزمایش ششم، یکپارچه‌سازی و استقرار خودکار

## نقطهٔ شروع

شاخهٔ `experiment/ci-cd` را از نوک شاخهٔ `experiment/docker-nginx` در نسخهٔ `75903e6` ساختم. در آزمایش قبل خودم آزمون‌ها را با Maven اجرا می‌کردم، دو ایمیج را می‌ساختم و با Compose سرویس‌ها را بالا می‌آوردم. بعد هم پاسخ‌های Nginx را بررسی می‌کردم. این بار با هر تغییر روی شاخه یا درخواست ادغام در آن، بررسی کد، آزمون و ساخت را خودکار می‌کنم. فقط پس از موفقیت این مراحل در پوش روی شاخه، انتشار و استقرار انجام می‌شود.

خروجی اجرای اولیهٔ `sh mvnw -o test` شامل سه آزمون پایه و ۲۸ آزمون رگرسیون بود.

```text
[INFO] Tests run: 31, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

با یک نمونه شروع کردم و بعد تعداد نمونه‌های بک‌اند را به سه رساندم. در هر دو حالت مرورگر شش کاربر و سه کارت درس نشان داد. تعداد ردیف‌های شش جدول به ترتیب کاربر، درس، ثبت‌نام، تکلیف، پاسخ و اعلان ثابت ماند. مسیر سلامت از داخل شبکه در دسترس بود و از بیرون فقط مسیرهای مجاز Nginx پاسخ می‌دادند.

```text
/var/run/postgresql:5432 - accepting connections
     6 |     5 |     7 |     8 |     6 |     2
/ 200 970
/assets/styles.css 200 6028
/src/main.js 200 3506
/actuator/health 404 153
```

در دو نوبت دوازده درخواست به `/api/whoami` فرستادم. خروجی شمارش شناسه‌ها قبل و بعد از افزایش تعداد نمونه‌ها به این شکل بود.

```text
     12 0276e100f616

      4 0276e100f616
      4 73fa903d9ddf
      4 cfeb611c8354
```

## بررسی کد و آزمون‌ها

در [اجرای اول](https://github.com/OstadTahmasb/selab_lab6_402111345/actions/runs/52978407995) یک متغیر بدون استفاده به فایل قالب‌بندی اضافه کردم. هر دو کار آزمون موفق شدند ولی ESLint این خطا را گرفت.

```text
32:7  error  'unusedExample' is assigned a value but never used  no-unused-vars
```

با حذف همان خط، در [اجرای بعدی](https://github.com/OstadTahmasb/selab_lab6_402111345/actions/runs/52978488112) هر سه کار موفق شدند. به ترتیب خروجی آزمون‌های اولیه، آزمون پایگاه داده، آزمون‌های واحد جاوااسکریپت و آزمون مرورگر را آورده‌ام.

```text
[INFO] Tests run: 31, Failures: 0, Errors: 0, Skipped: 0
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
ℹ pass 3
1 passed (1.9s)
```

برای هر کار آزمون یک PostgreSQL جدا بالا می‌آید و تا موفقیت `pg_isready` منتظر می‌مانیم. در `PostgresIT` ابتدا نوع پایگاه را بررسی کردم. بعد از ذخیرهٔ درس با `saveAndFlush`، حافظهٔ سطح اول را با `clear` پاک کردم تا خواندن عنوان فارسی واقعاً از پایگاه انجام شود. اگر دو درخواست هم‌زمان پیش از ذخیره کد درس را آزاد ببینند، یک مخزن ساختگی ممکن است هر دو را بپذیرد. در اجرای جداگانه با درج مستقیم کد تکراری در PostgreSQL فقط همان یک ردیف قبلی باقی ماند.

```text
ERROR:  23505: duplicate key value violates unique constraint "uk61og8rbqdd2y28rx2et5fdnxd"
DETAIL:  Key (code)=(CS101) already exists.
```

در فرانت‌اند نمایش نمرهٔ صفر، قالب تاریخ و ذخیره و پاک کردن شناسهٔ کاربر را آزمودم. رابط اولیه امکان حذف درس نداشت. صفحهٔ ویرایش پیش‌نویس و مسیرهای تغییر نام و حذف را در شاخهٔ فایل‌های آزمون قرار دادم. این مسیرها فقط با پروفایل `browser` فعال‌اند و وارد ایمیج نهایی نمی‌شوند. Playwright از صفحهٔ اصلی درس می‌سازد و پس از بارگذاری مجدد عنوان را می‌خواند. در صفحهٔ پیش‌نویس عنوان را تغییر می‌دهد، نتیجه را در فهرست اصلی می‌بیند و پس از حذف دوباره فهرست را بررسی می‌کند. همهٔ درخواست‌ها به برنامهٔ واقعی و PostgreSQL می‌رسند.

```mermaid
flowchart LR
  lint --> build
  test-backend --> build
  test-frontend --> build
  build --> push --> deploy
```

سه کار اول مستقل‌اند. با شکست هر کدام، دو کار دیگر می‌توانند تمام شوند ولی ساخت، انتشار و استقرار اجرا نمی‌شوند. در درخواست ادغام موفق هم مسیر در پایان ساخت متوقف می‌شود. فقط پوش روی `experiment/ci-cd` می‌تواند به انتشار و استقرار برسد.

## ساخت و انتشار ایمیج‌ها

در [اجرای نسخهٔ اول](https://github.com/OstadTahmasb/selab_lab6_402111345/actions/runs/52978976116) هر دو بار روی همان رانر و همان کامیت با Buildx ایمیج را ساختم و در Docker بارگذاری کردم. بار اول `--no-cache` دادم و بار دوم از لایه‌های ذخیره‌شدهٔ همان سازنده استفاده کردم. زمان را از شروع فرمان تا پایان بارگذاری گرفتم. درصد تغییر را از اختلاف زمان دوم و اول تقسیم بر زمان اول به دست آوردم.

```text
backend cold 31777ms
backend warm 1197ms
Change: -96.23%
nginx cold 2460ms
nginx warm 522ms
Change: -78.78%
```

در ساخت بک‌اند دریافت وابستگی‌ها و بسته‌بندی Maven روی هم بیش از ۲۱ ثانیه از زمان اجرای اول را گرفتند. در تکرار، نتیجهٔ هر دو مرحله از کش آمد. ساخت Nginx فقط به کپی تنظیمات و فایل‌های ایستا نیاز داشت. مجموع زمان از ۳۴٫۲۳۷ به ۱٫۷۱۹ ثانیه رسید.

با `docker save` دو ایمیج را در یک بایگانی گذاشتم و فهرست شناسه‌ها را هم همراهش فرستادم. در کار انتشار بعد از `docker load` شناسه‌ها را با همان فهرست مقایسه کردم. اختلاف باعث توقف کار می‌شود. در این اجرا سازنده دوباره اجرا نشد و برای هر ایمیج هر دو برچسب یک دیجیست داشتند.

```text
backend
fc74c2e2073af53232461721ecb82b5440b74dff: digest: sha256:0215a7eccf87ae4dfac704ccb42e1188feb88f34606e77df32768f6bb18b6ce2 size: 1812
latest: digest: sha256:0215a7eccf87ae4dfac704ccb42e1188feb88f34606e77df32768f6bb18b6ce2 size: 1812
nginx
fc74c2e2073af53232461721ecb82b5440b74dff: digest: sha256:848ea805ea5ab94bdefe27c7c7feb7a3d80e3a6a83d6e7f2e709f2be8375fa87 size: 2186
latest: digest: sha256:848ea805ea5ab94bdefe27c7c7feb7a3d80e3a6a83d6e7f2e709f2be8375fa87 size: 2186
```

فقط کار انتشار با `GITHUB_TOKEN` مجوز نوشتن بسته دارد. اگر کد یک آزمون یا یکی از وابستگی‌هایش به این مجوز دسترسی داشت، می‌توانست پیش از کامل شدن بررسی‌ها برچسب نسخه را عوض کند. کار استقرار فقط اجازهٔ خواندن بسته را دارد.

![برچسب‌های بک‌اند](ci-cd/backend.png)

![برچسب‌های وب‌سرور](ci-cd/nginx.png)

## استقرار

برای اجرای همان نسخه روی ماشین تازه، در پوشه‌ای خالی فایل `docker-compose.prod.yml` و نمونهٔ تنظیمات را می‌گذارم. هر دو ایمیج عمومی‌اند. دستورهای زیر برای پایگاه تازه‌اند. در اجرای بعدی همان فایل محلی و همان رمز را نگه می‌دارم.

```bash
cp .env.example .env
sed -i "s/^POSTGRES_PASSWORD=.*/POSTGRES_PASSWORD=$(openssl rand -hex 24)/" .env
export REGISTRY=ghcr.io/ostadtahmasb/selab_lab6_402111345
export VERSION=fc74c2e2073af53232461721ecb82b5440b74dff
docker compose -f docker-compose.prod.yml pull
docker compose -f docker-compose.prod.yml up -d --wait
docker compose -f docker-compose.prod.yml up -d --wait --scale backend=3
curl -fsS 'http://127.0.0.1:8080/api/whoami?delayMs=100'
```

شروع با یک نمونه باعث می‌شود ساخت جدول‌ها و ثبت داده‌های اولیه فقط یک بار انجام شود. بعد از آماده شدنش دو نمونهٔ دیگر را بالا می‌آورم. تنها درگاه ورودی Nginx است و پایگاه فقط به شبکهٔ داخلی وصل است. داده‌ها در حجم ماندگار قرار دارند.

در کار استقرار سورس برنامه را دریافت نکردم. فهرست کامل فایل‌های دریافتی و بخشی از خروجی نسخهٔ اول به این صورت بود.

```text
./scripts/probe.py
./scripts/deploy.py
./docker-compose.prod.yml
GET whoami 200 {'instanceId': '74f6a6fe0fab', 'version': 'fc74c2e2073af53232461721ecb82b5440b74dff'}
POST courses 200 {'id': 6, 'code': 'LAB726375236276879', 'title': 'Deployment check', 'instructorName': 'دکتر رضایی', 'status': 'DRAFT', 'enrollmentCount': 0, 'enrolled': False}
GET courses/6 200 {'id': 6, 'code': 'LAB726375236276879', 'title': 'Deployment check', 'instructorName': 'دکتر رضایی', 'status': 'DRAFT', 'enrollmentCount': 0, 'enrolled': False}
```

مقدار نسخه هنگام ساخت در ایمیج بک‌اند قرار می‌گیرد. بنابراین عوض کردن متغیر انتخاب ایمیج به‌تنهایی نمی‌تواند پاسخ یک نمونهٔ قدیمی را به نام نسخهٔ تازه ثبت کند. استقرارها در یک گروه هم‌زمانی قرار دارند و ورود کامیت بعدی کار در حال اجرا را قطع نمی‌کند. در رانر موقت شناسهٔ سالم قبلی را با `PREVIOUS_VERSION` تعیین کردم. ابتدا همان نسخه را بررسی کردم و شناسه و میزبان پایگاهش را در `healthy.json` نگه داشتم. رمز تصادفی همان رانر در طول آزمون ثابت ماند و در این فایل ذخیره نشد.

قبل از تغییر، ایمیج‌ها را با شناسهٔ کامل گرفتم. هر سه نمونهٔ قبلی را متوقف کردم و سپس سه نمونهٔ جدید را بالا آوردم. هر دو ثانیه وضعیت همه را تا سقف صد ثانیه بررسی کردم. بعد از آماده شدن هر سه، از مسیر عمومی نسخه را با شناسهٔ مورد انتظار و درس را با شناسه، کد و عنوان قبلی مقایسه کردم. تنها پس از موفقیت همهٔ بررسی‌ها فایل نسخهٔ سالم تغییر می‌کند.

### شکست استقرار و بازگشت

در [تلاش اول نسخهٔ دوم](https://github.com/OstadTahmasb/selab_lab6_402111345/actions/runs/52979492828/attempts/1) آزمون‌ها و انتشار موفق بودند. فقط برای استقرار نسخهٔ دوم مقدار `TARGET_DB` را به `missing-db.invalid` تغییر دادم. هر سه نمونه اتصالشان را از دست دادند و تا پایان مهلت آماده نشدند. اسکریپت با شناسه و میزبان ذخیره‌شده نسخهٔ اول را بدون ساخت دوباره برگرداند. خروجی پیش از تغییر و پس از بازیابی نشان می‌دهد درس شمارهٔ ۶ همان کد و عنوان را دارد.

```text
POST courses 200 {'id': 6, 'code': 'LAB726583147245024', 'title': 'Deployment check', 'instructorName': 'دکتر رضایی', 'status': 'DRAFT', 'enrollmentCount': 0, 'enrolled': False}
Starting 54889f01e800f51916edf5a9b7f5d4aa030817ed database host missing-db.invalid
Readiness: ['/selab_lab6_402111345-backend-1 unhealthy', '/selab_lab6_402111345-backend-2 unhealthy', '/selab_lab6_402111345-backend-3 unhealthy']
Deployment failed: Expected 3 healthy backends before deadline Starting rollback
GET whoami 200 {'instanceId': 'd7411f88065e', 'version': 'fc74c2e2073af53232461721ecb82b5440b74dff'}
GET courses/6 200 {'id': 6, 'code': 'LAB726583147245024', 'title': 'Deployment check', 'instructorName': 'دکتر رضایی', 'status': 'DRAFT', 'enrollmentCount': 0, 'enrolled': False}
Rollback succeeded. Deployment remains failed.
```

با وجود موفقیت بازیابی، خطای اصلی را دوباره بالا فرستادم تا شکست استقرار در سابقهٔ اجرا بماند. اگر اولین استقرار شکست بخورد، هنوز نسخهٔ سالمی نداریم و اسکریپت با اعلام همین وضعیت متوقف می‌شود.

### استقرار مجدد و زمان قطعی

تنظیم اشتباه را حذف کردم و در [تلاش دوم](https://github.com/OstadTahmasb/selab_lab6_402111345/actions/runs/52979492828/attempts/2) فقط کار ناموفق استقرار را دوباره اجرا کردم. رانر تازه ابتدا نسخهٔ اول را بالا آورد و یک درس تازه ساخت. شناسهٔ ایمیج‌های نسخهٔ دوم تغییر نکرد. این بار هر سه نمونه به پایگاه وصل شدند و همان درس این اجرا را پس از تغییر نسخه خواندم.

```text
POST courses 200 {'id': 6, 'code': 'LAB726797815829329', 'title': 'Deployment check', 'instructorName': 'دکتر رضایی', 'status': 'DRAFT', 'enrollmentCount': 0, 'enrolled': False}
GET whoami 200 {'instanceId': 'ee9f8274c3c3', 'version': '54889f01e800f51916edf5a9b7f5d4aa030817ed'}
GET whoami 200 {'instanceId': '994ae2cb6b8a', 'version': '54889f01e800f51916edf5a9b7f5d4aa030817ed'}
GET whoami 200 {'instanceId': '17a28bfdc4dd', 'version': '54889f01e800f51916edf5a9b7f5d4aa030817ed'}
GET courses/6 200 {'id': 6, 'code': 'LAB726797815829329', 'title': 'Deployment check', 'instructorName': 'دکتر رضایی', 'status': 'DRAFT', 'enrollmentCount': 0, 'enrolled': False}
2 Hz, timeout 0.4s, 52 samples, 45 failures (86.54%), deployment 23.780s
Outage window 1798726801.5431073 to 1798726824.0431712: 22.500s
```

[اسکریپت اندازه‌گیری](../../scripts/probe.py) از یک ثانیه قبل از توقف تا یک ثانیه بعد از بررسی نهایی، هر نیم ثانیه یک بار درخواست فرستاد. این نرخ از حد ده درخواست در ثانیهٔ Nginx پایین‌تر بود. در [داده‌های خام](ci-cd/downtime.csv) هفت پاسخ موفق، ۴۳ پاسخ با کد ۵۰۲ و دو پایان مهلت داریم. فاصلهٔ اولین شکست تا اولین موفقیت بعد از شکست‌ها حدود ۲۲٫۵ ثانیه شد. مرزهای قطعی را فقط با دقت فاصلهٔ نمونه‌ها می‌بینیم. زمان ۲۳٫۷۸ ثانیه از شروع تعویض تا پایان بررسی داده است و دریافت ایمیج را شامل نمی‌شود. چون هر سه نمونه را پیش از راه‌اندازی جایگزین‌ها متوقف کردم، در این فاصله مقصد آماده‌ای نداشتیم. برای کاهش قطعی می‌توان ابتدا یک نمونهٔ تازه را آماده کرد و پس از انتقال ترافیک و پایان درخواست‌های جاری، یک نمونهٔ قبلی را کنار گذاشت.

## تشخیص خطا پیش از انتشار

در [کامیت خطادار](https://github.com/OstadTahmasb/selab_lab6_402111345/commit/0d195291a02a757ce23dc458f3f9b921f81bec09) حد پایین تأخیر را یک واحد جابه‌جا کردم. مقدار منفی یک از شرط رد نشد و چون مثبت هم نبود، برنامه بدون مکث پاسخ موفق داد. آزمون تازهٔ `DelayValidationTest` با یک درخواست واقعی به `/api/whoami?delayMs=-1` این تفاوت را در [اجرای ناموفق](https://github.com/OstadTahmasb/selab_lab6_402111345/actions/runs/52980064825) گرفت.

```text
expected: 400
 but was: 200
[ERROR] Tests run: 33, Failures: 1, Errors: 0, Skipped: 0
```

بررسی کد و آزمون‌های فرانت‌اند موفق شدند. آزمون بک‌اند شکست خورد و هر سه کار ساخت، انتشار و استقرار وضعیت `skipped` گرفتند. بر خلاف خطای نشانی پایگاه که بعد از انتشار به بازگشت نیاز داشت، این بار نسخهٔ معیوب اصلاً ساخته نشد. خروجی خواندن برچسب‌های `latest` در [اندازه‌گیری قبل](https://github.com/OstadTahmasb/selab_lab6_402111345/actions/runs/52979944432) و [اندازه‌گیری بعد](https://github.com/OstadTahmasb/selab_lab6_402111345/actions/runs/52980287870) برای هر دو ایمیج یکسان بود.

```text
Name:      ghcr.io/ostadtahmasb/selab_lab6_402111345/backend:latest
Digest:    sha256:c4001f18febc1ba61c7b9616b0a3f582336aeccc4716f5e45d80ffab4ed72181
Name:      ghcr.io/ostadtahmasb/selab_lab6_402111345/nginx:latest
Digest:    sha256:93e498cae5131334dfd11250aa24213372aa5dbbf969c8cda93f814592364eb1
```

در [اصلاح شرط](https://github.com/OstadTahmasb/selab_lab6_402111345/commit/347aafbf569479157a12e3a99059e72d81267fd0) فقط حد پایین را به صفر برگرداندم. آزمون تغییر نکرد. در اجرای معیوب ۳۲ آزمون دیگر موفق بودند، پس بدون آزمون مرزی تضمینی برای تشخیص این عیب نداشتیم. در چرخهٔ قرمز و سبز ابتدا شکست آزمون نشان می‌دهد که رفتار اشتباه را تشخیص می‌دهد و بعد با کمترین تغییر در کد همان آزمون سبز می‌شود.

در [اجرای اصلاح‌شده](https://github.com/OstadTahmasb/selab_lab6_402111345/actions/runs/52980382541) هر شش کار موفق شدند. درس با کد `LAB726945212398770` قبل و بعد از جایگزینی خوانده شد.

```text
[INFO] Tests run: 33, Failures: 0, Errors: 0, Skipped: 0
Healthy release: 347aafbf569479157a12e3a99059e72d81267fd0
```

## سایت ایستا

[کد سایت](https://github.com/OstadTahmasb/selab_lab6_402111345-pages) را جداگانه با React و Vite نوشتم. مسیر پایه را برابر `/selab_lab6_402111345-pages/` گذاشتم تا مرورگر فایل‌های خروجی را از مسیر خود پروژه بگیرد. [سایت منتشرشده](https://ostadtahmasb.github.io/selab_lab6_402111345-pages/) سه صفحه برای بررسی، انتشار و بازیابی دارد. با تغییر بخش بعد از علامت `#`، همان فایل اصلی نمایش صفحه را عوض می‌کند و باز کردن مستقیم هر نشانی هم به مسیر جداگانه روی سرور نیاز ندارد.

در Vitest برای `Navigation` مشخص بودن تنها یک مسیر فعال و برای `Stage` نمایش شماره، عنوان و توضیح را آزمودم. Playwright روی خروجی ساخته‌شده هر سه صفحه را باز کرد و بعد از بارگذاری دوباره هم عنوان صفحهٔ بازیابی را بررسی کرد.

```text
Tests  2 passed (2)
1 passed (1.2s)
```

در تنظیمات Pages منبع انتشار را روی GitHub Actions گذاشتم. در [اجرای اول](https://github.com/OstadTahmasb/selab_lab6_402111345-pages/actions/runs/52978894462) بعد از موفقیت بررسی کد، آزمون‌ها و ساخت، پوشهٔ خروجی به کار انتشار رسید. سپس عنوان بالای صفحه را تغییر دادم. [اجرای دوم](https://github.com/OstadTahmasb/selab_lab6_402111345-pages/actions/runs/52979118918) با پوش روی `main` شروع شد و بدون اقدام دستی همان نشانی را به‌روز کرد. خروجی مرورگر از سایت عمومی را قبل و بعد از این تغییر آورده‌ام.

```text
CI/CD   /   Field guide
CI/CD   /   Release field guide
verify Catch defects early 3
release Ship the tested image 3
recover Restore a healthy version 3
```

وضعیت منبع انتشار را از تنظیمات مخزن هم خواندم.

```json
{"build_type":"workflow","html_url":"https://ostadtahmasb.github.io/selab_lab6_402111345-pages/","https_enforced":true}
```
