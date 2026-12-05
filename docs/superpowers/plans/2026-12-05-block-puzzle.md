# Block Puzzle Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Офлайн-гра Block Puzzle для Android, яка встановлюється з APK на власний телефон.

**Architecture:** Модуль `:core` (чистий Kotlin) містить правила, очки, математику перетягування та формат збереження і повністю покритий тестами. Модуль `:app` (Jetpack Compose) малює, приймає дотики, зберігає, відтворює звук і вібрацію.

**Tech Stack:** JDK 17, Gradle 8.10.2, Android Gradle Plugin 8.7.3, Kotlin 2.0.21, Compose BOM 2024.12.01, DataStore Preferences 1.1.1, JUnit 4.13.2.

**Spec:** `docs/superpowers/specs/2026-12-05-block-puzzle-design.md`

## Global Constraints

- `minSdk 26`, `compileSdk 35`, `targetSdk 35`; пакет `com.fg.blockpuzzle`.
- Єдиний дозвіл: `android.permission.VIBRATE`. Жодного `INTERNET`.
- Інтерфейс українською; тексти в `res/values/strings.xml`. Одна темна тема, лише портретна орієнтація.
- Поле 10×10, три фігури, фігури не обертаються.
- `:core` не імпортує `android.*` та `androidx.*`.
- Константи зміщення й магніту зібрані в `DragMath`.
- Коміти: Conventional Commits.

## Review Focus

1. Другий палець торкається іншої фігури під час перетягування: ігнорується (тест у Task 5).
2. Дзвінок або згортання посеред перетягування: фігура повертається в комірку, стан не змінюється (Task 5, перевірка в Task 6).
3. Пошкоджене збереження: гра не падає, починається нова партія, рекорд лишається (Task 4, 7).
4. Гру закрили на екрані кінця партії: після відкриття знову видно кінець партії, а не застиглу дошку (Task 4, 7).
5. Низький або вузький екран: уся гра вміщується, до нижнього рядка можна дотягнутися (Task 5).

## Файли

```
settings.gradle.kts, build.gradle.kts, gradle.properties, gradle/libs.versions.toml, .gitignore
core/build.gradle.kts
core/src/main/kotlin/com/fg/blockpuzzle/core/
    Shapes.kt  Board.kt  Game.kt  SaveCodec.kt  DragMath.kt  DragController.kt
core/src/test/kotlin/com/fg/blockpuzzle/core/   (тест на кожен файл)
app/build.gradle.kts, app/src/main/AndroidManifest.xml
app/src/main/kotlin/com/fg/blockpuzzle/
    MainActivity.kt  GameViewModel.kt  Storage.kt  Feedback.kt
    ui/GameScreen.kt  ui/BoardCanvas.kt  ui/Tray.kt  ui/Dialogs.kt  ui/ClearAnimation.kt  ui/Colors.kt
app/src/main/res/values/strings.xml, res/raw/*.wav
tools/make-sounds.mjs
```

---

### Task 1: Інструменти та порожній проєкт

**Files:** Create: файли Gradle, `.gitignore`, `core/build.gradle.kts`, `app/build.gradle.kts`, `AndroidManifest.xml`, `MainActivity.kt`, `strings.xml`

**Interfaces:** Produces: команди `.\gradlew.bat :core:test` та `.\gradlew.bat :app:assembleDebug`.

- [ ] **Step 1:** Встановити JDK 17: `winget install Microsoft.OpenJDK.17`. Перевірка: `java -version` показує 17.
- [ ] **Step 2:** Завантажити Android command-line tools з developer.android.com у `%LOCALAPPDATA%\Android\Sdk\cmdline-tools\latest`.
- [ ] **Step 3:** Попросити користувача самостійно прийняти ліцензії Google: `sdkmanager --licenses` (не приймати за користувача). Потім `sdkmanager "platform-tools" "platforms;android-35" "build-tools;35.0.0"`.
- [ ] **Step 4:** Створити проєкт із модулями `:core` (kotlin jvm) та `:app` (залежить від `:core`), Gradle wrapper 8.10.2, `local.properties` з `sdk.dir`. `.gitignore`: `.gradle/`, `build/`, `local.properties`, `keystore/`, `keystore.properties`, `*.apk`. `MainActivity` показує текст «Block Puzzle».
- [ ] **Step 5:** Run `.\gradlew.bat :core:test :app:assembleDebug`. Expected: `BUILD SUCCESSFUL`, є `app/build/outputs/apk/debug/app-debug.apk`.
- [ ] **Step 6:** Commit `chore: set up Android project`.

