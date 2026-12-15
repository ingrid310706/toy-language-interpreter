
package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import java.util.Optional;

import interpreter.model.adt.IDictionary;
import interpreter.model.type.IType;

//added in A6
public interface IStmt {
    Optional<PrgState> execute(PrgState state) throws MyException;

    IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv)   // new in A6
            throws MyException;
}

