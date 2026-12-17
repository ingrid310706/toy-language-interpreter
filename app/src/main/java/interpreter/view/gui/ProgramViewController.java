package interpreter.view.gui;

import interpreter.controller.Controller;
import interpreter.model.value.IValue;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.Map;

public class ProgramViewController {
    @FXML private TextField stateCount;
    @FXML private ListView<Integer> prgStateIds;
    @FXML private ListView<String> exeStack, out, fileTable;
    @FXML private TableView<Map.Entry<String, IValue>> symTable;
    @FXML private TableColumn<Map.Entry<String, IValue>, String> symName, symValue;
    @FXML private TableView<Map.Entry<Integer, IValue>> heap;
    @FXML private TableColumn<Map.Entry<Integer, IValue>, Integer> heapAddress;
    @FXML private TableColumn<Map.Entry<Integer, IValue>, String> heapValue;
    @FXML private Button runButton;

    private Controller controller;

    @FXML
    private void initialize() {
        // a row of a table is a Map.Entry; each column takes one part of it
        symName.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getKey()));
        symValue.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(c.getValue().getValue().toString()));
        heapAddress.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getKey()));
        heapValue.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(c.getValue().getValue().toString()));

        // a new id is selected -> show the SymTable and the ExeStack of that thread
        prgStateIds.getSelectionModel().selectedItemProperty().subscribe(this::showState);
    }

    public void setController(Controller controller) {
        this.controller = controller;
        // Step 5: refresh();
    }

    private void showState(Integer id) {
        // Step 5
    }

    @FXML
    private void handleRunOneStep() {
        // Step 6
    }
}