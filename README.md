# Download Manager & Riwayat Database (Java Swing, Thread & JDBC)



Aplikasi desktop berbasis Java yang menggabungkan simulasi pengunduh multi-file paralel (Multi-Threading) dengan pencatatan riwayat ke database MySQL menggunakan pola Data Access Object (DAO) dan Transaction.



## Struktur Project

* `AplikasiDownloaderDB.java` — Menangani antarmuka pengguna (GUI Swing) dan manajemen eksekusi Thread di latar belakang.

* `DownloadDAO.java` — Menangani seluruh operasi CRUD database MySQL (`Connection`, `PreparedStatement`, `Transaction`, `ResultSet`).



## IMPLEMENTASI



1. GUI

- **JFrame**, digunakan sebagai jendela utama aplikasi yang menampung panel pengunduh, tabel riwayat, dan tombol kontrol dengan syntax `public class AplikasiDownloaderDB extends JFrame` dan `setTitle("Download Manager & Riwayat Database")`.
<div align="center">
  <img width="352" height="34" alt="image" src="https://github.com/user-attachments/assets/926a680c-d52c-4d7b-8035-20c30721e752" />
</div>



- **JPanel**, digunakan sebagai wadah pengelompokan komponen berdasarkan area tata letak (`BorderLayout` dan `GridLayout`) dengan syntax `JPanel panelAtas = new JPanel(new GridLayout(4, 1, 8, 8));` dan `JPanel panelBawah = new JPanel(new BorderLayout(8, 8));`.
<div align="center">
  <img width="590" height="44" alt="image" src="https://github.com/user-attachments/assets/a9081c28-07c5-42cb-9e75-b7d898c7f1d1" />
</div>


- **JProgressBar**, digunakan untuk menampilkan indikator persentase proses pengunduhan setiap file secara visual dengan syntax `JProgressBar bar = new JProgressBar(0, 100);` dan `bar.setStringPainted(true);`.
<div align="center">
  <img width="376" height="119" alt="image" src="https://github.com/user-attachments/assets/66009fc9-b759-4ba4-b676-0b1605a82f5a" />
</div>


- **JTable & DefaultTableModel**, digunakan untuk menampilkan data riwayat unduhan dari database dalam bentuk baris dan kolom dengan syntax `modelTabel = new DefaultTableModel(kolom, 0);` dan `tabelRiwayat = new JTable(modelTabel);`.
<div align="center">
  <img width="391" height="78" alt="image" src="https://github.com/user-attachments/assets/f810f011-fa8b-4731-af40-98929d16e732" />
</div>


- **JButton & JLabel**, digunakan sebagai tombol pemicu aksi CRUD dan label indikator status real-time (`"Downloading..."`, `"Saving..."`, `"Updating..."`, `"Deleting..."`) dengan syntax `btnDownload = new JButton("Mulai Download & Simpan ke DB");` dan `lblStatus = new JLabel("Status: Siap");`.
<div align="center">
  <img width="419" height="51" alt="image" src="https://github.com/user-attachments/assets/41eaecb2-93c9-4a6d-914d-1dc9fb48647c" />
</div>

2. THREAD

- **Runnable & Multi-Thread Download**, digunakan untuk menjalankan pengunduhan tiga file secara paralel di latar belakang agar tampilan aplikasi tidak macet dengan syntax `new Thread(new TugasDownload(bar1, FILE_1, 30)).start();` dan `implements Runnable`.
<div align="center">
  <img width="384" height="67" alt="image" src="https://github.com/user-attachments/assets/8f99b0ea-2fd1-41fe-b39e-d69e50ac9d5e" />
</div>


- **Database on Background Thread**, digunakan untuk menjalankan operasi CRUD (simpan, muat, update, hapus) di luar UI Thread setelah tombol dinonaktifkan dan status diubah dengan syntax `new Thread(() -> { dao.simpanBatchDownload(...); ... }).start();`.
<div align="center">
  <img width="528" height="85" alt="image" src="https://github.com/user-attachments/assets/0c40aaeb-1b88-469d-8990-89a48413cf30" />
</div>

- **SwingUtilities.invokeLater()**, digunakan untuk memperbarui komponen GUI (`JProgressBar`, `JTable`, `JLabel`, dan mengaktifkan kembali `JButton`) secara aman dari dalam background thread dengan syntax `SwingUtilities.invokeLater(() -> { perbaruiIsiTabel(dataTerbaru); ... });`.
<div align="center">
  <img width="531" height="44" alt="image" src="https://github.com/user-attachments/assets/d0819f3d-a0f9-440f-a6b0-5b5c0aaa14d1" />
</div>


3. DATABASE

- **Connection & PreparedStatement (DAO)**, digunakan untuk membangun koneksi ke database MySQL dan menyusun query SQL berparameter secara aman dengan syntax `DriverManager.getConnection(URL, USER, PASSWORD)` dan `conn.prepareStatement(sql)`.
<div align="center">
  <img width="411" height="57" alt="image" src="https://github.com/user-attachments/assets/b178fdfc-cad1-4fd1-98d5-d20e25fab63a" />
</div>

- **Database Transaction (Commit & Rollback)**, digunakan untuk menjaga integritas data saat operasi tulis (`INSERT`, `UPDATE`, `DELETE`) dengan syntax `conn.setAutoCommit(false);`, `conn.commit();`, dan `conn.rollback();`.
<div align="center">
  <img width="362" height="66" alt="image" src="https://github.com/user-attachments/assets/38b222bf-2ca5-46bb-b2d3-77bfd4bafe3c" />
</div>


- **ResultSet**, digunakan untuk membaca hasil query `SELECT` baris demi baris dari database agar dapat dimuat ke `JTable` dengan syntax `ResultSet rs = ps.executeQuery()` dan `while (rs.next())`.
<div align="center">
  <img width="371" height="65" alt="image" src="https://github.com/user-attachments/assets/c16b1f7f-377a-4638-a4f4-1c025406b8e9" />
</div>
