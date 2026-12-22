import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class UlangTahunGUI extends JFrame {
    private final UlangTahunDAO dao = new UlangTahunDAO();

    private final JTextField tfNama = new JTextField(20);
    private final JTextField tfUcapan = new JTextField(20);
    private final JTextField tfCari = new JTextField(18);

    private final JButton btnAdd = new JButton("Add");
    private final JButton btnUpdate = new JButton("Update");
    private final JButton btnSapa = new JButton("Sapa");
    private final JButton btnCari = new JButton("Cari");
    private final JButton btnDelete = new JButton("Delete");
    private final JButton btnRefresh = new JButton("Refresh");
    private final JButton btnClear = new JButton("Clear");

    private final JCheckBox chkSafeMode = new JCheckBox("Safe Mode (PreparedStatement)", true);
    private final JLabel lblHasil = new JLabel("Tulis nama dulu.");
    private final JLabel lblStatus = new JLabel("Status: Ready");

    private final DefaultTableModel tableModel;
    private final JTable table;
    private int selectedId = -1;

    public UlangTahunGUI() {
        super("Aku Ulang Tahun - JDBC + Thread + SQL Injection");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(740, 500);
        setMinimumSize(new Dimension(640, 420));

        tableModel = new DefaultTableModel(new Object[]{"ID", "Nama", "Ucapan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(160);
        table.getColumnModel().getColumn(2).setPreferredWidth(460);

        lblHasil.setFont(lblHasil.getFont().deriveFont(Font.BOLD));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Data Ulang Tahun"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0; g.weightx = 0;
        formPanel.add(new JLabel("Nama:"), g);
        g.gridx = 1; g.gridy = 0; g.weightx = 1;
        formPanel.add(tfNama, g);
        g.gridx = 2; g.gridy = 0; g.weightx = 0;
        formPanel.add(btnAdd, g);

        g.gridx = 0; g.gridy = 1; g.weightx = 0;
        formPanel.add(new JLabel("Ucapan:"), g);
        g.gridx = 1; g.gridy = 1; g.weightx = 1;
        formPanel.add(tfUcapan, g);
        g.gridx = 2; g.gridy = 1; g.weightx = 0;
        formPanel.add(btnUpdate, g);

        g.gridx = 0; g.gridy = 2; g.weightx = 0;
        formPanel.add(new JLabel("Sapaan:"), g);
        g.gridx = 1; g.gridy = 2; g.weightx = 1;
        formPanel.add(lblHasil, g);
        g.gridx = 2; g.gridy = 2; g.weightx = 0;
        formPanel.add(btnSapa, g);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Pencarian & Demo SQL Injection"));
        searchPanel.add(new JLabel("Cari Nama:"));
        searchPanel.add(tfCari);
        searchPanel.add(btnCari);
        searchPanel.add(chkSafeMode);

        JPanel topPanel = new JPanel(new BorderLayout(0, 8));
        topPanel.add(formPanel, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnClear);

        JPanel bottomPanel = new JPanel(new BorderLayout(0, 6));
        bottomPanel.add(buttonPanel, BorderLayout.NORTH);
        bottomPanel.add(lblStatus, BorderLayout.SOUTH);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(10, 10, 10, 10));
        root.add(topPanel, BorderLayout.NORTH);
        root.add(new JScrollPane(table), BorderLayout.CENTER);
        root.add(bottomPanel, BorderLayout.SOUTH);

        setContentPane(root);
        setLocationRelativeTo(null);

        initEvents();
    }

    private void initEvents() {
        btnSapa.addActionListener(e -> previewSapaan());
        btnAdd.addActionListener(e -> addData());
        btnUpdate.addActionListener(e -> updateData());
        btnDelete.addActionListener(e -> deleteData());
        btnRefresh.addActionListener(e -> loadData());
        btnClear.addActionListener(e -> {
            clearForm();
            lblStatus.setText("Status: Form dibersihkan.");
        });
        btnCari.addActionListener(e -> searchData());
        tfCari.addActionListener(e -> searchData());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int row = table.getSelectedRow();
            if (row >= 0 && row < tableModel.getRowCount()) {
                selectedId = (int) tableModel.getValueAt(row, 0);
                tfNama.setText(String.valueOf(tableModel.getValueAt(row, 1)));
                tfUcapan.setText(String.valueOf(tableModel.getValueAt(row, 2)));
                lblHasil.setText(String.valueOf(tableModel.getValueAt(row, 2)));
            } else {
                selectedId = -1;
            }
        });
    }

    private String buildUcapan(String nama, String ucapanInput) {
        return ucapanInput.isEmpty()
                ? "Selamat ulang tahun, " + nama + "."
                : ucapanInput;
    }

    private void previewSapaan() {
        String nama = tfNama.getText().trim();
        String ucapanInput = tfUcapan.getText().trim();
        if (nama.isEmpty()) {
            lblHasil.setText("Namanya masih kosong mas.");
            return;
        }
        lblHasil.setText(buildUcapan(nama, ucapanInput));
    }

    private void loadData() {
        setBusy(true, "Loading...");
        new Thread(() -> {
            try {
                List<UlangTahun> list = dao.getAll();
                SwingUtilities.invokeLater(() -> {
                    populateTable(list);
                    setBusy(false, "Total data: " + list.size());
                });
            } catch (SQLException ex) {
                SwingUtilities.invokeLater(() -> handleDbError("Gagal memuat data", ex));
            }
        }, "db-load").start();
    }

    private void addData() {
        String nama = tfNama.getText().trim();
        String ucapanInput = tfUcapan.getText().trim();

        if (nama.isEmpty()) {
            lblHasil.setText("Namanya masih kosong mas.");
            JOptionPane.showMessageDialog(this, "Nama tidak boleh kosong.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        final String ucapan = buildUcapan(nama, ucapanInput);
        setBusy(true, "Saving...");

        new Thread(() -> {
            try {
                Thread.sleep(600);
                UlangTahun item = new UlangTahun(nama, ucapan);
                dao.insert(item);
                List<UlangTahun> list = dao.getAll();
                SwingUtilities.invokeLater(() -> {
                    populateTable(list);
                    clearForm();
                    lblHasil.setText(ucapan);
                    setBusy(false, "Berhasil menambah data (ID: " + item.getId() + ").");
                });
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                SwingUtilities.invokeLater(() -> setBusy(false, "Operasi dibatalkan."));
            } catch (SQLException ex) {
                SwingUtilities.invokeLater(() -> handleDbError("Gagal menambah data", ex));
            }
        }, "db-add").start();
    }

    private void updateData() {
        final int id = selectedId;
        if (id == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris di tabel yang ingin diubah dulu.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String nama = tfNama.getText().trim();
        String ucapanInput = tfUcapan.getText().trim();

        if (nama.isEmpty()) {
            lblHasil.setText("Namanya masih kosong mas.");
            JOptionPane.showMessageDialog(this, "Nama tidak boleh kosong.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        final String ucapan = buildUcapan(nama, ucapanInput);
        setBusy(true, "Updating...");

        new Thread(() -> {
            try {
                Thread.sleep(600);
                boolean updated = dao.update(new UlangTahun(id, nama, ucapan));
                List<UlangTahun> list = dao.getAll();
                SwingUtilities.invokeLater(() -> {
                    populateTable(list);
                    clearForm();
                    if (updated) {
                        lblHasil.setText(ucapan);
                        setBusy(false, "Berhasil mengubah data (ID: " + id + ").");
                    } else {
                        setBusy(false, "Data ID " + id + " tidak ditemukan di database.");
                    }
                });
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                SwingUtilities.invokeLater(() -> setBusy(false, "Operasi dibatalkan."));
            } catch (SQLException ex) {
                SwingUtilities.invokeLater(() -> handleDbError("Gagal mengubah data", ex));
            }
        }, "db-update").start();
    }

    private void deleteData() {
        final int id = selectedId;
        if (id == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris di tabel yang ingin dihapus dulu.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String nama = tfNama.getText().trim();
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Hapus data \"" + nama + "\" (ID: " + id + ")?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        setBusy(true, "Deleting...");
        new Thread(() -> {
            try {
                Thread.sleep(600);
                boolean deleted = dao.delete(id);
                List<UlangTahun> list = dao.getAll();
                SwingUtilities.invokeLater(() -> {
                    populateTable(list);
                    clearForm();
                    setBusy(false, deleted
                        ? "Berhasil menghapus data (ID: " + id + ")."
                        : "Data ID " + id + " tidak ditemukan di database.");
                });
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                SwingUtilities.invokeLater(() -> setBusy(false, "Operasi dibatalkan."));
            } catch (SQLException ex) {
                SwingUtilities.invokeLater(() -> handleDbError("Gagal menghapus data", ex));
            }
        }, "db-delete").start();
    }

    private void searchData() {
        final String keyword = tfCari.getText().trim();
        final boolean safeMode = chkSafeMode.isSelected();

        if (keyword.isEmpty()) {
            loadData();
            return;
        }

        setBusy(true, safeMode ? "Searching (SAFE)..." : "Searching (VULNERABLE)...");
        new Thread(() -> {
            try {
                List<UlangTahun> list = safeMode
                        ? dao.searchSafe(keyword)
                        : dao.searchVulnerable(keyword);
                SwingUtilities.invokeLater(() -> {
                    populateTable(list);
                    String mode = safeMode ? "SAFE" : "VULNERABLE";
                    setBusy(false, "Hasil pencarian [" + mode + "]: " + list.size() + " baris.");
                });
            } catch (SQLException ex) {
                SwingUtilities.invokeLater(() -> handleDbError("Gagal mencari data", ex));
            }
        }, "db-search").start();
    }

    private void populateTable(List<UlangTahun> list) {
        tableModel.setRowCount(0);
        for (UlangTahun item : list) {
            tableModel.addRow(new Object[]{
                item.getId(),
                item.getNama(),
                item.getUcapan()
            });
        }
    }

    private void clearForm() {
        selectedId = -1;
        tfNama.setText("");
        tfUcapan.setText("");
        table.clearSelection();
        lblHasil.setText("Tulis nama dulu.");
    }

    private void setBusy(boolean busy, String statusText) {
        boolean enabled = !busy;
        btnAdd.setEnabled(enabled);
        btnUpdate.setEnabled(enabled);
        btnSapa.setEnabled(enabled);
        btnCari.setEnabled(enabled);
        btnDelete.setEnabled(enabled);
        btnRefresh.setEnabled(enabled);
        btnClear.setEnabled(enabled);
        chkSafeMode.setEnabled(enabled);
        tfNama.setEnabled(enabled);
        tfUcapan.setEnabled(enabled);
        tfCari.setEnabled(enabled);
        table.setEnabled(enabled);
        lblStatus.setText("Status: " + statusText);
    }

    private void handleDbError(String title, SQLException ex) {
        setBusy(false, "Error - " + ex.getMessage());
        JOptionPane.showMessageDialog(
            this,
            title + ":\n" + ex.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UlangTahunGUI gui = new UlangTahunGUI();
            gui.setVisible(true);
            gui.loadData();
        });
    }
}