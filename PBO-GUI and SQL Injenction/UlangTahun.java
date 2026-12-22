public class UlangTahun {
    private int id;
    private String nama;
    private String ucapan;

    public UlangTahun() {
    }

    public UlangTahun(String nama, String ucapan) {
        this.nama = nama;
        this.ucapan = ucapan;
    }

    public UlangTahun(int id, String nama, String ucapan) {
        this.id = id;
        this.nama = nama;
        this.ucapan = ucapan;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getUcapan() {
        return ucapan;
    }

    public void setUcapan(String ucapan) {
        this.ucapan = ucapan;
    }
}