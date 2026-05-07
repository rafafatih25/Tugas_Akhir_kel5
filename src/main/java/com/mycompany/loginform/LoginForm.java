package com.mycompany.loginform;

import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

// ================= KONEKSI =================
class Koneksi {
    public static Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/tugas akhir_basdat",
            "root",
            ""
        );
    }
}

// ================= INTERFACE =================
interface CrudNilai {
    void tambah();
    void update();
    void hapus();
}

// ================= ABSTRACT =================
abstract class Dashboard extends JFrame {
    abstract void tampilData();
}

// ================= LOGIN =================
public class LoginForm extends JFrame {

    public static String currentUser;
    public static String currentPengguna;

    JTextField txtUser;
    JPasswordField txtPass;
    JComboBox<String> pengguna;

    LoginForm(){
        setTitle("Login Sistem Nilai");
        setSize(300,230);
        setLayout(new FlowLayout());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        txtUser = new JTextField(15);
        txtPass = new JPasswordField(15);

        pengguna = new JComboBox<>(
                new String[]{"Dosen","Asprak","Mahasiswa"}
        );

        JButton btnLogin = new JButton("Login");

        add(new JLabel("NIM / NIDN"));
        add(txtUser);
        add(new JLabel("Password"));
        add(txtPass);
        add(new JLabel("Pengguna"));
        add(pengguna);
        add(btnLogin);

        btnLogin.addActionListener(e -> login());
    }

    void login(){
        String user = txtUser.getText();
        String pass = new String(txtPass.getPassword());
        String r = pengguna.getSelectedItem().toString();

        if(user.isEmpty() || pass.isEmpty()){
            JOptionPane.showMessageDialog(null,"Tidak boleh kosong!");
            return;
        }

        try(Connection c = Koneksi.getConnection()){
            PreparedStatement ps;

            if(r.equals("Mahasiswa")){
                ps = c.prepareStatement(
                        "SELECT * FROM mahasiswa WHERE nim=? AND password=?"
                );
            } 
            else if(r.equals("Dosen")){
                ps = c.prepareStatement(
                        "SELECT * FROM dosen WHERE nidn=? AND password=?"
                );
            } 
            else {
                ps = c.prepareStatement(
                        "SELECT * FROM asprak WHERE id_asprak=? AND password=?"
                );
            }

            ps.setString(1,user);
            ps.setString(2,pass);

            ResultSet rs = ps.executeQuery();

            if(rs.next()){
                currentPengguna = r;
                Dashboard d;

                if(r.equals("Mahasiswa")){
                    currentUser = rs.getString("nim");
                    d = new DashboardMahasiswa(currentUser);
                } 
                else {
                    currentUser = r.equals("Dosen")
                            ? rs.getString("nidn")
                            : rs.getString("id_asprak");
                    d = new DashboardAdmin();
                }

                d.setVisible(true);
                dispose();
            } 
            else {
                JOptionPane.showMessageDialog(null,"Login gagal");
            }

        } catch(Exception e){
            JOptionPane.showMessageDialog(null,e.getMessage());
        }
    }

    public static void main(String[] args){
        new LoginForm().setVisible(true);
    }
}

// ================= DASHBOARD ADMIN =================
class DashboardAdmin extends Dashboard implements CrudNilai {

    JTextField txtNilai, txtPertemuan;
    JComboBox<String> cbNim, cbMk, cbJenis;
    JTable table;
    DefaultTableModel model;

    DashboardAdmin(){

        setTitle("Dashboard Nilai");
        setSize(900,500);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);

        JPanel inputPanel = new JPanel();

        txtNilai = new JTextField(5);
        txtPertemuan = new JTextField(5);

        cbNim = new JComboBox<>();
        cbMk = new JComboBox<>();

        cbJenis = new JComboBox<>(new String[]{
                "UTS","UAS","Tugas","Praktikum","Poin"
        });

        inputPanel.add(cbNim);
        inputPanel.add(cbMk);
        inputPanel.add(cbJenis);
        inputPanel.add(new JLabel("Pertemuan"));
        inputPanel.add(txtPertemuan);
        inputPanel.add(txtNilai);

