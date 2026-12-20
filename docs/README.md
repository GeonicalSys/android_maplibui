---
title: maplibui — GIS UI, layer fill и мобильные проекты
module_id: maplibui
last_verified: 2026-11-02
---

# maplibui — GIS UI, layer fill и мобильные проекты

## NextGIS ID sign-in

The shared sign-in screen labels the first field Login (Логин in Russian). In both
orientations it uses a text keyboard without automatic capitalization or suggestions.
Username autofill and sign-in with an email address remain available.

## Script notices with normal font and scrolling — 17.11.2026

Only `ProjectScriptFormController` messages use `ScriptNoticeDialogs`; global
`FittedDialogs` and script APIs remain unchanged. A bounded scrollable message panel
keeps normal/system-scaled text, while the complete title and actions stay fixed.
Short messages use natural height. Large-font landscape omits optional header top
padding. Existing views/listeners, warn/block distinction, ack keys and
back/cancel/close/draft behavior are preserved.

Phone/API37, tablet/API30 and CPU/API36 each passed4 native cases with24 local window
profiles: both themes/orientations, font100/200%, widths360/320/280dp and density up
to620dpi, real keyboard, last line, accessibility actions and protected form path.
No device font/density setting was changed. Manual TalkBack reading and General Full
remain NOT_RUN; merge and APK publication are separate. See update card
`maplibui-20261117-script-notice-scroll`.

## NextGIS ID local diagnostics — 17.11.2026

`NGIDLoginDiagnostics` supplies one correlated interactive attempt with numbered
paired token/profile/settings/support stages. `NGIDUtils` scopes it with ThreadLocal
and finally cleanup. Only safe hostname, monotonic duration, original status/unknown
and typed categories reach existing local HyperLog. Identifiers, passwords, tokens,
URL query, headers/bodies and raw exceptions are excluded; logging failure does not
change login. Normalization, unchanged password and callbacks remain protected.

Seven new unit cases pass. Phone/API37 and CPU/API36 each passed9 native cases,
including success,401,503,DNS,TLS,actual180s read timeout, malformed token/profile and
the prior login contract. The normal HyperLog export is taken once after a bounded
non-clearing wait for its terminal event; async partial-export failures remain in
prior evidence. This does not add remote sending or certify a General Full/release.
See update card `maplibui-20261117-ngid-login-diagnostics`.

## Мобильные проекты в нашем приложении — 1 ноября 2026

Названия и сообщения RU/EN используют «Мобильный проект» / «Mobile project».
Это серверный ресурс NGW `collector_project`, который читает наше Mobile;
отдельное приложение Collector в этот маршрут не входит. Протокольные имена,
resource keys, классы `CollectorResource`/`CollectorProject*` и сохранённые
идентификаторы не переименованы.

`NGWResourcesListAdapter` связывает подпись типа с прежним импортом проекта;
`LoadLisaCollectorProject` получает выбранный серверный проект и передаёт его
собственному workspace/import pipeline. Сообщения неполного состава, отсутствия
поддержанных слоёв, повторной загрузки и запрета редактирования получили тот же
термин. Причины отказа, счётчик `%d`, лимит попыток, permissions, callbacks,
saved state и обычные пользовательские имена проектов сохранены.

Проверки этого изменения — source binding review и структурный XML/readback:
по 8 значений в RU/EN, остальные узлы, ключи, атрибуты, порядок и placeholders
сохранены. Это не GUI/device acceptance. Resource build выполняется через
consuming App отдельно; источник сам по себе не подтверждает library merge,
App gitlink adoption или выпуск APK.

[Карточка](../update-reports/entries/maplibui-20261101-mobile-project-wording.md).

## Закрытие native SQLite запросов при смене проекта

`GISApplication.resetMap/closeMapObj` вызывают terminal
`MapDrawable.retireSqliteVectorSources()` до замены `mMap`. Вызов безопасен
с любого потока внутри существующего application monitor: он сразу закрывает
корутинные запросы/providers и запрещает новые поколения, не вызывает SDK,
не запрашивает `app.getMap()` и не ждёт Main. Освобождение controller references
отложено на UI. Это закрывает новый прямой SQLite путь при Collector switch и
удалении проекта. Старый HTTP tile server удалён; его clearLayers больше не вызывается.
Обычное пересоздание Activity использует отдельное nonterminal закрытие источников.
При повторном запуске приложение может отложить загрузку через `deferSavedMapLoad()`.
В таком случае приложение вызывает `loadStartupMap()` из своей фоновой очереди
до восстановления окна карты. Предупреждения отправляются через основной Looper.
По умолчанию и при первом запуске карта загружается в `GISApplication.onCreate()`.
Layer order, sync-workspace owner, deferred reload и recording sessions не меняются.
Контракт нижней библиотеки: `maplib/docs/sqlite-vector-source-bridge.md`;
новые pure ownership/dispatcher tests не заменяют native project-switch проверку.

GISApplication больше не принуждает SDK к connected: прямой SQLite
CustomVectorSource не использует HTTP. Реальные NetworkUtil/WorkManager guards
синхронизации, треков и обновлений сохранены. Offline direct rendering,
project switch/retirement и native full acceptance после правки NOT_RUN.

TrackActions объединяет Rename/Color/Visibility/Delete списка и нижней
TrackSelectionPanel. TrackerService.deleteTracks не останавливает чужой текущий
сеанс; удаление своего выполняется после durable drain с повторяемым намерением.
Контракт: consuming `docs/architecture/track-controls.md`.

Низкий альбомный редактор стиля использует закреплённый образец 40 dp, чтобы
полная кнопка цвета помещалась при шрифте 200%; портретный образец — 100 dp.

## Штриховки, контуры и живой образец

PolygonStyleControls редактирует независимые параметры узора и контура; неверные числа блокируют Save. StylePreviewView показывает геометрический символ через production MapLibre factories над прокруткой, без сети и изменений рабочей карты. Контракт — consuming docs/architecture/polygon-style-controls.md.

## «Светлячок»

В StyleFragment добавлен отдельный тип «Светлячок»: цвет/размер ядра,
цвет/ширина/размытие свечения и независимая непрозрачность. Смена типа сохраняет
параметры; отдельная кнопка пресета удалена; живой образец и ручные параметры сохранены.
Выбор типа переносит длинные названия. FeatureTypePreview использует тот же
sprite и вписывает его целиком. Матрица настоящего редактора проверяет 72
локальных font/display/theme/orientation профиля с реальными touches.
Контракт — consuming docs/architecture/point-firefly.md.

## Копирование, сдвиг и поворот

FeatureCopyDefaults адаптирует поля к control state обычной/NGFP формы и сохраняет raw поля вне формы/пустые исходные значения в durable checkpoint. ModifyAttributesActivity использует их в Save/scripts и сохраняет выбранные пользователем изменения. BottomToolbar.fitAllActions вписывает команды без overflow по density/insets; EditLayerOverlay добавляет режим сдвига/поворота. Полный контракт — consuming docs/architecture/feature-copy-transform.md.

Категория накладывается до адаптации типов checkbox/counter; большие целые счётчика сохраняют int64 precision. NGDialog восстанавливает тему до создания контекста, чтобы выбор слоя выдерживал пересоздание Activity.


