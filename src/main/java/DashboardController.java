import java.time.LocalDate;
import java.util.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.*;

public class DashboardController {

    private CatatFilm tracker;
    private Runnable onLogoutCallback;
    private final List<Integer> indeksTampil = new ArrayList<>();

    @FXML private Label lblJudulSistem, lblAdminAktif, lblStatusBar, lblStatistik;

    // Tab 1: Film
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

    // Tab 2: Member
    @FXML private TextField tfIdMember, tfNamaMember, tfEmailMember;
    @FXML private Label lblErrIdMember, lblErrNamaMember, lblErrEmailMember, lblErrSetuju;
    @FXML private CheckBox chkSetujuAturan;
    @FXML private ListView<String> lvMember;

    // Tab 3: Riwayat Nonton & Log
    @FXML private TextField tfIdMemberNonton;
    @FXML private ComboBox<String> cbPilihFilm;
    @FXML private DatePicker dpTanggalNonton;
    @FXML private TextArea taLogNonton;

    @FXML
    public void initialize() {
        cbGenre.getItems().addAll("Action", "Sci-Fi", "Drama", "Horor", "Komedi", "Dokumenter", "Umum");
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
        if (rbBioskop.isSelected()) {
            lblKhusus1.setText("Harga Tiket (Rp):"); tfKhusus1.setPromptText("Contoh: 50000");
            lblKhusus2.setText("Nama Studio:");      tfKhusus2.setPromptText("Contoh: Studio 1 IMAX");
        } else if (rbStreaming.isSelected()) {
            lblKhusus1.setText("Platform:");         tfKhusus1.setPromptText("Contoh: Netflix");
            lblKhusus2.setText("Resolusi:");         tfKhusus2.setPromptText("Contoh: 4K UHD");
        } else {
            lblKhusus1.setText("Format Fisik:");     tfKhusus1.setPromptText("Contoh: Blu-ray");
            lblKhusus2.setText("Harga Beli (Rp):");  tfKhusus2.setPromptText("Contoh: 150000");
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
        if (event.getCode() == KeyCode.ENTER) prosesTambahFilm();
    }

    private void prosesTambahFilm() {
        bersihkanErrorFilm();
        boolean valid = true;

        String judul = tfJudul.getText().trim();
        String sutradara = tfSutradara.getText().trim();
        String genre = cbGenre.getValue();
        String teksTahun = tfTahun.getText().trim();
        LocalDate tgl = dpTanggalCatat.getValue();
        String k1 = tfKhusus1.getText().trim();
        String k2 = tfKhusus2.getText().trim();

        if (judul.isEmpty()) { setErr(tfJudul, lblErrJudul, "Judul film wajib diisi."); valid = false; }
        else if (judul.length() < 3) { setErr(tfJudul, lblErrJudul, "Judul minimal 3 karakter."); valid = false; }

        if (sutradara.isEmpty()) { setErr(tfSutradara, lblErrSutradara, "Sutradara wajib diisi."); valid = false; }
        if (genre == null) { setErr(cbGenre, lblErrGenre, "Silakan pilih genre."); valid = false; }

        if (tgl == null) { setErr(dpTanggalCatat, lblErrTanggal, "Tanggal catat wajib dipilih."); valid = false; }
        else if (tgl.isAfter(LocalDate.now())) { setErr(dpTanggalCatat, lblErrTanggal, "Tanggal tidak boleh melebihi hari ini."); valid = false; }

        if (teksTahun.isEmpty()) { setErr(tfTahun, lblErrTahun, "Tahun rilis wajib diisi."); valid = false; }
        if (k1.isEmpty()) { setErr(tfKhusus1, lblErrKhusus1, "Kolom ini wajib diisi."); valid = false; }
        if (k2.isEmpty()) { setErr(tfKhusus2, lblErrKhusus2, "Kolom ini wajib diisi."); valid = false; }

        if (!valid) {
            DialogHelper.showAlert(AlertType.WARNING, "Validasi Gagal", "Data Film Belum Lengkap",
                    "Periksa kolom yang ditandai merah sebelum menambahkan film.");
            return;
        }

        try {
            int tahun = Integer.parseInt(teksTahun);
            Film filmBaru;
            if (rbBioskop.isSelected()) {
                filmBaru = new FilmBioskop(judul, sutradara, tahun, Integer.parseInt(k1), k2);
            } else if (rbStreaming.isSelected()) {
                filmBaru = new FilmStreaming(judul, sutradara, tahun, k1, k2);
            } else {
                filmBaru = new FilmDVD(judul, sutradara, tahun, k1, Integer.parseInt(k2));
            }

            filmBaru.setGenre(genre);
            filmBaru.setTanggalCatat(tgl);
            filmBaru.setCatatan(taCatatan.getText().trim());
            filmBaru.setFavorit(chkFavorit.isSelected());

            tracker.tambahFilm(filmBaru);
            resetFormFilm();
            refreshSemuaTampilan();
            lblStatusBar.setText("Film \"" + judul + "\" berhasil ditambahkan.");
            DialogHelper.showAlert(AlertType.INFORMATION, "Berhasil", "Koleksi film berhasil ditambahkan.");
        } catch (NumberFormatException e) {
            setErr(tfTahun, lblErrTahun, "Pastikan tahun & harga berupa angka bulat.");
            DialogHelper.showAlert(AlertType.ERROR, "Kesalahan Tipe Data", "NumberFormatException",
                    "Kolom Tahun Rilis / Harga Tiket / Harga Beli harus diisi angka bulat.");
        } catch (InvalidFilmException e) {
            setErr(tfTahun, lblErrTahun, e.getMessage());
            DialogHelper.showAlert(AlertType.ERROR, "Aturan Bisnis Dilanggar", "InvalidFilmException", e.getMessage());
        } catch (Exception e) {
            DialogHelper.showAlert(AlertType.ERROR, "Kesalahan Sistem", e.getMessage());
        }
    }

    @FXML
    private void handleLiveSearch(KeyEvent event) {
        muatListFilm(tfCariFilm.getText());
        lblStatusBar.setText("Filter aktif: \"" + tfCariFilm.getText() + "\"");
    }

    @FXML
    private void handleKlikListFilm(MouseEvent event) {
        int idx = lvFilm.getSelectionModel().getSelectedIndex();
        if (idx < 0 || idx >= indeksTampil.size()) return;
        Film f = tracker.getFilmInt(indeksTampil.get(idx));

        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            DialogHelper.showAlert(AlertType.INFORMATION, "Detail Film", f.getJudul(), f.getDetailLengkap());
        } else if (event.getButton() == MouseButton.SECONDARY) {
            lblStatusBar.setText(String.format("Klik kanan pada '%s' di koordinat (%.0f, %.0f).",
                    f.getJudul(), event.getX(), event.getY()));
        }
    }

