---
id: maplibui-20261213-diagnostics-delivery
area: ЛИСА Mobile
kind: internal
at: '2026-12-13T19:39:21+04:00'
title: Диагностика сохраняет фактическую координату из базы после формы
why: Геометрия на входе формы может отличаться от записанного значения.
covers:
- agent-system/knowledge/maplibui-module-manifest/manifest-key-components-modifyattributesactivity-6967debbaa.json
- agent-system/provenance/structured-views.json
- docs/README.md
- docs/manifest.yaml
- src/main/java/com/nextgis/maplibui/activity/ModifyAttributesActivity.java
- src/main/java/com/nextgis/maplibui/util/LayerUtil.java
---

Связаны выбор маркера и передача в форму. Контрольное чтение после фиксации использует идентификатор объекта и базу его проекта. Сохранённая геометрия не заменяется диагностическим значением.
