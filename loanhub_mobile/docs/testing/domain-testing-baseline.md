# Domain Unit Testing Baseline

## Цель
Минимально обязательный набор unit-тестов для `domains/*/impl`, который считается baseline (не бонусом):

1. `RepositoryImpl`:
- happy path;
- минимум одна error-ветка (исключение/ошибка источника);
- ключевая доменная ветка (например, проверка статуса, нормализация входа, фильтрация).

2. `UseCaseImpl`:
- корректная делегация или оркестрация зависимостей;
- проверка error propagation.

3. DI wiring (Koin):
- отдельный unit-тест на сборку тестового Koin-модуля;
- успешный resolve целевого use case и выполнение простого вызова.

4. API parsing для repository:
- интеграционный unit-тест `RemoteSourceImpl + RepositoryImpl` через `Ktor MockEngine`;
- проверка пути/параметров запроса;
- проверка десериализации JSON и маппинга в доменную модель.

## Что покрыто в этом baseline
- `domains/suggestions/impl`:
  - `SuggestionsRepositoryImplTest`
  - `SuggestionsRepositoryApiIntegrationTest`
  - `SuggestUseCaseImplTest`
  - `SuggestionsDomainKoinTest`
- `domains/exchange/impl`:
  - `ExchangeRepositoryImplTest`
  - `ExchangeRepositoryApiIntegrationTest`
  - `GetExchangeRateUseCaseImplTest`
  - `ExchangeDomainKoinTest`
- `domains/applications/impl`:
  - `ApplicationsRepositoryImplTest`
  - `GetApprovalProbabilityUseCaseImplTest`
  - `ApplicationsDomainKoinTest`

## Что считается бонусом
- branch/line coverage выше baseline;
- property-based тесты на валидацию;
- snapshot/contract тесты для мапперов;
- интеграционные тесты с Room/сетью и тестовым окружением.
