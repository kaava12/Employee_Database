import java.sql.*;
import java.util.Scanner;

public class EmployeeDatabase {
    static final String URL = "jdbc:mysql://localhost:3306/testdb";
    static final String USER = "root";
    static final String PASS = "ditter"; // change if your MySQL password is different

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(URL, USER, PASS);

            System.out.println("=======================================");
            System.out.println("       EMPLOYEE DATABASE SYSTEM        ");
            System.out.println("=======================================");

            while (true) {
                System.out.println("\n1. Add Employee");
                System.out.println("2. View Employees");
                System.out.println("3. Search by Department");
                System.out.println("4. Exit");
                System.out.print("Enter your choice: ");
                int choice = sc.nextInt();
                sc.nextLine(); // consume newline

                switch (choice) {
                    case 1 -> addEmployee(con, sc);
                    case 2 -> viewEmployees(con);
                    case 3 -> searchByDepartment(con, sc);
                    case 4 -> {
                        System.out.println("Exiting... Goodbye!");
                        con.close();
                        sc.close();
                        return;
                    }
                    default -> System.out.println("Invalid choice! Try again.");
                }
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void addEmployee(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter Employee Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Department: ");
        String dept = sc.nextLine();
        System.out.print("Enter Salary: ");
        double salary = sc.nextDouble();

        String sql = "INSERT INTO employees (name, department, salary) VALUES (?, ?, ?)";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, name);
        ps.setString(2, dept);
        ps.setDouble(3, salary);
        ps.executeUpdate();
        ps.close();

        System.out.println("Employee added successfully!");
    }

    static void viewEmployees(Connection con) throws SQLException {
        String sql = "SELECT * FROM employees";
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(sql);

        System.out.println("\nID | NAME | DEPARTMENT | SALARY");
        System.out.println("--------------------------------------");
        while (rs.next()) {
            System.out.printf("%d | %s | %s | %.2f\n",
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("department"),
                    rs.getDouble("salary"));
        }
        rs.close();
        st.close();
    }

    static void searchByDepartment(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter Department Name: ");
        String dept = sc.nextLine();
        String sql = "SELECT * FROM employees WHERE department LIKE ?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, "%" + dept + "%");
        ResultSet rs = ps.executeQuery();

        boolean found = false;
        while (rs.next()) {
            found = true;
            System.out.printf("%d | %s | %s | %.2f\n",
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("department"),
                    rs.getDouble("salary"));
        }
        if (!found) System.out.println("No employees found in that department.");

        rs.close();
        ps.close();
    }
}
