---
id: maplibui-20261220-sync-319
area: Синхронизация ВебГИС
kind: user
at: '2026-12-20T06:06:00+04:00'
title: Синхронизацией слоя управляет ВебГИС
why: Локальный переключатель мог отменить режим обмена, который нужен для работы проекта.
covers:
- src/main/java/com/nextgis/maplibui/service/LayerFillService.java
- src/main/java/com/nextgis/maplibui/activity/VectorLayerSettingsActivity.java
- src/main/java/com/nextgis/maplibui/fragment/NGWSettingsFragment.java
- src/main/java/com/nextgis/maplibui/fragment/LayerFillProgressDialogFragment.java
- src/main/res/values/strings.xml
- src/main/res/values-ru/strings.xml
- src/main/java/com/nextgis/maplibui/util/LocalChangesRepository.java
---

При импорте приложение проверяет сохранённый режим. На обоих экранах настроек обязательный обмен защищён от отключения. Сохранённые объекты без подтверждённой отправки видны в списке изменений и защищены от автоматической замены слоя.
