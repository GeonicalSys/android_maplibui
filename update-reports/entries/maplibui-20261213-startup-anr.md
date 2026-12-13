---
id: maplibui-20261213-startup-anr
area: ЛИСА Mobile
kind: internal
at: '2026-12-13T19:39:28+04:00'
title: Сохранены этапы запуска слоя и подготовки резервного архива
why: При завершении процесса прежняя стадия загрузки или архивации могла оставаться неизвестной.
covers:
- src/main/java/com/nextgis/maplibui/GISApplication.java
- src/main/java/com/nextgis/maplibui/service/LayerFillService.java
- src/main/java/com/nextgis/maplibui/util/LayerBackupManager.java
---

Передаются только известные обозначения этапов. Отдельно отмечаются отказы Android и обработка тайм-аута.
