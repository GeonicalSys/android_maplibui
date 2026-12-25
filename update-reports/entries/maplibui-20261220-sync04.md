---
id: maplibui-20261220-sync04
area: Сохранность данных
kind: user
at: '2026-12-20T08:01:00+04:00'
title: Незавершённые правки учитываются при проверке проекта
why: Отключённый слой мог скрывать недоставленные правки.
covers:
  - src/main/java/com/nextgis/maplibui/mapui/LocalChangesWorker.java
  - src/main/java/com/nextgis/maplibui/util/LocalChangesRepository.java
---

Проверка учитывает спорные объекты вне очереди. Если исход запроса неизвестен, в разделе изменений доступна сверка.
