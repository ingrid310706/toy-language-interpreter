
package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.stmt.IStmt;
import interpreter.repository.IRepository;

public class Controller {
    private final IRepository repo;
    private boolean displayFlag;

    public Controller(IRepository repo , boolean displayFlag){
        this.repo = repo;
        this.displayFlag = displayFlag;
    }

    public PrgState oneStep(PrgState state) throws MyException {
        state.oneStep();                 // the step itself moved into PrgState (A5)
        return state;
    }

    public void allStep() throws MyException {
        PrgState prg = repo.getPrgList().getFirst();     // one thread until fork (step 6 rewrites this)
        repo.logPrgStateExec(prg);
        display(prg);
        while (!prg.getExeStack().isEmpty()) {
            oneStep(prg);
            repo.logPrgStateExec(prg);
            display(prg);
            collectGarbage(prg);
            repo.logPrgStateExec(prg);
            display(prg);
        }
    }

    private void collectGarbage(PrgState state) {
        var heap = state.getHeap();
        heap.setContent(GarbageCollector.safeGarbageCollector(
                state.getSymTable().toMap().values(), heap.getContent()));
    }

    private void display(PrgState state) {
        if (displayFlag) {
            System.out.println(state);
        }
    }

    public void setDisplayFlag(boolean displayFlag) {
        this.displayFlag = displayFlag;
    }
}
