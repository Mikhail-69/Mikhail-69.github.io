# CHANGELOG проекта «Мобильная разработка»

Текущий этап описан по состоянию на 2026-12-20.

## Что уже реализовано (текущий этап)

### Сайт (GitHub Pages, `Mikhail-69/Mikhail-69.github.io`)

- Существующие учебные страницы: `index.html`, `auth.html`, `register.html`, `firebase.html`, `firebase-realtime.html`, `supabase.html`, `supabase-realtime.html`.
- Вход через Google и GitHub (Firebase Auth, compat SDK), профиль пользователя, выход.
- Firebase Realtime Database: чтение и добавление записей.
- Отдельная страница `firestore.html` + `js/firestore.js` + `js/firestore-data.js`: вход через Google/GitHub и чтение/добавление/удаление записей Cloud Firestore после входа.
- Правила безопасности Firestore в `firestore.rules`: чтение только авторизованным, создание с валидацией полей и `ownerUid`, удаление/изменение только владельцем.
- Тесты логики формы: `tests/firestore-data.test.js`, запуск через `npm run test:web`.

### Flutter-приложение (`flutter_project/`)

- Вход через Firebase Auth: Google (web + Android), GitHub (web popup, Android через `signInWithProvider`).
- Экран входа и экран данных после входа.
- Чтение, добавление и удаление студентов в Cloud Firestore через `StudentRepository`.
- GIF-индикатор загрузки в `assets/loading.gif`.
- Firebase-конфигурация: `lib/firebase_options.dart` с `currentPlatform` (web/Android).
- Виджет-тесты: `test/widget_test.dart` (6 сценариев).
- Flutter Web-платформа добавлена, сборка проверена.

### CI/CD

- `.github/workflows/android-release.yml` — сборка Android APK Flutter.
- `.github/workflows/flutter-web-pages.yml` — сборка Flutter Web и публикация сайта + `/flutter/` на GitHub Pages через `actions/deploy-pages`.
- `.github/workflows/java-android.yml` — сборка и тесты отдельного Java-проекта, артефакт debug APK.

### Java Android (`Java_приложение_Михаил/`)

- Отдельное нативное Android-приложение на Java.
- `EditText` + `FloatingActionButton`: кнопка увеличивает счётчик и обновляет текст (`Нажатий: N` или `Текст (N)`).
- Unit-тесты `CounterModelTest`.
- Сборка `assembleDebug` и APK проверены.

### Проверки, которые проходят

- `npm run test:web` — 3/3.
- `dart analyze` — без ошибок.
- `flutter test` — 6/6.
- `flutter build web --release --base-href /flutter/` — успешно.
- `flutter build apk --debug` — успешно.
- `./gradlew testDebugUnitTest` и `./gradlew assembleDebug` в Java-проекте — успешно.

### Требует ручных действий (вне репозитория)

- Firebase Console: провайдеры Google/GitHub включены; `firestore.rules` (включая `push_tokens`) опубликованы; добавить домен `mikhail-69.github.io` в Authorized domains при необходимости.
- Flutter Android: приложение зарегистрировано, `google-services.json`, `appId` и debug SHA-1 добавлены; при необходимости добавить SHA-1/SHA-256 release-ключа и проверить на устройстве.
- GitHub Pages публикуется через Actions (workflow `flutter-web-pages.yml`); GlitchTip настроен, RuStore: приложение ожидает модерации.

## Журнал изменений

### 2026-12-10

- Продолжена работа после Copilot: проверены и исправлены Flutter Firebase-опции (`currentPlatform`), обновлён `main.dart`.
- Java-приложение переделано под простое `EditText` + `FloatingActionButton` со счётчиком, обновлены layout, manifest, Gradle-зависимости, тесты и README.
- Повторно пройдены проверки: web-тесты, `dart format/analyze`, `flutter test`, сборки Flutter Web/APK, Java unit-тесты и APK.
- Добавлен этот `CHANGELOG.md`.

### 2026-12-10 (второй push)

- Добавлен подробный план подключения GlitchTip (Flutter, web, Java) и RuStore (release-подпись, сборка AAB, консоль, публикация): `.opencode/GLITCHTIP_RUSTORE.md`.
- Уточнено, что Firebase-провайдеры Google/GitHub уже включены, Android-приложение в Firebase зарегистрировано.

### 2026-12-13

