module edu.tk.game3d {
    requires javafx.controls;
    requires javafx.fxml;

    requires com.almasb.fxgl.all;

    opens edu.tk.game3d to javafx.fxml;
    exports edu.tk.game3d;
    exports edu.tk.game3d.controller;
    opens edu.tk.game3d.controller to javafx.fxml;
}