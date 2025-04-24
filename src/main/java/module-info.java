module com.example.ca2jamestreacysamitaire {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.ca2jamestreacysamitaire to javafx.fxml;
    exports com.example.ca2jamestreacysamitaire;
}