## Компас без вибрации

GlitchTip 101: `CompassFragment.onTouch` вращает лимб независимо от наличия
Vibrator service и физического оборудования. Необязательный импульс 5 ms
включается только при пользовательском разрешении вибрации и доступном
vibrator/hasVibrator. Отсутствующий сервис на планшете или ранний выход
инициализации при отсутствии location permission больше не вызывает NPE.
API 26/36 регрессии и native consumer `CompassTouchTest` находятся в app.

## Жизненный цикл вкладок формы

Tabs coalesces the latest requested page until its view is attached and the
Activity is resumed with an unsaved FragmentManager state. Resume/reattach
applies the page; destruction cancels the callback. No state-loss transaction is
used, and controls, selected page, cascade values and draft persistence remain
owned by the existing form. The consuming CascadingFormsTest covers saved-state
selection, actual resumed page visibility, retained values and immediate close.

## GPS diagnostic episodes

App explicit exit (double Back or recent-task removal) releases only automatic
GPS owners. TrackerService and WalkEditService retain their own foreground
recording sessions/listeners until the user's recording Stop. Minimization keeps
automatic background GPS. The consuming app owns this distinction.

Snapshot v2 separates reception loss, callback delivery and processing; bounded
24-sample history and correlated recovery/cancel preserve the episode UUID.
Short no-fix gaps stay local; long/repeated gaps are rate limited. Only sustained
fresh used-in-fix statuses without callbacks allow one same-listener re-registration.
Recorders, Network, precision leases, wake lock, filtering and segment rules remain owned
by their existing controllers. See consuming root docs/architecture/location-pipeline.md.

## Общая история треков и проверки обычных стилей

SharedTrackProjects migrates every registered history before recording/upload and
translates saved track ownership. TrackWorker is one application queue; TrackUploader
ACKs common point IDs without a project lease. Switch recording guards remain.
Startup migration pending state is observable for isolated fixtures. Contracts:
consuming root docs/architecture/shared-tracks.md and classic-style-verification.md.

## Доставка сохранённых локальных изменений

В версии 230 LocalChangesWorker ставит при запуске также задание без сетевых запросов для фиксации старой очереди. При обычной отправке действует тот же владелец карты. Связанный с обновлением журнал использует автоматическую сверку. Отдельная восстановленная копия сохраняет блокировку второго отправителя. Диагностика передаёт через форму номер операции, фиксирует выбор геометрии и отдельно читает результат сохранения.

GISApplication направляет after-commit callback нижней библиотеки в
LocalChangesWorker. События карты объединяются за секунду в network-constrained
one-off цепочку APPEND_OR_REPLACE; startup и 15-минутный recovery job подбирают
оставшиеся очереди. Работает независимо от account full-sync enabled, соблюдая
remote read-only, направление to-server, SYNC_NONE и отдельные Save-флаги.
Штатный sendLocalChanges подтверждает только принятые сервером изменения.
DATA_SYNC lease и SyncWorkspaceSession удерживают owner до children/HTTP окончания;
равные layer IDs разных карт не смешиваются и активные preferences не меняются.
Worker не пишет full-project clock и не выполняет полный pull. Network/HTTP
ошибка возвращает retry с сохранением данных. Native LocalChangesUploadTest
использует synthetic account и реальный loopback NGW только на isolated emulator.

## Сетевая точка и автоматический GPS приложения

CurrentLocationOverlay получает display-only Network estimate общего источника
между обновлениями, сохраняя timestamp/accuracy. `onLocationUnavailable` означает,
что допустимой display estimate больше нет; восьмисекундная свежесть по-прежнему
обязательна для recording stream. Automatic background lease принадлежит app,
не TrackerService/WalkEditService: его выключение или timeout не останавливают
запись. Источник не сбрасывается при переходе с карты к форме, пока lease активен.


## Назначение

Общие UI-компоненты поддерживают крупные системные font/display scales.
Подписи настроек, слоёв и ресурсов переносятся; кнопки растут по тексту.
`WrappingRow` переносит целые элементы, `FittedPanelLayout` вписывает уже
скомпонованный блок при оставшемся переполнении и сохраняет touch transform.
`WrappingLabel` сохраняет целые слова инструкции, уменьшая только слово,
которое шире доступной области. Подбор измеряет фактические glyph advances:
на API30 простая пропорция оставляла слово на1px шире строки из-за hinting.
Фиксированные ячейки таблицы используют
ограниченный autosize с восстановлением предпочитаемого размера.
Панель обхода переносит полное название над действиями. Вход в Веб ГИС в landscape
использует две колонки с компактным логотипом и кратким русским пояснением,
сохраняя крупнее поля и кнопки; при оставшемся переполнении форма вписывается,
а переполняющийся заголовок toolbar адаптируется локально. Общие builders
`FittedDialogs` вписывают non-list диалоги и их действия при крупном интерфейсе
с закрытой клавиатурой; тип окна, callbacks и штатные списки сохраняются. Native consuming-app
`LargeTextLayoutTest` проверяет русский текст, обе темы/ориентации и крупные
шрифт и display size вместе. Карты не получают дополнительной прокрутки.

Account/track work требует connected network. При потере сети до dispatch
`SyncAccountWorker` возвращает retry без requestSync; `TrackWorker` не получает
workspace lease, а общий `TrackUploader` не выполняет регистрацию/пакеты без
подключения. Неотправленные точки и пользовательский upload intent сохраняются.

`WalkEditService` при потере GPS сохраняет принятый хвост, сбрасывает sampler
и автоматически принимает следующую пригодную координату. `gps_paused` меняется
только ручной Pause/Resume; GPS gap, unexpected onDestroy и sticky restart не
создают паузу. Сохраняются геометрия, владелец и point lock. Старое сохранённое
значение паузы не сбрасывается. Проверка consuming app: `SyncOfflineAndWalkGpsTest`.

`GISApplication` использует `maplib.LocalLogInitializer` для process-wide
локального HyperLog без фиктивного endpoint; app-формат и crash delegation
сохраняются. Collector form transaction получает общий канонический JSON hash:
разный порядок ключей не ломает sync, реальные изменения по-прежнему блокируют
установку до замены предыдущей пары файлов.

TrackUploader обслуживает живой recorder и WorkManager через общую базу треков;
ошибка регистрации/сервера оставляет SQLite outbox для повтора. TrackWorker
владеет одной очередью установки, не переключая активную карту. Старые задания
workspace завершаются и планируют общую очередь без чтения старых таблиц.
TrackRegistrationState сохраняет подтверждение регистрации для точной пары
сервер/UID. До первого подтверждения или после registered=false отметки трека
скрыты; сетевой сбой не снимает прежнее подтверждение. Intent остаётся независимым.
Конфигурация, миграция default и ACK: consuming root
контракт доставки docs/architecture/ngw-sync-and-storage.md.

