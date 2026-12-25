---
id: maplibui-20261212-field-diagnostics
area: Интерфейс Android
kind: internal
at: '2026-12-12T12:04:00+04:00'
title: Диагностика форм, геометрии, импорта и треков
why: По одному исключению нельзя восстановить выбор режима и прохождение проверок
covers:
  - src/main/java/com/nextgis/maplibui/activity/ModifyAttributesActivity.java
  - src/main/java/com/nextgis/maplibui/mapui/TrackUploader.java
  - src/main/java/com/nextgis/maplibui/overlay/EditLayerOverlay.java
  - src/main/java/com/nextgis/maplibui/service/LayerFillService.java
  - src/main/java/com/nextgis/maplibui/util/CollectorProjectImportHelper.java
  - src/main/java/com/nextgis/maplibui/util/GpxSharePublisher.java
  - src/main/java/com/nextgis/maplibui/util/LayerUtil.java
  - src/main/java/com/nextgis/maplibui/util/NGIDLoginDiagnostics.java
  - src/main/java/com/nextgis/maplibui/util/ProjectArchiveManager.java
  - src/main/java/com/nextgis/maplibui/util/ProjectScriptFormController.java
  - src/main/java/com/nextgis/maplibui/util/WalkSessionStore.java
---

Добавлены этапы передачи геометрии, применения черновика, проверки, сохранения и локального чтения, а также события авторизации, импорта и работы с треками. Журнал не включает введённые значения полей.
