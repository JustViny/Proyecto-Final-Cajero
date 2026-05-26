module org.example.proyecto_final_cajero {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens org.example.proyecto_final_cajero to javafx.fxml;
    opens org.example.proyecto_final_cajero.Controller to javafx.fxml;
    opens org.example.proyecto_final_cajero.Model to javafx.fxml;
    opens org.example.proyecto_final_cajero.Model.Exception to javafx.fxml;
    opens org.example.proyecto_final_cajero.Model.Singleton to javafx.fxml;
    opens org.example.proyecto_final_cajero.Model.DAO to javafx.fxml;

    exports org.example.proyecto_final_cajero;
    exports org.example.proyecto_final_cajero.Model;
    exports org.example.proyecto_final_cajero.Model.Strategy;
    exports org.example.proyecto_final_cajero.Model.DAO;
    exports org.example.proyecto_final_cajero.Model.Singleton;
    exports org.example.proyecto_final_cajero.Model.Factory;
    opens org.example.proyecto_final_cajero.Controller.Util to javafx.fxml;
}