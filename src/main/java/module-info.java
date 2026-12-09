module com.fabian.evaluacionpoojavafxmysql {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.fabian.evaluacionpoojavafxmysql to javafx.fxml;
    exports com.fabian.evaluacionpoojavafxmysql;
}