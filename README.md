# Poker Holdem — механика Техасского холдема + третий этап

Учебный проект: механика Техасского холдема (вторая аттестация) и надстройка
третьего этапа — JSON-сохранение состояния, умный бот, турнир на 1000 раздач,
параллельный прогон, статистика через Stream API.

## Модель предметной области

- `Card`, `Rank`, `Suit` — карта, достоинство, масть.
- `Deck` — колода 52 карт, перемешивание через общий `Random` (воспроизводимость).
- `HandEvaluator`, `HandRank`, `HandResult` — оценка лучшей пятикарточной
  комбинации из семи карт.
- `Player`, `PlayerStatus` — игрок, стек, рука, ставки, статус
  (ACTIVE / FOLDED / ALL_IN / OUT).
- `Pot`, `SidePot` — главный и побочные банки при неравных стеках.
- `PokerGame` — состояние стола: игроки, общие карты, фаза, текущая ставка,
  блайнды.
- `GamePhase` — PRE_FLOP, FLOP, TURN, RIVER, SHOWDOWN, FINISHED.

## Правила (реализовано)

- Блайнды (малый/большой), ротация дилера.
- Раздача двух карт каждому игроку.
- Четыре круга торговли: FOLD, CHECK, CALL, RAISE, ALL_IN.
- Минимальное повышение — не меньше предыдущего рейза (изначально — большой
  блайнд).
- Побочные банки при неравных стеках.
- Вскрытие: лучшая комбинация из 7 карт, деление банка при равенстве.
- Победа без вскрытия, если остался один активный игрок.

## Архитектура

- `model` — чистые данные и правила. Не знает о консоли и файлах.
- `engine` — `PokerEngine`: управляет раздачей, возвращает `List<GameEvent>`,
  ничего не печатает. `GameException` — недопустимый ход.
- `player` — интерфейс `PlayerStrategy` и реализации:
  `HumanStrategy` (консольный ввод), `RandomBotStrategy` (случайный бот),
  `SmartBotStrategy` (умный бот: пороги по стеку + оценка руки на ривере).
- `console` — `ConsoleView` (весь вывод) и `ConsoleController` (меню и запуск).
- `persistence` — JSON-сохранение/загрузка состояния и журнала действий
  (Jackson, `java.nio.file`).
- `tournament` — турнир на N независимых раздач, параллельный прогон,
  статистика через Stream API.

Правила отделены от вывода: тесты гоняют полные партии без единой строки в
консоль. Третий этап — надстройка сверху: механика не переписывалась.

## Воспроизводимость

Все случайные величины берутся из `Random` с задаваемым зерном. Один и тот же
seed → одна и та же партия. В турнире seed раздачи — детерминированная функция
от номера раздачи (`baseSeed * 31 + handNumber`), поэтому параллельный прогон
даёт тот же результат, что и последовательный.

## Третий этап: что добавлено

### JSON-сохранение состояния

- `persistence.JsonStateRepository.save(...)` — сохраняет состояние стола и
  журнал действий в `saves/game-state.json` (Jackson, `Files.createDirectories`,
  `ObjectMapper.writeValue`).
- `persistence.JsonStateRepository.load(...)` — читает JSON и восстанавливает
  `PokerGame` без потерь (`ObjectMapper.readValue`, `GameStateMapper.fromDto`,
  `Pot.recalculate`).
- `persistence.ReplayEngine.replay(...)` — повтор партии из журнала действий.
- DTO: `GameStateDto`, `ActionLogEntryDto`, `SaveFileDto`; маппер
  `GameStateMapper`. Доменные классы о Jackson не знают.

### Умный бот

`player.SmartBotStrategy`:
- на префлопе и ранних улицах — пороги по `toCall` относительно стека
  (`FOLD_THRESHOLD = 0.25`, `CALL_THRESHOLD = 0.10`) плюс эвристика по своим
  картам (пара или две высокие ≥ Q);
- на ривере — полная оценка руки через `HandEvaluator` (7 карт), сильная рука —
  категория не ниже пары;
- детерминирован при фиксированном `Random`;
- защита от рейза выше стека → `all-in`.

### Турнир

- `tournament.HandSummary` — итог одной раздачи (номер, банк, вскрытие,
  победители, категория руки).
- `tournament.HandSummaryExtractor` — извлекает итог по стекам до/после и
  событиям, не меняя `PokerEngine`.
- `tournament.TournamentRunner` — N независимых раздач с фиксированными стеками,
  seed раздачи = `baseSeed * 31 + handNumber`.

### Параллельность

- `tournament.ParallelTournamentRunner` — `ExecutorService`
  (`Executors.newFixedThreadPool`), `Callable<HandSummary>`, `Future.get()`,
  сбор результатов в порядке номеров раздач, корректное завершение пула.
- Результат совпадает с последовательным прогоном (тесты
  `ParallelTournamentRunnerTest`).

### Статистика (Stream API)

- `tournament.TournamentStats` — средний банк, частота вскрытий, доля
  выигранных раздач по игрокам, средний выигрыш по игрокам, распределение
  категорий выигрышных рук. Всё через `mapToInt`/`average`, `filter`/`count`,
  `flatMap`/`groupingBy`/`counting`, `toMap`, `groupingBy`/`averagingInt`,
  `Map.copyOf`.
- `tournament.StatsFormatter` — текстовое представление статистики (отдельный
  класс, не печатает сам).

## Запуск

```bash
mvn clean test
mvn package
java -jar target/poker-holdem-1.0-SNAPSHOT.jar