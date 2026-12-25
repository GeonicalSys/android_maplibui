---
id: maplibui-20261213-fill-quota
area: ЛИСА Mobile
kind: internal
at: '2026-12-13T19:39:41+04:00'
title: Отказ Android в запуске загрузки оставляет журнал у владельца
why: После исчерпания времени dataSync служба могла завершить приложение.
covers:
- src/main/java/com/nextgis/maplibui/GISApplication.java
- src/main/java/com/nextgis/maplibui/service/ForegroundFillPolicy.java
- src/main/java/com/nextgis/maplibui/service/LayerFillService.java
- src/main/res/values-ru/strings.xml
- src/main/res/values/strings.xml
- src/test/java/com/nextgis/maplibui/service/ForegroundFillPolicyTest.java
---

Отказ при запросе, создании или доставке команды возвращает ресурсы её владельцу. Прогресс закрывается, повторное повышение службы во время обработки не требуется. Другие ошибки не маскируются.
