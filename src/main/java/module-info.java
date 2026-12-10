module com.fabian.evaluacionpoojavafxmysql {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.fabian.evaluacionpoojavafxmysql to javafx.fxml;
    exports com.fabian.evaluacionpoojavafxmysql;
    exports com.fabian.evaluacionpoojavafxmysql.model;
    exports com.fabian.evaluacionpoojavafxmysql.exception;
}
