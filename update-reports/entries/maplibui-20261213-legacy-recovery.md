---
id: maplibui-20261213-legacy-recovery
area: ЛИСА Mobile
kind: internal
at: '2026-12-13T19:39:18+04:00'
title: Фоновая проверка открывает сохранённые рабочие области по отдельности
why: Неактивную карту и фотографии необходимо защитить ещё до восстановления связи.
covers:
- agent-system/knowledge/documentation/saved-change-worker-ownership-and-separate-isolated-test-reference.json
- agent-system/knowledge/maplibui-module-manifest/manifest-key-components-localchangesworker-a35dfa2f42.json
- agent-system/provenance/structured-views.json
- docs/README.md
- docs/manifest.yaml
- src/main/java/com/nextgis/maplibui/mapui/LocalChangesWorker.java
- src/main/java/com/nextgis/maplibui/util/LocalChangesRepository.java
---

Проверка исходной очереди не требует подключения. Отправитель проверяет назначение и защиту восстановленной копии. Центр изменений различает незавершённый перенос, ожидание сервера и сохранённое намерение об удалении.
