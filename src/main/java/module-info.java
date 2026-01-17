module com.example.interfazproyecto1 {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;
    requires java.net.http;
    requires org.json;


    opens com.example.interfazproyecto1 to javafx.fxml;
    exports com.example.interfazproyecto1;
    exports com.example.interfazproyecto1.supabase;
}