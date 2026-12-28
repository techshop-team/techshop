# Раздел 3. Руководство системного администратора

## 3.1. Системные требования
| Часть | Требования |
|---|---|
| Сервер | Windows или Linux, Python 3.12+, SQLite, 500 МБ диска |
| Android | Android 7.0+, 2 ГБ RAM, 50 МБ |
| Десктоп | Windows 10/11, .NET 10 Desktop Runtime, 4 ГБ RAM, 100 МБ |

## 3.2. Развёртывание сервера (Windows)
    git clone https://github.com/techshop-team/techshop
    cd techshop\web_django
    python -m venv venv
    venv\Scripts\activate
    pip install -r requirements.txt
    copy .env.example .env
    python manage.py migrate
    python manage.py createsuperuser
    python manage.py runserver

В `.env` задаются `SECRET_KEY`, `DEBUG`, `ALLOWED_HOSTS`. Замените `SECRET_KEY` на свой. Настройки рассчитаны на локальный запуск и демонстрацию.

## 3.3. Клиенты
- **Android:** адрес сервера задан в `Api.java` (`http://10.0.2.2:8000/api/`, это компьютер с точки зрения эмулятора).
- **Десктоп:** адрес сервера задан в `desktop_csharp/appsettings.json`.

## 3.4. Пути хранения баз данных
- Сервер: `web_django/db.sqlite3`.
- Телефон: `/data/data/com.technomarket.app/databases/shop.db`.

## 3.5. Резервная копия
Остановите сервер и скопируйте `web_django/db.sqlite3`.
