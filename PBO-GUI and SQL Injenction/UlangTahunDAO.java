import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class UlangTahunDAO {
    private static final String URL = "jdbc:mysql://localhost:3306/ulang_tahun_db";
    private static final String USER = "root";
    private static final String PASSWORD = "1";
    private static final String TIMEZONE;

    static {
        String tz;
        try {
            tz = ZoneId.systemDefault().getId();
        } catch (Exception e) {
            tz = "+08:00";
        }
        TIMEZONE = tz;
    }

    private Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                "Driver MySQL Connector/J (.jar) belum masuk classpath! Cek folder lib/ dan perintah -cp.",
                e
            );
        }

        Properties props = new Properties();
        props.setProperty("user", USER);
        props.setProperty("password", PASSWORD);
        props.setProperty("useSSL", "false");
        props.setProperty("allowPublicKeyRetrieval", "true");
        props.setProperty("serverTimezone", TIMEZONE);
        props.setProperty("characterEncoding", "UTF-8");

        return DriverManager.getConnection(URL, props);
    }

    public List<UlangTahun> getAll() throws SQLException {
        String sql = "SELECT id, nama, ucapan FROM ulang_tahun ORDER BY id";
        List<UlangTahun> list = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public void insert(UlangTahun data) throws SQLException {
        String sql = "INSERT INTO ulang_tahun (nama, ucapan) VALUES (?, ?)";

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, data.getNama());
                ps.setString(2, data.getUcapan());
                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        data.setId(rs.getInt(1));
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
                throw e;
            }
        }
    }

    public boolean update(UlangTahun data) throws SQLException {
        String sql = "UPDATE ulang_tahun SET nama = ?, ucapan = ? WHERE id = ?";

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, data.getNama());
                ps.setString(2, data.getUcapan());
                ps.setInt(3, data.getId());
                int affected = ps.executeUpdate();
                conn.commit();
                return affected > 0;
            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
                throw e;
            }
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM ulang_tahun WHERE id = ?";

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                int affected = ps.executeUpdate();
                conn.commit();
                return affected > 0;
            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
                throw e;
            }
        }
    }

    public List<UlangTahun> searchSafe(String keyword) throws SQLException {
        String sql = "SELECT id, nama, ucapan FROM ulang_tahun WHERE nama LIKE ? ORDER BY id";
        List<UlangTahun> list = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<UlangTahun> searchVulnerable(String keyword) throws SQLException {
        String sql = "SELECT id, nama, ucapan FROM ulang_tahun WHERE nama LIKE '%" + keyword + "%' ORDER BY id";
        List<UlangTahun> list = new ArrayList<>();

        try (Connection conn = getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    private UlangTahun mapRow(ResultSet rs) throws SQLException {
        return new UlangTahun(
            rs.getInt("id"),
            rs.getString("nama"),
            rs.getString("ucapan")
        );
    }
}