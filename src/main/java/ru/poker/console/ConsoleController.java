package ru.poker.console;

import ru.poker.engine.Action;
import ru.poker.engine.PokerEngine;
import ru.poker.model.Player;
import ru.poker.model.PokerGame;
import ru.poker.persistence.JsonStateRepository;
import ru.poker.player.HumanStrategy;
import ru.poker.player.PlayerStrategy;
import ru.poker.player.RandomBotStrategy;
import ru.poker.player.SmartBotStrategy;
import ru.poker.tournament.HandSummary;
import ru.poker.tournament.ParallelTournamentRunner;
import ru.poker.tournament.TournamentRunner;
import ru.poker.tournament.TournamentStats;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;

/**
 * Консольный контроллер: меню и запуск режимов.
 * <p>
 * Единственное место, где читается ввод ({@link Scanner}) и вызываются
 * сервисы (движок, турнир, JSON). Печать — только через {@link ConsoleView}.
 */
public class ConsoleController {

    private final ConsoleView view = new ConsoleView();
    private final Scanner scanner = new Scanner(System.in);
    private final JsonStateRepository jsonRepo = new JsonStateRepository();

    /** Путь к файлу сохранения. */
    private static final Path SAVE_PATH = Path.of("saves", "game-state.json");

    /**
     * Точка входа: показывает меню и обрабатывает выбор.
     */
    public void run() {
        view.printLine("=== Техасский холдем ===");
        boolean running = true;
        while (running) {
            view.printMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> playHumanGame();
                case "2" -> runSequentialTournament();
                case "3" -> runParallelTournament();
                case "4" -> saveState();
                case "5" -> loadState();
                case "0" -> {
                    running = false;
                    view.printLine("Выход.");
                }
                default -> view.printLine("Неизвестный пункт меню: " + choice);
            }
        }
    }

    /**
     * Игра с человеком (как на втором этапе): человек — игрок 0,
     * остальные — умные боты.
     */
    private void playHumanGame() {
        Random random = new Random(42L);

        Player human = new Player(0, "Вы", 1000);
        Player bot1 = new Player(1, "Бот-1", 1000);
        Player bot2 = new Player(2, "Бот-2", 1000);

        HumanStrategy humanStrategy = new HumanStrategy(scanner);
        Map<Integer, PlayerStrategy> strategies = new HashMap<>();
        strategies.put(0, humanStrategy);
        strategies.put(1, new SmartBotStrategy(new Random(1L)));
        strategies.put(2, new SmartBotStrategy(new Random(2L)));

        PokerEngine engine = new PokerEngine(List.of(human, bot1, bot2), strategies,
                random, 10, 20);

        int handNumber = 1;
        while (human.getStack() > 0 && (bot1.getStack() > 0 || bot2.getStack() > 0)) {
            view.printLine("\n================ РАЗДАЧА " + handNumber + " ================");
            engine.playHand();
            view.printState(engine.getGame());
            view.printEvents(engine.getEvents());
            handNumber++;

            System.out.print("\nЕщё раздачу? (y/n): ");
            String ans = scanner.nextLine().trim();
            if (!ans.equalsIgnoreCase("y")) break;
        }
        view.printLine("Игра окончена.");
    }

    /**
     * Последовательный турнир на 1000 раздач, вывод статистики.
     */
    private void runSequentialTournament() {
        view.printLine("Запуск турнира: 1000 раздач (последовательно)...");
        long start = System.nanoTime();

        TournamentRunner runner = new TournamentRunner();
        List<HandSummary> summaries = runner.run(1000, 42L);
        TournamentStats stats = TournamentStats.from(summaries);

        long elapsedMs = (System.nanoTime() - start) / 1_000_000;
        view.printStats(stats);
        view.printLine("Время выполнения: " + elapsedMs + " мс");
    }

    /**
     * Параллельный турнир на 1000 раздач (4 потока), вывод статистики.
     */
    private void runParallelTournament() {
        view.printLine("Запуск турнира: 1000 раздач (параллельно, 4 потока)...");
        long start = System.nanoTime();

        ParallelTournamentRunner runner = new ParallelTournamentRunner();
        List<HandSummary> summaries = runner.run(1000, 42L, 4);
        TournamentStats stats = TournamentStats.from(summaries);

        long elapsedMs = (System.nanoTime() - start) / 1_000_000;
        view.printStats(stats);
        view.printLine("Время выполнения: " + elapsedMs + " мс");
    }

    /**
     * Сохранение текущего состояния в JSON. Поскольку состояние игры
     * живёт только внутри методов, сохраняем состояние последней сыгранной
     * партии из поля {@code lastGame} (если оно есть).
     */
    private PokerGame lastGame;
    private List<Action> lastActionLog = List.of();

    private void saveState() {
        if (lastGame == null) {
            view.printLine("Нет состояния для сохранения. Сначала сыграйте партию (пункт 1).");
            return;
        }
        try {
            jsonRepo.save(lastGame, lastActionLog, SAVE_PATH);
            view.printLine("Состояние сохранено в " + SAVE_PATH.toAbsolutePath());
        } catch (IOException e) {
            view.printLine("Ошибка сохранения: " + e.getMessage());
        }
    }

    /**
     * Загрузка состояния из JSON и вывод его на экран.
     */
    private void loadState() {
        try {
            JsonStateRepository.LoadedGame loaded = jsonRepo.load(SAVE_PATH);
            view.printState(loaded.game());
            view.printLine("Журнал действий: " + loaded.actionLog().size() + " записей");
        } catch (IOException e) {
            view.printLine("Ошибка загрузки: " + e.getMessage());
        }
    }
}