### Task 2: Фігури та поле

**Files:** Create: `core/.../Shapes.kt`, `Board.kt`; Test: `ShapesTest.kt`, `BoardTest.kt`

**Interfaces — Produces:**
```kotlin
data class Cell(val row: Int, val col: Int)
enum class ShapeKind(mask: String) { /* 18 */ ; val orientations: List<List<Cell>> }
data class Piece(val kind: ShapeKind, val orientation: Int) { val cells: List<Cell>; val width: Int; val height: Int }
data class Lines(val rows: List<Int>, val cols: List<Int>) { val count: Int }
data class Board(val cells: List<Int> = List(100) { 0 }) {   // 0 = порожньо, інакше kind.ordinal + 1
    fun colorAt(row: Int, col: Int): Int
    fun canPlace(piece: Piece, origin: Cell): Boolean
    fun place(piece: Piece, origin: Cell): Board
    fun fullLines(): Lines
    fun clear(lines: Lines): Board
    fun fitsAnywhere(piece: Piece): Boolean
    companion object { const val SIZE = 10 }
}
```
Маски (рядки через `/`), у такому порядку:
`SINGLE "#"`, `I2 "##"`, `I3 "###"`, `I4 "####"`, `I5 "#####"`, `O2 "##/##"`, `O3 "###/###/###"`, `RECT "###/###"`, `CORNER3 "##/#."`, `L "#./#./##"`, `J ".#/.#/##"`, `CORNER5 "###/#../#.."`, `T "###/.#."`, `S ".##/##."`, `Z "##./.##"`, `PLUS ".#./###/.#."`, `DIAG2 "#./.#"`, `DIAG3 "#../.#./..#"`.
Положення = різні повороти маски на 90° (без дзеркалення), клітинки нормалізовані до (0,0).

- [ ] **Step 1: Тести**
```kotlin
@Test fun `18 kinds and 42 orientations`() {
    assertEquals(18, ShapeKind.entries.size)
    assertEquals(listOf(1,2,2,2,2,1,1,2,4,4,4,4,4,2,2,1,2,2), ShapeKind.entries.map { it.orientations.size })
    assertEquals(42, ShapeKind.entries.sumOf { it.orientations.size })
}
@Test fun `cannot place outside or over a block`() {
    val o2 = Piece(ShapeKind.O2, 0)
    assertFalse(Board().canPlace(o2, Cell(9, 0)))
    assertFalse(Board().canPlace(o2, Cell(0, -1)))
    assertFalse(Board().place(o2, Cell(0, 0)).canPlace(o2, Cell(1, 1)))
}
@Test fun `row and column clear together without gravity`() {
    var b = Board()
    val dot = Piece(ShapeKind.SINGLE, 0)
    for (i in 0..9) { b = b.place(dot, Cell(5, i)); if (i != 5) b = b.place(dot, Cell(i, 5)) }
    b = b.place(dot, Cell(0, 0))
    val lines = b.fullLines()
    assertEquals(Lines(listOf(5), listOf(5)), lines)
    val after = b.clear(lines)
    assertEquals(1, after.cells.count { it != 0 })
    assertTrue(after.colorAt(0, 0) != 0)
}
```
- [ ] **Step 2:** `.\gradlew.bat :core:test` → FAIL (не компілюється).
- [ ] **Step 3:** Реалізувати за інтерфейсом.
- [ ] **Step 4:** `.\gradlew.bat :core:test` → PASS.
- [ ] **Step 5:** Commit `feat: add shapes and board`.

### Task 3: Правила партії

**Files:** Create: `core/.../Game.kt`; Test: `GameTest.kt`