ChooseFeatureTypeDialog асинхронно загружает категории FieldStyleRule и возвращает
явное начальное состояние вместе с исходным способом создания (карандаш,
местоположение или обход); arguments/result сохраняют маршрут при пересоздании.
WalkSessionStore атомарно сохраняет typed walk_initial_values нового объекта
вместе с геометрией и владельцем записи до передачи в geometry/form draft.
FeatureTypeDefaults подбирает имена legacy пары
и стабильные keys всей цепочки lisa_form_dependencies; несколько допустимых
родителей показываются раздельно. При обходе смешанной формы нормализуются только
непустые привязки combobox/double_combobox: подписи, вкладки и отсутствие второго
поля у обычного списка не прерывают загрузку категорий. FeatureTypePreview рисует копию символа.
Индикатор загрузки и сообщение об ошибке живут в шапке списка, без отдельной
custom panel AlertDialog: длинный список прокручивается, «Отменить» остаётся
на экране. Header не превращается в выбранную категорию.
LayerUtil использует общую пару form/meta и сохраняет checkpoint до запуска
формы; GeometryEditDraftStore v1 сохраняет typed initial_values. Контракт:
consuming root docs/architecture/feature-type-creation.md.

Внешние NGFP-вкладки закреплены под toolbar; взмах по полям переключает соседнюю
вкладку без потери данных, включая взмах над обычным списком, флажком,
комментарием и пустой областью короткой страницы. FormScrollView оставляет
вертикальную прокрутку, выделение текста, подпись, фото и собственные
горизонтальные жесты их владельцам. При TalkBack работают штатные вкладки.
LayerUtil передаёт matching metadata и при автоматическом выборе default form.

`CascadingFormElements` разворачивает управляемые каскадом legacy
`double_combobox` в два отдельных обычных поля с подписями из alias слоя.
Это преобразование отображения в корне и внутри Tabs: исходный JSON,
имена полей и pin черновика сохраняются. `FormFieldLayout` задаёт спискам
минимальную высоту 56 dp и контейнер с отступом 20 dp до раннего выхода cascade init.

FormFieldLayout оформляет обычные и NGFP-поля: подпись 14sp сверху, значение
17sp в рамке, высота от 56dp и отступ 20dp; длинные названия в списке переносятся.
Нижний Save закреплён и использует общий gate. Обе темы сохраняют контраст.
Bundle и durable draft сохраняют зарегистрированные controls независимо от
FieldContainer; прямая группа Tabs дополнительно сохраняет активную страницу.

ConditionalRequiredController читает независимый `lisa_form_rules` v1/v2. V2
visible управляет field-контейнером или element/lisa_id, включая inactive/nested
Tabs и pinned header. Скрытые поля не блокируют required/cascade Save, но их
значения/черновик сохраняются. Видимые поля усиливают штатный required.
Ошибки идентификатора/цели блокируют Save; view-only тоже применяет visibility.
Условия закреплены атомарным SHA-256 снимком; observer не заменяет listeners и
не читает SQLite на кадрах. Подробнее: consuming root
`docs/architecture/conditional-form-rules.md` и пользовательское руководство.

Каскадные таблицы закрепляются атомарным SHA-256 snapshot в папке своего слоя.
Bundle/draft содержит короткую ссылку, ключи выбора, привязки и исходные значения;
большие списки не превышают Binder-лимит состояния Activity. Повреждение файла
блокирует Save и оставляет выбор восстанавливаемым.

В строке слоя жёлтая точка означает наличие несинхронизированных изменений.
`LayersListAdapter.setPendingChanges` получает фоновый снимок layer ID от app;
row bind не читает SQLite и сбрасывает отметку при переиспользовании строки.
Изменения карты вызывают общий фоновый refresh, listener снимается при уничтожении
экрана. Точка на кнопке синхронизации использует тот же снимок.
Состав и порядок строк обновляются одним снимком в момент уведомления `ListView`.
Фоновая вставка или удаление до доставки уведомления не меняют видимые позиции.
Перетаскивание использует исходный и целевой слои из показанного снимка.

UI-библиотека и runtime orchestration: выбор NGW resources, создание/настройка
слоёв, batch fill, layer list/reorder, edit overlays, sync/account UI,
Collector workspaces и защитные backups. MapLibre Android `13.7.1` подключён
через явный OpenGL-артефакт, согласованный с `app` и `maplib`.

При подготовке production `3.1.2.27` библиотека проверяется вместе с consuming
app и maplib; shared UI, account identities и OpenGL backend сохраняют прежний
контракт. APK version matrix выполняется после закрытия library PRs.

`ExternalGnssService` удерживает внешнюю сессию, а готовность BLE-подписки и
свежесть качества определяет maplib. Живой foreground service не подтверждает
наличие свежего фикса; Pigo использует профиль UART `3A20` и BESTPOSB.

## Основные сценарии

- NGFP `meta.json.lisa_form_dependencies` включает встроенную фильтрацию
  combobox/double_combobox по нескольким родителям с общей таблицей и без
  фиксированной глубины. Новый сеанс не выбирает первый вариант и не использует
  last. Смена родителя очищает всех потомков, Save пишет SQL NULL и проверяет
  принадлежность перед required. Определение/key/исходные значения закреплены
  в Bundle и durable draft. Исторические значения не заменяются автоматически.
  Подробнее: consuming root `docs/architecture/cascading-form-lists.md`.

- Формы NGFP и стандартные формы проверяют Field.isRequired() в общем пути
  Save, включая сохранение через Back. Отсутствующее значение, пустота/пробелы
  и строка «Нет значения» без учёта регистра блокируют окончательный Save;
  «не применимо», 0 и false допустимы. Необязательные поля не меняются.
  Подпись получает *, диалог перечисляет пропуски и открывает вкладку первого
  поля. Оба значения зависимого списка проверяются по собственным полям.
  До проверки сохраняется черновик, но запись и вложения ещё не изменяются.
  Значение существующего объекта, которого нет в форме, сохраняется; отсутствие
  такого обязательного поля у нового объекта требует исправления формы.
  Контракт и ограничения описаны в docs/architecture/ngw-sync-and-storage.md
  consuming root; RequiredFieldsTest проверяет реальную Android-форму и SQLite.

- `TrackerService` следит за Battery Saver и выбором источника GNSS во время
  записи. При screen-off ограничении системного GPS постоянное уведомление
  предупреждает о возможном разрыве и возвращается к обычному тексту после
  снятия ограничения. Экран получает VALUE_TRACK_POWER; запись и Stop сохраняются.

- `TrackerService` сохраняет выбранный в кнопке карты режим «Пешеход» или
  «Пешеход + машина». Track-only `TrackSpeedGate` пропускает скорость выше
  30 км/ч до sampling/queue, дописывает только разрешённый хвост и возобновляет
  запись новым сегментом. Без скорости приёмника используется соседняя GNSS-пара;
  без пригодной пары запись ждёт измерений. Stop работает и во время пропуска.
  Режим переживает restart/split, legacy default — смешанный. Heartbeat трека
  молчит во время пропуска; общие GNSS callbacks, курсор и обход не меняются.

- В списке слоёв карты значок включённой видимости зелёный; выключенное
  состояние сохраняет прежний значок и цвет в светлой и тёмной темах.
  Кольцо прогресса ручной NGW-синхронизации принадлежит app/`NgwSyncProgress`;
  диалог LayerFill не использует эту шкалу.
