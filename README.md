# Лаб 12: Загварт суурилсан тест ба мини model checker

- Овог нэр: Н.Баярбаясгалан
- Оюутны код: B242270012
- Хичээл: F.CSA313 Программ хангамжийн чанарын баталгаа ба туршилт

## Орчин

`java -version` гаралт:
openjdk 17.0.21.1 2026-11-17
OpenJDK Runtime Environment (build 17.0.21.1+2-1-26.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 17.0.21.1+2-1-26.04.1-Ubuntu, mixed mode, sharing)
`mvn -version` гаралт:
Apache Maven 3.9.12
Maven home: /usr/share/maven
Java version: 17.0.21.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-17-openjdk-amd64
Default locale: en, platform encoding: UTF-8
OS name: "linux", version: "6.18.33.2-microsoft-standard-wsl2", arch: "amd64", family: "unix"

## Юуны тухай

Бохь зарагч машин гурван төлөвтэй: IDLE зоосгүй, READY зоос орсон, SOLD_OUT бохь дууссан. Дөрвөн үйлдэл хийдэг: `insertCoin`, `ejectCoin`, `turnCrank`, `refill(n)`.

Эхлээд машиныг диаграмаар зурж, диаграмаас тест гаргана. Дараа нь 30 орчим мөр Java-гаар өөрөө жижиг model checker бичиж, доорхыг шалгана.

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

Диаграмд 13 шилжилт, эхлэлийн 2 шилжилт, нийт 15 сум байгаа. Өөр рүүгээ буцдаг шилжилтүүдийг ч оруулсан. `READY` дээрх `turnCrank` нь guard-аараа хоёр хуваагдсан: бохь 1-ээс олон бол `IDLE`, яг 1 бол `SOLD_OUT`.

`refill(n)` дээр `n <= 0` үед аль ч төлөвт юу ч өөрчлөгдөхгүй, `false` буцаана. Үүнийг диаграмыг шигүү болгохгүйн тулд зураагүй, Хэсэг B-ийн хүснэгтэд нэг мөрөөр оруулсан.


## Хэсэг B: Шилжилтийн тестүүд

Диаграмын шилжилт бүрт `GumballMachineTest.java` дотор нэг тест бичсэн. Тест бүр: машиныг тухайн төлөвт хүргэх богино бэлтгэл, event дуудах, дараа нь төлөв, буцаах утга, үлдэгдэл бохь, `dispensed`-ийг шалгана.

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

Эхний 15 мөр = эхлэл 2 + шилжилт 13. Хамгийн сүүлийн мөр нь `refill(n <= 0)`-ийн нэмэлт тест.

`mvn clean test` ажиллуулахад `results/mvn-test-B.txt`-д `Tests run: 16, Failures: 0, Errors: 0, Skipped: 0` гарсан, бүх тест ногоон.

**Энэ юуг баталж байна вэ?** Диаграмын 13 шилжилт бүр нэг удаа ажиллаж төлөв буцаах утга үлдэгдэл бохь `dispensed` нь спецификацид бичсэнтэй таарч байна.

**Юуг батлаж чадахгүй вэ?** Тест бүр ганц богино замаар л явдаг, олон үйлдлийг дараалуулж шалгаагүй. Бас би `hasCoin`-ийг ямар ч тест дээр шалгаагүй, тиймээс I3 инвариант тестэд огт орсонгүй. Бүх тест ногоон байна гэдэг нь машин алдаагүй гэсэн үг биш.

## Хэсэг C: Мини bounded model checker

`ExplorerTest.java` дотор JUnit тест болгон бичсэн. 4 event (`insertCoin`, `ejectCoin`, `turnCrank`, `refill(2)`), гүн нь 0-ээс 5 хүртэл, эхний бохь 0, 1, 3 гэсэн гурван утгаар бүх дарааллыг туулаад. Гүнийг 0, 1, 2 гэж өсгөж хайдаг, тиймээс эхэнд олдсон зөрчил нь хамгийн богино. Дараалалын төгсгөлд I1, I2, I3-ийг шалгана. Зөрчил олдсон ч хайлтаа зогсоодолгүй бүх дарааллыг дуустал нь тоолно.

`results/checker-bug.txt` дээрх гаралт:

```
Shalgasan daraaliin niit too (hooson daraaliig oruulaad): 4095
Zorchiltei daraaliin too: 196
Hamgiin bogino sorog jishee: ehnii bohi=1, daraalal=[insertCoin, turnCrank], zorchigdsun=I3 (hasCoin <=> READY), ets-iin tuluv=SOLD_OUT, hasCoin=true, gumballs=0
```

- Шалгасан нийт дараалал: **4095** хоосон дарааллыг тоолохгүй бол 4092
- Зөрчилтэй дараалал: **196**
- Тест `BUILD FAILURE` болж унасан Tests run: 1, Failures: 1

**Хамгийн богино сөрөг жишээ** урт нь 2: эхний бохь = 1, дараалал `insertCoin`, `turnCrank`. Эцэст нь машин `SOLD_OUT` төлөвт байхад `hasCoin` нь `true` хэвээр үлдэж байсан.  I3 `hasCoin == true` <=> `state == READY`-г зөрчөөд байх шиг байна.

**Хэсэг B яагаад үүнийг алдсан бэ?** Яг энэ дарааллыг B-ийн 10-р тест `ready_turnCrank_lastGumball_goesToSoldOut` аль хэдийн гүйцэтгэсэн: 1 бохьтой машинд зоос хийгээд бариулыг эргүүлсэн. Гэтэл тэр тест зөвхөн төлөв `SOLD_OUT`, буцаах утга `true`, үлдэгдэл 0, `dispensed` 1 гэдгийг шалгасан, `hasCoin`ийг огт хараагүй. Алдаа яг `hasCoin` дээр байсан болохоор тест ногоон хэвээр үлдсэн байх.
