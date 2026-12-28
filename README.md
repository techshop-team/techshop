# ИС «Интернет-магазин техники»
Разработчики:

- Логвинов Матвей Сергеевич, группа 3 ИНФА
- Петросян Араик Рафаелович, группа 3 ИНФА
```mermaid
flowchart LR
  A[Android] -->|REST| D[Django API]
  C[C# админка] -->|REST| D
  S[Сайт] --> D
  D --> DB[(SQLite)]
```
## Запуск сервера (Windows)
    cd web_django
    python -m venv venv
    venv\Scripts\activate
    pip install -r requirements.txt
    copy .env.example .env
    python manage.py migrate
    python manage.py createsuperuser
    python manage.py runserver
Товары добавляются на /admin/.
## Запуск десктоп-админки
Сервер Django должен быть запущен.

    cd desktop_csharp
    dotnet run

## Скриншоты
### Заказы
![Заказы](doc/screenshots/orders.png)
### Склад
![Склад](doc/screenshots/stock.png)
### Сайт
![Сайт](doc/screenshots/browser.png)
### Мобильное приложение (светлая и тёмная темы)
<img src="doc/screenshots/mobile_light.png" width="300"> <img src="doc/screenshots/mobile_dark.png" width="300">

## Запуск мобильного приложения
Открыть папку mobile_android в Android Studio, запустить сервер Django и нажать Run.