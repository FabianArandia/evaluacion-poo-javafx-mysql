module com.fabian.evaluacionpoojavafxmysql {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.fabian.evaluacionpoojavafxmysql to javafx.fxml;
    exports com.fabian.evaluacionpoojavafxmysql;
    exports com.fabian.evaluacionpoojavafxmysql.model;
    exports com.fabian.evaluacionpoojavafxmysql.exception;
    exports com.fabian.evaluacionpoojavafxmysql.db;
    exports com.fabian.evaluacionpoojavafxmysql.dao;
    exports com.fabian.evaluacionpoojavafxmysql.repository;
    exports com.fabian.evaluacionpoojavafxmysql.service;
}
