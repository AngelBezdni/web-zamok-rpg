# Сайт аккаунта Telegram RPG

Java-сервис на Maven: регистрация с кодом на почту, вход, профиль, Telegram-логин и оплата картой через Альфа-Банк.

## Настройки

Логины, пароли, адреса, секреты бота и реквизиты компании задаются только в `.env` рядом с `pom.xml`. Образец: `.env.example`. Файл `.env` в git не попадает.

## Почта Mail.ru

Письма уходят через SMTP Mail.ru. Адрес и пароль внешнего приложения: `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_FROM`.

## Эквайринг Альфа-Банка

Документация: REST `register.do` и `getOrderStatusExtended.do`.

В `.env` укажите:

```env
ALFA_API_URL=https://alfa.rbsuat.com/payment/rest
ALFA_USERNAME=
ALFA_PASSWORD=
ALFA_TOKEN=
ALFA_CALLBACK_SECRET=
PAYMENTS_SANDBOX=false
APP_PUBLIC_URL=https://ваш-сайт
```

Тестовый шлюз: `https://alfa.rbsuat.com/payment/rest`.  
Боевой шлюз для логина без префикса: `https://pay.alfabank.ru/payment/rest`.  
Для логина с префиксом `r-` или `i-`: `https://payment.alfabank.ru/payment/rest`.

Сайт регистрирует заказ, отправляет покупателя на `formUrl` и подтверждает оплату через callback или `getOrderStatusExtended.do`. Статус `orderStatus = 2` означает успешную оплату. Карта на наш сервер не попадает.

Callback: `{APP_PUBLIC_URL}/api/payments/alfa/notify`.  
Return URL: `{APP_PUBLIC_URL}/pay/success`.  
Fail URL: `{APP_PUBLIC_URL}/pay/fail`.

Пока логин Альфа-Банка не указан и `PAYMENTS_SANDBOX=true`, на локальном стенде можно провести тестовую оплату.

## Запуск

```powershell
docker compose up -d
$env:JAVA_HOME = "C:\Program Files\Java\jdk-25"
mvn spring-boot:run
```

Сайт: значение `APP_PUBLIC_URL` из `.env`.  
Параметры базы: `DB_URL`, `DB_USER`, `DB_PASSWORD`.

## Администратор

Учётка администратора создаётся из `ADMIN_USERNAME` и `ADMIN_PASSWORD` в `.env`.

Администратор видит число клиентов, платежи, статусы подписок и товары. Главный администратор может назначать и снимать других администраторов.

В профиле клиент видит данные аккаунта и может сменить пароль: текущий пароль, новый пароль и повтор.

## Регистрация

1. Указать логин, Telegram в формате `@goodsweetie`, почту и пароль.
2. Получить код на почту.
3. Ввести код. Только после этого пользователь записывается в базу.

## Оплата и доступ бота

1. В Telegram бот проверяет подписку.
2. Если подписки нет, бот присылает ссылку ` /pay?telegram=@username `.
3. Клиент входит на сайт и платит картой.
4. После статуса `orderStatus = 2` выдаётся товар: подписка на день, месяц или год либо пакет ходов. Стартовые цены: день 249 ₽, месяц 1 490 ₽, год 11 990 ₽, пакеты 79 / 199 ₽. Цены задаёт администратор в админке.
5. Подписка открывает игру на весь оплаченный срок без ограничения ходов. При покупке сохраняются время покупки, начало и окончание срока.
6. Пакеты дают фиксированные 40 или 120 ходов и продаются независимо от подписки. Новые ходы прибавляются к уже имеющемуся балансу пользователя.
7. Бот открывает доступ, пока подписка активна или на балансе есть ходы из пакетов. Пока подписка активна, ход не списывается с пакетного баланса.

Проверка для бота:

`GET /api/internal/subscription?telegramUsername=@goodsweetie`  
заголовок `X-Bot-Secret`

Секрет бота: `TELEGRAM_BIND_SECRET`.

В ответе: `subscriptionActive`, `unlimitedTurns`, `turnsBalance`, `accessGranted`, `startsAt`, `purchasedAt`, `expiresAt`, `payUrl`.

Списание хода:

`POST /api/internal/turns/consume`  
заголовок `X-Bot-Secret`  
тело: `{"telegramUsername":"@goodsweetie","turns":1}`

## Страницы для эквайринга

В подвале сайта: данные о компании, реквизиты, контакты, жалобы, политика конфиденциальности, пользовательское соглашение, публичная оферта, возврат и отмена.

Реквизиты и контакты заполняются полями `COMPANY_*` в `.env`.
