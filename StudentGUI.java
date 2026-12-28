import java.awt.*;
import java.util.Locale;
import javax.swing.*;

public class StudentGUI extends JPanel {
    private Student student;
    private JTextField id = new JTextField();
    private JTextField name = new JTextField();
    private JTextField department = new JTextField();
    private JTextField course = new JTextField(12);
    private JButton create = new JButton("Create Student");
    private JButton register = new JButton("Add Course");
    private JButton drop = new JButton("Drop Course");
    private DefaultListModel<String> courses = new DefaultListModel<>();
    private JList<String> list = new JList<>(courses);
    private JLabel message = new JLabel("Enter student details first.");

    public StudentGUI() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridLayout(4, 2, 6, 6));
        form.add(new JLabel("Student ID"));
        form.add(id);
        form.add(new JLabel("Full name"));
        form.add(name);
        form.add(new JLabel("Department"));
        form.add(department);
        form.add(create);
        JButton reset = new JButton("New Student");
        form.add(reset);
        add(form, BorderLayout.NORTH);

        JPanel buttons = new JPanel();
        buttons.add(new JLabel("Course code"));
        buttons.add(course);
        buttons.add(register);
        buttons.add(drop);

        JPanel center = new JPanel(new BorderLayout());
        center.add(buttons, BorderLayout.NORTH);
        list.setVisibleRowCount(6);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(BorderFactory.createTitledBorder("Registered courses"));
        center.add(scroll);
        add(center);
        add(message, BorderLayout.SOUTH);

        setStudentReady(false);
        create.addActionListener(e -> createStudent());
        register.addActionListener(e -> addCourse());
        course.addActionListener(e -> addCourse());
        list.addListSelectionListener(e -> drop.setEnabled(!list.isSelectionEmpty()));
        drop.addActionListener(e -> dropCourse());
        reset.addActionListener(e -> {
            if (student != null && !confirm("Clear this student and all courses?")) return;
            student = null;
            id.setText("");
            name.setText("");
            department.setText("");
            course.setText("");
            courses.clear();
            setStudentReady(false);
            message.setText("Enter student details first.");
        });
    }

    private void setStudentReady(boolean ready) {
        id.setEditable(!ready);
        name.setEditable(!ready);
        department.setEditable(!ready);
        create.setEnabled(!ready);
        course.setEnabled(ready);
        register.setEnabled(ready);
        drop.setEnabled(false);
    }

    private void createStudent() {
        int number;
        try {
            number = Integer.parseInt(id.getText().trim());
        } catch (NumberFormatException ex) {
            message.setText("Enter a valid student ID.");
            return;
        }
        if (number <= 0 || name.getText().isBlank() || department.getText().isBlank()) {
            message.setText("Enter a positive ID, name and department.");
            return;
        }
        student = new Student(number, name.getText().trim(), department.getText().trim());
        setStudentReady(true);
        message.setText("Student created. You can now add courses.");
        course.requestFocusInWindow();
    }

    private void addCourse() {
        String code = course.getText().trim().toUpperCase(Locale.ROOT);
        if (!code.matches("[A-Z0-9][A-Z0-9_-]{0,23}")) {
            message.setText("Enter a course code, for example AII003.");
        } else if (student.registerCourse(code)) {
            courses.addElement(code);
            message.setText(code + " added.");
            course.setText("");
        } else {
            message.setText("This course is already registered.");
        }
    }

    private void dropCourse() {
        String code = list.getSelectedValue();
        if (code != null && confirm("Drop " + code + "?") && student.dropCourse(code)) {
            courses.removeElement(code);
            message.setText(code + " dropped.");
        }
    }

    boolean confirm(String question) {
        return JOptionPane.showConfirmDialog(this, question, "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Student Registration");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new StudentGUI());
            frame.pack();
            frame.setMinimumSize(frame.getSize());
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
