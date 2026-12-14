package com.mycompany.sistemfilm.controller;

import com.mycompany.sistemfilm.model.*;
import com.mycompany.sistemfilm.view.DialogHelper;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.*;

/**
 * Controller MVC untuk halaman Dashboard utama CatatFILM.
 * Menjembatani interaksi pengguna dari {@code DashboardView.fxml} ke model {@link CatatFilm}.
 *
 * @author Ghulaman Zakia Al Falah
 * @version 2.0
 */
public class DashboardController {

    private static final String STYLE_ERROR_BORDER = "-fx-border-color: #dc2626;";
    private static final int PANJANG_MINIMAL_TEKS = 3;
    private static final List<String> DAFTAR_GENRE =
            List.of("Action", "Sci-Fi", "Drama", "Horor", "Komedi", "Dokumenter", "Umum");

    private CatatFilm tracker;
    private Runnable onLogoutCallback;
    private final List<Integer> indeksTampil = new ArrayList<>();

    @FXML private Label lblJudulSistem, lblAdminAktif, lblStatusBar, lblStatistik;

    @FXML private ToggleGroup tgJenisFilm;
    @FXML private RadioButton rbBioskop, rbStreaming, rbDVD;
    @FXML private TextField tfJudul, tfSutradara, tfTahun, tfKhusus1, tfKhusus2, tfCariFilm;
    @FXML private Label lblErrJudul, lblErrSutradara, lblErrGenre, lblErrTahun, lblErrTanggal;
    @FXML private Label lblKhusus1, lblKhusus2, lblErrKhusus1, lblErrKhusus2;
    @FXML private ComboBox<String> cbGenre;
    @FXML private DatePicker dpTanggalCatat;
    @FXML private TextArea taCatatan;
    @FXML private CheckBox chkFavorit;
    @FXML private ListView<String> lvFilm;

    @FXML private TextField tfIdMember, tfNamaMember, tfEmailMember;
    @FXML private Label lblErrIdMember, lblErrNamaMember, lblErrEmailMember, lblErrSetuju;
    @FXML private CheckBox chkSetujuAturan;
    @FXML private ListView<String> lvMember;

    @FXML private TextField tfIdMemberNonton;
    @FXML private ComboBox<String> cbPilihFilm;
    @FXML private DatePicker dpTanggalNonton;
    @FXML private TextArea taLogNonton;

    @FXML
    public void initialize() {
        cbGenre.getItems().addAll(DAFTAR_GENRE);
        dpTanggalCatat.setValue(LocalDate.now());
        dpTanggalNonton.setValue(LocalDate.now());
    }

    public void initData(CatatFilm tracker, String admin, Runnable onLogout) {
        this.tracker = tracker;
        this.onLogoutCallback = onLogout;
        lblJudulSistem.setText(tracker.getNamaSistem().toUpperCase());
        lblAdminAktif.setText("Admin: " + admin);
        refreshSemuaTampilan();
    }

    // ==================== TAB 1: KOLEKSI FILM ====================

    @FXML
    private void handlePilihJenis(ActionEvent event) {
        String jenis = ((RadioButton) tgJenisFilm.getSelectedToggle()).getText();
        switch (jenis) {
            case "Bioskop" -> {
                lblKhusus1.setText("Harga Tiket (Rp):"); tfKhusus1.setPromptText("Contoh: 50000");
                lblKhusus2.setText("Nama Studio:");      tfKhusus2.setPromptText("Contoh: Studio 1 IMAX");
            }
            case "Streaming" -> {
                lblKhusus1.setText("Platform:");         tfKhusus1.setPromptText("Contoh: Netflix");
                lblKhusus2.setText("Resolusi:");         tfKhusus2.setPromptText("Contoh: 4K UHD");
            }
            default -> {
                lblKhusus1.setText("Format Fisik:");     tfKhusus1.setPromptText("Contoh: Blu-ray");
                lblKhusus2.setText("Harga Beli (Rp):");  tfKhusus2.setPromptText("Contoh: 150000");
            }
        }
        tfKhusus1.setStyle(""); lblErrKhusus1.setText("");
        tfKhusus2.setStyle(""); lblErrKhusus2.setText("");
    }