        add(inputPanel, BorderLayout.NORTH);

        JButton tambahBtn = new JButton("Tambah");
        JButton updateBtn = new JButton("Update");
        JButton hapusBtn = new JButton("Delete");
        JButton refreshBtn = new JButton("Refresh");
        JButton kelolaMhsBtn = new JButton("Kelola Mahasiswa");
        JButton logoutBtn = new JButton("Logout");

        JPanel panelBtn = new JPanel();
        panelBtn.add(tambahBtn);
        panelBtn.add(updateBtn);
        panelBtn.add(hapusBtn);
        panelBtn.add(refreshBtn);
        panelBtn.add(kelolaMhsBtn);
        panelBtn.add(logoutBtn);

        add(panelBtn, BorderLayout.SOUTH);

        model = new DefaultTableModel();
        model.addColumn("ID");
        model.addColumn("NIM");
        model.addColumn("MK");
        model.addColumn("Jenis");
        model.addColumn("Pertemuan");
        model.addColumn("Nilai");
        model.addColumn("Penginput");

        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadNIM();
        loadMK();
        tampilData();

        tambahBtn.addActionListener(e->tambah());
        updateBtn.addActionListener(e->update());
        hapusBtn.addActionListener(e->hapus());
        refreshBtn.addActionListener(e->tampilData());
        logoutBtn.addActionListener(e->logout());

        // hanya DOSEN yang bisa melihat tombol
        if(!LoginForm.currentPengguna.equals("Dosen")){
            kelolaMhsBtn.setVisible(false);
        }

