# Отчёт по лабораторной работе: автоматизация UI-тестирования (Selenium WebDriver + JUnit 4)

* **Репозиторий (GitHub):** `https://github.com/DmitryVoti/SeleniumTest`
* **Стек:** Java, Selenium WebDriver, JUnit 4, ChromeDriver (Selenium 4.55.0, Chrome 159, Java 25, Windows 11)
* **Структура тестов:**
* `tests.BaseTest` — инициализация/завершение `WebDriver` и `WebDriverWait`, сохранение скриншотов (`saveScreenshot`).
* `tests.SeleniumTest` — автотесты для `old.vyatsu.ru`.
* `tests.OtzovikTest` — автотесты для `otzovik.com`.
* `tests.CdsVyatkaTest` — автотесты для `m.cdsvyatka.com`.



---

## Инфраструктура и обработка ошибок

В `BaseTest` вынесены общие хуки `@Before` / `@After` и сохранение скриншотов через `TakesScreenshot`. Каждый тестовый сценарий обёрнут в `try/catch` (`AssertionError | RuntimeException`), чтобы при падении фиксировать состояние экрана (`*_fail.png`).

---

## Задача 1. Портал ВятГУ (`old.vyatsu.ru`)

### Описание задачи

Проверка навигации по разделам, работы поиска и логики подписки на рассылку 

### Сценарии и подтверждения

1. **Проверка заголовка**
* Скриншоты: `screenshots/titleTest.png`

2. **Сценарий 1 — переход в раздел «Образовательные стандарты»**
* Шаги: открытие главной -> раскрытие меню *«Сведения об образовательной организации»* -> переход в *«Образовательные стандарты»*.
* Скриншоты: `screenshots/vyatsu_s1_home.png`, `screenshots/vyatsu_s1_menu_open.png`, `screenshots/vyatsu_s1_result.png`


3. **Сценарий 2 — поиск по сайту (запрос «отпуск»)**
* Шаги: ввод запроса -> отправка формы -> проверка выдачи результатов.
* **Выявленная проблема / ошибка:** при попытке кликнуть по кнопке `найти` возникла ошибка `org.openqa.selenium.ElementClickInterceptedException` — клик перехватывало текстовое поле поиска. Это указывает на дефект вёрстки формы поиска на стороне сайта. Для прохождения сценария использован обход через отправку формы (`submit()`).
* Фрагмент стектрейса:
```text
org.openqa.selenium.ElementClickInterceptedException: element click intercepted: Element <input type="submit" value="Найти" class="submit"> is not clickable at point (1027, 72). Other element would receive the click: <input type="text" name="query" value="" class="text">
  (Session info: chrome=159.0.8154.113)
  Command: [35d9de80cdc93972081c4aea75684148, clickElement {id=f.D432DD101E91F9B96C96E6FE4F3A2FE4.d.7B1E3C6577C8FC47602C57D5CF455EE3.e.120}]
```


* Скриншоты: `screenshots/vyatsu_s2_home.png`, `screenshots/vyatsu_s2_typed.png`, `screenshots/vyatsu_s2_submitted.png`, `screenshots/vyatsu_s2_results.png`, `screenshots/vyatsu_s2_fail.png`


4. **Сценарий 3 — подписка на новости на странице студента**
* Шаги: переход на `/studentu-1.html` -> проверка 3 кейсов:
* некорректный e-mail (ожидание alert о неверном формате),
* новый уникальный e-mail,
* повторная отправка того же e-mail (ожидание alert о дубликате).


* Скриншоты: `screenshots/vyatsu_s3_home.png`, `screenshots/vyatsu_s3_student_page.png`, `screenshots/vyatsu_s3_invalid_filled.png`, `screenshots/vyatsu_s3_invalid.png`, `screenshots/vyatsu_s3_valid_filled.png`, `screenshots/vyatsu_s3_valid.png`, `screenshots/vyatsu_s3_duplicate_filled.png`, `screenshots/vyatsu_s3_duplicate.png`



---

## Задача 2. Сервис отзывов (`otzovik.com`)

### Описание задачи

Проверка поиска объекта через выпадающие подсказки и валидации неполной формы отзыва.

### Сценарии и подтверждения

1. **Сценарий 1 — поиск «Яндекс» и выбор `Yandex Metro`**
* Шаги: ввод `яндекс` в `#header-search-input` -> клик по подсказке `yandex_metro` -> проверка карточки товара и счётчика отзывов (`a.reviews.tab span.counter`).
* Скриншоты: `screenshots/otzovik_s1_home.png`, `screenshots/otzovik_s1_typed.png`, `screenshots/otzovik_s1_product.png`


2. **Сценарий 2 — проверка ошибок при неполном заполнении формы отзыва**
* Шаги: переход на `/postreview.php` -> выбор объекта (`Ботанический сад (Россия, Киров)`, `pid=2788664`) -> частичное заполнение полей (`#content_title`, текст отзыва, оценка звёздами) -> нажатие `#previewbtn` -> проверка модального окна `.dia.diAlert.diError`.
* Скриншоты: `screenshots/otzovik_s2_home.png`, `screenshots/otzovik_s2_form_open.png`, `screenshots/otzovik_s2_object_selected.png`, `screenshots/otzovik_s2_partial.png`, `screenshots/otzovik_s2_errors.png`, `screenshots/otzovik_s2_fail.png`.



---

## Задача 3. Мониторинг транспорта (`m.cdsvyatka.com`)

### Описание задачи

Проверка каскадных выпадающих списков (город -> маршрут -> остановка), расчёта прогноза прибытия и отображения транспорта на карте.

### Сценарии и подтверждения

1. **Сценарий 1 — просмотр транспорта и характеристик на карте**
* Шаги: выбор Кирова (`1`), маршрута Т1 (`50010`), остановки (`307`) -> нажатие *«Прогноз»* -> переход по ссылке карты (`td.likehref`) -> ожидание прогрузки маркеров Leaflet -> клик по маркеру (`canvas.leaflet-marker-icon.leaflet-clickable`) -> ожидание отрисовки попапа (`.leaflet-popup .leaflet-popup-content`).

* Скриншоты: `screenshots/cds_s1_home.png`, `screenshots/cds_s1_selected.png`, `screenshots/cds_s1_forecast.png`, `screenshots/cds_s1_map.png`, `screenshots/cds_s1_map_popup.png`, `screenshots/cds_s1_fail.png`

2. **Сценарий 2 — проверка таблицы прогноза прибытия**
* Шаги: выбор города, маршрута и остановки -> нажатие *«Прогноз»* -> проверка строки таблицы (маршрут, `td.minutes`, направление, гос. номер).
* Скриншоты: `screenshots/cds_s2_home.png`, `screenshots/cds_s2_selected.png`, `screenshots/cds_s2_forecast.png`