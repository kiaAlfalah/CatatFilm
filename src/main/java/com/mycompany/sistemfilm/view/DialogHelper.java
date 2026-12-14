package com.mycompany.sistemfilm.view;

import java.util.List;
import java.util.Optional;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;

public class DialogHelper {

    private static Alert buatAlert(AlertType tipe, String judul, String header, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(header);
        alert.setContentText(pesan);
        return alert;
    }

    public static void showAlert(AlertType tipe, String judul, String header, String pesan) {
        buatAlert(tipe, judul, header, pesan).showAndWait();
    }

    public static void showAlert(AlertType tipe, String judul, String pesan) {
        showAlert(tipe, judul, null, pesan);
    }

    public static boolean showConfirm(String judul, String header, String pesan) {
        return buatAlert(AlertType.CONFIRMATION, judul, header, pesan)
                .showAndWait()
                .orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    public static Optional<String> showTextInput(String judul, String header, String prompt, String nilaiDefault) {
        TextInputDialog dialog = new TextInputDialog(nilaiDefault);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(prompt);
        return dialog.showAndWait();
    }

    public static <T> Optional<T> showChoice(String judul, String header, String prompt, T nilaiDefault, List<T> opsi) {
        ChoiceDialog<T> dialog = new ChoiceDialog<>(nilaiDefault, opsi);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(prompt);
        return dialog.showAndWait();
    }
}