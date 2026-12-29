# Online Shop – فاز ۱، بخش دوم

فروشگاه آنلاین ترمینالی با جاوا ۱۷ (لایه‌های Model / Service / CLI / Main، ذخیره‌سازی درون حافظه).

## اجرا

- **IntelliJ IDEA:** پوشه را به‌عنوان پروژه Maven باز کنید و `org.example.Main` را اجرا کنید.
- **ترمینال:**

```bash
mvn clean package                          # ساخت و اجرای تست‌ها
java -jar target/online-shop-1.0-SNAPSHOT.jar
```

## حساب‌های نمونه

| نقش | ورود | رمز |
|---|---|---|
| مدیر | admin@shop.com | Admin@1234 |
| مشتری | ali@shop.com | Customer@1234 |

در شبیه‌ساز درگاه پرداخت، کارت ۱۶ رقمی که با رقم `0` تمام شود رد می‌شود (برای تست «پرداخت ناموفق»).

## مستندات

- مدل دامنه، روابط، تعدّد، قوانین و نگاشت داستان‌های کاربری به متدها: [`docs/domain-model.md`](docs/domain-model.md)
- نمودارهای کلاس (تصویر): [Model](docs/uml/images/class-diagram-model.svg)، [Service](docs/uml/images/class-diagram-service.svg)، [CLI](docs/uml/images/class-diagram-cli.svg)
- منبع PlantUML همه نمودارها: [`docs/uml/`](docs/uml/)
- گزارش بازبینی و اصلاحات: [`docs/design-review.md`](docs/design-review.md)

در نمودارهای کلاس، getterهای ساده برای خوانایی حذف شده‌اند؛ فهرست کامل اعضا در `domain-model.md` است.
