# Лаб 12: Загварт суурилсан тест ба мини model checker

- Овог нэр: Н.Баярбаясгалан
- Оюутны код: B242270012
- Хичээл: F.CSA313 Программ хангамжийн чанарын баталгаа ба туршилт

## Орчин

`java -version` гаралт:
```
openjdk 17.0.21.1 2026-11-17
OpenJDK Runtime Environment (build 17.0.21.1+2-1-26.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 17.0.21.1+2-1-26.04.1-Ubuntu, mixed mode, sharing)
```

`mvn -version` гаралт:

```
Apache Maven 3.9.12
Maven home: /usr/share/maven
Java version: 17.0.21.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-17-openjdk-amd64
Default locale: en, platform encoding: UTF-8
OS name: "linux", version: "6.18.33.2-microsoft-standard-wsl2", arch: "amd64", family: "unix"
```

## Юуны тухай

Бохь зарагч машин байгаа. 3 төлөвтэй: IDLE (зоосгүй), READY (зоос орсон), SOLD_OUT (бохь дууссан). 4 үйлдэл хийнэ: `insertCoin`, `ejectCoin`, `turnCrank`, `refill(n)`.

Энэ лабд эхлээд машиныг диаграмаар зурсан, диаграмаас тест гаргасан. Дараа нь 30 орчим мөр Java-гаар жижиг model checker бичиж доорх 3 инвариантыг шалгасан.

- I1: `gumballs >= 0`
- I2: `state == SOLD_OUT` <=> `gumballs == 0`
- I3: `hasCoin == true` <=> `state == READY`

