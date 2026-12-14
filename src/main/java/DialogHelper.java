import java.util.List;
import java.util.Optional;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;

public class DialogHelper {

    public static void showAlert(AlertType tipe, String judul, String header, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(header);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    public static void showAlert(AlertType tipe, String judul, String pesan) {
        showAlert(tipe, judul, null, pesan);
    }

    public static boolean showConfirm(String judul, String header, String pesan) {
        Alert konfirmasi = new Alert(AlertType.CONFIRMATION);
        konfirmasi.setTitle(judul);
        konfirmasi.setHeaderText(header);
        konfirmasi.setContentText(pesan);
        Optional<ButtonType> hasil = konfirmasi.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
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