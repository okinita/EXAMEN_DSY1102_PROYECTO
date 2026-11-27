module com.commission.cl.commission {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.kordamp.bootstrapfx.core;

    opens com.commission.cl.commission to javafx.fxml;
    opens com.commission.cl.commission.controller to javafx.fxml;
    exports com.commission.cl.commission;
    exports com.commission.cl.commission.controller to javafx.fxml;
}