- импорт обычных NGW и Collector vector/style resources;
- Activity/Dialog выбора NGW сохраняют только account/server, пути remote ID и
  выбранные флаги; деревья ресурсов и credentials не входят в saved state или
  новые launch intents. Имена слоёв и групп в списке переносятся, а не
  обрезаются. `NgwResourceSelectionState` повторно получает учётные
  данные через AccountManager и восстанавливает путь/выбор в фоне. При ошибке
  сохранённый выбор остаётся для повтора, импорт заблокирован; закрытие экрана
  отменяет restore и не позволяет позднему результату открыть диалог.
  Начальный выбор аккаунта сохраняет тип действия/ID слоя вместо callback со
  старой Activity; после process recreation переход в импорт/экспорт остаётся
  доступен. Отсутствующая кнопка Add в account picker не разыменовывается.
- безопасное сообщение об ошибке подключения в выборе NGW-ресурсов без попытки
  открыть окно через application context или уничтоженную Activity;
- импорт vector/raster NGW-ресурса по прямому URL через общий fill pipeline
  (пункт меню скрыт, обработчик сохранён);
- локальный KML/GPX направляется в отдельную fill-задачу, которая создаёт один
  редактируемый точечный слой и удаляет его целиком при ошибке разбора/записи;
- вставка NGRc/raster/vector layers в правильном порядке;
- импорт `.mbtiles` и ZIP с `.mbtiles` через local-underlay pipeline; raster
  добавляется над OSM, получает обычный hot reload и сохраняет порядок;
  «Открыть локальный» классифицирует NGRc/MBTiles/ZIP так же, как «Новая
  подложка из файла»;
- каталог QMS применяет ответ текущего запроса, пока диалог существует.
  Закрытие диалога или смена запроса делает прежний ответ неактуальным.
- «Загрузить проект» ищет группу Веб ГИС с ключом `lisa`, показывает проекты
  radio-списком с разделителями и прокруткой и импортирует выбранный
  Collector-проект после «Загрузить» тем же isolated-workspace pipeline;
- lease `UNDERLAY_MIGRATION` исключает одновременные switch/sync/fill операции,
  пока приложение потоково собирает подложки старого Debug в активном проекте;
- deferred reload карты после batch fill, который остаётся pending до фактического
  завершения MapLibre style/source apply;
- изолированные Web GIS/local projects, atomic registry/sidecar, switch/create/
  rename/delete и project-wide operation leases; до первого открытия карты
  создаётся начальный local workspace, а прежняя штатная standalone-карта один
  раз копируется в него без удаления оригинала; fill заранее резервирует
  workspace; scoped зависимый fill ждёт разрешения своей сессии перед доступом к SQLite;
- попытка импортировать новый Collector-проект, слой или подложку во время sync
  показывает предупреждение с возможностью прервать sync; действие продолжится
  после освобождения lease. Gate повторяется перед фактической подготовкой
  workspace, поэтому sync, начавшийся во время выбора ресурса, не обходит
  предупреждение. Успешная подготовка без разрыва переводит exclusive
  project-switch lease в layer-fill lease и передаёт его foreground service.
  Во время fill/rebuild остаётся модальное ожидание, а реестр до этого не
  изменяется;
- staged schema rebuild/removal только после успешного backup, с ограничением
  повторов неизменного mismatch fingerprint;
- backup сохраняет таблицы слоя и только файлы вложений, физически
  имеющиеся на этом устройстве; server-only payload не скачивается и не
  блокирует удаление;
- перед account sync одинаковые managed layers группируются по
  `account + project_uid + remote_id`: без pending changes лишние копии
  backup-гейтятся и удаляются одним map commit, с правками sync блокируется;
- staged replacement на main thread одним сохранением одновременно вставляет
  replacement и убирает старые ссылки; storage удаляется только после commit,
  а слой другого проекта или manual origin не затрагивается;
- toolbar Back в NGW resource tree поднимается к родительскому каталогу и
  закрывает экран только из корня;
- просмотр вкладок свойств NGW-слоя не меняет направление синхронизации;
  направление можно вернуть из «только с сервера» в двустороннее по политике
  владельца слоя, даже если generic mobile `is_editable` у Collector-слоя false;
- track/edit/form UI и foreground workers/services;
- фото-вложения по умолчанию получают видимый штамп координат из геометрии объекта;
  оба preference можно выключить в настройках карты;
  карта по умолчанию не гасит экран (`keep_screen_on=true`);
- `TrackerService`, `WalkEditService` и `ExternalGnssService` подписаны на общий GNSS-only поток
  Application. `ExternalGnssService` держит процесс при выбранном внешнем
  приёмнике без второй LocationManager-подписки. Tracker и Walk сохраняют отфильтрованные точки после прореживания с сохранением
  поворотов. Network используется картой только без свежего GPS. Mock внешнего
  GNSS и native NMEA пишутся без пешеходного smoother, не грубее 2 с / 1 м. Трек хранит номер сегмента и
  экспортирует разрывы через GPX `trkseg`; обход хранит `gps_paused` и ждёт
  явного «Продолжить и соединить». Перед Save UI получает финальный durable
  snapshot без raw GPS-хвоста. Звуковой контроль получает общий проверенный поток
  до прореживания, продолжает работать на стоянке и проверяет время измерения.
  Подробности и миграция: [GPS pipeline](../../docs/architecture/location-pipeline.md).
  Сервисы работают в основном процессе, сохраняют durable intent/черновики при
  неожиданном завершении и не запускают запрещённый location FGS без permission.
  Track и Walk запускаются только с foreground type `location`, без требований
  `connectedDevice`. Меню подтверждает активную запись после публикации
  запущенного сервиса, а не только после восстановления прежнего трека. Состояния
  Start/Starting/Recording/Error общие для меню и кнопки карты; обычный запуск
  больше не мигает ложным «Не пишется». Выключенная системная геопозиция
  блокирует Start до создания строки трека; ошибка запуска или сохранения точки
  предупреждает отдельно. Черновик обхода и уже записанные точки сохраняются
  для восстановления.
- сообщения результата сохранения мультиполигона: успешное исправление с числом
  частей либо возврат в редактор при невозможности получить валидную геометрию;
- LineString, Polygon и Multi-варианты используют tap-скетч с одним стартовым
  узлом, вычисленным через экранную проекцию актуального центра камеры; обратное
  преобразование экранных координат линий и полигонов также выполняется текущей
  MapLibre-проекцией, а не устаревающим legacy display. В панели нет overflow и
  дополнения касанием, у полигонов также нет добавления/удаления частей и отверстий.
  Перед тапом или запуском обхода MapLibre показывает выбранный узел красным,
  следующую вершину и сегмент внутри той же части/кольца — оранжевыми. Обход
  вставляет GPS после выбранного узла; отдельная панель завершает запись
  после подтверждения финального снимка сервисом. Undo/Redo хранит до 100 реальных
  изменений геометрии и сравнивает координатный WKT: выбор узла, повторный callback
  и тот же скетч с обновлённым CRS не занимают отдельный шаг истории;
  инструмент линейки показывает те же кнопки и записывает в эту историю каждое
  добавление или завершённый перенос измерительной точки, используя активную
  MapLibre-геометрию из `MapDrawable`, а не legacy `RulerOverlay`;
- durable crash journals: track recording resumes silently, while walk geometry,
  normal vertex/tap geometry and attribute forms use explicit Continue/Discard recovery;
  walk и point geometry могут сосуществовать с разными владельцами; один
  переданный скетч не открывается дважды;
