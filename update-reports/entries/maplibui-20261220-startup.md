---
id: maplibui-20261220-startup
area: Запуск приложения
kind: user
at: '2026-12-20T11:23:00+04:00'
title: Сохранённую карту можно открыть в фоновом потоке
why: При повторном запуске загрузка большого проекта задерживала показ окна.
covers:
  - agent-system/knowledge/documentation/terminal-project-retirement-nonterminal-activity-detach.json
  - docs/README.md
  - src/main/java/com/nextgis/maplibui/GISApplication.java
---

Приложение может перенести чтение сохранённой карты в свою очередь. Предупреждения возвращаются в главный поток. При первом запуске начальные слои создаются в прежнем порядке.
