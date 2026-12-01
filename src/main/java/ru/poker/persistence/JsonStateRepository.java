package ru.poker.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import ru.poker.engine.Action;
import ru.poker.model.PokerGame;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Сохранение и загрузка состояния партии в JSON-файл.
 * <p>
 * Использует Jackson {@link ObjectMapper}. Файловый ввод-вывод — через
 * {@link Files} (java.nio.file), без ручных потоков.
 */
public class JsonStateRepository {

    private final ObjectMapper mapper;

    /**
     * Создаёт репозиторий с настроенным {@link ObjectMapper}.
     */
    public JsonStateRepository() {
        this.mapper = new ObjectMapper();
        this.mapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    /**
     * Сохраняет состояние стола и журнал действий в файл.
     *
     * @param game      текущее состояние
     * @param actionLog журнал действий (может быть пустым)
     * @param file      путь к файлу (например, {@code saves/game-state.json})
     * @throws IOException при ошибке записи
     */
    public void save(PokerGame game, List<Action> actionLog, Path file) throws IOException {
        SaveFileDto dto = new SaveFileDto();
        dto.state = GameStateMapper.toDto(game);
        dto.actionLog = actionLog.stream().map(ActionLogEntryDto::from).toList();

        Path parent = file.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        mapper.writeValue(file.toFile(), dto);
    }

    /**
     * Загружает состояние стола из файла.
     *
     * @param file путь к файлу
     * @return восстановленный {@link PokerGame} + журнал действий
     * @throws IOException при ошибке чтения
     */
    public LoadedGame load(Path file) throws IOException {
        SaveFileDto dto = mapper.readValue(file.toFile(), SaveFileDto.class);
        PokerGame game = GameStateMapper.fromDto(dto.state);
        List<Action> log = dto.actionLog.stream()
                .map(ActionLogEntryDto::toAction)
                .toList();
        return new LoadedGame(game, log, dto.comment);
    }

    /**
     * Результат загрузки: состояние + журнал + комментарий.
     *
     * @param game      восстановленное состояние
     * @param actionLog журнал действий
     * @param comment   комментарий из файла
     */
    public record LoadedGame(PokerGame game, List<Action> actionLog, String comment) {
    }
}