- `BottomToolbar`: lean action menus (≤3 items) keep icons visible; identify
  attribute form gated by layer edit policy in `app`; «Поля → метка» сохраняет
  `feature_label_field` слоя;
- настройка стиля векторного слоя: простой и «По правилу», включая
  **«Стиль для прочих (по умолчанию)»** как базу новых категорий и источник
  незаданных опциональных параметров.

## Ограничения

- Нет compile dependency на `app`.
- MapLibre dependency совпадает с `app` и `maplib`:
  `org.maplibre.gl:android-sdk-opengl:13.7.1`; generic MapLibre 13 artifact
  использует Vulkan и не допускается в production dependency graph.
- UI не выбирает типы для topology repair: решение разрешено только app/maplib
  для точного `GTMultiPolygon`; Polygon и линии сохраняют прежнее поведение.
- LayerGroup index `0` — bottom; UI и MapLibre должны совпадать.
- Raster MBTiles и migrated underlay остаются manual local layers и не попадают
  под destructive Collector composition sync. Режим фона карты `light`
  возвращает сплошной белый bitmap (`#FFFFFF`).
- Collector fill вставляет project-managed слои ниже «Мои треки» и применяет
  editable-флаг элемента проекта отдельно от общего mobile config.
- Activity и Dialog используют единый `CollectorProjectImportHelper`; initial
  import и composition sync создают штатные QGIS styles только через
  `CollectorRasterLayerHelper`, в общем порядке с vectors и всегда read-only.
- Backup failure блокирует destructive mutation; отсутствие локальной копии
  server-only вложения не является failure.
- Project UID/map path не смешиваются между workspaces; во время sync UI предлагает
  прервать sync перед switch/create/rename/delete или destructive project
  mutation. Несколько владельцев отмены регистрируются независимо; завершение
  отклонённого запуска не снимает handler активного worker. Пока подтверждается
  уже отправленная серверная правка, UI объясняет безопасное ожидание;
  fill/rebuild остаются взаимоисключающими с изменением проекта.
- Чистая установка до первого `MapDrawable` публикует active UID локального
  проекта; legacy migration копирует только map-owned layer paths и track DB,
  не захватывая соседние файлы или каталог остальных проектов.
- Карта приложения переоткрывается потокобезопасно, ContentProvider следует активному workspace,
  а project switch запрещён до остановки записываемого трека.
- `SYNC_NONE` оценивается отдельно для feature data и поддерживаемой config logic.
- Успешная preprocessing-задача без собственного слоя не вставляет `null` в
  `LayerGroup`; отсутствие server `data.write` оставляет pull, но запрещает edit/push.
- Каждая параллельная fill-задача получает заранее зарезервированный уникальный
  каталог. Ошибка первого SQL insert откатывает и удаляет неполный слой вместо
  продолжения партии по заведомо неверной таблице.
- Новый каталог fill получает marker незавершённой публикации до первого
  обращения к данным. После process death приложение удаляет только помеченные
  и не указанные в загруженной карте stages вместе с их таблицами; помеченный,
  но уже опубликованный слой сохраняется, а старые непомеченные каталоги никогда
  не считаются автоматически удаляемым мусором.
- Collector journal закреплён за project UID. Если после restart активен другой
  workspace, repair сохраняется и ждёт открытия целевого проекта; layer и все
  его SQLite-операции заранее привязываются к target group.
- KML/GPX fill не восстанавливает исходную геометрию или стиль: он сохраняет
  только упорядоченные точки и доступные name/time/elevation.
- Сравнение сохранённых строковых значений формы с typed controls выполняется по
  строковому представлению, чтобы число `42` не считалось ложной правкой к `"42"`.
- Successful form Save/Discard is terminal before `Activity.finish()`; its trailing
  `onPause()` must not recreate `feature_form_draft`. A successful Save result carries
  enough layer/feature/new-row identity for the app host to reload the persisted feature,
  terminate either creation or existing-feature editing and clear selection back to the
  normal map screen. Walk Finish stops the service after its acknowledgement but retains
  `walkedit_temp` until successful feature Save or explicit Discard. Normal
  vertex/tap editing keeps `geometry_edit_draft` until explicit Cancel, successful
  update, form handoff or recovery Discard.
- После cold Continue обхода пассивный source показывает контур независимо от
  редактора точки; Polygon получает заливку, LineString/MultiLineString — только
  линию. Панель ждёт подтверждение Finish перед переходом к ручным вершинам.
- Во время point session даже ранее открытое меню или старое уведомление не
  может завершить, удалить либо продолжить обход.

- Успешная серверная авторизация не считается добавлением Веб ГИС, пока
  `AccountManager` не создал и не вернул variant-specific Android account; при
  локальном отказе форма остаётся открытой и пишет безопасную диагностику без credentials.
- Mobile/Collector behavior определяется `IGISApplication.isCollectorApplication()`,
  а не жёстким сравнением package name, чтобы suffix `.geonical`/`.debug` не менял UI сервисов.
- Источник трека принадлежит только `tracks_location_source`, источник обхода —
  только обычному `location_source`; настройки не включают providers друг другу.
- Фоновая загрузка дерева NGW может использовать application context для сети и
  строковых ресурсов, но диалог ошибки показывается только через живую Activity;
  после её закрытия результат не должен создавать новое окно.

## Диагностика

- Долгий/зависший fill: `LayerFillService`, notification/foreground lifecycle,
  SQLite transaction, project UID, `.layer-fill-partial` и deferred map reload.
- После прерывания появились лишние `layer_*`: автоматически удаляются только
  новые каталоги с `.layer-fill-partial`, которых нет в `LayerGroup`. Legacy
  каталоги без marker требуют отдельной диагностики и явного решения, поскольку
  среди них могут быть тяжёлые MBTiles или пользовательские данные.
- Crash `No Vulkan compatible GPU found` до появления карты означает, что в
  runtime dependency graph вернулся generic/Vulkan MapLibre artifact вместо
  согласованного `android-sdk-opengl`.
- На старте MaplibUI отмечает вход и выход из инициализации MapLibre
  в общем наблюдателе загрузки. Отчёт сохраняет длительность стадии.
- Повторяется rebuild тяжёлого слоя: проверить mismatch fingerprint в
  `SchemaRebuildRetryGuard`, staged replacement и число остановленных слоёв в
  настройках проекта; не удалять старый слой до успешного fill.
- Пересборка через форму передаёт позицию замены до загрузки данных.
  Слой с неотправленными правками остаётся в проекте. Замена проверяет
  очередь повторно и требует резервную копию каждого удаляемого слоя.
- Fill закончен, identify видит объекты, но слой не отрисован: pending reload
  снимается только callback после проверки MapLibre source/style layer; проверить
  `MapLibre post-load verification`, а не перезапускать приложение как штатный путь.
- Неверный порядок: insertion index в model и последующий style reload.
- «Нет редактируемых слоёв»: проверить Collector item `editable`,
  `managed_by_project` и исходящее направление sync.
- После просмотра «Синхронизация», «Поля» или «Общие» слой стал read-only:
  проверить no-op guard начального события `Spinner` и доступность направления
  через `NGWVectorLayer.isSyncDirectionConfigurable()`.