    @FXML
    private void handleAksiFilm(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnTambahFilm".equals(sumber.getId())) {
            prosesTambahFilm();
        } else {
            resetFormFilm();
            lblStatusBar.setText("Form input film dibersihkan.");
        }
    }

    @FXML
    private void handleEnterFilm(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesTambahFilm();
        }
    }

    private void prosesTambahFilm() {
        if (!validasiFormFilm()) {
            return;
        }
        try {
            Film filmBaru = buatFilmDariForm();
            String judulTersimpan = filmBaru.getJudul();
            tracker.tambahFilm(filmBaru);

            resetFormFilm();
            refreshSemuaTampilan();
            lblStatusBar.setText("Film \"" + judulTersimpan + "\" berhasil ditambahkan.");
            DialogHelper.showAlert(AlertType.INFORMATION, "Berhasil", "Koleksi film berhasil ditambahkan.");
        } catch (NumberFormatException e) {
            setErr(tfTahun, lblErrTahun, "Pastikan tahun & harga berupa angka bulat.");
            DialogHelper.showAlert(AlertType.ERROR, "Kesalahan Tipe Data", "NumberFormatException",
                    "Kolom Tahun Rilis / Harga Tiket / Harga Beli harus diisi angka bulat.");
        } catch (InvalidFilmException e) {
            setErr(tfTahun, lblErrTahun, e.getMessage());
            DialogHelper.showAlert(AlertType.ERROR, "Aturan Bisnis Dilanggar", "InvalidFilmException", e.getMessage());
        }
    }

    private boolean validasiFormFilm() {
        bersihkanErrorFilm();
        boolean valid = cekWajib(tfJudul, lblErrJudul, "Judul film wajib diisi.");
        if (valid && tfJudul.getText().trim().length() < PANJANG_MINIMAL_TEKS) {
            setErr(tfJudul, lblErrJudul, "Judul minimal " + PANJANG_MINIMAL_TEKS + " karakter.");
            valid = false;
        }

        valid &= cekWajib(tfSutradara, lblErrSutradara, "Sutradara wajib diisi.");
        valid &= cekWajib(tfTahun, lblErrTahun, "Tahun rilis wajib diisi.");
        valid &= cekWajib(tfKhusus1, lblErrKhusus1, "Kolom ini wajib diisi.");
        valid &= cekWajib(tfKhusus2, lblErrKhusus2, "Kolom ini wajib diisi.");

        if (cbGenre.getValue() == null) {
            setErr(cbGenre, lblErrGenre, "Silakan pilih genre.");
            valid = false;
        }

        LocalDate tgl = dpTanggalCatat.getValue();
        if (tgl == null) {
            setErr(dpTanggalCatat, lblErrTanggal, "Tanggal catat wajib dipilih.");
            valid = false;
        } else if (tgl.isAfter(LocalDate.now())) {
            setErr(dpTanggalCatat, lblErrTanggal, "Tanggal tidak boleh melebihi hari ini.");
            valid = false;
        }

        if (!valid) {
            DialogHelper.showAlert(AlertType.WARNING, "Validasi Gagal", "Data Film Belum Lengkap",
                    "Periksa kolom yang ditandai merah sebelum menambahkan film.");
        }
        return valid;
    }

    private Film buatFilmDariForm() throws InvalidFilmException {
        String judul = tfJudul.getText().trim();
        String sutradara = tfSutradara.getText().trim();
        int tahun = Integer.parseInt(tfTahun.getText().trim());
        String k1 = tfKhusus1.getText().trim();
        String k2 = tfKhusus2.getText().trim();
        String jenis = ((RadioButton) tgJenisFilm.getSelectedToggle()).getText();

        Film filmBaru = switch (jenis) {
            case "Bioskop"   -> new FilmBioskop(judul, sutradara, tahun, Integer.parseInt(k1), k2);
            case "Streaming" -> new FilmStreaming(judul, sutradara, tahun, k1, k2);
            default          -> new FilmDVD(judul, sutradara, tahun, k1, Integer.parseInt(k2));
        };

        filmBaru.setGenre(cbGenre.getValue());
        filmBaru.setTanggalCatat(dpTanggalCatat.getValue());
        filmBaru.setCatatan(taCatatan.getText().trim());
        filmBaru.setFavorit(chkFavorit.isSelected());
        return filmBaru;
    }

    @FXML
    private void handleLiveSearch(KeyEvent event) {
        muatListFilm(tfCariFilm.getText());
        lblStatusBar.setText("Filter aktif: \"" + tfCariFilm.getText() + "\"");
    }

    @FXML
    private void handleKlikListFilm(MouseEvent event) {
        int idxList = lvFilm.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            return;
        }
        Film f = tracker.getFilmInt(indeksTampil.get(idxList));

        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            DialogHelper.showAlert(AlertType.INFORMATION, "Detail Film", f.getJudul(), f.getDetailLengkap());
        } else if (event.getButton() == MouseButton.SECONDARY) {
            lblStatusBar.setText(String.format("Klik kanan pada '%s' di koordinat (%.0f, %.0f).",
                    f.getJudul(), event.getX(), event.getY()));
        }
    }

    @FXML
    private void handleCariExact(ActionEvent event) {
        DialogHelper.showTextInput("Cari Film (Exact)", "Pencarian Judul Tepat",
                "Masukkan judul lengkap film:", "").ifPresent(judul -> {
            if (judul.trim().isEmpty()) {
                DialogHelper.showAlert(AlertType.WARNING, "Input Kosong", "Judul pencarian tidak boleh kosong.");
                return;
            }
            try {
                Film ditemukan = tracker.cariFilmObjek(judul);
                DialogHelper.showAlert(AlertType.INFORMATION, "Film Ditemukan",
                        ditemukan.getJudul(), ditemukan.getDetailLengkap());
            } catch (InvalidFilmException e) {
                DialogHelper.showAlert(AlertType.WARNING, "Tidak Ditemukan", "Custom Exception", e.getMessage());
            }
        });
    }

    @FXML
    private void handleBeriRating(ActionEvent event) {
        Integer idxAsli = ambilIndexFilmAsli();
        if (idxAsli == null) {
            return;
        }
        Film terpilih = tracker.getFilmInt(idxAsli);
        DialogHelper.showChoice("Beri Rating Film", "Ulasan untuk: " + terpilih.getJudul(),
                "Pilih jumlah bintang (1-5):", 5, List.of(1, 2, 3, 4, 5)).ifPresent(bintang -> {
            try {
                tracker.beriRatingFilm(idxAsli, bintang);
                lblStatusBar.setText("Rating " + bintang + "/5 diberikan untuk \"" + terpilih.getJudul() + "\".");
                DialogHelper.showAlert(AlertType.INFORMATION, "Rating Tersimpan",
                        "Anda memberi " + bintang + "/5 bintang untuk \"" + terpilih.getJudul() + "\".");
            } catch (IllegalArgumentException | IllegalStateException e) {
                DialogHelper.showAlert(AlertType.WARNING, "Tidak Didukung", e.getMessage());
            }
        });
    }

    @FXML
    private void handleUnduhFilm(ActionEvent event) {
        Integer idxAsli = ambilIndexFilmAsli();
        if (idxAsli == null) {
            return;
        }
        Film terpilih = tracker.getFilmInt(idxAsli);
        try {
            tracker.unduhFilm(idxAsli);
            lblStatusBar.setText("Mengunduh \"" + terpilih.getJudul() + "\"...");
            DialogHelper.showAlert(AlertType.INFORMATION, "Unduhan Dimulai",
                    "Film \"" + terpilih.getJudul() + "\" sedang diunduh untuk ditonton offline.");
        } catch (IllegalStateException e) {
            DialogHelper.showAlert(AlertType.WARNING, "Tidak Didukung", e.getMessage());
        }
    }

    @FXML
    private void handleHapusFilm(ActionEvent event) {
        Integer idxAsli = ambilIndexFilmAsli();
        if (idxAsli == null) {
            return;
        }
        Film target = tracker.getFilmInt(idxAsli);
        if (DialogHelper.showConfirm("Konfirmasi Hapus", "Hapus Film: " + target.getJudul(),
                "Apakah Anda yakin ingin menghapus film ini secara permanen?")) {
            tracker.hapusFilm(idxAsli);
            refreshSemuaTampilan();
            lblStatusBar.setText("Film \"" + target.getJudul() + "\" telah dihapus.");
            DialogHelper.showAlert(AlertType.INFORMATION, "Terhapus", "Data film berhasil dihapus.");
        }
    }

    private Integer ambilIndexFilmAsli() {
        int idxList = lvFilm.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            DialogHelper.showAlert(AlertType.WARNING, "Belum Ada Pilihan", "Pilih terlebih dahulu satu film dari daftar.");
            return null;
        }
        return indeksTampil.get(idxList);
    }

    // ==================== TAB 2: MEMBER ====================

    @FXML
    private void handleAksiMember(ActionEvent event) {
        if ("btnResetMember".equals(((Button) event.getSource()).getId())) {
            resetFormMember();
            return;
        }
        if (!validasiFormMember()) {
            return;
        }

        String id = tfIdMember.getText().trim();
        String nama = tfNamaMember.getText().trim();
        String email = tfEmailMember.getText().trim();

        try {
            tracker.tambahMember(new Member(id, nama, email));
            resetFormMember();
            refreshSemuaTampilan();
            lblStatusBar.setText("Member baru terdaftar: " + nama + " (" + id + ")");
            DialogHelper.showAlert(AlertType.INFORMATION, "Pendaftaran Sukses",
                    "Member " + nama + " berhasil didaftarkan.");
        } catch (IllegalArgumentException e) {
            setErr(tfIdMember, lblErrIdMember, e.getMessage());
            DialogHelper.showAlert(AlertType.WARNING, "Pendaftaran Ditolak", e.getMessage());
        }
    }

    private boolean validasiFormMember() {
        bersihkanErrorMember();
        boolean valid = cekWajib(tfIdMember, lblErrIdMember, "ID Member wajib diisi.");
        if (valid && !tfIdMember.getText().trim().matches(Member.POLA_ID)) {
            setErr(tfIdMember, lblErrIdMember, "ID harus terdiri dari 6-10 digit angka.");
            valid = false;
        }

        boolean namaAda = cekWajib(tfNamaMember, lblErrNamaMember, "Nama wajib diisi.");
        if (!namaAda) {
            valid = false;
        } else if (tfNamaMember.getText().trim().length() < PANJANG_MINIMAL_TEKS) {
            setErr(tfNamaMember, lblErrNamaMember, "Nama minimal " + PANJANG_MINIMAL_TEKS + " karakter.");
            valid = false;
        }

        if (!tfEmailMember.getText().trim().matches(Member.POLA_EMAIL)) {
            setErr(tfEmailMember, lblErrEmailMember, "Format email tidak valid (cth: nama@email.com).");
            valid = false;
        }

        if (!chkSetujuAturan.isSelected()) {
            lblErrSetuju.setText("Wajib menyetujui ketentuan layanan.");
            valid = false;
        }

        if (!valid) {
            DialogHelper.showAlert(AlertType.WARNING, "Validasi Member Gagal",
                    "Periksa kembali ID Member, Nama, Email, dan persetujuan layanan.");
        }
        return valid;
    }

    // ==================== TAB 3: RIWAYAT NONTON & LOG ====================

    @FXML
    private void handleCatatNonton(ActionEvent event) {
        String id = tfIdMemberNonton.getText().trim();
        int idxFilm = cbPilihFilm.getSelectionModel().getSelectedIndex();
        LocalDate tgl = dpTanggalNonton.getValue();

        if (id.isEmpty() || idxFilm < 0 || tgl == null) {
            DialogHelper.showAlert(AlertType.WARNING, "Form Belum Lengkap",
                    "Lengkapi ID Member, pilihan film, dan tanggal menonton.");
            return;
        }

        try {
            String struk = tracker.catatAktivitasNonton(id, idxFilm, tgl);
            taLogNonton.setText(tracker.bacaLogNontonTeks());
            lblStatusBar.setText("Riwayat menonton dicatat untuk ID " + id + ".");
            DialogHelper.showAlert(AlertType.INFORMATION, "Catatan Menonton", "Berhasil Disimpan", struk);
        } catch (IllegalArgumentException e) {
            DialogHelper.showAlert(AlertType.ERROR, "Member Tidak Ditemukan", e.getMessage());
        } catch (IOException e) {
            DialogHelper.showAlert(AlertType.ERROR, "Gagal Mencatat Log", "IOException: " + e.getMessage());
        }
    }

    @FXML
    private void handleMuatLog(ActionEvent event) {
        taLogNonton.setText(tracker.bacaLogNontonTeks());
        lblStatusBar.setText("File log_nonton.txt berhasil dimuat ulang.");
    }

    // ==================== NAVBAR & HELPER ====================

    @FXML
    private void handleUbahNamaSistem(ActionEvent event) {
        DialogHelper.showTextInput("Ubah Nama Sistem", "Pembaruan Identitas Aplikasi",
                "Masukkan nama sistem baru:", tracker.getNamaSistem()).ifPresent(namaBaru -> {
            try {
                tracker.setNamaSistem(namaBaru);
                lblJudulSistem.setText(tracker.getNamaSistem().toUpperCase());
                lblStatusBar.setText("Nama sistem diubah menjadi: " + tracker.getNamaSistem());
            } catch (IllegalArgumentException e) {
                DialogHelper.showAlert(AlertType.WARNING, "Nama Tidak Valid", e.getMessage());
            }
        });
    }

    @FXML
    public void handleSimpanData() {
        try {
            tracker.simpanDataKeFile();
            lblStatusBar.setText("Data berhasil disimpan ke data_catatfilm.dat.");
            DialogHelper.showAlert(AlertType.INFORMATION, "Penyimpanan Berhasil",
                    "Seluruh data film dan member telah diserialisasi ke data_catatfilm.dat.");
        } catch (IOException e) {
            DialogHelper.showAlert(AlertType.ERROR, "Gagal Menyimpan",
                    "Terjadi kesalahan File I/O: " + e.getMessage());
        }
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        if (DialogHelper.showConfirm("Konfirmasi Logout", "Keluar dari Dashboard",
                "Data akan disimpan otomatis sebelum kembali ke halaman Login. Lanjutkan?")) {
            try {
                tracker.simpanDataKeFile();
            } catch (IOException e) {
                DialogHelper.showAlert(AlertType.ERROR, "Peringatan Simpan Data", e.getMessage());
            }
            if (onLogoutCallback != null) {
                onLogoutCallback.run();
            }
        }
    }

    private void refreshSemuaTampilan() {
        muatListFilm(tfCariFilm.getText());
        lvMember.getItems().setAll(tracker.getDaftarMember().stream()
                .map(m -> m.getIdMember() + " - " + m.getNama() + " (" + m.getEmail() + ")").toList());
        cbPilihFilm.getItems().setAll(tracker.getDaftarFilm().stream()
                .map(f -> f.getJudul() + " [" + f.getGenre() + "]").toList());
        taLogNonton.setText(tracker.bacaLogNontonTeks());
        lblStatistik.setText("Film: " + tracker.getJumlahFilm() + " | Member: " + tracker.getJumlahMember());
    }

    private void muatListFilm(String filter) {
        lvFilm.getItems().clear();
        indeksTampil.clear();
        String kunci = (filter == null) ? "" : filter.trim().toLowerCase();
        List<Film> semua = tracker.getDaftarFilm();
        for (int i = 0; i < semua.size(); i++) {
            Film f = semua.get(i);
            if (kunci.isEmpty() || f.getJudul().toLowerCase().contains(kunci)) {
                String bintangFav = f.isFavorit() ? " ★" : "";
                lvFilm.getItems().add((indeksTampil.size() + 1) + ". " + f.getInfoTeks() + " [" + f.getGenre() + "]" + bintangFav);
                indeksTampil.add(i);
            }
        }
    }

    private boolean cekWajib(TextField tf, Label lbl, String pesan) {
        if (tf.getText().trim().isEmpty()) {
            setErr(tf, lbl, pesan);
            return false;
        }
        return true;
    }

    private void setErr(Control c, Label lbl, String msg) {
        c.setStyle(STYLE_ERROR_BORDER);
        lbl.setText(msg);
    }

    private void bersihkanErrorFilm() {
        List.of(tfJudul, tfSutradara, cbGenre, tfTahun, dpTanggalCatat, tfKhusus1, tfKhusus2).forEach(c -> c.setStyle(""));
        List.of(lblErrJudul, lblErrSutradara, lblErrGenre, lblErrTahun, lblErrTanggal, lblErrKhusus1, lblErrKhusus2).forEach(l -> l.setText(""));
    }

    private void resetFormFilm() {
        bersihkanErrorFilm();
        List.of(tfJudul, tfSutradara, tfTahun, tfKhusus1, tfKhusus2).forEach(TextField::clear);
        taCatatan.clear();
        cbGenre.setValue(null);
        dpTanggalCatat.setValue(LocalDate.now());
        chkFavorit.setSelected(true);
        rbBioskop.setSelected(true);
        handlePilihJenis(null);
    }

    private void bersihkanErrorMember() {
        List.of(tfIdMember, tfNamaMember, tfEmailMember).forEach(c -> c.setStyle(""));
        List.of(lblErrIdMember, lblErrNamaMember, lblErrEmailMember, lblErrSetuju).forEach(l -> l.setText(""));
    }

    private void resetFormMember() {
        bersihkanErrorMember();
        List.of(tfIdMember, tfNamaMember, tfEmailMember).forEach(TextField::clear);
        chkSetujuAturan.setSelected(false);
    }
}