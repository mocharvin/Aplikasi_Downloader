import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DownloadDAO {
    private static final String URL = "jdbc:mysql://localhost:3306/db_latihan";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    //CREATE: Simpan batch hasil download dengan PreparedStatement & Transaction
    public void simpanBatchDownload(List<String> daftarFile, String status) throws SQLException {
        String sql = "INSERT INTO riwayat_download (nama_file, status) VALUES (?, ?)";
        Connection conn = null;

        try {
            conn = getConnection();
            conn.setAutoCommit(false); // Mulai transaction

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (String namaFile : daftarFile) {
                    ps.setString(1, namaFile);
                    ps.setString(2, status);
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            conn.commit(); //Commit jika semua baris berhasil disimpan
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback(); //Rollback jika terjadi kegagalan di tengah proses
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    //READ: Ambil seluruh riwayat download menggunakan ResultSet
    public List<Object[]> ambilSemuaData() throws SQLException {
        List<Object[]> daftarData = new ArrayList<>();
        String sql = "SELECT id, nama_file, status FROM riwayat_download ORDER BY id DESC";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Object[] baris = {
                    rs.getInt("id"),
                    rs.getString("nama_file"),
                    rs.getString("status")
                };
                daftarData.add(baris);
            }
        }
        return daftarData;
    }

    //UPDATE: Ubah status data berdasarkan ID dengan Transaction
    public void updateStatus(int id, String statusBaru) throws SQLException {
        String sql = "UPDATE riwayat_download SET status = ? WHERE id = ?";
        Connection conn = null;

        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, statusBaru);
                ps.setInt(2, id);
                ps.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    //DELETE: Hapus data berdasarkan ID dengan Transaction
    public void hapusData(int id) throws SQLException {
        String sql = "DELETE FROM riwayat_download WHERE id = ?";
        Connection conn = null;

        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }
}