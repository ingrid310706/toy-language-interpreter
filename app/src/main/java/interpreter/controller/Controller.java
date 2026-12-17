package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.value.IValue;
import interpreter.repository.IRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

public class Controller {
    private final IRepository repo;
    private boolean displayFlag;
    private ExecutorService executor;

    public Controller(IRepository repo, boolean displayFlag) {
        this.repo = repo;
        this.displayFlag = displayFlag;
    }

    // only the program states that still have something to execute
    List<PrgState> removeCompletedPrg(List<PrgState> inPrgList) {
        return inPrgList.stream()
                .filter(PrgState::isNotCompleted)
                .collect(Collectors.toList());               // a mutable list
    }

    // one step of every thread, in parallel; the threads created by fork join the list
    void oneStepForAllPrg(List<PrgState> prgList) throws MyException, InterruptedException {
        for (PrgState prg : prgList) {
            repo.logPrgStateExec(prg);                       // before the step
        }

        List<Callable<Optional<PrgState>>> callList = prgList.stream()
                .map(p -> (Callable<Optional<PrgState>>) p::oneStep)
                .toList();

        List<PrgState> newPrgList = new ArrayList<>();
        for (Future<Optional<PrgState>> future : executor.invokeAll(callList)) {
            try {
                future.get().ifPresent(newPrgList::add);     // a new thread?
            } catch (ExecutionException e) {                 // a statement failed
                if (e.getCause() instanceof MyException me) throw me;
                throw new MyException("unexpected error: " + e.getCause());
            }
        }
        prgList.addAll(newPrgList);                          // the new threads

        for (PrgState prg : prgList) {
            repo.logPrgStateExec(prg);                       // after the step
            display(prg);
        }
        repo.setPrgList(prgList);
    }

    public void allStep() throws MyException, InterruptedException {
        executor = Executors.newFixedThreadPool(2);
        try {
            List<PrgState> prgList = removeCompletedPrg(repo.getPrgList());
            while (!prgList.isEmpty()) {
                collectGarbage(prgList);
                oneStepForAllPrg(prgList);
                prgList = removeCompletedPrg(repo.getPrgList());
            }
        } finally {
            executor.shutdownNow();                          // also after an error
        }
    }

    // one heap, several SymTables: a location is reachable from the SymTable of ANY thread
    private void collectGarbage(List<PrgState> prgList) {
        List<IValue> symTableValues = prgList.stream()
                .flatMap(p -> p.getSymTable().toMap().values().stream())
                .toList();
        var heap = prgList.getFirst().getHeap();             // shared by all threads
        heap.setContent(GarbageCollector.safeGarbageCollector(symTableValues, heap.getContent()));
    }

    private void display(PrgState state) {
        if (displayFlag) {
            System.out.println(state);
        }
    }

    public void setDisplayFlag(boolean displayFlag) {
        this.displayFlag = displayFlag;
    }

    // ---- A7: one round at a time, for the GUI ----

    public boolean runOneRound() throws MyException, InterruptedException {
        if (executor == null)
            executor = Executors.newFixedThreadPool(2);      // created at the first round
        List<PrgState> prgList = removeCompletedPrg(repo.getPrgList());
        if (prgList.isEmpty()) {                             // nothing left to execute
            shutdown();
            return false;
        }
        try {
            collectGarbage(prgList);                         // as in allStep
            oneStepForAllPrg(prgList);                       // sets the new list in repo
            return true;
        } catch (MyException | InterruptedException e) {
            shutdown();                                      // the program cannot go on
            throw e;
        }
    }

    public boolean isFinished() {
        return removeCompletedPrg(repo.getPrgList()).isEmpty();
    }

    public List<PrgState> getPrgList() {                     // for the view
        return repo.getPrgList();
    }

    public void shutdown() {
        if (executor != null) {
            executor.shutdownNow();
            executor = null;
        }
    }
}