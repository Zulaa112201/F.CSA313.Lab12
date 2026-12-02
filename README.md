# Лаборатори №12: Загварт суурилсан тест ба мини model checker

**Овог нэр:** Э.Номинзул
**Оюутны код:** B242270082
**Хичээл:** F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)

### Орчин

```
$ java -version
openjdk version "17.0.13" 2024-10-15
OpenJDK Runtime Environment Temurin-17.0.13+11 (build 17.0.13+11)
OpenJDK 64-Bit Server VM Temurin-17.0.13+11 (build 17.0.13+11, mixed mode, sharing)

$ mvn -version
Apache Maven 3.9.9 (8e8579a9e76f7d015ee5ec7bfcdc97d260186937)
Maven home: C:\Users\Dell\OneDrive\MyJavaProject\apache-maven-3.9.9
Java version: 17.0.13, vendor: Eclipse Adoptium, runtime: C:\Program Files\Eclipse Adoptium\jdk-17.0.13.11-hotspot
Default locale: en_US, platform encoding: Cp1252
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

### Нотолгооны файлууд (`results/`)

| Файл | Команд | Үр дүн |
|---|---|---|
| `mvn-test-B.txt` | `mvn clean test` (Хэсэг B) | Tests run: 16, Failures: 0 — BUILD SUCCESS |
| `checker-bug.txt` | `mvn test -Dtest=ExplorerTest` (засварын өмнө) | 4095 шалгасан, 196 зөрчилтэй — BUILD FAILURE |
| `mvn-test-regression-red.txt` | `mvn test -Dtest=GumballMachineTest` (D1) | Tests run: 17, Failures: 1 — BUILD FAILURE |
| `checker-clean.txt` | `mvn test -Dtest=ExplorerTest` (D2-ийн дараа) | 4095 шалгасан, 0 зөрчилтэй — BUILD SUCCESS |
| `mvn-test-final.txt` | `mvn clean test` (D2-ийн дараа) | Tests run: 18, Failures: 0 — BUILD SUCCESS |

---

## Хэсэг A: Бохь зарагч машины FSM (Mermaid)

Шошгын хэлбэр: `event [guard] / activity (буцаах утга)`. `g` = `gumballs` (үлдэгдэл бохь).

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / үл тоомсорлоно (false)
    IDLE --> IDLE : turnCrank / үл тоомсорлоно (false)
    IDLE --> IDLE : refill(n) [n > 0] / g += n (true)

    READY --> READY : insertCoin / илүү зоосыг буцаана (false)
    READY --> IDLE : ejectCoin / зоос буцаана, hasCoin=false (true)
    READY --> IDLE : turnCrank [g > 1] / бохь гаргана, g--, hasCoin=false (true)
    READY --> SOLD_OUT : turnCrank [g == 1] / бохь гаргана, g=0, hasCoin=false (true)
    READY --> READY : refill(n) [n > 0] / g += n (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / зоосыг шууд буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / үл тоомсорлоно (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / үл тоомсорлоно (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / g += n (true)
```

Нийт 13 шилжилт (IDLE 4, READY 5, SOLD_OUT 4) + эхлэлийн 2. `refill(n)` `[n <= 0]` нь дурын төлөвт `false` буцааж юу ч өөрчлөхгүй (өөр рүүгээ буцах шилжилт) — диаграмыг ачаалахгүйн тулд зөвхөн хүснэгтэд тэмдэглэв.

---

## Хэсэг B: Шилжилтийн 100% хамралттай тестүүд

Тест файл: [`src/test/java/mn/edu/must/sqat/GumballMachineTest.java`](src/test/java/mn/edu/must/sqat/GumballMachineTest.java)

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|---|---|---|---|---|
| S1 | [*] | new GumballMachine(n) | n > 0 | IDLE | `init_positiveGumballs_goesToIdle` |
| S2 | [*] | new GumballMachine(n) | n == 0 | SOLD_OUT | `init_zeroGumballs_goesToSoldOut` |
| T1 | IDLE | insertCoin | — | READY | `idle_insertCoin_goesToReady` |
| T2 | IDLE | ejectCoin | — | IDLE | `idle_ejectCoin_isIgnored` |
| T3 | IDLE | turnCrank | — | IDLE | `idle_turnCrank_isIgnored` |
| T4 | IDLE | refill(n) | n > 0 | IDLE | `idle_refill_staysIdle` |
| T5 | READY | insertCoin | — | READY | `ready_insertCoin_isRejected` |
| T6 | READY | ejectCoin | — | IDLE | `ready_ejectCoin_goesToIdle` |
| T7 | READY | turnCrank | gumballs > 1 | IDLE | `ready_turnCrank_withMoreThanOne_goesToIdle` |
| T8 | READY | turnCrank | gumballs == 1 | SOLD_OUT | `ready_turnCrank_withLastOne_goesToSoldOut` |
| T9 | READY | refill(n) | n > 0 | READY | `ready_refill_staysReady` |
| T10 | SOLD_OUT | insertCoin | — | SOLD_OUT | `soldOut_insertCoin_isReturned` |
| T11 | SOLD_OUT | ejectCoin | — | SOLD_OUT | `soldOut_ejectCoin_isIgnored` |
| T12 | SOLD_OUT | turnCrank | — | SOLD_OUT | `soldOut_turnCrank_isIgnored` |
| T13 | SOLD_OUT | refill(n) | n > 0 | IDLE | `soldOut_refill_goesToIdle` |
| — | дурын | refill(n) | n <= 0 | өөрчлөлтгүй (false) | `any_refillNonPositive_isRejected` |

