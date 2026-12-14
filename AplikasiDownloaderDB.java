import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class AplikasiDownloaderDB extends JFrame {
    private JProgressBar bar1, bar2, bar3;
    private JButton btnDownload, btnRefresh, btnUpdate, btnHapus;
    private JLabel lblStatus;
    private JTable tabelRiwayat;
    private DefaultTableModel modelTabel;

    private final DownloadDAO dao = new DownloadDAO();
    private final AtomicInteger jumlahSelesai = new AtomicInteger(0);

    private static final String FILE_1 = "Modul_Java.pdf";
    private static final String FILE_2 = "Video_Tutorial.mp4";
    private static final String FILE_3 = "Dataset_Latihan.zip";

    public AplikasiDownloaderDB() {
        setTitle("Download Manager & Riwayat Database");
        setSize(560, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        //BAGIAN ATAS: Panel Multi-Thread Downloader
        JPanel panelAtas = new JPanel(new GridLayout(4, 1, 8, 8));
        panelAtas.setBorder(BorderFactory.createTitledBorder("Simulasi Multi-Thread Download"));

        bar1 = buatProgressBar(FILE_1);
        bar2 = buatProgressBar(FILE_2);
        bar3 = buatProgressBar(FILE_3);

        btnDownload = new JButton("Mulai Download & Simpan ke DB");
        btnDownload.addActionListener(e -> mulaiDownloadDanSimpan());

        panelAtas.add(bar1);
        panelAtas.add(bar2);
        panelAtas.add(bar3);
        panelAtas.add(btnDownload);

        //BAGIAN TENGAH: Tabel Riwayat dari Database
        String[] kolom = {"ID", "Nama File", "Status"};
        modelTabel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelRiwayat = new JTable(modelTabel);
        JScrollPane scrollTabel = new JScrollPane(tabelRiwayat);
        scrollTabel.setBorder(BorderFactory.createTitledBorder("Riwayat Download (Database MySQL)"));

        //BAGIAN BAWAH: Tombol CRUD & Label Status
        JPanel panelBawah = new JPanel(new BorderLayout(8, 8));

        JPanel panelTombolCRUD = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRefresh = new JButton("Refresh");
        btnUpdate = new JButton("Update Status");
        btnHapus = new JButton("Hapus Data");

        btnRefresh.addActionListener(e -> muatDataDariDB());
        btnUpdate.addActionListener(e -> updateDataTerpilih());
        btnHapus.addActionListener(e -> hapusDataTerpilih());

        panelTombolCRUD.add(btnRefresh);
        panelTombolCRUD.add(btnUpdate);
        panelTombolCRUD.add(btnHapus);

        lblStatus = new JLabel("Status: Siap");
        lblStatus.setFont(new Font("SansSerif", Font.BOLD, 12));

        panelBawah.add(panelTombolCRUD, BorderLayout.WEST);
        panelBawah.add(lblStatus, BorderLayout.EAST);

        add(panelAtas, BorderLayout.NORTH);
        add(scrollTabel, BorderLayout.CENTER);
        add(panelBawah, BorderLayout.SOUTH);

        setLocationRelativeTo(null);

        //Muat data awal dari database di background thread saat aplikasi dibuka
        muatDataDariDB();
    }

    private JProgressBar buatProgressBar(String namaFile) {
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setStringPainted(true);
        bar.setString(namaFile + " (0%)");
        return bar;
    }

    private void setSemuaTombolAktif(boolean aktif) {
        btnDownload.setEnabled(aktif);
        btnRefresh.setEnabled(aktif);
        btnUpdate.setEnabled(aktif);
        btnHapus.setEnabled(aktif);
    }

    private void perbaruiIsiTabel(List<Object[]> daftarData) {
        modelTabel.setRowCount(0);
        for (Object[] baris : daftarData) {
            modelTabel.addRow(baris);
        }
    }

    //Pola: Click Handler -> Disable Button -> Show Label -> Download Thread -> DB Thread -> invokeLater -> UI
    private void mulaiDownloadDanSimpan() {
        setSemuaTombolAktif(false);
        lblStatus.setText("Status: Downloading...");
        jumlahSelesai.set(0);

        new Thread(new TugasDownload(bar1, FILE_1, 30)).start();
        new Thread(new TugasDownload(bar2, FILE_2, 60)).start();
        new Thread(new TugasDownload(bar3, FILE_3, 45)).start();
    }

    private class TugasDownload implements Runnable {
        private final JProgressBar bar;
        private final String namaFile;
        private final int jedaMs;

        public TugasDownload(JProgressBar bar, String namaFile, int jedaMs) {
            this.bar = bar;
            this.namaFile = namaFile;
            this.jedaMs = jedaMs;
        }

        @Override
        public void run() {
            try {
                for (int persen = 0; persen <= 100; persen++) {
                    final int progres = persen;
                    SwingUtilities.invokeLater(() -> {
                        bar.setValue(progres);
                        bar.setString(progres == 100
                                ? namaFile + " - Selesai!"
                                : namaFile + " (" + progres + "%)");
                    });
                    Thread.sleep(jedaMs);
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            } finally {
                //Jika ketiga file selesai diunduh, simpan ke database di background thread
                if (jumlahSelesai.incrementAndGet() == 3) {
                    simpanHasilKeDatabase();
                }
            }
        }
    }

    // CREATE: Menyimpan hasil download ke database lewat thread terpisah
    private void simpanHasilKeDatabase() {
        SwingUtilities.invokeLater(() -> lblStatus.setText("Status: Saving..."));

        new Thread(() -> {
            try {
                Thread.sleep(500); //Jeda singkat agar status "Saving..." terlihat jelas di UI
                List<String> fileSelesai = Arrays.asList(FILE_1, FILE_2, FILE_3);
                dao.simpanBatchDownload(fileSelesai, "Selesai");
                List<Object[]> dataTerbaru = dao.ambilSemuaData();

                SwingUtilities.invokeLater(() -> {
                    perbaruiIsiTabel(dataTerbaru);
                    lblStatus.setText("Status: Tersimpan ke database!");
                    setSemuaTombolAktif(true);
                });
            } catch (SQLException | InterruptedException ex) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Status: Gagal menyimpan!");
                    setSemuaTombolAktif(true);
                    JOptionPane.showMessageDialog(this, "Error Database: " + ex.getMessage());
                });
            }
        }).start();
    }

    //READ: Mengambil data dari DB lewat thread terpisah
    private void muatDataDariDB() {
        setSemuaTombolAktif(false);
        lblStatus.setText("Status: Loading...");

        new Thread(() -> {
            try {
                List<Object[]> data = dao.ambilSemuaData();
                SwingUtilities.invokeLater(() -> {
                    perbaruiIsiTabel(data);
                    lblStatus.setText("Status: Data dimuat (" + data.size() + " baris)");
                    setSemuaTombolAktif(true);
                });
            } catch (SQLException ex) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Status: Gagal memuat data");
                    setSemuaTombolAktif(true);
                    JOptionPane.showMessageDialog(this, "Error Database: " + ex.getMessage());
                });
            }
        }).start();
    }

    //UPDATE: Mengubah status baris yang dipilih di JTable
    private void updateDataTerpilih() {
        int barisTerpilih = tabelRiwayat.getSelectedRow();
        if (barisTerpilih == -1) {
            JOptionPane.showMessageDialog(this, "Pilih satu baris di tabel terlebih dahulu!");
            return;
        }

        int id = (int) modelTabel.getValueAt(barisTerpilih, 0);
        setSemuaTombolAktif(false);
        lblStatus.setText("Status: Updating...");

        new Thread(() -> {
            try {
                Thread.sleep(400);
                dao.updateStatus(id, "Terverifikasi");
                List<Object[]> dataTerbaru = dao.ambilSemuaData();

                SwingUtilities.invokeLater(() -> {
                    perbaruiIsiTabel(dataTerbaru);
                    lblStatus.setText("Status: ID " + id + " di-update!");
                    setSemuaTombolAktif(true);
                });
            } catch (SQLException | InterruptedException ex) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Status: Gagal update!");
                    setSemuaTombolAktif(true);
                    JOptionPane.showMessageDialog(this, "Error Update: " + ex.getMessage());
                });
            }
        }).start();
    }

    // DELETE: Menghapus baris yang dipilih di JTable
    private void hapusDataTerpilih() {
        int barisTerpilih = tabelRiwayat.getSelectedRow();
        if (barisTerpilih == -1) {
            JOptionPane.showMessageDialog(this, "Pilih satu baris yang ingin dihapus!");
            return;
        }

        int id = (int) modelTabel.getValueAt(barisTerpilih, 0);
        setSemuaTombolAktif(false);
        lblStatus.setText("Status: Deleting...");

        new Thread(() -> {
            try {
                Thread.sleep(400);
                dao.hapusData(id);
                List<Object[]> dataTerbaru = dao.ambilSemuaData();

                SwingUtilities.invokeLater(() -> {
                    perbaruiIsiTabel(dataTerbaru);
                    lblStatus.setText("Status: ID " + id + " dihapus!");
                    setSemuaTombolAktif(true);
                });
            } catch (SQLException | InterruptedException ex) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Status: Gagal menghapus!");
                    setSemuaTombolAktif(true);
                    JOptionPane.showMessageDialog(this, "Error Delete: " + ex.getMessage());
                });
            }
        }).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AplikasiDownloaderDB().setVisible(true));
    }
}