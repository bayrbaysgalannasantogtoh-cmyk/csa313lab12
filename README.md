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
