# فروشگاه اینترنتی — فاز ۲

اصول طراحی نرم‌افزار · دکتر هانیه فلاح · پاییز ۱۴۰۵ · دانشگاه صنعتی امیرکبیر

یک فروشگاه اینترنتی خط فرمانی در جاوا، با لایه‌بندی `model / repository / service / cli`.
کد از فاز اول آمده و در این فاز **بر اساس اصول SOLID بازطراحی شده** و با شش نمودار UML
مستند شده است.

---

## اعضای گروه

| نام و نام خانوادگی | شمارهٔ دانشجویی | گیت‌هاب | سهم کار |
|---|---|---|---|
| امیرمهدی ابوترابیان | ۴۰۳۱۳۰۰۱ | [@RohamAbootorabian](https://github.com/RohamAbootorabian) | بازطراحی SOLID، پنج نمودار اصلی، مستندات |
| آرش منوچهری | ۴۰۲۱۱۴۱۸ | [@ArashManouchehri](https://github.com/ArashManouchehri) | نمودار توالی نوشتن نظر، Code Review |

مخزن: <https://github.com/RohamAbootorabian/aut-online-shop>

---

## معرفی پروژه

مشتری ثبت‌نام می‌کند، فهرست محصولات را می‌بیند و جست‌وجو و فیلتر و مرتب‌سازی می‌کند، سبد
می‌بندد، سفارش ثبت می‌کند، پرداخت می‌کند و نظر می‌گذارد. مدیر محصول و دسته‌بندی و موجودی را
مدیریت می‌کند. در مجموع ۳۶ داستان کاربری، که در فاز اول به ۱۵ Domain Story و ۱۰۹ فعالیت
تبدیل شده بودند.

سه تصمیم که کل طراحی را شکل داده‌اند:

- **قیمت در لحظهٔ افزودن به سبد قفل می‌شود.** `CartLine` یک کپی از قیمت نگه می‌دارد، نه یک
  اشاره به محصول. تغییر بعدی قیمت، سبد و سفارش گذشته را دست نمی‌زند.
- **پرداخت یک «تلاش» است، نه یک «نتیجه».** هر بار پرداخت یک `Payment` تازه می‌سازد. پرداخت
  ناموفق سفارش را قابل‌پرداخت نگه می‌دارد تا بشود دوباره تلاش کرد، و خودِ تلاش ناموفق هم
  حذف نمی‌شود.
- **غیرفعال کردن محصول، گذشته را خراب نمی‌کند.** محصول از فهرست فروش می‌رود ولی سفارش‌های
  قبلی و نام محصول درونشان سر جایشان می‌مانند.

---

## اجرا

نیاز: جاوا ۱۷ یا بالاتر، و Maven.

```sh
git clone https://github.com/RohamAbootorabian/aut-online-shop.git
cd aut-online-shop
mvn compile
mvn exec:java
```

مدیر نمونه برای ورود: `admin@shop.ir` / `admin123`
فروشگاه با دو دسته‌بندی و چهار محصول پر می‌شود تا بشود بدون تایپ کردن کل مسیر را رفت.

## تست

```sh
mvn test
```

**۷۱ تست.** هر تست نام داستان کاربری‌ای را که از آن آمده در `@DisplayName` دارد، پس شکستن
یک قانون مستقیم به نیازمندی‌اش اشاره می‌کند.

> `-ea` در `pom.xml` روشن است، یعنی `checkRep()` در تست‌ها **واقعاً اجرا می‌شود**. بدون آن،
> `assert` در جاوا بی‌صدا نادیده گرفته می‌شود.

---

## ساختار پروژه

```
online-shop/
├── pom.xml
├── README.md                   ← همین فایل
├── DOMAIN-MODEL.md             ← مدل دامنه (فاز ۱)
├── CONVENTIONS.md              ← استانداردهای کد پروژه
├── docs/
│   ├── DESIGN-PHASE2.md        ← مستند طراحی فاز ۲
│   ├── DESIGN-PHASE2.pdf       ← همان مستند، راست‌چین (فایل تحویلی)
│   └── diagrams/               ← هشت نمودار UML، هم `.puml` و هم `.png`
├── tools/
│   └── md2pdf.py               ← ساخت دوبارهٔ PDF از روی DESIGN-PHASE2.md
└── src/
    ├── main/java/ir/aut/shop/
    │   ├── Main.java           ← تنها جایی که می‌داند داده کجا نگه داشته می‌شود
    │   ├── model/              ← Entity، Value Object، قوانین دامنه
    │   ├── repository/         ← رابط‌های ذخیره‌سازی (پورت)
    │   ├── repository/memory/  ← پیاده‌سازی درون‌حافظه (آداپتور)
    │   ├── service/            ← هماهنگی سناریوها
    │   ├── service/sorting/    ← استراتژی‌های مرتب‌سازی
    │   └── cli/                ← گرفتن ورودی و نمایش خروجی
    └── test/java/ir/aut/shop/  ← ۱۰ کلاس تست، ۷۱ تست
```

### قاعدهٔ وابستگی

| لایه | به چه چیزی وابسته است |
|---|---|
| `model` | **به هیچ‌چیز** |
| `repository` | فقط `model` |
| `service` | `model` و **رابط‌های** `repository` — نه پیاده‌سازی‌شان |
| `repository.memory` | `model` و رابط‌های `repository` |
| `cli` | `service` و `model` |
| `Main` | به همه — و تنها جایی است که پیاده‌سازی‌ها را انتخاب می‌کند |

این ادعا نیست، قابل بررسی است — هر پنج دستور باید **هیچ** چیزی برنگردانند:

```sh
grep -rl 'import ir.aut.shop.\(service\|cli\|repository\)' src/main/java/ir/aut/shop/model/
grep -rl 'import ir.aut.shop.cli'                          src/main/java/ir/aut/shop/service/
grep -rl 'repository.memory'                               src/main/java/ir/aut/shop/service/
grep -rn 'public [A-Z][A-Za-z]*Service(.*Map<'             src/main/java/
grep -rl 'System.out' src/main/java/ir/aut/shop --exclude-dir=cli
```

---

## نمودارها

در [docs/diagrams/](docs/diagrams/). هر نمودار یک فایل `.puml` (منبع) و یک `.png` (خروجی)
دارد. برای رندر دوباره:

```sh
plantuml -tpng docs/diagrams/*.puml
python3 tools/md2pdf.py          # PDF مستند را دوباره می‌سازد (Chrome لازم است)
```

| فایل | نمودار |
|---|---|
| `01-class-diagram` | کلاس — مدل دامنه |
| `01b-class-diagram-architecture` | کلاس — سرویس‌ها، پورت‌ها و repositoryها بعد از SOLID |
| `02-object-diagram` | شیء |
| `03-activity-diagram` | فعالیت — ثبت سفارش و پرداخت |
| `04-component-diagram` | کامپوننت |
| `05-deployment-diagram` | استقرار |
| `06-sequence-diagram` | توالی — پرداخت سفارش (بخش امتیازی) |
| `07-sequence-review` | توالی — نوشتن نظر |

---

## سندها

| فایل | محتوا |
|---|---|
| [docs/DESIGN-PHASE2.md](docs/DESIGN-PHASE2.md) | مستند طراحی فاز ۲: شش نمودار، و هر پنج اصل SOLID با نقض، اصلاح و commit مربوطه |
| `DOMAIN-MODEL.md` | خروجی فاز ۱: تفکیک Entity/Value Object، روابط و تعدّد، جزئیات کلاس‌ها، نگاشت ۳۶ داستان |
| `CONVENTIONS.md` | چک‌لیست عملی از چهار سند درس که کد مقابلش نوشته شده |

> **توجه:** `DOMAIN-MODEL.md` وضعیت کد را در پایان فاز اول توصیف می‌کند. بازطراحی SOLID این
> فاز، کلاس‌های تازه‌ای افزوده و امضای چند سازنده را عوض کرده است؛ آنچه با کد امروز می‌خواند
> `docs/DESIGN-PHASE2.md` و نمودارهاست.

---

## روند کار با Git

```
main                      نسخه‌های پایدار
└── develop               یکپارچه‌سازی
    ├── member-1          شاخهٔ شخصی عضو اول
    │   └── feature/…     هر قابلیت یک شاخه
    └── member-2          شاخهٔ شخصی عضو دوم
        └── feature/sequence-diagram-review
```

هیچ شاخهٔ `feature` مستقیم به `develop` یا `main` ادغام نمی‌شود. مسیر همیشه
`feature → شاخهٔ شخصی → develop → main` است، و ادغام در `develop` بعد از Code Review عضو
دیگر انجام می‌شود.

پیام‌های commit از الگوی `<type>: <short summary>` پیروی می‌کنند — انگلیسی، فعل امری،
حداکثر ۷۲ کاراکتر، و هر تغییر منطقی در یک commit جداگانه.

---

## چند تصمیم طراحی (از فاز اول)

**قانون دامنه در نوع، نه در شرطِ تکراری.** به‌جای تکرار «تعداد باید مثبت باشد» در هر متد،
`Quantity` خودش منفی و صفر را رد می‌کند. همین‌طور `Money` (نامنفی)، `StockCount` (نامنفی)،
`Rating` (۱ تا ۵)، `SearchPhrase`. یک Precondition تکرارشونده تبدیل به یک RI سطح نوع شد.

**`Order` فقط در `status` تغییر می‌کند.** قلم‌ها، آدرس و سه مبلغ بعد از ثبت `final` اند؛
سفارش یک سند تاریخی است.

**جلوگیری از Rep Exposure.** `Cart.lines()`، `User.addresses()` و `Product.imageUrls()` همه
`List.copyOf` برمی‌گردانند، نه ارجاع داخلی.