**Үр дүн** (`results/mvn-test-B.txt`): `Tests run: 16, Failures: 0, Errors: 0, Skipped: 0` — **BUILD SUCCESS**, бүгд ногоон.

**Юу батлав / юу баталж чадахгүй вэ:** Эдгээр тестүүд FSM-ийн 13 шилжилт тус бүр (+ эхлэлийн 2) дор хаяж нэг удаа ажиллаж, тухайн нэг жишээн дээр зөв төлөв, буцаах утга, үлдэгдэл/dispensed гаргаж байгааг баталж байна. Гэхдээ тест бүр зөвхөн өөрийн assert хийсэн талбаруудыг, нэг л бэлтгэлийн замаар шалгадаг тул assert хийгээгүй талбарын (жишээ нь T8 дээр `hasCoin`) буруу утгыг, эсвэл хэд хэдэн шилжилт дараалсны дараа л илрэх инвариантын зөрчлийг баталж чадахгүй. Шилжилтийн 100% хамралт = «шилжилт бүр ажилласан», харин «ямар ч дарааллын дараа машин зөв төлөвт байна» гэсэн үг биш.

---

## Хэсэг C: Мини bounded model checker

Checker: [`src/test/java/mn/edu/must/sqat/ExplorerTest.java`](src/test/java/mn/edu/must/sqat/ExplorerTest.java) — JUnit тест. Events = `insertCoin, ejectCoin, turnCrank, refill(2)`; эхний бохь ∈ {0, 1, 3}; гүнийг 0→5 хүртэл ӨСГӨЖ (iterative deepening) бүх дарааллыг гүйцэтгээд I1–I3-ийг шалгана. Зөрчил олдсон ч хайлтыг зогсоохгүй; эхний олдсон зөрчил = хамгийн богино сөрөг жишээ. Эцэст нь `assertEquals(4095, total)` ба `assertEquals(0, violations)`.

**Гаралт** (`results/checker-bug.txt`, засварын өмнө):

```
=== Bounded model checker (depth 0..5, initial gumballs 0/1/3) ===
Checked sequences (executions): 4095
Violating sequences: 196
Shortest counterexample: new GumballMachine(1) -> [insertCoin, turnCrank]  violates I3: hasCoin <=> READY  [state=SOLD_OUT, hasCoin=true, gumballs=0]
...
[INFO] BUILD FAILURE
```

Нийт 4095 = (4⁰ + 4¹ + … + 4⁵) × 3 = 1365 × 3 гүйцэтгэл (хоосон дарааллыг оруулаад), үүнээс **196** нь инвариант зөрчсөн.

**Хамгийн богино сөрөг жишээ (2 алхам):**

```
new GumballMachine(1) -> insertCoin -> turnCrank
=> state = SOLD_OUT, gumballs = 0, hasCoin = true   (I3: hasCoin <=> READY зөрчигдөв)
```

**Хэсэг B яагаад алдсан бэ:** Яг энэ дарааллыг T8 тест (`ready_turnCrank_withLastOne_goesToSoldOut`) ажиллуулдаг — төлөв, буцаах утга, `gumballs`, `dispensed`-ийг шалгадаг тул ногоон гарсан. Харин `hasCoin`-ийг assert хийгээгүй, учир нь спецификацийн шилжилтийн мөрөнд энэ талбарыг шууд дурдаагүй, зөвхөн I3 инвариантаар л тодорхойлогддог. Тест «хүлээгдэж буй утга»-аа тестийн зохиогчийн санасан талбарууд дээр л шалгадаг бол checker ЯМАР Ч дарааллын дараа бүх инвариантыг шалгадаг тул мартагдсан талбарыг заавал барьсан. Мөн зөрчил үүнээс цааш тархдаг: SOLD_OUT → `refill` → IDLE болсон ч `hasCoin=true` хэвээр үлддэг тул 196 дараалал зөрчилтэй гарсан.

---

## Хэсэг D: Алдааг засах ба дахин баталгаажуулах

**Алдаа:** `turnCrank()`-д `hasCoin = false` нь зөвхөн `gumballs > 0` (→ IDLE) салбарт байсан; сүүлчийн бохь зарагдаж SOLD_OUT болох салбарт зоос «мартагдаж» `hasCoin == true` хэвээр үлдсэн.

