# Домашнее задание 5 

**Зарайкина Анна Сергеевна**  
**Б9123-09.03.03пикд**

## Что сделано

В проекте есть:

- **11 unit-тестов**
- **5 integration-тестов**

## Unit-тесты

### `PokemonListUiStateTest`
- `blank_query_returns_all` - при пустом запросе показывается весь список
- `query_filters_by_name_ignore_case` - поиск работает без учета регистра
- `empty_state_true_when_filtered_empty_without_error` - пустой результат поиска дает состояние `Empty`

### `PokemonListViewModelTest`
- `initial_refresh_success_loads_list` - успешная загрузка списка
- `initial_refresh_error_sets_error_state` - ошибка загрузки списка
- `toggle_favorite_twice_returns_to_empty` - добавление и удаление из избранного

### `PokemonDetailViewModelTest`
- `load_success_sets_pokemon` - успешная загрузка деталей
- `load_error_sets_error_state` - ошибка загрузки деталей
- `toggleFavorite_updates_favorite_flag_via_flow` - обновление флага избранного через поток

### `PokemonRepositoryFlowTest`
- `favoriteIds_emits_full_sequence_empty_add_remove` - проверка полной последовательности изменений в избранном
- `favoriteIds_does_not_emit_duplicate_when_same_id_reinserted` - повторное добавление того же Pokemon не создает дубль

## Integration-тесты

### `FavoritePokemonDaoTest`
- `insert_two_items_returns_sorted_by_addedAt_desc` - проверка DAO и сортировки в Room

### `PokemonRepositoryIntegrationTest`
- `addFavorite_then_observeFavorites_reads_saved_from_room` - проверка работы Repository вместе с Room

### `AppNavigationIntegrationTest`
- `list_click_opens_detail_for_correct_id` - переход со списка на экран деталей нужного Pokemon

### `PokemonListRetryIntegrationTest`
- `error_retry_recovers_to_success` - после ошибки кнопка `Retry` заново загружает данные

### `FavoritesFlowIntegrationTest`
- `add_favorite_then_open_favorites_screen_shows_item` - добавленный Pokemon появляется на экране избранного

## Нетривиальные тесты

Отдельной папки для них нет. Это часть уже перечисленных тестов.

К нетривиальным я отношу:

- `PokemonRepositoryFlowTest.favoriteIds_emits_full_sequence_empty_add_remove`
- `PokemonRepositoryFlowTest.favoriteIds_does_not_emit_duplicate_when_same_id_reinserted`
- `PokemonListRetryIntegrationTest.error_retry_recovers_to_success`
- `AppNavigationIntegrationTest.list_click_opens_detail_for_correct_id`

## Проверки для Flow

В проекте используется `Flow / StateFlow`, поэтому отдельно покрыты такие сценарии:

- полная последовательность эмиссий:  
  `emptySet<Int>() -> setOf(1) -> emptySet<Int>()`
- повторное добавление одного и того же Pokemon не создает лишнюю эмиссию

## Что покрыто тестами

Тестами проверяются:

- загрузка списка
- ошибка загрузки списка
- загрузка деталей
- ошибка загрузки деталей
- поиск по названию
- состояние `Empty`
- добавление и удаление из избранного
- отсутствие дублей в избранном
- работа Room
- работа Repository вместе с Room
- переход `List -> Detail`
- сценарий `Error -> Retry -> Success`
- отображение избранного на отдельном экране

