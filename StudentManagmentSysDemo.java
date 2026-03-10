import java.sql.*;
import java.util.Scanner;

public class StudentManagmentSysDemo {

    public static void main(String[] args) {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("Driver not found.");
            e.printStackTrace();
            return;
        }
        // try with (automatically closes the resources that are created in try(HERE ){}
        try (
                Connection con = DriverManager.getConnection(
                        DBConfigStudentDB.getUrl(),
                        DBConfigStudentDB.getUser(),
                        DBConfigStudentDB.getPass()
                );
                Scanner sc = new Scanner(System.in)
        ) {

            while (true) {

                System.out.println("\n===== Student Management System =====");
                System.out.println("1. Add Student");
                System.out.println("2. View All Students");
                System.out.println("3. Search Student by Roll Number");
                System.out.println("4. Update Student Marks");
                System.out.println("5. Delete Student");
                System.out.println("6. Exit");
                System.out.print("Enter your choice: ");

                int choice = sc.nextInt();

                switch (choice) {

                    case 1:
                        addStudent(con, sc);
                        break;

                    case 2:
                        viewStudents(con);
                        break;

                    case 3:
                        searchStudent(con, sc);
                        break;

                    case 4:
                        updateMarks(con, sc);
                        break;

                    case 5:
                        deleteStudent(con, sc);
                        break;

                    case 6:
                        System.out.println("Exiting...");
                        return;

                    default:
                        System.out.println("Invalid choice!");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void addStudent(Connection con, Scanner sc) {

        String query = "INSERT INTO student VALUES (?, ?, ?)";

        try {

            System.out.print("Enter Roll No: ");
            int rollno = sc.nextInt();
//     Rule:     If nextLine() comes after nextInt()/nextDouble() → clear buffer
            sc.nextLine(); // REMOVE THE left NEXTLINE CHARECTER from buffer

            System.out.print("Enter Name: ");
            String name = sc.nextLine();

            System.out.print("Enter Marks: ");
            double marks = sc.nextDouble();
            sc.nextLine();   // consume leftover newline (not necessay but recommended practice since we are using
            // nextInt() for taking choice
            // ehcih automatically skipps tabs, newlines, spaces
            try (PreparedStatement ps = con.prepareStatement(query)) {

                ps.setInt(1, rollno);
                ps.setString(2, name);
                ps.setDouble(3, marks);

                ps.executeUpdate();

                System.out.println("Student added successfully!");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void viewStudents(Connection con) {

        String query = "SELECT * FROM student";

        try (
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery(query)
        ) {

            while (rs.next()) {

                System.out.println(
                        rs.getInt("rollno") + " " +
                                rs.getString("name") + " " +
                                rs.getDouble("marks")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void searchStudent(Connection con, Scanner sc) {

        String query = "SELECT * FROM student WHERE rollno = ?";

        try {

            System.out.print("Enter Roll No to search: ");
            int roll = sc.nextInt();

            try (PreparedStatement ps = con.prepareStatement(query)) {

                ps.setInt(1, roll);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        System.out.println("Roll No: " + rs.getInt("rollno"));
                        System.out.println("Name: " + rs.getString("name"));
                        System.out.println("Marks: " + rs.getDouble("marks"));
                    } else {
                        System.out.println("Student not found.");
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void updateMarks(Connection con, Scanner sc) {

        String query = "UPDATE student SET marks = ? WHERE rollno = ?";

        try {

            System.out.print("Enter Roll No: ");
            int roll = sc.nextInt();

            System.out.print("Enter New Marks: ");
            double marks = sc.nextDouble();

            try (PreparedStatement ps = con.prepareStatement(query)) {

                ps.setDouble(1, marks);
                ps.setInt(2, roll);

                int rows = ps.executeUpdate();

                if (rows > 0)
                    System.out.println("Marks updated successfully!");
                else
                    System.out.println("Student not found.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void deleteStudent(Connection con, Scanner sc) {

        String query = "DELETE FROM student WHERE rollno = ?";

        try {

            System.out.print("Enter Roll No to delete: ");
            int roll = sc.nextInt();

            try (PreparedStatement ps = con.prepareStatement(query)) {

                ps.setInt(1, roll);

                int rows = ps.executeUpdate();

                if (rows > 0)
                    System.out.println("Student deleted successfully!");
                else
                    System.out.println("Student not found.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        catch (Exception e){
            e.printStackTrace();
        }   
    }
}