# Store

مخزن محل كمبيوتر: أقسام وموردين ومنتجات، ولكل منتج كمية في المخزن.
Spring Boot 4، Java 21، PostgreSQL.

## التشغيل

**١. الداتابيز.** من pgAdmin بالـ user `postgres`:

```sql
CREATE USER store WITH PASSWORD 'store';
CREATE DATABASE store OWNER store;
```

وبعدين افتح Query Tool على داتابيز `store` وإنت داخل بالـ user `store`، والصق `db/schema.sql` كله، و F5.

**٢. التطبيق.** شغّل `StoreApplication` من IntelliJ، أو:

```
.\mvnw.cmd spring-boot:run
```

الـ API على `http://localhost:8080`، و Swagger على `http://localhost:8080/swagger-ui.html`.

**من غير ما تسطّب PostgreSQL:** الأمر ده بيشغّل نفس التطبيق على PostgreSQL مؤقتة، وبتتمسح لما تقفله:

```
.\mvnw.cmd spring-boot:test-run
```

## الـ Endpoints

| | |
| --- | --- |
| `/api/categories` و `/api/suppliers` و `/api/products` | CRUD كامل |
| `GET /api/categories/{id}/products` | منتجات القسم |
| `GET /api/suppliers/{id}/products` | منتجات المورد |
| `POST /api/products/{id}/sell` | بيع `quantity` |
| `POST /api/products/{id}/restock` | توريد `quantity` |

## الـ Rules (كلها 409)

| القاعدة | مكانها |
| --- | --- |
| اسم المنتج أو القسم أو المورد ميتكررش (من غير فرق بين capital و small) | `create` و `update` في كل service |
| متبعش أكتر من اللي في المخزن | `ProductService.sell` |
| السعر ميتغيّرش أكتر من النص مرة واحدة (النص بالظبط مسموح) | `ProductService.checkPriceChange` |
| متمسحش قسم أو مورد ليه منتجات | `delete` في الـ service |

`productCount` و `stockValue` في رد القسم محسوبين في `CategoryService.toDto`، مش متخزنين.

## التجربة

- `store.http`: كل الـ endpoints وحالة لكل error، والـ status المتوقع في أول كل عنوان. شغّلهم بالترتيب على داتابيز جديدة.
- `.\mvnw.cmd test`: الاختبارات، على PostgreSQL مؤقتة.
