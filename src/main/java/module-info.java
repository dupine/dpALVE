module com.world.fxmaven {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires javafx.swing;

    exports com.world.fxmaven.core;
    opens com.world.fxmaven.core to javafx.fxml;
}