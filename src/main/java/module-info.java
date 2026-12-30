module com.mycompany.mydrinkorder {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.mycompany.mydrinkorder to javafx.fxml;
    exports com.mycompany.mydrinkorder;
}
