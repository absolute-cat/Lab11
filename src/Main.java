import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Консольна програма до лабораторної роботи №11 (бази даних).
 * Підключається до БД, виконує шість запитів і виводить результати.
 * Необов'язковий аргумент — шлях до файлу властивостей (за замовчуванням db.properties).
 */
public class Main {

    private static final PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);

    private static final String DEPARTMENT = "Розробка";
    private static final int EMPLOYEE_ID = 3;
    private static final String NEW_TASK = "Перевірити регресію після релізу";
    private static final int EMPLOYEE_TO_DELETE = 7;

    public static void main(String[] args) {
        String propertiesPath = args.length > 0 ? args[0] : "db.properties";
        try {
            DatabaseConnection db = new DatabaseConnection(propertiesPath);
            try (Connection connection = db.open()) {
                out.println("З'єднання з базою даних встановлено.");
                run(new CompanyRepository(connection));
            }
        } catch (IOException e) {
            out.println("Не вдалося прочитати файл властивостей: " + e.getMessage());
        } catch (SQLException e) {
            out.println("Помилка роботи з базою даних: " + e.getMessage());
        }
    }

    private static void run(CompanyRepository repo) throws SQLException {
        out.println("\n1. Усі співробітники:");
        printEmployees(repo.getAllEmployees());

        out.println("\n2. Усі завдання:");
        printTasks(repo.getAllTasks());

        out.println("\n3. Співробітники відділу \"" + DEPARTMENT + "\":");
        printEmployees(repo.getEmployeesByDepartment(DEPARTMENT));

        out.println("\n4. Додаємо завдання співробітнику №" + EMPLOYEE_ID + ":");
        int taskId = repo.addTask(EMPLOYEE_ID, NEW_TASK);
        out.println("  Додано завдання №" + taskId + ": " + NEW_TASK);

        out.println("\n5. Завдання співробітника №" + EMPLOYEE_ID + ":");
        printTasks(repo.getTasksByEmployee(EMPLOYEE_ID));

        out.println("\n6. Видаляємо співробітника №" + EMPLOYEE_TO_DELETE + ":");
        int tasksBefore = repo.getTasksByEmployee(EMPLOYEE_TO_DELETE).size();
        if (repo.deleteEmployee(EMPLOYEE_TO_DELETE)) {
            out.println("  Співробітника видалено (разом із його завданнями: " + tasksBefore + ").");
        } else {
            out.println("  Співробітника з таким номером не знайдено.");
        }
        out.println("\nСписок співробітників після видалення:");
        printEmployees(repo.getAllEmployees());
    }

    private static void printEmployees(List<Employee> employees) {
        if (employees.isEmpty()) {
            out.println("  (порожньо)");
            return;
        }
        out.printf("  %-4s %-12s %-10s %-18s %s%n", "№", "Прізвище", "Ім'я", "Посада", "Відділ");
        for (Employee e : employees) {
            out.printf("  %-4d %-12s %-10s %-18s %d%n", e.id(), e.lastName(), e.firstName(),
                    e.position() == null ? "—" : e.position(), e.departmentId());
        }
    }

    private static void printTasks(List<Task> tasks) {
        if (tasks.isEmpty()) {
            out.println("  (порожньо)");
            return;
        }
        out.printf("  %-4s %-42s %s%n", "№", "Опис", "Співробітник");
        for (Task t : tasks) {
            out.printf("  %-4d %-42s %d%n", t.id(), t.description(), t.employeeId());
        }
    }
}
