module com.commission.cl.commission {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.zaxxer.hikari;

    requires org.kordamp.bootstrapfx.core;
    requires java.sql;
    requires jbcrypt;
    requires java.net.http;
    requires org.postgresql.jdbc;
    requires java.desktop;

    opens com.commission.cl.commission to javafx.fxml;
    opens com.commission.cl.commission.controller to javafx.fxml;
    opens com.commission.cl.commission.model.detalle to javafx.base;

    exports com.commission.cl.commission;
    exports com.commission.cl.commission.controller to javafx.fxml;
    exports com.commission.cl.commission.dao to javafx.fxml;
    opens com.commission.cl.commission.dao to javafx.fxml;
}