**D1 — регресс тест (засварын өмнө УЛААН):** сөрөг жишээг `GumballMachineTest`-д `regression_lastGumballSold_coinIsConsumed` болгож нэмэв.
`results/mvn-test-regression-red.txt`:

```
[ERROR]   GumballMachineTest.regression_lastGumballSold_coinIsConsumed:192 I3 violated: coin must not remain after selling the last gumball ==> expected: <false> but was: <true>
[ERROR] Tests run: 17, Failures: 1, Errors: 0, Skipped: 0
[INFO] BUILD FAILURE
```

**D2 — засвар (`src/main` зөвхөн энэ commit-д өөрчлөгдсөн):**

```diff
@@ -60,8 +60,8 @@ public class GumballMachine {
         if (state != State.READY) return false;
         gumballs--;
         dispensed++;
+        hasCoin = false;          // зоос аль ч салбарт зарцуулагдана (I3)
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
             state = State.SOLD_OUT;
```

**Засварын дараа:**

- `results/checker-clean.txt`: `Checked sequences (executions): 4095`, `Violating sequences: 0`, `Shortest counterexample: none` — BUILD SUCCESS («гүн 5 хүртэл зөрчилгүй»).
- `results/mvn-test-final.txt`: `Tests run: 18, Failures: 0, Errors: 0, Skipped: 0` (GumballMachineTest 17 — регресс орно, ExplorerTest 1) — BUILD SUCCESS. Регресс тест улаан → ногоон болсон.

**«Гүн 5-д зөрчилгүй» = баталгаа мөн үү?** Үгүй — энэ нь зөвхөн шалгасан хязгаарлагдмал орон зайн (≤5 алхам, эхний бохь 0/1/3, `refill` зөвхөн 2-оор) дотор зөрчил байхгүй гэдгийн баталгаа юм. Урт дараалал (жишээ нь 6+ алхамын дараа л илрэх алдаа), өөр эхний утга (их тоо, overflow), `refill(n)`-ийн бусад n утга, эсвэл зэрэгцээ дуудалт зэрэг шалгаагүй хэсэгт алдаа үлдэж болно. Энэ машины төлөвийн орон зай жижиг тул гүн 5 практикт хангалттай итгэл өгдөг ч математик нотолгоо биш; бүрэн баталгаанд төлөвийн орон зайг бүхэлд нь (эсвэл индукцаар) хамарсан шалгалт хэрэгтэй.

---

## Дүгнэлт

Загвараас тест гаргах арга (Хэсэг B) нь FSM-ийн шилжилт бүрийг системтэйгээр хамарч, шилжилт бүрийн хүлээгдэж буй үр дүнг уншигдахуйц, нэр бүхий тестүүдээр баримтжуулсан — гэвч 16 тест бүгд ногоон байхад алдаа кодонд үлдсэн хэвээр байв. Инвариант шалгалт (Хэсэг C) нь «юуг assert хийх вэ» гэдгийг тестийн зохиогчийн санаанаас салгаж, I1–I3-ийг 4095 гүйцэтгэл бүрийн дараа автоматаар шалгаснаар мартагдсан `hasCoin` талбарыг шууд илрүүлж, хамгийн богино (2 алхамтай) сөрөг жишээг өгсөн. Тест нь «сонгосон жишээнүүд дээр зөв ажилладаг» гэдгийг харуулдаг бол bounded model checking нь «тодорхой хязгаар доторх БҮХ замд шинж чанар хадгалагдана» гэдгийг харуулдаг. Хоёулаа хэрэгтэй: checker алдааг олсон, харин олсон сөрөг жишээг энгийн регресс тест болгосноор (D1) алдаа дахин гарахаас хамгаалж, засварын үр дүнг ойлгомжтой баримтжуулсан. Мөн checker нь инвариант зөв бичигдсэн байхаас бүрэн хамаардаг — спецификацид инвариант тодорхойлоогүй бол юу ч олохгүй. TLA+ шиг багаж энэ лабын Хэсэг C-г «том» болгодог: бидний гараар бичсэн 30 мөрийн хайлтын оронд TLC model checker төлөвийн бүх орон зайг (гүний хязгааргүйгээр, давхардсан төлөвийг нэгтгэж) хайж, safety инвариант төдийгүй liveness шинж чанар (жишээ нь «зоос хийвэл эцэст нь бохь эсвэл зоосоо авна») болон зэрэгцээ үйлдлүүдийг шалгадаг. Түүнчлэн Хэсэг A-гийн Mermaid зургийн оронд TLA+ спецификаци нь өөрөө гүйцэтгэгдэх, шалгагдах албан ёсны загвар болж, загвар ба кодын хоорондох зөрүүг багасгадаг. Ингэснээр «гүн 5-д зөрчилгүй» гэсэн хязгаарлагдмал итгэлийг загварын түвшинд бүрэн хайлтын баталгаа болгон өргөжүүлэх боломжтой.
