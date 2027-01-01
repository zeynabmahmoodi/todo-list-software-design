# مدیریت کارهای روزانه (To Do List)

نسخه اولیه میان‌ترم عملی درس اصول طراحی نرم‌افزار. این نسخه با Java 17، رابط خط فرمان و ذخیره‌سازی درون‌حافظه‌ای پیاده‌سازی شده است. با پایان اجرای برنامه، داده‌ها از بین می‌روند.

## پیش‌نیاز

- JDK 17 یا جدیدتر
- ترمینال (PowerShell، CMD، Linux یا macOS)

## اجرا با اسکریپت

Linux / macOS:

```bash
bash run.sh
```

Windows PowerShell:

```powershell
.\run.ps1
```

## کامپایل و اجرا بدون اسکریپت

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src/main/java -name "*.java")
java -cp out todo.Main
```

در PowerShell:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
$files = Get-ChildItem -Recurse src/main/java -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out $files
java -cp out todo.Main
```

## امکانات

1. ثبت‌نام، ورود و خروج
2. ایجاد، مشاهده و حذف فهرست
3. افزودن، مشاهده، ویرایش، تغییر وضعیت و حذف کار
4. مشاهده کارهای عقب‌افتاده با ترتیب مهلت و شناسه
5. محدودسازی دسترسی هر کاربر به داده‌های خودش
6. هش رمز عبور با PBKDF2 و Salt تصادفی

## ساختار اولیه

- `model`: مدل‌های دامنه و انواع مقداری
- `service`: قواعد برنامه و احراز هویت
- `store`: نگهداری ساده داده‌ها در حافظه
- `cli`: دریافت ورودی و نمایش خروجی
- `Main`: ساخت اجزا و راه‌اندازی برنامه

این ساختار نسخه اولیه است. در مرحله بازطراحی، دسترسی مستقیم سرویس‌ها به ساختار داده با Repository Interface جایگزین خواهد شد.

## اجرای آزمون‌های پذیرش

Linux / macOS:

```bash
bash scripts/test.sh
```

Windows PowerShell:

```powershell
.\test.ps1
```

## ثبت نسخه اولیه در Git

پس از باز کردن ترمینال در پوشه پروژه، اطلاعات واقعی Git خود را تنظیم و نسخه اولیه را ثبت کنید:

```bash
git init -b main
git config user.name "YOUR NAME"
git config user.email "YOUR EMAIL"
git add .
git commit -m "init: create initial todo application"
```

## نکات دامنه

- نام کاربری و نام فهرست پس از حذف فاصله‌های ابتدا و انتها ذخیره می‌شوند.
- یکتایی نام کاربری و نام فهرست برای هر کاربر بر مبنای متن Trim‌شده و با حساسیت به بزرگی/کوچکی حروف بررسی می‌شود.
- عنوان تکراری کار مجاز است.
- مهلت با قالب میلادی `YYYY-MM-DD` و از امروز به بعد پذیرفته می‌شود.
- حذف فهرست فقط در صورت نداشتن هیچ کاری مجاز است.
- در ویرایش، تمام مقادیر جدید پیش از جایگزینی اعتبارسنجی می‌شوند؛ بنابراین ویرایش نامعتبر هیچ تغییر جزئی ایجاد نمی‌کند.
