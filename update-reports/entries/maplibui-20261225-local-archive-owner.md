---
id: maplibui-20261225-local-archive-owner
area: Синхронизация
kind: user
at: '2026-12-25T04:44:00+04:00'
title: Один отправитель при восстановлении сохранённого проекта
why: Повторное восстановление копии могло создать пустую папку прежнего проекта и остановить передачу очереди.
covers:
  - src/main/java/com/nextgis/maplibui/mapui/LocalChangesWorker.java
  - src/main/java/com/nextgis/maplibui/util/CollectorProjectRegistry.java
  - src/main/java/com/nextgis/maplibui/util/LocalChangesRepository.java
  - src/main/java/com/nextgis/maplibui/util/ProjectArchiveManager.java
---

Архив узнаётся по локальной записи о создании и контрольной сумме. Реестр не создаёт заново папки отсутствующих проектов при сохранении списка. При подтверждённом отсутствии исходника отправку продолжает одна копия. Остальные получают её подтверждения.
