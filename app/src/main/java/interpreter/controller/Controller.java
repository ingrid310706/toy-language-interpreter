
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
        var stack = state.getExeStack();
        if(stack.isEmpty()){
            throw new StatementException("program state stack is empty");
        }
        IStmt crtStmt = stack.pop();
        crtStmt.execute(state);
        return state;
    }

    public void allStep() throws MyException {
        PrgState prg = repo.getCrtPrg();
        repo.logPrgStateExec();
        display(prg);
        while (!prg.getExeStack().isEmpty()) {
            oneStep(prg);
            repo.logPrgStateExec();
            display(prg);
            collectGarbage(prg);
            repo.logPrgStateExec();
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
