---
id: maplibui-20261225-restore-draft
area: Резервные копии
kind: user
at: '2026-12-25T14:59:00+04:00'
title: Открытие незавершённой формы после восстановления проекта
why: После восстановления на том же устройстве черновик мог ссылаться на файл формы в уже отсутствующем проекте.
covers:
  - src/main/java/com/nextgis/maplibui/util/FeatureFormDraftStore.java
  - src/test/java/com/nextgis/maplibui/util/FeatureFormDraftStoreTest.java
  - src/main/java/com/nextgis/maplibui/util/ProjectArchiveManager.java
---

Если исходного проекта больше нет, приложение связывает его черновик с первой восстановленной копией по сохранённой операции. Перед этим оно проверяет пути к форме и файлам проекта. При наличии исходного проекта черновик остаётся в нём.