## Хэсэг A: FSM диаграм

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / үл тоомсорлоно (false)
    IDLE --> IDLE : turnCrank / үл тоомсорлоно (false)
    IDLE --> IDLE : refill(n) [n > 0] / gumballs += n (true)

    READY --> READY : insertCoin / илүү зоосыг буцаана (false)
    READY --> IDLE : ejectCoin / hasCoin=false, зоос буцаана (true)
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана (true)
    READY --> READY : refill(n) [n > 0] / gumballs += n (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / зоосыг шууд буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / үл тоомсорлоно (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / үл тоомсорлоно (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs += n (true)
```

Диаграмд 13 шилжилт, эхлэлийн 2 шилжилт, нийт 15 сум байгаа. Өөр рүүгээ буцдаг шилжилтүүдийг ч оруулсан. READY дээрх `turnCrank` нь guard-аасаа хамаараад 2 өөр рүү явдаг: бохь 1-ээс олон бол IDLE, яг 1 бол SOLD_OUT.

`refill(n)` дээр `n <= 0` бол аль ч төлөвт юу ч өөрчлөгдөхгүй, `false` буцаана. Үүнийг диаграмыг эвгүй болгохгүйн тулд зураагүй, Хэсэг B-ийн хүснэгтэд нэг мөрөөр оруулсан.

## Хэсэг B: Шилжилтийн тестүүд

Диаграмын шилжилт болгонд `GumballMachineTest.java` дотор нэг тест бичсэн. Тест болгон эхлээд машиныг тухайн төлөвт аваачина, дараа нь event дуудна, төгсгөлд нь төлөв, буцаасан утга, үлдсэн бохь, `dispensed`-ийг шалгана.

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|----------|-------|-------|------------|-------------|
| 1 | [*] | new GumballMachine(n) | n > 0 | IDLE | `start_withGumballs_goesToIdle` |
| 2 | [*] | new GumballMachine(n) | n == 0 | SOLD_OUT | `start_withZeroGumballs_goesToSoldOut` |
| 3 | IDLE | insertCoin | - | READY | `idle_insertCoin_goesToReady` |
| 4 | IDLE | ejectCoin | - | IDLE | `idle_ejectCoin_ignored` |
| 5 | IDLE | turnCrank | - | IDLE | `idle_turnCrank_ignored` |
| 6 | IDLE | refill(n) | n > 0 | IDLE | `idle_refill_addsGumballs_staysIdle` |
| 7 | READY | insertCoin | - | READY | `ready_insertCoin_ignored_returnsFalse` |
| 8 | READY | ejectCoin | - | IDLE | `ready_ejectCoin_goesToIdle` |
| 9 | READY | turnCrank | gumballs > 1 | IDLE | `ready_turnCrank_moreThanOneLeft_goesToIdle` |
| 10 | READY | turnCrank | gumballs == 1 | SOLD_OUT | `ready_turnCrank_lastGumball_goesToSoldOut` |
| 11 | READY | refill(n) | n > 0 | READY | `ready_refill_addsGumballs_staysReady` |
| 12 | SOLD_OUT | insertCoin | - | SOLD_OUT | `soldOut_insertCoin_rejected` |
| 13 | SOLD_OUT | ejectCoin | - | SOLD_OUT | `soldOut_ejectCoin_ignored` |
| 14 | SOLD_OUT | turnCrank | - | SOLD_OUT | `soldOut_turnCrank_ignored` |
| 15 | SOLD_OUT | refill(n) | n > 0 | IDLE | `soldOut_refill_goesToIdle` |
| - | дурын | refill(n) | n <= 0 | өөрчлөлтгүй (false) | `anyState_refill_nonPositive_returnsFalse_noChange` |

Эхний 15 мөр нь эхлэл 2 + шилжилт 13. Хамгийн сүүлийн мөр нь `refill(n <= 0)`-ийн нэмэлт тест.

`mvn clean test` ажиллуулахад `results/mvn-test-B.txt`-д `Tests run: 16, Failures: 0, Errors: 0, Skipped: 0` гарсан. Бүх тест ногоон.

Энэ юуг баталж байна вэ гэвэл, диаграмын 13 шилжилт болгон (мөн эхлэл 2) нэг удаа ажиллаад төлөв, буцаасан утга, үлдсэн бохь, `dispensed` нь спецификацид бичсэнтэй таарч байна.

Юуг батлаж чадахгүй вэ гэвэл, тест болгон ганц богино замаар л явдаг, олон үйлдлийг дараалуулж шалгаагүй. Мөн би `hasCoin`-ийг ямар ч тест дээр шалгаагүй, тэгэхээр I3 инвариант тестэд огт орсонгүй. Бүх тест ногоон байна гэдэг нь машин алдаагүй гэсэн үг биш.

## Хэсэг C: Мини bounded model checker

`ExplorerTest.java` дотор JUnit тест болгож бичсэн. 4 event (`insertCoin`, `ejectCoin`, `turnCrank`, `refill(2)`), гүн нь 0-ээс 5 хүртэл, эхний бохь 0, 1, 3 гэсэн 3 утгатай бүх дарааллыг туулна. Гүнийг 0, 1, 2 гэж өсгөж хайдаг болохоор эхэнд олдсон зөрчил нь хамгийн богино байна. Дараалал бүрийн төгсгөлд I1, I2, I3-ийг шалгана. Зөрчил олдсон ч зогсохгүй, бүх дарааллыг дуустал нь тоолно.

`results/checker-bug.txt` дээрх гаралт:

```
Shalgasan daraaliin niit too (hooson daraaliig oruulaad): 4095
Zorchiltei daraaliin too: 196
Hamgiin bogino sorog jishee: ehnii bohi=1, daraalal=[insertCoin, turnCrank], zorchigdsun=I3 (hasCoin <=> READY), ets-iin tuluv=SOLD_OUT, hasCoin=true, gumballs=0
```

- Шалгасан нийт дараалал 4095 (хоосон дарааллыг тоолохгүй бол 4092)
- Зөрчилтэй дараалал 196
- Тест унасан, `BUILD FAILURE` гарсан (`Tests run: 1, Failures: 1`)

Хамгийн богино сөрөг жишээ нь урт нь 2: эхний бохь 1, дараалал `insertCoin`, `turnCrank`. Төгсгөлд нь машин SOLD_OUT төлөвт байхад `hasCoin` нь `true` хэвээр үлдэж байна. Энэ нь I3-ыг (`hasCoin == true` <=> `state == READY`) зөрчиж байна.

Хэсэг B яагаад үүнийг олоогүй вэ гэвэл, яг энэ дарааллыг B-ийн 10-р тест (`ready_turnCrank_lastGumball_goesToSoldOut`) аль хэдийн хийчихсэн байсан: 1 бохьтой машинд зоос хийгээд бариулыг эргүүлсэн. Гэхдээ тэр тест зөвхөн төлөв SOLD_OUT, буцаасан утга `true`, үлдэгдэл 0, `dispensed` 1 гэдгийг шалгасан, `hasCoin`-ийг огт харахгүй. Алдаа нь яг `hasCoin` дээр байсан болохоор тест ногоон хэвээр байсан.

## Хэсэг D: Алдааг засах

Алдаа нь `turnCrank()` дотор байсан. `hasCoin = false` гэдгийг зөвхөн `gumballs > 0` буюу IDLE руу очих салаанд бичсэн байсан. Сүүлийн бохь гараад SOLD_OUT руу очих салаанд `hasCoin`-ийг цэвэрлэхээ мартсан тул `true` хэвээр үлддэг байсан.

Засахаасаа өмнө сөрөг жишээгээ `GumballMachineTest.java` дотор энгийн тест болгож нэмсэн (D1): `regression_start1_insertCoin_turnCrank_soldOutClearsCoin`. Эхний бохь 1, `insertCoin`, `turnCrank` хийгээд төлөв SOLD_OUT, `hasCoin` нь `false` байх ёстойг шалгана. Засахаас өмнө энэ тест улаан болсон: `results/mvn-test-regression-red.txt` дотор `Tests run: 17, Failures: 1` байгаа (өмнөх 16 ногоон, шинэ 1 унасан). Унасан мөр нь `expected: <false> but was: <true>`, тэгэхээр `hasCoin` үнэхээр `true` хэвээр байсан гэсэн үг.

Дараа нь кодыг зассан (D2). `src/main` зөвхөн энэ commit-д өөрчлөгдсөн. `git diff -- src/main` гаралт:

```diff
diff --git a/src/main/java/mn/edu/must/sqat/GumballMachine.java b/src/main/java/mn/edu/must/sqat/GumballMachine.java
index f43ac6d..4c52e5c 100644
--- a/src/main/java/mn/edu/must/sqat/GumballMachine.java
+++ b/src/main/java/mn/edu/must/sqat/GumballMachine.java
        public class GumballMachine {
         if (state != State.READY) return false;
         gumballs--;
         dispensed++;
+        hasCoin = false;   // зоос бохь гарахад зарцуулагдана: ямар ч үед цэвэрлэнэ
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
             state = State.SOLD_OUT;
```

Өөрөөр хэлбэл `hasCoin = false`-ийг салаанаас гаргаад, 2 тохиолдолд хоёуланд нь ажиллахаар `if`-ийн өмнө тавьсан.

Засварын дараа:

- `results/checker-clean.txt`: нийт 4095 дараалал шалгасан, зөрчил 0, сөрөг жишээ олдоогүй (`Tests run: 1, Failures: 0`, `BUILD SUCCESS`).
- `results/mvn-test-final.txt`: `mvn clean test` бүгд ногоон, `Tests run: 18, Failures: 0, Errors: 0, Skipped: 0` (GumballMachineTest 17 + ExplorerTest 1). Регресс тест улаанаас ногоон болсон.

Гүн 5-д зөрчилгүй гэдэг нь алдаагүй гэсэн баталгаа юу гэвэл үгүй. Би зөвхөн гүн 5 хүртэл, эхний бохь 0, 1, 3, `refill`-д зөвхөн 2 гэсэн утгаар шалгасан болохоор 6-аас урт дараалал эсвэл өөр утгаар (жишээ нь эхний бохь 10, `refill(7)`) гарах алдаа алдагдаж болно. Мөн зөвхөн I1, I2, I3-ыг шалгасан тул `dispensed` буруу тоологдох гэх мэт өөр төрлийн алдааг энэ checker харахгүй.

## Дүгнэлт

Диаграмаас тест гаргахад шилжилт болгон тусдаа тест болсон тул юу хамрагдсан нь хүснэгтээс шууд харагдаж, 13 шилжилт болон эхлэлийн 2 бүгд ногоон гарсан. Гэхдээ тест болгон богино ганц замаар явдаг, мөн би зөвхөн төлөв, буцаасан утга, бохийн тоог шалгасан болохоор `hasCoin`-ийн алдаа ногоон тестүүдийн дундуур гараад өгсөн. Инвариант шалгахад өөр байсан: шилжилт болгоныг биш, ямар ч үед үнэн байх ёстой 3 дүрмийг 4095 дарааллын төгсгөлд шалгахад 196 нь зөрчсөн. Тэр нь хамгийн богино сөрөг жишээг (1 бохьтой машинд зоос хийгээд бариул эргүүлэх) өөрөө олж өгсөн нь гараар тест бодож олохоос хавьгүй амар байсан. Тэгэхээр 2 арга бие биеэ нөхдөг юм байна: тест нь машин юу хийх ёстойг шалгадаг, инвариант нь юу хэзээ ч болохгүй байх ёстойг олон дарааллаар шалгадаг. Гэхдээ миний checker гүн 5 хүртэл, 3 эхлэлээр л шалгасан болохоор баталгаа биш, зүгээр л хайлт. TLA+ шиг багаж Хэсэг C-ийг том болгодог: би дарааллыг гараар туулсан бол TLA+-ийн TLC нь бүх төлөвийг автоматаар туулж, инвариантыг хүрч болох бүх төлөвт шалгадаг. Бас загварыг кодоос өмнө бичдэг болохоор ийм алдааг код бичихээс өмнө олж болох юм байна.

## Яаж ажиллуулах вэ

```
mvn clean test
```

Тест болон checker ажиллуулсан бүтэн гаралтуудыг `results/` хавтсанд текстээр хадгалсан:

- `results/mvn-test-B.txt`
- `results/checker-bug.txt`
- `results/mvn-test-regression-red.txt`
- `results/checker-clean.txt`
- `results/mvn-test-final.txt`
