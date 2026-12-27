# Flower Quote

HTTP-сервис для расчёта стоимости заказа цветочных композиций. Доставка стоит 500 рублей, от 10 000 рублей включительно она бесплатная. Расчёт ведётся в целых рублях.

## Сборка и тестирование

Нужны JDK 17, Maven 3.9 и Python 3. Из корня проекта выполните

```sh
mvn -B clean verify
java -jar target/quote.jar
```

Во втором терминале проверьте API

```sh
curl -fsS 'http://127.0.0.1:8080/quote?count=3&price=2000'
python3 tests/e2e.py
```

Ожидаемый ответ — `{"subtotal":6000,"delivery":500,"total":6500}`.
Параметр count принимает значения от 1 до 100, price от 1 до 100000. Для некорректного заказа сервер возвращает HTTP 400. Проверка доступности — GET /health. Для остановки нажмите Ctrl+C.

## GitHub Actions

[Конфигурация](.github/workflows/ci-cd.yml) запускается при каждом push, при открытии или обновлении pull request и вручную через Run workflow. Задание build устанавливает Temurin 17, восстанавливает кеш Maven по pom.xml, запускает JUnit, собирает исполняемый JAR и проверяет пять сценариев HTTP. При изменении pom.xml ключ кеша меняется.

В [списке запусков](https://github.com/ogrisivrog/flower-quote-ci/actions/workflows/ci-cd.yml) откройте успешный запуск и скачайте артефакт flower-quote из раздела Artifacts. Для загрузки артефакта войдите в GitHub. Распакуйте ZIP и запустите `java -jar quote.jar`. Для этого достаточно Java 17.