**Interfaces — Consumes:** Task 2. **Produces:**
```kotlin
data class GameState(val board: Board, val tray: List<Piece?>, val score: Int, val best: Int, val combo: Int)
data class ClearedCell(val cell: Cell, val color: Int)
data class MoveResult(val state: GameState, val placed: List<Cell>, val cleared: List<ClearedCell>, val lines: Lines, val points: Int)
object Game {
    fun newGame(best: Int, random: Random): GameState
    fun deal(board: Board, random: Random): List<Piece>
    fun move(state: GameState, slot: Int, origin: Cell, random: Random): MoveResult?  // null = хід неможливий
    fun isOver(state: GameState): Boolean
    fun linePoints(lines: Int, combo: Int): Int   // 10 * n * (n + 1) / 2 * combo
}
```
`combo` = кількість ходів поспіль із зникненням, включно з поточним; без зникнення 0.
`deal`: тричі (рівноймовірна фігура з 18 → рівноймовірне положення); якщо жодна не вміщується, випадкову комірку замінити фігурою, обраною так само лише серед тих, що вміщуються.

- [ ] **Step 1: Тести** (допоміжна `boardOf(vararg filled: Cell)`)
```kotlin
@Test fun `line points`() {
    assertEquals(listOf(10, 30, 60, 100, 150), (1..5).map { Game.linePoints(it, 1) })
    assertEquals(90, Game.linePoints(2, 3))
    assertEquals(0, Game.linePoints(0, 0))
}
```
- `placing scores one point per cell and resets combo`: O2 на порожнє поле при `combo = 2` → `points == 4`, `combo == 0`, `tray[slot] == null`.
- `consecutive clears multiply`: два ходи, кожен закриває рядок кубиком → points 11, потім 21; `combo == 2`.
- `combo survives a new deal`: останньою фігурою трійки закрити рядок → `combo == 1`, у `tray` три фігури.
- `best follows score`: `best >= score` після ходу; більший старий `best` не зменшується.
- `invalid move returns null`: зайнята клітинка; порожня комірка; `slot = 3`.
- `deal always has a fitting piece`: поле, заповнене все, крім клітинок (r, r) для r у 0..9 та ще (0, 9); для seed 0..999 `deal(...).any(board::fitsAnywhere)`.
- `over only when no remaining piece fits`: те саме поле, `tray = [null, O3, null]` → true; з `SINGLE` → false.
- [ ] **Step 2:** Тести → FAIL.
- [ ] **Step 3:** Реалізувати.
- [ ] **Step 4:** Тести → PASS.
- [ ] **Step 5:** Commit `feat: add game rules and scoring`.

### Task 4: Формат збереження

**Files:** Create: `core/.../SaveCodec.kt`; Test: `SaveCodecTest.kt`

**Interfaces — Produces:** `object SaveCodec { fun encode(s: GameState): String; fun decode(text: String): GameState? }`. Текстовий формат із номером версії `1` на початку; без сторонніх бібліотек.

- [ ] **Step 1: Тести**
  - `round trip`: стан із блоками, однією використаною коміркою, `combo = 3` → `assertEquals(s, decode(encode(s)))`.
  - `bad input returns null`: `""`, `"garbage"`, обрізаний рядок, невідома версія, невідома фігура, `orientation = 9`, поле з 99 клітинок.
  - `finished game stays finished`: `Game.isOver(decode(encode(over))!!)` → true.
- [ ] **Step 2:** FAIL. **Step 3:** Реалізувати. **Step 4:** PASS.
- [ ] **Step 5:** Commit `feat: add save format`.

### Task 5: Математика перетягування та макет

**Files:** Create: `core/.../DragMath.kt`, `DragController.kt`; Test: `DragMathTest.kt`, `DragControllerTest.kt`