- Потеря слоя после composition: backup result и removal scheduling.
- Неверный проект после restart: registry JSON, active project и map path.
- Импорт во время sync показывает предупреждение с кнопкой прерывания; проверить
  `ProjectSyncInterruption`, отмену worker и то, что блокировка срабатывает до
  `ensureProject()`. При fill/rebuild сохраняется `PrepareWorkspaceResult.BUSY`.
  и открыть модальное сообщение.
- После успешного удаления показана ошибка: не открывать fallback-карту из
  фонового потока удаления; её открывает `MainActivity` после результата.
- Пустая/чужая история треков после switch: проверить active project preference, создание нового
  `MapDrawable` и перепривязку `LayerContentProvider` к тому же workspace.
- На скорости перестал расти трек или обход: проверить provider-qualified
  `LocationTrackFilter` и итоговые filter stats. Каскад `drop:speed_dist` при
  реальном движении до 160 км/ч является регрессией. Network не входит в запись;
  дополнительно проверить gps_paused у обхода и счётчики общего источника.
- Валидный вход закрывается без аккаунта: проверить совпадение account type в
  runtime, authenticator и sync adapter, затем сообщения `NGW account add` в HyperLog.
- Сервер NGW отвечает `5xx`, а приложение падает с `BadTokenException`: проверить,
  что `NGWResourceAsyncTask.onPostExecute()` не передаёт application context в
  `AlertDialog` и пропускает UI после уничтожения Activity.
- Для отмены одной вершины требуется несколько нажатий: проверить, что
  `UndoRedoOverlay` отбрасывает подряд идущие снимки с одинаковым координатным
  WKT, даже если callback обновил CRS, и не сдвигает курсор при недоступном Undo/Redo.

## Проверки

Собрать `:maplibui:assembleDebug`, затем выполнить относящиеся device smoke IDs,
включая `SMOKE-NGW-CONNECTION-FAILURE` для недоступного сервера.

## GPS: фон и уточнение стоянок

GPS-подписка записи сохраняется при скрытии/возврате карты. Источник удерживает
partial wake lock, пока активен хотя бы один recorder, независимо от звука.
Акселерометр 25 Гц дополняет GNSS-проверку стоянок; при отсутствии свежих сенсорных
событий используется состояние «неизвестно». Согласованное движение автомобиля
может опровергнуть неподвижность телефона в держателе. Уточнение стоянки через
  `takeStationaryCorrection` изменяет последнюю свою вершину, а не дописывает линию.
Диагностика `GPS health` позволяет сравнить сырые интервалы и accuracy со включённым
и выключенным экраном. Курсор текущей позиции не пишет каждую GPS-точку и autopan
в HyperLog: это остаётся только в Logcat при `DEBUG_MODE`. См. [контракт GPS](../../docs/architecture/location-pipeline.md).
Шаринг GPX идёт через FileProvider: Intent `application/gpx+xml`, URI MIME
`text/xml`, чтобы получатель не склеивал `.bin` или `.null`. MAX может показать
`.gpx.xml`; QGIS такой файл открывает.

Трек и обход используют общий протокол подтверждения движения: неподтверждённый
буфер не рисуется и не выгружается при Stop или потере GPS. Подтверждённое начало
сохраняется с исходными временами, не создавая фиктивного разрыва получения GPS.
Явный Stop передаёт фактическую константу ACTION_STOP, закрывает строку трека
и очищает намерение восстановления; onDestroy сохраняет прежнюю семантику восстановления.

Панель обхода содержит название слоя и три значка с естественными целями 48 dp.
Если название не помещается рядом с действиями, оно переносится над ними;
при недостатке высоты общий контейнер вписывается в доступную область.
Save, Pause/Resume и Cancel вызывают host confirmation; tooltip и TalkBack
объясняют значки; native проверки контролируют реальные touch targets после
адаптации. Цвета берутся из темы бренда, полное название переносится,
сообщения point lock/persistence failure остаются.
PAUSE — session-owned команда: flush принятого хвоста, существующий gps_paused,
без завершения владельца; новые callbacks не добавляют вершины до RESUME.
Дискета после подтверждения FINISHED и проверки вершин сразу открывает атрибуты.

## Независимый обход и начало движения

Обход владеет геометрией в `WalkSessionStore`, а карта показывает отдельный
`walk-preview-source`, восстановленный после загрузки style. Приватная копия
сохраняет CRS перед переводом метров в широту/долготу. Обычные меню доступны;
панель обхода не занимает foreground-редактор точки. От начала выбора слоя точки
до Save/Cancel заблокированы все команды обхода в UI и сервисе. Начальный черновик
формы сохраняется до её запуска; ошибка, камера и перезапуск не снимают блокировку.
После Finish сервис подтверждает финальный снимок, который можно проверить и
сохранить обычным редактором. Панель компактная, без точности GPS и меню действий;
Дискета, пауза/продолжение и крестик требуют подтверждения. Дискета после
FINISHED сразу открывает форму атрибутов. Линии требуют две разные точки, кольца — три;
пустые части или коллекции не допускаются. Недостаточный финальный снимок закрывает
обход без создания объекта или формы, с понятным сообщением.
Общий `ControlHelper` изолирует drawable перед изменением alpha/tint и поддерживает
пункты без иконки, чтобы состояние соседней кнопки не делало активную кнопку серой.
См. [восстановление](../../docs/architecture/crash-recovery.md).

`WalkSessionRecoveryPolicy` на старте отделяет пустой initial owner без живого
сервиса от уже подтверждённого черновика. Пустой ghost удаляется автоматически;
реальный stopped draft получает Continue/Discard, а owner другой карты — явный
аварийный сброс. Сброс обходит только map-identity guard по точному UUID сессии,
останавливает соответствующий сервис и не трогает проекты или слои.

Курсор показывает текущую сглаженную позицию независимо от удержания записанной
стоянки. При хорошем сигнале начало линии подтверждается коротким окном, при
обычной уличной точности — медианными частями 12-секундного окна с допуском
поворота; начало пути сохраняется из буфера. Диагностика `stationary`/`departureMs`
различает ожидание фильтра и отсутствие GNSS. См. [GPS](../../docs/architecture/location-pipeline.md).


## Подложки между проектами

SharedUnderlayProjects координирует migration, attach, usage и подтверждённое глобальное удаление через UNDERLAY_MIGRATION lease. LayerFillService не добавляет второй shared ID в один проект и не подменяет имя NGRc-подложки SAF-идентификатором документа. Старые подложки защищаются перед удалением проекта; список слоёв снимает только проектную ссылку. Контракт: [shared-underlays](../../docs/architecture/shared-underlays.md).

## Восстановление и безопасное сохранение — 2026-10-03

Форма собирает значения контролов в UI-потоке, пишет данные в worker и остаётся
открытой при ошибке фотографии/подписи. Черновик сохраняется периодически,
перед записью и после назначения id; UUID позволяет повторить insert без второго
объекта. Подпись хранит штрихи и закрывает файловые потоки. AndroidX Back
сохраняет подтверждение выхода и блокирует уход во время Save.

TrackerService сохраняет очередь точек и намерение Stop до успешной выгрузки
хвоста. WalkEditService показывает ошибку checkpoint в панели/уведомлении и
снимает её после успешной записи. Внутренние службы не экспортированы; dataSync
службы обрабатывают timeout отменой и быстрым stopSelf.

