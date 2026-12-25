---
id: maplibui-20261213-collector-window
area: ЛИСА Mobile
kind: internal
at: '2026-12-13T19:39:39+04:00'
title: Поздний ответ каталога не начинает импорт на закрытом экране
why: При закрытии окна Веб ГИС приложение могло завершиться с ошибкой.
covers:
- src/main/java/com/nextgis/maplibui/util/LoadLisaCollectorProject.java
---

Проверяются состояние владельца, родитель окна и факт его удаления. Новый экран не получает результат старого запроса.
