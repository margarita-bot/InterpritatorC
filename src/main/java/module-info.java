module ru.nosova.kurs.kurs_interpritator {
    requires javafx.controls;
    requires javafx.fxml;


    opens ru.nosova.kurs.kurs_interpritator to javafx.fxml;
    exports ru.nosova.kurs.kurs_interpritator;
}