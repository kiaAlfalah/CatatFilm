import java.io.Serializable;

public class Member implements Serializable {
    private static final long serialVersionUID = 1L;
    private String idMember;
    private String nama;
    private String email;

    public Member(String idMember, String nama) {
        this(idMember, nama, "-");
    }

    public Member(String idMember, String nama, String email) {
        this.idMember = idMember;
        this.nama = nama;
        this.email = email;
    }

    public String getIdMember() { return idMember; }
    public String getNama() { return nama; }
    public String getEmail() { return (email == null || email.isBlank()) ? "-" : email; }
}