    @FXML
    private void handleCariExact(ActionEvent event) {
        Optional<String> hasil = DialogHelper.showTextInput("Cari Film (Exact)",
                "Pencarian Judul Tepat", "Masukkan judul lengkap film:", "");
        hasil.ifPresent(judul -> {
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
        try {
            Film terpilih = ambilFilmTerpilih();
            if (!(terpilih instanceof DapatDinilai)) {
                DialogHelper.showAlert(AlertType.WARNING, "Tidak Didukung",
                        "Film \"" + terpilih.getJudul() + "\" bukan format Streaming (tidak menerapkan DapatDinilai).");
                return;
            }
            Optional<Integer> rating = DialogHelper.showChoice("Beri Rating Film",
                    "Ulasan untuk: " + terpilih.getJudul(), "Pilih jumlah bintang (1-5):", 5, List.of(1, 2, 3, 4, 5));
            rating.ifPresent(bintang -> {
                ((DapatDinilai) terpilih).beriRating(bintang);
                lblStatusBar.setText("Rating " + bintang + "/5 diberikan untuk \"" + terpilih.getJudul() + "\".");
                DialogHelper.showAlert(AlertType.INFORMATION, "Rating Tersimpan",
                        "Anda memberi " + bintang + "/5 bintang untuk \"" + terpilih.getJudul() + "\".");
            });
        } catch (NullPointerException e) {
            DialogHelper.showAlert(AlertType.WARNING, "Belum Ada Pilihan", e.getMessage());
        }
    }

    @FXML
    private void handleUnduhFilm(ActionEvent event) {
        try {
            Film terpilih = ambilFilmTerpilih();
            if (!(terpilih instanceof DapatDiunduh)) {
                DialogHelper.showAlert(AlertType.WARNING, "Tidak Didukung",
                        "Film \"" + terpilih.getJudul() + "\" tidak mendukung fitur unduh offline.");
                return;
            }
            ((DapatDiunduh) terpilih).prosesUnduh();
            lblStatusBar.setText("Mengunduh \"" + terpilih.getJudul() + "\"...");
            DialogHelper.showAlert(AlertType.INFORMATION, "Unduhan Dimulai",
                    "Film \"" + terpilih.getJudul() + "\" sedang diunduh untuk ditonton offline.");
        } catch (NullPointerException e) {
            DialogHelper.showAlert(AlertType.WARNING, "Belum Ada Pilihan", e.getMessage());
        }
    }

    @FXML
    private void handleHapusFilm(ActionEvent event) {
        int idxList = lvFilm.getSelectionModel().getSelectedIndex();
        if (idxList < 0) {
            DialogHelper.showAlert(AlertType.WARNING, "Belum Dipilih", "Pilih film yang ingin dihapus terlebih dahulu.");
            return;
        }
        int idxAsli = indeksTampil.get(idxList);
        Film target = tracker.getFilmInt(idxAsli);
        if (DialogHelper.showConfirm("Konfirmasi Hapus", "Hapus Film: " + target.getJudul(),
                "Apakah Anda yakin ingin menghapus film ini secara permanen?")) {
            tracker.hapusFilm(idxAsli);
            refreshSemuaTampilan();
            lblStatusBar.setText("Film \"" + target.getJudul() + "\" telah dihapus.");
            DialogHelper.showAlert(AlertType.INFORMATION, "Terhapus", "Data film berhasil dihapus.");
        }
    }

    private Film ambilFilmTerpilih() {
        int idx = lvFilm.getSelectionModel().getSelectedIndex();
        if (idx < 0) throw new NullPointerException("Pilih terlebih dahulu satu film dari daftar.");
        return tracker.getFilmInt(indeksTampil.get(idx));
    }

    // ==================== TAB 2: MEMBER ====================

    @FXML
    private void handleAksiMember(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnResetMember".equals(sumber.getId())) {
            resetFormMember();
            return;
        }
        bersihkanErrorMember();
        boolean valid = true;

        String id = tfIdMember.getText().trim();
        String nama = tfNamaMember.getText().trim();
        String email = tfEmailMember.getText().trim();

        if (id.isEmpty()) { setErr(tfIdMember, lblErrIdMember, "ID Member wajib diisi."); valid = false; }
        else if (!id.matches("\\d{6,10}")) { setErr(tfIdMember, lblErrIdMember, "ID harus terdiri dari 6-10 digit angka."); valid = false; }
        else if (tracker.isMemberTerdaftar(id)) { setErr(tfIdMember, lblErrIdMember, "ID " + id + " sudah terdaftar (duplikasi)."); valid = false; }

        if (nama.isEmpty()) { setErr(tfNamaMember, lblErrNamaMember, "Nama wajib diisi."); valid = false; }
        else if (nama.length() < 3) { setErr(tfNamaMember, lblErrNamaMember, "Nama minimal 3 karakter."); valid = false; }

        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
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
            return;
        }

        tracker.tambahMember(new Member(id, nama, email));
        resetFormMember();
        refreshSemuaTampilan();
        lblStatusBar.setText("Member baru terdaftar: " + nama + " (" + id + ")");
        DialogHelper.showAlert(AlertType.INFORMATION, "Pendaftaran Sukses",
                "Member " + nama + " berhasil didaftarkan.");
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

        Member m = tracker.getMember(id);
        if (m == null) {
            DialogHelper.showAlert(AlertType.ERROR, "Member Tidak Ditemukan",
                    "ID Member \"" + id + "\" belum terdaftar. Silakan daftarkan di tab Manajemen Member.");
            return;
        }

        Film f = tracker.getFilmInt(idxFilm);
        String struk = TransaksiNonton.catatNontonGUI(m, f, tgl);
        taLogNonton.setText(tracker.bacaLogNontonTeks());
        lblStatusBar.setText("Riwayat menonton dicatat untuk " + m.getNama() + ".");
        DialogHelper.showAlert(AlertType.INFORMATION, "Catatan Menonton", "Berhasil Disimpan", struk);
    }

