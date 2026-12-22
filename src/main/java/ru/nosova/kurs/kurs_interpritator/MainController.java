package ru.nosova.kurs.kurs_interpritator;

import javafx.beans.property.SimpleStringProperty;
import ru.nosova.kurs.kurs_interpritator.tools.TokenType;
import ru.nosova.kurs.kurs_interpritator.sintax.SyntaxLR;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;
import java.nio.file.Files;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

public class MainController {
    private Analyzer analyzer;
    private SyntaxLR syntaxLR;
    private List<TokenType> table;
    private List<String> id;

    @FXML
    private TextArea consolArea;

    @FXML
    private TextArea findFailArea;

    @FXML
    private TextArea genKodArea;

    @FXML
    private TableColumn<TokenType, String> indexColom;

    @FXML
    private TableColumn<TokenType, String> tokenColom;

    @FXML
    private TableView<TokenType> tokenTable;

    @FXML
    private TableColumn<TokenType, String> typeColom;

    @FXML
    private TableColumn<TokenType, String> znachColom;

    @FXML
    void initialize() {
        indexColom.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().index)));

        typeColom.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().type)));

        znachColom.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().znac));

        tokenColom.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().token)));
    }

    @FXML
    void onDefaultButton(ActionEvent event) {
        try {
            String path = "C:/Users/Asus/IdeaProjects/kurs_interpritator/src/main/java/ru/nosova/kurs/kurs_interpritator/testProgramms/TestMain.txt";

            String content = Files.readString(Path.of(path));

            findFailArea.setText(content);

        } catch (IOException e) {
            findFailArea.setText("Ошибка загрузки файла: " + e.getMessage());
        }
    }

    @FXML
    void onExitButton(ActionEvent event) {
        Platform.exit();
    }

    @FXML
    void onFindFailButton() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setInitialDirectory(new File("C:/Users/Asus/IdeaProjects/kurs_interpritator/src/main/java/ru/nosova/kurs/kurs_interpritator/testProgramms"));
        Stage stage = (Stage) findFailArea.getScene().getWindow();
        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            try {
                String content = Files.readString(file.toPath());
                findFailArea.setText(content);
            } catch (IOException e) {
                findFailArea.setText("Ошибка чтения файла: " + e.getMessage());
            }
        }
    }

    @FXML
    void onGenButton(ActionEvent event) {
        try {
            String content = Files.readString(Path.of("result.txt"));
            genKodArea.setText(content);
        } catch (IOException e) {
            genKodArea.setText("Ошибка чтения файла: " + e.getMessage());
        }
    }

    @FXML
    void onLexsButton(ActionEvent event) {
        analyzer = new Analyzer();
        List<String> file = Arrays.asList(findFailArea.getText().split("\\R", -1));
        List<String> res = analyzer.analiz(file);
        if (!res.isEmpty()) {
            consolArea.setText(String.join("\n", res));
            tokenTable.getItems().clear();
            return;
        }
        id = analyzer.getIdentifier();
        table = analyzer.getTable();
        tokenTable.getItems().setAll(table);
        consolArea.setText("Лексический анализ завершён успешно.");
    }

    @FXML
    void onSintaxButton(ActionEvent event) {
        if (table == null || table.isEmpty()) {
            consolArea.setText("Сначала выполните лексический анализ.");
            return;
        }
        syntaxLR = new SyntaxLR(table, id);
        int x = syntaxLR.sintax();
        if (x == -1) {
            consolArea.setText("LR разбор завершен успешно\n" +
                            "Обратная польская запись:\n" +
                            String.join(" ", syntaxLR.getPoliz()));
        } else {
            consolArea.setText(syntaxLR.getErrorMessage());
        }
    }

}