        // hanya DOSEN yang bisa membuka
        kelolaMhsBtn.addActionListener(e -> {
            if(LoginForm.currentPengguna.equals("Dosen")){
                new KelolaMahasiswa();
            }else{
                JOptionPane.showMessageDialog(null,
                        "Hanya Dosen yang bisa mengelola mahasiswa");
            }
        });
    }

    void loadNIM(){
        try(Connection c = Koneksi.getConnection()){
            ResultSet rs = c.createStatement()
                    .executeQuery("SELECT nim FROM mahasiswa");

            while(rs.next()){
                cbNim.addItem(rs.getString("nim"));
            }
        }catch(Exception e){
            JOptionPane.showMessageDialog(null,e.getMessage());
        }
    }

    void loadMK(){
        try(Connection c = Koneksi.getConnection()){
            ResultSet rs = c.createStatement()
                    .executeQuery("SELECT kode_mk FROM mata_kuliah");

            while(rs.next()){
                cbMk.addItem(rs.getString("kode_mk"));
            }
        }catch(Exception e){
            JOptionPane.showMessageDialog(null,e.getMessage());
        }
    }

    @Override
    public void tampilData(){
        model.setRowCount(0);

        try(Connection c = Koneksi.getConnection()){

            String sql =
                "SELECT n.*, " +
                "COALESCE(d.nama_dosen, a.nama_asprak) AS nama_penginput, " +
                "CASE " +
                "WHEN d.nama_dosen IS NOT NULL THEN 'Dosen' " +
                "WHEN a.nama_asprak IS NOT NULL THEN 'Asprak' " +
                "ELSE '-' END AS role_penginput " +
                "FROM nilai n " +
                "LEFT JOIN dosen d ON n.nidn = d.nidn " +
                "LEFT JOIN asprak a ON n.id_asprak = a.id_asprak";

            ResultSet rs = c.createStatement().executeQuery(sql);

            while(rs.next()){
                String penginput = rs.getString("role_penginput")
                        + " : " + rs.getString("nama_penginput");

                model.addRow(new Object[]{
                        rs.getInt("id_nilai"),
                        rs.getString("nim"),
                        rs.getString("kode_mk"),
                        rs.getString("jenis"),
                        rs.getInt("pertemuan"),
                        rs.getInt("nilai"),
                        penginput
                });
            }

        }catch(Exception e){
            JOptionPane.showMessageDialog(null,e.getMessage());
        }
    }

    @Override
    public void tambah(){
        try(Connection c = Koneksi.getConnection()){
            PreparedStatement ps = c.prepareStatement(
            "INSERT INTO nilai(nim,kode_mk,jenis,pertemuan,nilai,nidn,id_asprak) VALUES(?,?,?,?,?,?,?)");

            ps.setString(1, cbNim.getSelectedItem().toString());
            ps.setString(2, cbMk.getSelectedItem().toString());
            ps.setString(3, cbJenis.getSelectedItem().toString());
            ps.setInt(4, Integer.parseInt(txtPertemuan.getText()));
            ps.setInt(5, Integer.parseInt(txtNilai.getText()));

            if(LoginForm.currentPengguna.equals("Dosen")){
                ps.setString(6,LoginForm.currentUser);
                ps.setNull(7,Types.VARCHAR);
            } else {
                ps.setNull(6,Types.VARCHAR);
                ps.setString(7,LoginForm.currentUser);
            }

            ps.executeUpdate();
            tampilData();

        }catch(Exception e){
            JOptionPane.showMessageDialog(null,e.getMessage());
        }
    }

    @Override
    public void update(){
        try(Connection c = Koneksi.getConnection()){
            PreparedStatement ps = c.prepareStatement(
            "UPDATE nilai SET nilai=? WHERE nim=? AND kode_mk=? AND jenis=? AND pertemuan=?");

            ps.setInt(1, Integer.parseInt(txtNilai.getText()));
            ps.setString(2, cbNim.getSelectedItem().toString());
            ps.setString(3, cbMk.getSelectedItem().toString());
            ps.setString(4, cbJenis.getSelectedItem().toString());
            ps.setInt(5, Integer.parseInt(txtPertemuan.getText()));

            ps.executeUpdate();
            tampilData();

        }catch(Exception e){
            JOptionPane.showMessageDialog(null,e.getMessage());
        }
    }

    @Override
    public void hapus(){
        try(Connection c = Koneksi.getConnection()){
            PreparedStatement ps = c.prepareStatement(
            "DELETE FROM nilai WHERE nim=? AND kode_mk=? AND jenis=? AND pertemuan=?");

            ps.setString(1, cbNim.getSelectedItem().toString());
            ps.setString(2, cbMk.getSelectedItem().toString());
            ps.setString(3, cbJenis.getSelectedItem().toString());
            ps.setInt(4, Integer.parseInt(txtPertemuan.getText()));

            ps.executeUpdate();
            tampilData();

        }catch(Exception e){
            JOptionPane.showMessageDialog(null,e.getMessage());
        }
    }

    void logout(){
        dispose();
        new LoginForm().setVisible(true);
    }
}

// ================= DASHBOARD MAHASISWA =================
class DashboardMahasiswa extends Dashboard {

    JTable table;
    DefaultTableModel model;
    String nim;

    DashboardMahasiswa(String nim){
        this.nim=nim;

        setTitle("Nilai Mahasiswa");
        setSize(500,500);
        setLayout(new FlowLayout());
        setLocationRelativeTo(null);

        model=new DefaultTableModel();
        model.addColumn("MK");
        model.addColumn("Jenis");
        model.addColumn("Pertemuan");
        model.addColumn("Nilai");

        table=new JTable(model);

        JButton refresh = new JButton("Refresh");
        JButton logout = new JButton("Logout");

        add(new JScrollPane(table));
        add(refresh);
        add(logout);

        refresh.addActionListener(e->tampilData());
        logout.addActionListener(e->logout());

        tampilData();
    }

    @Override
    void tampilData(){
        model.setRowCount(0);

        try(Connection c = Koneksi.getConnection()){
            PreparedStatement ps = c.prepareStatement(
                    "SELECT * FROM nilai WHERE nim=?");

            ps.setString(1,nim);
            ResultSet rs = ps.executeQuery();

            while(rs.next()){
                model.addRow(new Object[]{
                        rs.getString("kode_mk"),
                        rs.getString("jenis"),
                        rs.getInt("pertemuan"),
                        rs.getInt("nilai")
                });
            }

        }catch(Exception e){
            JOptionPane.showMessageDialog(null,e.getMessage());
        }
    }

