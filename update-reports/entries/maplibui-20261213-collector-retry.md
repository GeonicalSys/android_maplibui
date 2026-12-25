---
id: maplibui-20261213-collector-retry
area: ЛИСА Mobile
kind: internal
at: '2026-12-13T19:39:43+04:00'
title: Журнал импорта сохраняется при исчерпании попыток
why: Вне синхронизации открытие интерфейса могло удалить описание недостающих слоёв.
covers:
- src/main/java/com/nextgis/maplibui/GISApplication.java
- src/main/java/com/nextgis/maplibui/service/LayerFillService.java
- src/main/java/com/nextgis/maplibui/util/CollectorImportJournal.java
- src/main/res/values-ru/strings.xml
- src/main/res/values/strings.xml
- src/test/java/com/nextgis/maplibui/util/CollectorImportJournalTest.java
---

При другой попытке синхронизации открывается одна новая серия. Состав и владелец проекта проверяются по журналу. Передаётся код ответа заключительной неудачной попытки.
