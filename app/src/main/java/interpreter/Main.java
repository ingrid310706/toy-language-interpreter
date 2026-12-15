package interpreter;

import interpreter.controller.Controller;
import interpreter.model.PrgState;
import interpreter.model.stmt.IStmt;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import interpreter.view.ExitCommand;
import interpreter.view.RunExampleCommand;
import interpreter.view.TextMenu;

import java.util.List;

import interpreter.exceptions.MyException;
import interpreter.model.adt.MyDictionary;

public class Main {
    public static void main(String[] args) {
        List<IStmt> programs = List.of(Examples.EX1, Examples.EX2, Examples.EX3,
                Examples.EX4, Examples.EX5, Examples.EX6, Examples.EX7,
                Examples.EX8, Examples.EX9, Examples.EX10, Examples.EX11,
                Examples.BAD1, Examples.BAD2, Examples.BAD3);

        TextMenu menu = new TextMenu();
        menu.addCommand(new ExitCommand("0", "exit"));
        for (int i = 0; i < programs.size(); i++) {
            IStmt program = programs.get(i);

            //A6
            try {
                program.typecheck(new MyDictionary<>());           // the static check
            } catch (MyException e) {
                System.out.println("Example " + (i + 1) + " rejected by the type checker: "
                        + e.getMessage());
                continue;                                          // not executed
            }

            var repo = new Repository(PrgState.of(program), "log" + (i + 1) + ".txt");
            var controller = new Controller(repo, true);
            menu.addCommand(new RunExampleCommand(String.valueOf(i + 1),
                    program.toString(), controller));
        }
        menu.show();
    }
}