**Interfaces — Produces:**
```kotlin
data class Point(val x: Float, val y: Float)
data class Layout(val cell: Float, val boardLeft: Float, val boardTop: Float, val trayTop: Float, val trayHeight: Float)
object DragMath {
    const val LIFT_CELLS = 2f; const val SIDE_CELLS = 1f; const val SNAP_RADIUS = 1f
    const val HEADER_CELLS = 2.5f; const val TRAY_CELLS = 4f
    fun layout(width: Float, height: Float): Layout          // cell = min(width / 10.4, height / (10 + HEADER_CELLS + TRAY_CELLS))
    fun sideShift(fingerX: Float, width: Float, cell: Float): Float
    fun liftedTopLeft(finger: Point, width: Float, cell: Float, piece: Piece): Point
    fun snap(board: Board, piece: Piece, col: Float, row: Float): Cell?  // найближча дозволена позиція в межах SNAP_RADIUS
}
class DragController {
    val activeSlot: Int?
    fun start(slot: Int, pointerId: Long): Boolean
    fun owns(pointerId: Long): Boolean
    fun finish(pointerId: Long): Int?   // повертає slot
    fun cancel()
}
```
Бічне зміщення: `u = fingerX / width`; кусково-лінійне: 0 при u=0, `+SIDE_CELLS*cell` при 0.25, 0 при 0.5, `-SIDE_CELLS*cell` при 0.75, 0 при 1.
Низ піднятої фігури = `finger.y - LIFT_CELLS*cell`; центр по x = `finger.x + sideShift`.

- [ ] **Step 1: Тести** (`width = 1040f`, `cell = 100f`)
  - `shift is zero at edges and middle`: x = 0, 520, 1040 → 0; x = 260 → 100; x = 780 → -100.
  - `piece is above finger`: низ фігури = `finger.y - 200`.
  - `horizontal position is monotonic`: x від 0 до 1040 із кроком 1 → left не спадає.
  - `every column and the bottom row are reachable`: для `layout(1080f, 1920f)`, `layout(720f, 1280f)`, `layout(1080f, 1600f)`, `layout(1600f, 2000f)` і кожного з 42 положень: existує палець у межах екрана, для якого `snap` на порожньому полі дає стовпець 0, останній стовпець та останній рядок.
  - `layout fits`: `trayTop + trayHeight <= height` і поле в межах ширини.
  - `snap picks nearest free`: порожнє поле, (2.4, 3.6) → `Cell(4, 2)`; позиція далі ніж 1 від будь-якої дозволеної → null; зайнята клітинка → сусідня в радіусі.
  - `second finger is ignored`: `start(0, 1)` true, `start(1, 2)` false, `finish(2)` null, `finish(1)` 0.
  - `cancel releases`: після `cancel()` `activeSlot == null`, `start` знову true.
- [ ] **Step 2:** FAIL. **Step 3:** Реалізувати. **Step 4:** PASS.
- [ ] **Step 5:** Commit `feat: add drag math`.

### Task 6: Ігровий екран

**Files:** Create: `app/.../GameViewModel.kt`, `ui/GameScreen.kt`, `ui/BoardCanvas.kt`, `ui/Tray.kt`, `ui/Colors.kt`; Modify: `MainActivity.kt`, `AndroidManifest.xml` (`screenOrientation="portrait"`)

**Interfaces — Consumes:** Task 2–5. **Produces:**
```kotlin
class GameViewModel : ViewModel() {
    val state: StateFlow<GameState>
    val lastMove: SharedFlow<MoveResult>
    fun place(slot: Int, origin: Cell)
    fun restart()
}
@Composable fun GameScreen(vm: GameViewModel, onSettings: () -> Unit)
```

- [ ] **Step 1:** Макет за `DragMath.layout` у межах безпечної області (без системних панелей): рахунок, рекорд із ★, кнопка ⚙, «Комбо ×N» при `combo >= 2`, поле, три комірки.
- [ ] **Step 2:** Перетягування через `pointerInput` і `DragController`; зона дотику — вся комірка. Скасований жест та `ON_PAUSE` викликають `cancel()`.
- [ ] **Step 3:** Під час перетягування: фігура розміром клітинок поля, напівпрозора тінь у позиції `snap`, підсвічування рядків і стовпців із `board.place(...).fullLines()`. Відпускання з тінню → `place`.
- [ ] **Step 4:** `.\gradlew.bat :core:test :app:assembleDebug` → `BUILD SUCCESSFUL`.
- [ ] **Step 5:** Перевірка на телефоні (користувач вмикає налагодження по USB; `adb install -r app\build\outputs\apk\debug\app-debug.apk`): крайні клітинки досяжні, палець не закриває фігуру, другий палець нічого не ламає, згортання посеред перетягування повертає фігуру.
- [ ] **Step 6:** Commit `feat: add game screen with drag and drop`.

