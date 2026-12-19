import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Усі SQL-запити до бази даних. Використовуються PreparedStatement, щоб уникнути SQL-ін'єкцій. */
public class CompanyRepository {

    private final Connection connection;

    public CompanyRepository(Connection connection) {
        this.connection = connection;
    }

    /** Список усіх співробітників. */
    public List<Employee> getAllEmployees() throws SQLException {
        String sql = "SELECT employee_id, last_name, first_name, position, department_id "
                + "FROM employees ORDER BY employee_id";
        try (PreparedStatement st = connection.prepareStatement(sql);
             ResultSet rs = st.executeQuery()) {
            return readEmployees(rs);
        }
    }

    /** Список усіх завдань. */
    public List<Task> getAllTasks() throws SQLException {
        String sql = "SELECT task_id, description, employee_id FROM tasks ORDER BY task_id";
        try (PreparedStatement st = connection.prepareStatement(sql);
             ResultSet rs = st.executeQuery()) {
            return readTasks(rs);
        }
    }

    /** Співробітники зазначеного відділу (за назвою відділу). */
    public List<Employee> getEmployeesByDepartment(String departmentName) throws SQLException {
        String sql = "SELECT e.employee_id, e.last_name, e.first_name, e.position, e.department_id "
                + "FROM employees e JOIN departments d ON d.department_id = e.department_id "
                + "WHERE d.name = ? ORDER BY e.employee_id";
        try (PreparedStatement st = connection.prepareStatement(sql)) {
            st.setString(1, departmentName);
            try (ResultSet rs = st.executeQuery()) {
                return readEmployees(rs);
            }
        }
    }

    /** Додає завдання співробітнику і повертає згенерований номер завдання. */
    public int addTask(int employeeId, String description) throws SQLException {
        String sql = "INSERT INTO tasks (description, employee_id) VALUES (?, ?)";
        try (PreparedStatement st = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            st.setString(1, description);
            st.setInt(2, employeeId);
            st.executeUpdate();
            try (ResultSet keys = st.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    /** Завдання зазначеного співробітника. */
    public List<Task> getTasksByEmployee(int employeeId) throws SQLException {
        String sql = "SELECT task_id, description, employee_id FROM tasks "
                + "WHERE employee_id = ? ORDER BY task_id";
        try (PreparedStatement st = connection.prepareStatement(sql)) {
            st.setInt(1, employeeId);
            try (ResultSet rs = st.executeQuery()) {
                return readTasks(rs);
            }
        }
    }

    /** Видаляє співробітника (його завдання видаляються каскадно). Повертає true, якщо запис був. */
    public boolean deleteEmployee(int employeeId) throws SQLException {
        String sql = "DELETE FROM employees WHERE employee_id = ?";
        try (PreparedStatement st = connection.prepareStatement(sql)) {
            st.setInt(1, employeeId);
            return st.executeUpdate() > 0;
        }
    }

    private static List<Employee> readEmployees(ResultSet rs) throws SQLException {
        List<Employee> list = new ArrayList<>();
        while (rs.next()) {
            list.add(new Employee(rs.getInt("employee_id"), rs.getString("last_name"),
                    rs.getString("first_name"), rs.getString("position"), rs.getInt("department_id")));
        }
        return list;
    }

    private static List<Task> readTasks(ResultSet rs) throws SQLException {
        List<Task> list = new ArrayList<>();
        while (rs.next()) {
            list.add(new Task(rs.getInt("task_id"), rs.getString("description"), rs.getInt("employee_id")));
        }
        return list;
    }
}
