# Раздел 1. Функциональные требования

## 1.1. Назначение системы
ИС «ТехноМаркет» автоматизирует работу интернет-магазина техники. Покупатель выбирает товары и оформляет заказы на сайте или в мобильном приложении, менеджер обрабатывает заказы и ведёт склад в десктопном приложении. Все части работают с одной базой данных через Django и REST API.

## 1.2. Роли
| Роль | Возможности |
|---|---|
| Гость | Просмотр каталога на сайте, регистрация |
| Покупатель | Корзина, оформление заказов, история своих заказов |
| Администратор (is_staff) | Все заказы, смена статусов, цены и остатки, отчёт, админ-панель |

## 1.3. Требования по компонентам
**Web (Django).** Хранение данных; регистрация и вход; каталог с поиском, категориями и пагинацией; корзина и промокоды на сайте; личный список заказов; REST API с авторизацией по токену; админ-панель.

**Mobile (Android, Java).** Регистрация и вход; каталог с фильтром по категориям; изменение количества в корзине; оформление заказа; список заказов; локальный кэш SQLite; сохранение заказа без сети; светлая и тёмная темы; сохранение вкладки и категории при повороте.

**Desktop (C#, WinForms).** Вход только для администратора; вкладки «Заказы» и «Склад»; фильтр по статусу, датам, номеру и адресу; изменение статусов, цен и остатков; экспорт заказов в Excel; асинхронная работа с API.

## 1.4. Схема базы данных сервера
```mermaid
erDiagram
  CATEGORY ||--o{ CATEGORY : parent
  CATEGORY ||--o{ PRODUCT : contains
  USER ||--o{ CART : has
  PRODUCT ||--o{ CART : in
  USER ||--o{ ORDER : makes
  PROMOCODE |o--o{ ORDER : discounts
  ORDER ||--|{ ORDERITEM : includes
  PRODUCT |o--o{ ORDERITEM : sold
```

| Таблица | Поля | Удаление связанных записей |
|---|---|---|
| Category | name, parent | parent: CASCADE |
| Product | category, name, description, price, stock | category: CASCADE |
| PromoCode | code (уникальный), percent (1–90) | |
| Cart | user, product, quantity | user, product: CASCADE |
| Order | user, promo, address, status, total, created | user: CASCADE; promo: SET_NULL |
| OrderItem | order, product, price, quantity | order: CASCADE; product: SET_NULL |

Статусы заказа: new (Новый), paid (Оплачен), shipped (Отправлен), done (Выполнен).

## 1.5. Локальная база Android (shop.db)
| Таблица | Поля |
|---|---|
| categories | id, name |
| products | id, category_id → categories.id, name, price, stock |
| cart | product_id, quantity |
| orders | id, total, status |
| pending | address (заказ, ожидающий отправки) |

## 1.6. REST API
| Адрес | Методы | Доступ |
|---|---|---|
| /api/register/ | POST | все |
| /api/token/ | POST | все |
| /api/me/ | GET | авторизованные |
| /api/categories/, /api/products/ | GET; POST, PATCH, DELETE | чтение: все; изменение: администратор |
| /api/cart/ | GET, POST, PATCH, DELETE | владелец |
| /api/orders/ | GET, POST; PATCH, DELETE | свои заказы; изменение: администратор |

Списки разбиты на страницы по 12 записей. Токен передаётся в заголовке `Authorization: Token <ключ>`.

## 1.7. Безопасность
Секретный ключ и хосты хранятся в `.env`; формы защищены CSRF-токеном; запросы к базе идут через ORM (защита от SQL-инъекций); шаблоны экранируют вывод (защита от XSS).
