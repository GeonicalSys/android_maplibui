---
id: maplibui-20261213-share-backups
area: ЛИСА Mobile
kind: internal
at: '2026-12-13T19:39:32+04:00'
title: Архив резервных копий публикуется после завершения упаковки
why: Ошибка записи нового архива могла оставить недоступным предыдущий.
covers:
- src/main/java/com/nextgis/maplibui/util/LayerBackupManager.java
- src/test/java/com/nextgis/maplibui/util/LayerBackupManagerTest.java
---

Один фоновый исполнитель готовит архив в промежуточном файле. Незавершённые резервные копии исключены из выдачи.