- `firestore.rules` расширены на три коллекции: `students`, `students_nastya`, `students_masha`.
- Коллекция Flutter вынесена в `lib/config/app_config.dart`; `StudentRepository` использует `AppConfig.studentsCollection`.
- Настроена release-подпись Flutter для RuStore: keystore `~/keystores/college-release.jks`, `android/key.properties` (в `.gitignore`), собран подписанный `app-release.aab`.
- Workflow GitHub Pages обновлён: надёжное копирование статики и поддержка каталога `auth/`.
- Проекты Ксюши и Маши подтянуты к текущему уровню: коллекции `students_nastya`/`students_masha`, Firestore-страница, Flutter Firebase Auth + Firestore, web-сборка, тесты, workflow, Java-приложение.

### 2026-12-14

- Firestore Database создана в регионе `europe-west1`; правила из `firestore.rules` опубликованы для `students`, `students_nastya`, `students_masha`.
- GlitchTip/Sentry подключён во всех трёх приложениях: web (`@sentry/browser`), Flutter (`sentry_flutter 10.8.0`), Java Android (`io.sentry:sentry-android:8.68.0`).
- Web: добавлен `js/monitoring.js` и локальный `js/sentry.bundle.min.js` (Sentry browser 8.47.0), подключены на всех страницах; environment `mikhail`.
- Flutter: `SentryFlutter.init` в `main.dart`, DSN через `--dart-define=SENTRY_DSN`, environment `mikhail`, `tracesSampleRate = 0.01`, `enableAutoSessionTracking = false`.
- Java: Sentry Android auto-init через `AndroidManifest.xml` (DSN, environment, sample rate, отключён auto session tracking).
- Пересобраны Flutter Web и release AAB с Sentry; `dart analyze`, `flutter test`, Java `assembleDebug` проходят.
- Java: настроена release-подпись через `key.properties` (файл в `.gitignore`), `app/build.gradle.kts` и `.gitignore` обновлены; собраны подписанные APK 8,45 MiB и AAB 5,9 MiB.
- Добавлена страница `privacy.html` с описанием обработки данных для сайта и приложений; ссылка добавлена в футер `index.html`.
- В Java-приложение добавлена ссылка «Политика конфиденциальности», открывающая `privacy.html`; release APK пересобран.
- В RuStore создано приложение `College Java App` и черновик версии `2065026534`: загружен release APK, заполнены технические сведения, карточка, иконка 512×512 и три скриншота 1080×1920, выбрана автоматическая публикация после модерации.

### 2026-12-20

- Добавлен блок web push через Firebase Cloud Messaging: `push.html`, `js/push.js`, `js/push-config.js`, `firebase-messaging-sw.js`, ссылки в навигации.
- `firestore.rules`: добавлена коллекция `push_tokens` с доступом только владельцу; для отправки используется Admin SDK.
- Добавлены скрипты `tools/send_push.js` (Node.js, `firebase-admin`) и `tools/send_push.py` (Python, `firebase-admin`), `.gitignore` для сервисных ключей.
- Flutter: добавлены `firebase_messaging 17.2.0`, `PushNotificationsPage` с `FutureBuilder` и переход через `Navigator.push`; widget-тест на открытие страницы и токен.
- Java: добавлены `firebase-messaging 26.0.3`, `minSdk 24`, кнопка получения FCM-токена, `CollegeMessagingService`; сборки и unit-тесты проходят.
- README и README Java-приложения обновлены.
- Проверки: `npm run test:web`, `node --check`, `python3 -m py_compile`, `dart analyze`, `flutter test` (6/6), `flutter build web`, `flutter build apk --debug`, `./gradlew testDebugUnitTest assembleDebug` проходят.
- Публичный VAPID-ключ прописан в `js/push-config.js` и `AppConfig.firebaseVapidKey`.
- В Firebase Console зарегистрированы Android-приложения `com.example.college_app`, `com.example.college_app_nastya`, `com.example.college_app_masha`, `ru.mikhail.collegejava`, `ru.nastya.collegejava`, `ru.maria.collegejava` (проект `college-7ceff`); для всех добавлен SHA-1 debug-ключа и скачан общий `google-services.json`.
- `google-services.json` добавлен в `flutter_project/android/app/` и `Java_*/app/`; в `firebase_options.dart` и `FirebasePushConfig` прописаны реальные Android `appId` и API key.
- Правила `firestore.rules` с `push_tokens` опубликованы в Firebase Console; после push workflow успешно завершились, live-страницы `push.html` и VAPID-ключ доступны на всех трёх сайтах; тестовое сообщение из Firebase Console доставлено на все три сайта (service worker показал уведомление).
- Осталось вручную: добавить JSON сервисного аккаунта (не в git) для реальной отправки Node.js/Python и при необходимости release SHA-1/SHA-256; проверить FCM на устройстве.

> Правило: при каждом следующем push добавлять новую запись в раздел «Журнал изменений» с датой и кратким списком выполненного.