Backup format2 публикуется уникальным ZIP после проверки содержимого; ручной
backup выполняется вне UI-потока, окончательное удаление повторно проверяет
карту, резервирование и поколение данных. Текущая невозможность редактировать
слой не отключает защиту уже существующих локальных данных.
NextGIS ID просит почту или логин, приводит только идентификатор к нижнему
регистру; Web GIS folder/up icons привязываются при каждом повторном использовании
строки. См. [хранение](../../docs/architecture/ngw-sync-and-storage.md),
[восстановление](../../docs/architecture/crash-recovery.md) и
[результаты аудита](../../docs/reference/mobile-reliability-audit.md).

## Project scripts

Владеет единым import hook, form controller, pin версии в Bundle/draft, debounce/stale guards, warning/block и before-save gate. Native GIS/формат принадлежит maplib; не дублировать интерпретатор и host functions в UI.

[Архитектура](../../docs/architecture/project-scripts.md),
[руководство](../../docs/guides/project-scripts-user-guide.md).

## Изоляция общей синхронизации

Настройка sync_all_projects включена по умолчанию. ProjectSyncRunner сериализует
project/account passes, а SyncWorkspaceSession связывает owning map с каждым
callback, provider URI и service ticket до фактического завершения. Закрытая карта
не активируется; открытая форма/черновик и preferences остаются прежними.
Полный контракт: consuming root docs/architecture/ngw-sync-and-storage.md;
пользовательская инструкция: docs/guides/project-synchronization-user-guide.md.
Перед изменениями читать оба документа. Нельзя заменить изоляцию временным
переключением глобальной карты или prefs, либо закрыть БД по timeout при живом child.

## Многорядный выбор слоя

FittedDialogs не оборачивает в FittedPanelLayout весь диалог с вложенным
AbsListView/RecyclerView, включая custom `AlertDialog.setView`. При
UNSPECIFIED height ListView измерял только первую строку, скрывая остальные
слои при увеличенном системном интерфейсе. Список сохраняет bounded native
viewport и обычную прокрутку; фильтрация разрешённых слоёв не менялась.
Native LayerSelectionDialogTest consumer app проверяет viewport, полный текст,
каждый geometry choice и Cancel реальным касанием в 36 UI profiles.
ProjectLayerSelectionTest проверяет реальный состав разрешённого проекта.
Контракт: [интерфейс](../../docs/architecture/ui-accessibility.md).

## Последовательный запуск скриптов

ProjectScriptClient на API 29+ привязывает каждый запрос через отдельный
bindIsolatedService instanceName. Это устраняет гонку быстрого unbind/rebind
на Samsung Android 16, обнаруженную Full phone suite. API 26–28 сохраняют
bindService fallback, deadline и обязательное освобождение binding.
ProjectScriptsTest проверяет настоящие JNI/Binder/UID и последовательные
вызовы на смартфоне; [контракт](../../docs/architecture/project-scripts.md).

GlitchTip triage 2026-10-17 не меняет UI/sync callbacks maplibui. App-owned
SyncRecoveryJournal подтверждает disk enqueue/ACK собственным writer и сохраняет
сигнал отмены. Library map-runtime observer теперь сохраняет startup и исходный
process snapshot для delayed ANR; UI не подменяет identity прежнего события.


## Учёт доработок

Карточки и автоматический контроль исходных путей: [реестр обновлений](../update-reports/README.md).
Перед push выполняется локальный hook; в новом клоне требуется его установка.

Редактор существующей категории открывает effective clone; Cancel не изменяет исходную категорию/Other, а Save закрепляет показанный snapshot. Это проверяется consuming native входом из настоящего списка категорий.

TrackActions.confirmStop — общий FittedDialogs Stop/Cancel. Notification
открывает private TrackStopConfirmationActivity напрямую. TrackerService
проверяет durable track_recording_session UUID перед pending_stop; старый ответ
не завершает новый сеанс. Split/recovery сохраняют UUID, Cancel/Back не меняют
запись. Внутренний confirmed Stop/retry не открывает повторный диалог.

Панель трека использует карандаш с той же непрозрачностью, что остальные действия; тема продолжает задавать цвет. Кнопка отдельного пресета «Полевые точки» удалена. В редакторе остаются ручные параметры, сохранение пользовательских цветов и живой образец.


## Подготовка справочников вложенной NGFP — 30 октября2026

Новый LayerUtil.fillLookupTableIdsForPrefetch читает combobox lookup в root array,
вложенных tabs/pages/elements и обоих declared album/portrait layouts. ID возвращаются
без повторов в первом нормализованном порядке. Только GISApplication.fillMissingLookupTablesForCollectorForm
и LayerFillService.UnzipForm.execute переведены на него; Android getLong/-1 сохранён.
Старый public reader и весь NGWVectorLayerUI прежние: shared-cache deletion и
account-removal safety не расширяются и не принимаются как исправленные.

App actual-method SDK28: baseline12/3 AssertionFAIL/9 PASS, затем12 PASS/0errors/skips,
XML2.149с, Gradle0/49с; LisaDebug source compile включён. BelkaRelease Java/Kotlin0/41с
отдельно от NOT_PASS prelaunch classifier/sequence: exact100 и4 Java JAR подтверждены
post-readback, controlled exit7 проверил исправленный fail-fast без нового JVM.
Старые cache9/clock19/journal22/storage21 и desktop1117/1192 не перезапускались.

[Центральный контракт и открытые границы](../../docs/architecture/ngw-sync-and-storage.md)
и новая App internal карточка android-20261030-ngfp-lookup-prefetch-regression содержат
public recipe. Own-live source не означает поставку с committed UI E66/maplib F61,
выпуск APK или actual import/native acceptance. Новые metadata official docs/report
checks после C-интеграции ещё NOT_RUN; общего PASS нет. Library Merge Commit до App pointer.


## Понятные сообщения форм, списка ресурсов и загрузки — source-срез30 октября2026

Три legacy ошибки FormBuilder теперь используют localized resource IDs вместо
буквального R.string.*. Нет новой проверки данных: mColumn/mRow reset, callback,
metadata и Save прежние. Actual no-lifecycle SDK28 literal4 baseline дал3 comparison
FAIL/1 control/0 errors (3.180с); same4/6eb9 GREEN0.434с включён в actual89,
не добавляется к89 повторно.

NGWResourcesListAdapter получает structured ChildrenLoadResult: known HTTP server
failure → общий Core текст о возможных техработах/перегрузке и повторе позже;
401/403 → прежние разные login/rights; unknown IO/JSON → human retry text.
Успешный empty[] не является ошибкой. Post-execute live Activity gate, sort/cache/
legacy void API/Parcelable прежние. Connection.connect(false) пока сохраняет
общий connect-failed outcome, а partial child parse/retry policy не исправляется.

LayerFillErrorMessage пропускает только positively typed HTTP cause либо owned
human resource copy; прочие IOException/SQLite/JSON/NGException получают безопасный
fallback, technical детали остаются в логах. No value for fields больше не выдаётся
за403. Numeric-only owned count mismatch сохраняет числа без arbitrary suffix.
POINTZ flag/особый dialog и отмена coordinate import остаются в своих handlers.
Разные Core IOException/NGException subtype сохраняют old retry/catch policy.

