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

