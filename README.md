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

## Docker

При push в main после успешной проверки JAR задание publish формирует тег из версии и первых 12 символов SHA коммита. Docker Buildx собирает приложение в образе Maven на архитектуре сборщика. В образы для linux/amd64 и linux/arm64 попадает один и тот же JAR, а среда выполнения Java подбирается для каждой архитектуры. Обе версии публикуются под одним тегом в [GHCR](https://github.com/ogrisivrog/flower-quote-ci/pkgs/container/flower-quote-ci). Задание check-image на двух чистых машинах скачивает соответствующие образы и проверяет API. Публикация из pull request и при ручном запуске отключена.

### Запуск из реестра

Для версии из основной ветки выполните в каталоге нужного коммита после успешного publish

```sh
IMAGE="ghcr.io/ogrisivrog/flower-quote-ci:1.0-$(git rev-parse --short=12 HEAD)"
docker pull "$IMAGE"
docker run -d --name quote -p 127.0.0.1:18080:8080 "$IMAGE"
BASE_URL=http://127.0.0.1:18080 python3 tests/e2e.py
curl -fsS 'http://127.0.0.1:18080/quote?count=3&price=2000'
docker rm -f quote
```

Если каталог загружен как ZIP, скопируйте тег из шага Build and push both platforms вместо вычисления версии через git.

### Локальная сборка

В Docker с BuildKit выполните `docker build -t flower-quote-ci:local .`. Для классического сборщика передайте дополнительно `--build-arg BUILDPLATFORM=linux/arm64` на ARM64 или `--build-arg BUILDPLATFORM=linux/amd64` на x86-64. Далее задайте `IMAGE=flower-quote-ci:local` и выполните команды выше начиная с docker run.
