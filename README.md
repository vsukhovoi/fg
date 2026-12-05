# Block Puzzle

Офлайн-гра для Android: поле 10×10, три фігури за раз.

## Збирання

Потрібні JDK 17 та Android SDK (`platforms/android-35`, `build-tools/35.0.0`).
Шлях до SDK записується в `local.properties` (`sdk.dir=...`).

```powershell
$env:JAVA_HOME = "C:\Program Files\Microsoft\jdk-17.0.21.103-hotspot"
.\gradlew.bat :core:test :app:assembleRelease
```

Готовий файл: `app\build\outputs\apk\release\app-release.apk`.

## Встановлення

**Кабелем:** увімкніть на телефоні налагодження по USB і виконайте

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" install -r app\build\outputs\apk\release\app-release.apk
```

**Без кабелю:** перекиньте APK на телефон, відкрийте його й дозвольте встановлення з цього джерела.

Якщо раніше стояла debug-версія, спершу видаліть її: у неї інший підпис.

## Ключ підпису

`keystore\release.jks` та `keystore.properties` не зберігаються в Git. Зробіть копію обох файлів:
без них нову версію не вдасться встановити поверх старої, і рекорд буде втрачено.

## Що де

- `core/` : правила, очки, перетягування, збереження (з тестами). Налаштування магніту в `DragMath.kt`.
- `app/` : екран, звук, вібрація.
- `tools/make-sounds.mjs` : генерує звуки.
