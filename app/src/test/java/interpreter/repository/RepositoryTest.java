package interpreter.repository;

import interpreter.exceptions.MyException;
import interpreter.exceptions.RepositoryException;
import interpreter.model.PrgState;
import interpreter.model.stmt.NopStmt;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;


class RepositoryTest {

    @TempDir
    Path dir;

    private PrgState createState() {
        return PrgState.of(new NopStmt());
    }

    private String logPath() {
        return dir.resolve("log.txt").toString();
    }

    @Test
    void theListHoldsTheMainProgram() {
        PrgState state = createState();

        IRepository repo = new Repository(state, logPath());

        assertEquals(1, repo.getPrgList().size());
        assertSame(state, repo.getPrgList().getFirst());
    }

    @Test
    void setPrgListReplacesTheListAndTheListsAreCopies() {
        PrgState first = createState(), second = createState();
        IRepository repo = new Repository(first, logPath());

        List<PrgState> newList = new ArrayList<>(List.of(first, second));
        repo.setPrgList(newList);
        newList.clear();                          // must not affect the repository
        repo.getPrgList().clear();                // neither this

        assertEquals(List.of(first, second), repo.getPrgList());
    }

    @Test
    void logWritesTheCurrentStateToTheFile() throws Exception {
        PrgState state = createState();
        IRepository repo = new Repository(state, logPath());

        repo.logPrgStateExec(state);

        assertEquals(state.toLogString() + System.lineSeparator(),
                Files.readString(dir.resolve("log.txt")));
    }
    @Test
    void logAppendsInsteadOfOverwriting() throws Exception {
        PrgState state = createState();
        IRepository repo = new Repository(state, logPath());

        repo.logPrgStateExec(state);
        state.getOut().add(new IntValue(10));
        repo.logPrgStateExec(state);

        String log = Files.readString(dir.resolve("log.txt"));
        assertEquals(2, log.split("ExeStack:", -1).length - 1);
        assertTrue(log.contains("Out:\n10\n"));
    }

    @Test
    void unwritableLogFileThrowsRepositoryException() {
        IRepository repo = new Repository(createState(),
                dir.resolve("missing-folder").resolve("log.txt").toString());

        assertThrows(RepositoryException.class, () -> repo.logPrgStateExec(createState()));
    }
}