### Task 7: Збереження та віконця

**Files:** Create: `app/.../Storage.kt`, `ui/Dialogs.kt`; Modify: `GameViewModel.kt`, `MainActivity.kt`, `strings.xml`

**Interfaces — Produces:**
```kotlin
data class Settings(val sound: Boolean = true, val vibration: Boolean = true)
class Storage(context: Context) {
    suspend fun load(random: Random): GameState      // пошкоджене або відсутнє збереження → newGame(best)
    suspend fun save(state: GameState)               // пише save і окремо best
    val settings: Flow<Settings>
    suspend fun setSettings(s: Settings)
}
```

- [ ] **Step 1:** DataStore із ключами `save`, `best`, `sound`, `vibration`; зберігати після кожного ходу та `restart`. До завершення `load` ходи не приймаються.
- [ ] **Step 2:** Віконце налаштувань: «Звук», «Вібрація», «Нова гра» з підтвердженням. Віконце кінця партії, коли `Game.isOver(state)`: «Кінець гри», рахунок, рекорд, «Новий рекорд!» якщо `score == best && score > 0`, «Ще раз».
- [ ] **Step 3:** `.\gradlew.bat :app:assembleDebug` → `BUILD SUCCESSFUL`.
- [ ] **Step 4:** На телефоні: закрити застосунок із недавніх → партія та рекорд на місці; закрити на кінці партії → віконце знову видно. Пошкоджене збереження: тимчасово записати `save = "garbage"` → нова партія, рекорд лишився.
- [ ] **Step 5:** Commit `feat: add persistence and dialogs`.

### Task 8: Анімація, звук, вібрація

**Files:** Create: `ui/ClearAnimation.kt`, `app/.../Feedback.kt`, `tools/make-sounds.mjs`, `res/raw/place.wav`, `clear.wav`, `combo.wav`; Modify: `GameScreen.kt`, `AndroidManifest.xml` (VIBRATE)

**Interfaces — Consumes:** `lastMove`, `Settings`. **Produces:** `class Feedback(context: Context) { fun play(result: MoveResult, settings: Settings); fun release() }`

- [ ] **Step 1:** Анімація 400 мс із `result.cleared`: спалах, потім клітинки зменшуються й розлітаються хвилею (затримка за відстанню від `placed`). Малюється поверх поля, дотиків не блокує.
- [ ] **Step 2:** `node tools/make-sounds.mjs` синтезує три WAV (16-біт моно). `SoundPool`; швидкість відтворення combo = `min(1f + 0.1f * (combo - 2), 2f)`.
- [ ] **Step 3:** Вібрація: постановка 15 мс; зникнення 40 мс; комбо (`combo >= 2`) візерунок 30-40-60 мс. Вимкнені налаштування — тиша.
- [ ] **Step 4:** `.\gradlew.bat :core:test :app:assembleDebug` → `BUILD SUCCESSFUL`.
- [ ] **Step 5:** На телефоні користувач оцінює анімацію, звуки, вібрацію та обидва вимикачі.
- [ ] **Step 6:** Commit `feat: add clear animation, sound and haptics`.

### Task 9: Фінальна збірка

**Files:** Modify: `app/build.gradle.kts`, `AndroidManifest.xml`; Create: іконка застосунку, `README.md`, `keystore/` (не в Git)

- [ ] **Step 1:** Векторна іконка; назва «Block Puzzle».
- [ ] **Step 2:** `keytool` створює ключ у `keystore/`, паролі в `keystore.properties`; `release` підписується ним. Попередити користувача зберегти копію ключа.
- [ ] **Step 3:** `.\gradlew.bat :core:test :app:assembleRelease` → `BUILD SUCCESSFUL`; `aapt dump permissions` не показує `INTERNET`.
- [ ] **Step 4:** README: збірка та встановлення. Debug-версію перед встановленням release треба видалити (інший підпис).
- [ ] **Step 5:** Користувач встановлює release APK і грає партію.
- [ ] **Step 6:** Commit `feat: add release build`.