App resource9/presentation10 и Core typed5+5 прошли в actual89 source checks:
Core46/App43,0fail/errors/skips,11 XML10.995с, Gradle0/BUILD50с. Первый85 остаётся
NOT_PASS81/4: реальный408 classifier исправлен централизованно body-only422 guard,
retry unchanged; один Producer stale integer oracle8→12 скорректирован вручную
по исходному known-prefix|OTHER контракту, не ослаблением UI или сменой API.
BelkaRelease source compile0/59с;4 Java JAR28/535/670/45 classes,100taskSET exact/
order different,68 inputs неизменны и unit15/compile13 процессов завершились.
Физический импорт/SQL/server/device/GUI fitting/native не запускались. Raw response,
URL, SQL columns или private path не должны становиться пользовательским объяснением.
Source delivery не означает library Merge Commit, App pointer update или выпуск APK.
Карточки: [формы](../update-reports/entries/maplibui-20261030-form-list-messages.md),
[список ресурсов](../update-reports/entries/maplibui-20261030-resource-load-messages.md),
[загрузка слоёв](../update-reports/entries/maplibui-20261030-layer-fill-messages.md).


## Resource selector: checkbox projection and compact restore

Contract `UI-NGW-RESOURCE-CHECKBOX-SELECTION` / invariant `INV-NGW-RESOURCE-CHECKBOX-SELECTION` traces row XML and adapter mode binding,
process-local CheckState identity, Activity/Dialog import and compact JSON/legacy
parcel boundaries. Both modes and every recycled label must agree with the
bound resource; binding itself must not alter checks. Callback duplicate handling
and owned JSON OR merge are different operations, with external setter/Parcel
and generic import multiplicity intentionally unchanged. See central
docs/architecture/ui-contracts.md and ngw-sync-and-storage.md; unresolved refresh
questions remain in the canonical resource-browser refresh investigation linked from the consuming UI contract. User card `maplibui-20261030-ngw-resource-checkbox-binding` owns product source; App
`android-20261030-ngw-resource-checkbox-selection` owns28 new +9 protected browser technical models, actual37 PASS; Belka source compile0/BUILD47s. No native/device/
real-server/import acceptance or replay of historical89 is implied.


## Полные подписи, имя и путь выбора ресурсов

Три caption width=wrap_content сохраняют полный owned RU/EN текст. NgwResourceRowLayout сначала измеряет обычную горизонтальную строку; лишь фактический glyph clipping имени переводит две статические header/mode группы друг под друга. Перед обычным и full-width измерением локально forceLayout для каждого descendant обновляет getLayout до решения о размещении; parent requestLayout/reparent нет. При расширении та же строка возвращается в горизонтальную компоновку. Шрифт, IDs, порядок controls, listeners/CheckState/local-vs-remote identity/JSON/Parcel/import/refresh прежние. Shared breadcrumb layout переносит5dp child margin в5dp padding HorizontalScrollView: API28 clamp учитывает padding, а child margin не учитывает. Визуальный отступ сохранён, конец пути достижим в технической модели.
Actual App5 source regression: полные glyph bounds, обе темы/RU-EN/font1x-2x/280-320dp,
recycling и тот же Collector wide640→narrow280→wide640; assertions сохраняются.
Фактически5 caption layout methods PASS/0 failures/errors/skips, XML10.06s. Ораклы и whole fixture SHA256 cc1fb961f2459d6b9e71097f403f5898b82aaa2425093b6157ee76edf03d06ac неизменны относительно предыдущего4PASS/1FAIL. Finalized Root receipt SHA256 68f7f6bdc072f9f25fd2af02e0584ac467a4dbb1a0c1b1e1959341b2126630ef. В этом запуске общий cohort10 НЕ PASS: 6 PASS/4 отдельные Panel assertion FAIL, Gradle exit1; 120 входов без drift, все13 owned processes settled absent, наблюдалось110.0625s. Это технические API28 CPU native Paint/text measurements, без Android device/OEM/GPU/display/GIS native/touch/rotation acceptance. Исторический cohort10 checkpoint предшествовал consumer compile. Финальная consumer source compile Belka: Gradle exit0, BUILD SUCCESSFUL in 1m 23s, 86.8108238s observed, 100 source-only tasks,120 inputs unchanged/all12 owned processes naturally stopped. Java/Kotlin source compilation; no APK/AAB/AAR/dex/NDK/install/publish or native Android/GPU/device acceptance. Receipt Q:\Codex\Scratch\lisa-ecosystem-depth-audit-20261029\evidence\resume-20261031-source-checkpoint\belka-resume-compile\final-result-source-stop.json SHA256 be7f54baa369662c2cd44a509c745fbc099f357a0df91c9a30a7d69a12008d1c.
Оставшийся viewport/touch/OEM вопрос описан в consuming UI contract и едином внешнем risk registry;
это не device/native GIS/весь UI или выпуск APK. Historical selector37/message89 source pins сохранены.
Карточки `maplibui-20261030-resource-caption-layout` / `android-20261030-resource-caption-layout-regression`.


### Поделиться треком с карты

Нижняя панель выбранного трека использует прежний GPX exporter списка с одним
shared track ID. Скрытие трека не убирает действие; запись не останавливается,
а GPX содержит сохранённые точки и сегменты. Панель переносит действия по
доступной ширине. Полное имя остаётся XML-текстом; basename не является путём.
Согласованность snapshot, конкурентные экспорты, жизнь cache/recipient и
короткие окна остаются отдельными границами проверки.

Для2ноября consuming app подготовил phase-aware progress переноса Debug;
shared-underlay/catalog/operation coordinator API не менялся. Unit/native
source compile подтверждает consumers, но project switch, offline direct
rendering и actual Debug transfer после удаления loopback ещё NOT_RUN.

### REL-03: ordered walk journal and backup budget

WalkCheckpointWriter appends constant-sized immutable edits through Android AtomicFile+fd.sync in the producer, then one private worker saves the full part. Bounded tail2048, batches128, sequence acknowledgement and Finish barrier preserve exact order and retry without reapplying edits. Journal failure is bounded RAM-pending and visibly pauses; only DURABLE promises cold recovery. Files stay in the owning map archive. Cold overlay/legacy preferences preserve other geometry members/holes and point ownership. A gap/corrupt committed record is retained and rejected; only an incomplete last first-write is unadmitted.

WalkSessionStore commits full WKT plus sequence together, restores typed RAM preferences on a failed commit, and fences live writers against cold Finish/clear. WalkEditService initializes before GPS subscription, preserves a live sticky tail, and asynchronously flushes Finish/Stop; shutdown keeps recovery. LayerBackupManager checks the selected row size before hydration and checks actual ZIP output against disk reserve without changing ZIP payload/CRC or attachment policy. A stopped recorder commits FINISHED directly. A checkpoint writer still closing can reject the commit while the draft remains in RECORDING for another Finish attempt.

Addressed unit tests use controlled IO/prefs failures and ordering latches. Native verification uses actual Android AtomicFile/prefs and synthetic owners on an isolated emulator. General Full, physical matrix and release remain separate.
