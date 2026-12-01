package ru.poker;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.poker.engine.Action;
import ru.poker.engine.PokerEngine;
import ru.poker.model.Player;
import ru.poker.model.PokerGame;
import ru.poker.persistence.JsonStateRepository;
import ru.poker.player.PlayerStrategy;
import ru.poker.player.RandomBotStrategy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Тесты JSON-сохранения состояния и журнала действий.
 */
class JsonStateRepositoryTest {

    private PokerEngine makeEngine(long seed) {
        Random r = new Random(seed);
        Player p0 = new Player(0, "A", 1000);
        Player p1 = new Player(1, "B", 1000);
        Map<Integer, PlayerStrategy> strat = new HashMap<>();
        strat.put(0, new RandomBotStrategy(new Random(seed + 1)));
        strat.put(1, new RandomBotStrategy(new Random(seed + 2)));
        return new PokerEngine(List.of(p0, p1), strat, r, 10, 20);
    }

    @Test
    void saveAndLoadRoundTripPreservesState(@TempDir Path tmp) throws IOException {
        PokerEngine engine = makeEngine(42);
        engine.playHand();
        PokerGame game = engine.getGame();

        JsonStateRepository repo = new JsonStateRepository();
        Path file = tmp.resolve("state.json");
        repo.save(game, engine.getActionLog(), file);

        assertTrue(Files.exists(file), "Файл сохранения должен существовать");

        JsonStateRepository.LoadedGame loaded = repo.load(file);
        PokerGame restored = loaded.game();

        assertEquals(game.getSmallBlind(), restored.getSmallBlind());
        assertEquals(game.getBigBlind(), restored.getBigBlind());
        assertEquals(game.getPhase(), restored.getPhase());
        assertEquals(game.getCurrentBet(), restored.getCurrentBet());
        assertEquals(game.getMinRaise(), restored.getMinRaise());
        assertEquals(game.getDealerIndex(), restored.getDealerIndex());
        assertEquals(game.getCommunityCards().size(), restored.getCommunityCards().size());
        assertEquals(game.getPlayers().size(), restored.getPlayers().size());

        for (int i = 0; i < game.getPlayers().size(); i++) {
            Player a = game.getPlayers().get(i);
            Player b = restored.getPlayers().get(i);
            assertEquals(a.getId(), b.getId());
            assertEquals(a.getName(), b.getName());
            assertEquals(a.getStack(), b.getStack());
            assertEquals(a.getStatus(), b.getStatus());
            assertEquals(a.getCurrentBet(), b.getCurrentBet());
            assertEquals(a.getTotalBetInHand(), b.getTotalBetInHand());
            assertEquals(a.getHand(), b.getHand());
        }
    }

    @Test
    void actionLogIsPreserved(@TempDir Path tmp) throws IOException {
        PokerEngine engine = makeEngine(7);
        engine.playHand();
        List<Action> originalLog = engine.getActionLog();

        JsonStateRepository repo = new JsonStateRepository();
        Path file = tmp.resolve("log.json");
        repo.save(engine.getGame(), originalLog, file);

        JsonStateRepository.LoadedGame loaded = repo.load(file);
        assertEquals(originalLog, loaded.actionLog());
    }

    @Test
    void jsonFileIsReadableText(@TempDir Path tmp) throws IOException {
        PokerEngine engine = makeEngine(1);
        engine.playHand();

        JsonStateRepository repo = new JsonStateRepository();
        Path file = tmp.resolve("readable.json");
        repo.save(engine.getGame(), engine.getActionLog(), file);

        String content = Files.readString(file);
        assertTrue(content.contains("\"state\""), "JSON должен содержать поле state");
        assertTrue(content.contains("\"actionLog\""), "JSON должен содержать поле actionLog");
        assertTrue(content.contains("\"players\""), "JSON должен содержать players");
    }

    @Test
    void missingFileThrows(@TempDir Path tmp) {
        JsonStateRepository repo = new JsonStateRepository();
        Path missing = tmp.resolve("nope.json");
        assertThrows(IOException.class, () -> repo.load(missing));
    }
}