    void logout(){
        dispose();
        new LoginForm().setVisible(true);
    }
}

// ================= KELOLA MAHASISWA =================
class KelolaMahasiswa extends JFrame implements CrudNilai {

    // encapsulation
    private JTextField txtNim, txtNama, txtPass;
    JTable table;
    DefaultTableModel model;

    KelolaMahasiswa(){
        setTitle("Kelola Mahasiswa");
        setSize(600,400);
        setLayout(new FlowLayout());
        setLocationRelativeTo(null);

        txtNim = new JTextField(10);
        txtNama = new JTextField(10);
        txtPass = new JTextField(10);

        JButton tambah = new JButton("Tambah");
        JButton update = new JButton("Update");
        JButton hapus = new JButton("Hapus");
        JButton refresh = new JButton("Refresh");

        model = new DefaultTableModel();
        model.addColumn("NIM");
        model.addColumn("Nama");
        model.addColumn("Password");

        table = new JTable(model);
        add(new JLabel("NIM"));
        add(txtNim);
        add(new JLabel("Nama"));
        add(txtNama);
        add(new JLabel("Password"));
        add(txtPass);
        add(tambah);
        add(update);
        add(hapus);
        add(refresh);
        add(new JScrollPane(table));

        tampilData();
        tambah.addActionListener(e -> tambah());
        update.addActionListener(e -> update());
        hapus.addActionListener(e -> hapus());
        refresh.addActionListener(e -> tampilData());

        setVisible(true);
    }

    // getter dan setter
    public JTextField getTxtNim() {
        return txtNim;
    }
    public void setTxtNim(JTextField txtNim) {
        this.txtNim = txtNim;
    }
    public JTextField getTxtNama() {
        return txtNama;
    }
    public void setTxtNama(JTextField txtNama) {
        this.txtNama = txtNama;
    }
    public JTextField getTxtPass() {
        return txtPass;
    }

    public void setTxtPass(JTextField txtPass) {
        this.txtPass = txtPass;
    }

    void tampilData(){
        model.setRowCount(0);
        try(Connection c = Koneksi.getConnection()){
            ResultSet rs = c.createStatement()
                    .executeQuery("SELECT * FROM mahasiswa");

            while(rs.next()){
                model.addRow(new Object[]{
                        rs.getString("nim"),
                        rs.getString("nama"),
                        rs.getString("password")
                });
            }

        }catch(Exception e){
            JOptionPane.showMessageDialog(null,e.getMessage());
        }
    }

    @Override
    public void tambah(){
        try(Connection c = Koneksi.getConnection()){

            PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO mahasiswa VALUES(?,?,?)");
            ps.setString(1, getTxtNim().getText());
            ps.setString(2, getTxtNama().getText());
            ps.setString(3, getTxtPass().getText());
            ps.executeUpdate();
            tampilData();

        }catch(Exception e){
            JOptionPane.showMessageDialog(null,e.getMessage());
        }
    }

    @Override
    public void update(){

        try(Connection c = Koneksi.getConnection()){
            PreparedStatement ps = c.prepareStatement(
                    "UPDATE mahasiswa SET nama=?, password=? WHERE nim=?");

            ps.setString(1, getTxtNama().getText());
            ps.setString(2, getTxtPass().getText());
            ps.setString(3, getTxtNim().getText());
            ps.executeUpdate();
            tampilData();

        }catch(Exception e){
            JOptionPane.showMessageDialog(null,e.getMessage());
        }
    }

    @Override
    public void hapus(){

        try(Connection c = Koneksi.getConnection()){
            PreparedStatement ps = c.prepareStatement(
                    "DELETE FROM mahasiswa WHERE nim=?");
            ps.setString(1, getTxtNim().getText());
            ps.executeUpdate();
            tampilData();

        }catch(Exception e){
            JOptionPane.showMessageDialog(null,e.getMessage());
        }
    }
}