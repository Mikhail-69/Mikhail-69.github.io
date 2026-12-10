# GlitchTip и RuStore: подробный план подключения

Документ-бланк. Отмечайте пункты по мере выполнения.

---

## Часть 1. GlitchTip (сбор ошибок)

GlitchTip — self-hosted/SaaS сервис трекинга ошибок, совместимый с Sentry SDK. Нужен, чтобы видеть падения Flutter, веба и Java-приложения.

### 1.1. Выбрать вариант размещения

- [ ] Вариант A: SaaS `https://glitchtip.com` (быстрее, но данные на чужом сервере).
- [ ] Вариант B: self-hosted на своём сервере (например, `mvs-cloud`) через Docker Compose.

Для варианта B (кратко, выполнять на сервере, не в репозитории):

```yaml
# docker-compose.glitchtip.yml (пример, не коммитить пароли)
services:
  postgres:
    image: postgres:16
    environment:
      POSTGRES_DB: glitchtip
      POSTGRES_USER: glitchtip
      POSTGRES_PASSWORD: <ПАРОЛЬ>
    volumes:
      - glitchtip-pg:/var/lib/postgresql/data
  redis:
    image: redis:7
  web:
    image: glitchtip/glitchtip
    depends_on: [postgres, redis]
    environment:
      DATABASE_URL: postgres://glitchtip:<ПАРОЛЬ>@postgres:5432/glitchtip
      REDIS_URL: redis://redis:6379/0
      SECRET_KEY: <СЛУЧАЙНАЯ_СТРОКА>
      GLITCHTIP_DOMAIN: https://errors.example.com
      ENABLE_OPEN_USER_REGISTRATION: "false"
    ports:
      - "8000:8080"
volumes:
  glitchtip-pg:
```

- [ ] Настроить reverse proxy (Caddy/Nginx) и HTTPS.
- [ ] Создать администратора: `docker compose exec web ./manage.py createsuperuser`.

### 1.2. Создать проект и получить DSN

- [ ] Войти в GlitchTip.
- [ ] Создать Organization (например, `Mikhail-69`).
- [ ] Создать Project типа `Flutter` / `JavaScript` / `Android` (можно отдельные проекты).
- [ ] Скопировать DSN вида `https://<key>@errors.example.com/<project-id>`.

DSN не является паролем, но не стоит публиковать его в открытом виде. Хранить в GitHub Secrets / `.env` / `--dart-define`.

### 1.3. Flutter (`flutter_project`)

- [ ] Добавить зависимость:

```sh
cd flutter_project
flutter pub add sentry_flutter
```

- [ ] Инициализировать в `lib/main.dart` (пример):

```dart
import 'package:sentry_flutter/sentry_flutter.dart';

Future<void> main() async {
  await SentryFlutter.init(
    (options) {
      options.dsn = const String.fromEnvironment('GLITCHTIP_DSN');
      options.environment = const String.fromEnvironment(
        'APP_ENV',
        defaultValue: 'production',
      );
      options.tracesSampleRate = 0.2;
    },
    appRunner: () async {
      // текущая инициализация Firebase + runApp
    },
  );
}
```

- [ ] Передавать DSN при сборке:

```sh
flutter build web --release --dart-define=GLITCHTIP_DSN=https://...
flutter build apk --release --dart-define=GLITCHTIP_DSN=https://...
```

- [ ] В CI добавить `GLITCHTIP_DSN` в Repository secrets и передавать через `--dart-define`.

### 1.4. Веб-сайт

- [ ] Подключить Sentry browser SDK в общий скрипт (например, `js/monitoring.js`):

```html
<script src="https://browser.sentry-cdn.com/8.x.x/bundle.min.js"></script>
<script>
  Sentry.init({
    dsn: 'https://<key>@errors.example.com/<project-id>',
    environment: 'production',
    tracesSampleRate: 0.2,
  });
</script>
```

- [ ] Не хардкодить DSN в публичном репозитории, если это критично; подставлять при деплое через переменную окружения.

### 1.5. Java Android (`Java_приложение_Михаил`)

- [ ] Добавить зависимость в `app/build.gradle.kts`:

```kotlin
dependencies {
    implementation("io.sentry:sentry-android:8.x.x")
}
```

- [ ] Инициализировать в `MainActivity.onCreate`:

```java
Sentry.init(options -> {
    options.setDsn(BuildConfig.SENTRY_DSN);
    options.setEnvironment("production");
});
```

- [ ] Прокинуть DSN через `buildConfigField` из Gradle-свойства/CI-секрета.

### 1.6. Проверка

- [ ] Отправить тестовую ошибку в каждом приложении.
- [ ] Убедиться, что событие появилось в GlitchTip.
- [ ] Проверить, что DSN не попал в git (`git grep` по ключу).

---

## Часть 2. RuStore (публикация Android)

RuStore — российский магазин приложений. Нужна release-подпись и аккаунт разработчика.

### 2.1. Подготовить release-keystore

- [ ] Сгенерировать keystore (не коммитить):

```sh
keytool -genkeypair \
  -v \
  -keystore ~/keystores/college-release.jks \
  -alias college \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000
```

- [ ] Создать `android/key.properties` (в `.gitignore`):

```properties
storePassword=<ПАРОЛЬ>
keyPassword=<ПАРОЛЬ>
keyAlias=college
storeFile=/home/<user>/keystores/college-release.jks
```

- [ ] Убедиться, что `key.properties`, `*.jks`, `*.keystore` в `.gitignore`.

### 2.2. Настроить подпись в Flutter (`flutter_project/android/app/build.gradle.kts`)

- [ ] Добавить чтение `key.properties` и `signingConfigs.release`.
- [ ] Подключить `signingConfig` к `buildTypes.release`.
- [ ] Проверить сборку:

```sh
cd flutter_project
flutter build appbundle --release
# или
flutter build apk --release
```

- [ ] Проверить подпись:

```sh
apksigner verify --print-certs build/app/outputs/bundle/release/app-release.aab
```

(для AAB используйте `bundletool` или проверьте через `jarsigner -verify`).

### 2.3. Java-приложение (`Java_приложение_Михаил`)

- [ ] Аналогично настроить `signingConfigs.release` в `app/build.gradle.kts`.
- [ ] Собрать `./gradlew bundleRelease` или `assembleRelease`.
- [ ] Проверить подпись.

### 2.4. Аккаунт RuStore

- [ ] Зарегистрироваться: `https://console.rustore.ru/`.
- [ ] Подтвердить аккаунт разработчика (данные, документы, если нужно).
- [ ] Создать приложение в консоли.

### 2.5. Карточка приложения

- [ ] Название, короткое и полное описание.
- [ ] Иконка (512×512 PNG).
- [ ] Скриншоты (телефон/планшет, минимум 2–3).
- [ ] Категория, возрастной рейтинг.
- [ ] Политика конфиденциальности (URL).
- [ ] Контактные данные разработчика.

### 2.6. Загрузка и тестирование

- [ ] Загрузить AAB/APK в раздел «Версии».
- [ ] Создать внутренний тест-трек, добавить тестировщиков.
- [ ] Установить и проверить сборку на устройстве.
- [ ] Исправить замечания.

### 2.7. Публикация

- [ ] Отправить версию на модерацию.
- [ ] Дождаться проверки.
- [ ] Опубликовать в production.
- [ ] Сохранить release keystore в надёжном месте (потеря = невозможность обновлять приложение).

### 2.8. CI (опционально)

- [ ] Добавить keystore в GitHub Secrets как base64:

```sh
base64 -w0 ~/keystores/college-release.jks
```

- [ ] В workflow декодировать в файл, создать `key.properties`, собрать `bundleRelease`.
- [ ] Загружать AAB как artifact.

---

## Чек-лист перед публикацией

- [ ] `flutter analyze` и `flutter test` проходят.
- [ ] Release-сборка запускается без ошибок.
- [ ] Подпись проверена.
- [ ] DSN и keystore не в git.
- [ ] Политика конфиденциальности доступна.
- [ ] Скриншоты и иконка соответствуют требованиям RuStore.
- [ ] Версия (`versionCode`, `versionName`) увеличена.