    @FXML
    private void handleMuatLog(ActionEvent event) {
        taLogNonton.setText(tracker.bacaLogNontonTeks());
        lblStatusBar.setText("File log_nonton.txt berhasil dimuat ulang.");
    }

    // ==================== NAVBAR & HELPER ====================

    @FXML
    private void handleUbahNamaSistem(ActionEvent event) {
        Optional<String> hasil = DialogHelper.showTextInput("Ubah Nama Sistem",
                "Pembaruan Identitas Aplikasi", "Masukkan nama sistem baru:", tracker.getNamaSistem());
        hasil.ifPresent(namaBaru -> {
            if (namaBaru.trim().length() < 3) {
                DialogHelper.showAlert(AlertType.WARNING, "Terlalu Pendek", "Nama sistem minimal 3 karakter.");
            } else {
                tracker.setNamaSistem(namaBaru.trim());
                lblJudulSistem.setText(tracker.getNamaSistem().toUpperCase());
                lblStatusBar.setText("Nama sistem diubah menjadi: " + namaBaru.trim());
            }
        });
    }

    @FXML
    public void handleSimpanData() {
        tracker.simpanDataKeFile();
        lblStatusBar.setText("Data berhasil disimpan ke data_catatfilm.dat.");
        DialogHelper.showAlert(AlertType.INFORMATION, "Penyimpanan Berhasil",
                "Seluruh data film dan member telah diserialisasi ke data_catatfilm.dat.");
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        if (DialogHelper.showConfirm("Konfirmasi Logout", "Keluar dari Dashboard",
                "Data akan disimpan otomatis sebelum kembali ke halaman Login. Lanjutkan?")) {
            tracker.simpanDataKeFile();
            if (onLogoutCallback != null) onLogoutCallback.run();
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
        ArrayList<Film> semua = tracker.getDaftarFilm();
        for (int i = 0; i < semua.size(); i++) {
            Film f = semua.get(i);
            if (kunci.isEmpty() || f.getJudul().toLowerCase().contains(kunci)) {
                String bintangFav = f.isFavorit() ? " ★" : "";
                lvFilm.getItems().add((indeksTampil.size() + 1) + ". " + f.getInfoTeks() + " [" + f.getGenre() + "]" + bintangFav);
                indeksTampil.add(i);
            }
        }
    }

    private void setErr(Control c, Label lbl, String msg) {
        c.setStyle("-fx-border-color: #dc2626;");
        lbl.setText(msg);
    }

    private void bersihkanErrorFilm() {
        for (Control c : List.of(tfJudul, tfSutradara, cbGenre, tfTahun, dpTanggalCatat, tfKhusus1, tfKhusus2)) c.setStyle("");
        for (Label l : List.of(lblErrJudul, lblErrSutradara, lblErrGenre, lblErrTahun, lblErrTanggal, lblErrKhusus1, lblErrKhusus2)) l.setText("");
    }

    private void resetFormFilm() {
        bersihkanErrorFilm();
        tfJudul.clear(); tfSutradara.clear(); tfTahun.clear(); tfKhusus1.clear(); tfKhusus2.clear(); taCatatan.clear();
        cbGenre.setValue(null); dpTanggalCatat.setValue(LocalDate.now()); chkFavorit.setSelected(true);
    }

    private void bersihkanErrorMember() {
        for (Control c : List.of(tfIdMember, tfNamaMember, tfEmailMember)) c.setStyle("");
        for (Label l : List.of(lblErrIdMember, lblErrNamaMember, lblErrEmailMember, lblErrSetuju)) l.setText("");
    }

    private void resetFormMember() {
        bersihkanErrorMember();
        tfIdMember.clear(); tfNamaMember.clear(); tfEmailMember.clear(); chkSetujuAturan.setSelected(false);
    }
}