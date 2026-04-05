package main;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    CardLayout cardLayout;
    JPanel mainPanel;

    Font bigFont = new Font("Arial", Font.BOLD, 16);
    Font titleFont = new Font("Arial", Font.BOLD, 26);

    int loggedStudentId;

    public MainFrame() {

        setTitle("Student Course Registration System");
        setSize(750, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(createRolePanel(), "Role");
        mainPanel.add(createAdminLogin(), "AdminLogin");
        mainPanel.add(createAdminDashboard(), "AdminDashboard");
        mainPanel.add(createStudentLogin(), "StudentLogin");
        mainPanel.add(createSemesterPanel(), "Semester");
        mainPanel.add(createCoursePanel(), "Courses");

        add(mainPanel);
        setVisible(true);
    }

    // ROLE PANEL
    private JPanel createRolePanel() {

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        JLabel title = new JLabel("STUDENT COURSE REGISTRATION");
        title.setFont(titleFont);

        JButton admin = new JButton("Admin Login");
        JButton student = new JButton("Student Login");

        admin.setFont(bigFont);
        student.setFont(bigFont);

        gbc.insets = new Insets(15,15,15,15);

        gbc.gridy = 0;
        panel.add(title, gbc);

        gbc.gridy = 1;
        panel.add(admin, gbc);

        gbc.gridy = 2;
        panel.add(student, gbc);

        admin.addActionListener(e -> cardLayout.show(mainPanel,"AdminLogin"));
        student.addActionListener(e -> cardLayout.show(mainPanel,"StudentLogin"));

        return panel;
    }

    // ADMIN LOGIN
    private JPanel createAdminLogin() {

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        JLabel title = new JLabel("ADMIN LOGIN");
        title.setFont(titleFont);

        JTextField user = new JTextField(12);
        JPasswordField pass = new JPasswordField(12);

        JButton login = new JButton("Login");
        login.setFont(bigFont);

        gbc.insets = new Insets(10,10,10,10);

        gbc.gridwidth = 2;
        gbc.gridy = 0;
        panel.add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        panel.add(new JLabel("Username:"), gbc);

        gbc.gridx = 1;
        panel.add(user, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Password:"), gbc);

        gbc.gridx = 1;
        panel.add(pass, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        panel.add(login, gbc);

        login.addActionListener(e -> {
            if(user.getText().equals("admin") &&
                    new String(pass.getPassword()).equals("admin123")) {

                setSize(900,600);
                cardLayout.show(mainPanel,"AdminDashboard");

            } else {
                JOptionPane.showMessageDialog(this,"Invalid Admin Login");
            }
        });

        return panel;
    }

    // ADMIN DASHBOARD
    private JPanel createAdminDashboard() {

        JPanel panel = new JPanel(new GridLayout(6,1,15,15));

        JButton addStudent = new JButton("Add Student");
        JButton viewStudents = new JButton("View Students");
        JButton viewCourses = new JButton("View Courses");
        JButton viewRegistrations = new JButton("View Registrations");
        JButton deleteRegistration = new JButton("Delete Registration");
        JButton logout = new JButton("Logout");

        JButton[] buttons = {
                addStudent, viewStudents,
                viewCourses, viewRegistrations,
                deleteRegistration, logout
        };

        for(JButton b : buttons){
            b.setFont(bigFont);
            panel.add(b);
        }

        addStudent.addActionListener(e -> addStudent());
        viewStudents.addActionListener(e -> showStudents());
        viewCourses.addActionListener(e -> showCourses());
        viewRegistrations.addActionListener(e -> showRegistrations());
        deleteRegistration.addActionListener(e -> deleteRegistration());

        logout.addActionListener(e -> {
            setSize(750,480);
            cardLayout.show(mainPanel,"Role");
        });

        return panel;
    }

    // STUDENT LOGIN
    private JPanel createStudentLogin() {

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        JLabel title = new JLabel("STUDENT LOGIN");
        title.setFont(titleFont);

        JTextField user = new JTextField(12);
        JPasswordField pass = new JPasswordField(12);

        JButton login = new JButton("Login");
        login.setFont(bigFont);

        gbc.insets = new Insets(10,10,10,10);

        gbc.gridwidth = 2;
        gbc.gridy = 0;
        panel.add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        panel.add(new JLabel("Username:"), gbc);

        gbc.gridx = 1;
        panel.add(user, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Password:"), gbc);

        gbc.gridx = 1;
        panel.add(pass, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        panel.add(login, gbc);

        login.addActionListener(e -> {

            try {

                Connection con = DBConnection.getConnection();

                String sql = "SELECT * FROM students WHERE username=? AND password=?";
                PreparedStatement ps = con.prepareStatement(sql);

                ps.setString(1, user.getText());
                ps.setString(2, new String(pass.getPassword()));

                ResultSet rs = ps.executeQuery();

                if(rs.next()) {

                    loggedStudentId = rs.getInt("student_id");

                    setSize(900,600);
                    cardLayout.show(mainPanel,"Semester");

                } else {
                    JOptionPane.showMessageDialog(this,"Invalid Student Login");
                }

            } catch(Exception ex) {
                ex.printStackTrace();
            }

        });

        return panel;
    }

    // SEMESTER
    private JPanel createSemesterPanel() {

        JPanel panel = new JPanel();

        JComboBox<String> sem = new JComboBox<>(
                new String[]{"I","II","III","IV","V","VI","VII","VIII"});

        sem.setFont(bigFont);

        JButton proceed = new JButton("Proceed");
        proceed.setFont(bigFont);

        panel.add(new JLabel("Select Semester:"));
        panel.add(sem);
        panel.add(proceed);

        proceed.addActionListener(e -> {
            if(sem.getSelectedItem().equals("IV")) {
                cardLayout.show(mainPanel,"Courses");
            }
        });

        return panel;
    }

    // COURSE PANEL
    private JPanel createCoursePanel() {

        JPanel panel = new JPanel(new BorderLayout());

        JLabel title = new JLabel("COURSE REGISTRATION - IV Semester", JLabel.CENTER);
        title.setFont(titleFont);

        panel.add(title, BorderLayout.NORTH);

        String[] columns = {"S.No","Course Code","Course Name","Credits","Select"};

        Object[][] data = {
                {"1","241MA009","PROBABILITY & STATISTICS",3,false},
                {"2","241IT006","JAVA PROGRAMMING",4,false},
                {"3","241CS013","OPERATING SYSTEMS",3,false},
                {"4","241AI002","ARTIFICIAL INTELLIGENCE",3,false},
                {"5","241CS010","ADVANCED DATA STRUCTURES",3,false},
                {"6","241AI007","COMPUTER VISION",2,false},
                {"7","241CS018","ADVANCED MERN STACK",2,false}
        };

        DefaultTableModel model = new DefaultTableModel(data,columns){
            public Class<?> getColumnClass(int column){
                return column==4 ? Boolean.class : Object.class;
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(28);

        panel.add(new JScrollPane(table),BorderLayout.CENTER);

        JPanel bottom = new JPanel();

        JButton register = new JButton("Register");
        JButton logout = new JButton("Logout");

        register.setFont(bigFont);
        logout.setFont(bigFont);

        bottom.add(register);
        bottom.add(logout);

        panel.add(bottom,BorderLayout.SOUTH);

        register.addActionListener(e -> {

            try {

                Connection con = DBConnection.getConnection();

                for(int i=0;i<table.getRowCount();i++){

                    if((Boolean)table.getValueAt(i,4)){

                        String courseCode = table.getValueAt(i,1).toString();

                        String sql = "INSERT INTO registrations(student_id, course_code) VALUES (?, ?)";
                        PreparedStatement ps = con.prepareStatement(sql);

                        ps.setInt(1, loggedStudentId);
                        ps.setString(2, courseCode);

                        ps.executeUpdate();
                    }
                }

                JOptionPane.showMessageDialog(this,"Registration Successful");

            } catch(Exception ex){
                JOptionPane.showMessageDialog(this,"Already Registered!");
            }

        });

        logout.addActionListener(e -> {
            setSize(750,480);
            cardLayout.show(mainPanel,"Role");
        });

        return panel;
    }

    // DATABASE FUNCTIONS

    private void addStudent(){

        try {

            String id = JOptionPane.showInputDialog("Enter Student ID");
            String username = JOptionPane.showInputDialog("Enter Username");
            String password = JOptionPane.showInputDialog("Enter Password");
            String name = JOptionPane.showInputDialog("Enter Student Name");
            String dept = JOptionPane.showInputDialog("Enter Department");

            Connection con = DBConnection.getConnection();

            String sql = "INSERT INTO students VALUES (?, ?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, Integer.parseInt(id));
            ps.setString(2, username);
            ps.setString(3, password);
            ps.setString(4, name);
            ps.setString(5, dept);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,"Student Added!");

        } catch(Exception e){
            JOptionPane.showMessageDialog(this,"Error adding student");
        }
    }

    private void showStudents(){

        try {

            Connection con = DBConnection.getConnection();
            String sql = "SELECT * FROM students";
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            DefaultTableModel model = new DefaultTableModel(
                    new String[]{"ID","Username","Name","Department"},0);

            while(rs.next()){
                model.addRow(new Object[]{
                        rs.getInt("student_id"),
                        rs.getString("username"),
                        rs.getString("name"),
                        rs.getString("department")
                });
            }

            JTable table = new JTable(model);
            JOptionPane.showMessageDialog(this,new JScrollPane(table));

        } catch(Exception e){
            e.printStackTrace();
        }
    }

    private void showCourses(){
        JOptionPane.showMessageDialog(this,"Courses are fixed for IV Semester.");
    }

    private void showRegistrations(){

        try {

            Connection con = DBConnection.getConnection();

            String sql = "SELECT * FROM registrations";
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            DefaultTableModel model = new DefaultTableModel(
                    new String[]{"Student ID","Course Code"},0);

            while(rs.next()){
                model.addRow(new Object[]{
                        rs.getInt("student_id"),
                        rs.getString("course_code")
                });
            }

            JTable table = new JTable(model);
            JOptionPane.showMessageDialog(this,new JScrollPane(table));

        } catch(Exception e){
            e.printStackTrace();
        }
    }

    private void deleteRegistration(){

        try {

            String studentId = JOptionPane.showInputDialog("Enter Student ID");

            if(studentId == null || studentId.trim().isEmpty()){
                JOptionPane.showMessageDialog(this,"Please enter a valid Student ID");
                return;
            }

            Connection con = DBConnection.getConnection();

            String sql = "DELETE FROM registrations WHERE student_id=?";
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, Integer.parseInt(studentId));
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,"Registrations Deleted Successfully");

        } catch(Exception e){
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainFrame::new);
    }
}