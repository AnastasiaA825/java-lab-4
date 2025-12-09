package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;


/**
 * Тестовый класс для проверки функциональности классов Employee и Department.
 * Содержит модульные тесты для проверки корректности работы основных методов.
 *
 * @author Анастасия
 * @version 1.0
 */
class EmployeeTest {

    private Department itDepartment;
    private Department hrDepartment;
    private Employee testEmployee;

    /**
     * Настройка тестового окружения перед каждым тестом.
     * Создает тестовые объекты подразделений и сотрудника.
     */
    @BeforeEach
    void setUp() {
        // Сбрасываем счетчик ID для предсказуемости тестов
        Department.resetIdCounter();

        itDepartment = new Department("IT");
        hrDepartment = new Department("HR");

        LocalDate birthDate = LocalDate.of(1990, 5, 15);
        testEmployee = new Employee(1, "Иван Иванов", "М", itDepartment,
                50000.0, birthDate);
    }

    /**
     * Тест конструктора и геттеров класса Employee.
     * Проверяет корректность создания объекта и получения значений полей.
     */
    @Test
    @DisplayName("Тест создания сотрудника и геттеров")
    void testEmployeeCreationAndGetters() {
        assertEquals(1, testEmployee.getId(), "ID должен быть 1");
        assertEquals("Иван Иванов", testEmployee.getName(), "Имя должно совпадать");
        assertEquals("М", testEmployee.getGender(), "Пол должен быть 'М'");
        assertEquals(itDepartment, testEmployee.getDepartment(), "Подразделение должно совпадать");
        assertEquals(50000.0, testEmployee.getSalary(), 0.001, "Зарплата должна быть 50000.0");
        assertEquals(LocalDate.of(1990, 5, 15), testEmployee.getBirthDate(),
                "Дата рождения должна совпадать");
    }

    /**
     * Тест создания подразделения.
     * Проверяет автоматическую генерацию ID и корректность названия.
     */
    @Test
    @DisplayName("Тест создания подразделения")
    void testDepartmentCreation() {
        assertEquals("IT", itDepartment.getName(), "Название должно быть 'IT'");
        assertEquals(1, itDepartment.getId(), "ID первого отдела должен быть 1");
        assertEquals(2, hrDepartment.getId(), "ID второго отдела должен быть 2");
    }

    /**
     * Тест метода toString класса Employee.
     * Проверяет корректность строкового представления объекта.
     */
    @Test
    @DisplayName("Тест строкового представления сотрудника")
    void testEmployeeToString() {
        String expected = "Employee{id=1, name='Иван Иванов', gender='М', " +
                "department=Department{id=1, name='IT'}, salary=50000.00, " +
                "birthDate=1990-05-15}";
        assertEquals(expected, testEmployee.toString(),
                "Строковое представление должно совпадать");
    }

    /**
     * Тест метода toString класса Department.
     * Проверяет корректность строкового представления объекта.
     */
    @Test
    @DisplayName("Тест строкового представления подразделения")
    void testDepartmentToString() {
        String expected = "Department{id=1, name='IT'}";
        assertEquals(expected, itDepartment.toString(),
                "Строковое представление должно совпадать");
    }

    /**
     * Тест метода equals класса Employee.
     * Проверяет корректность сравнения объектов сотрудников.
     */
    @Test
    @DisplayName("Тест сравнения сотрудников")
    void testEmployeeEquals() {
        Employee sameEmployee = new Employee(1, "Другой Имя", "Ж", hrDepartment,
                30000.0, LocalDate.now());
        Employee differentEmployee = new Employee(2, "Иван Иванов", "М",
                itDepartment, 50000.0,
                LocalDate.of(1990, 5, 15));

        assertEquals(testEmployee, sameEmployee,
                "Сотрудники с одинаковым ID должны быть равны");
        assertNotEquals(testEmployee, differentEmployee,
                "Сотрудники с разным ID не должны быть равны");
        assertNotEquals(testEmployee, null,
                "Сотрудник не должен быть равен null");
        assertNotEquals(testEmployee, new Object(),
                "Сотрудник не должен быть равен объекту другого класса");
    }

    /**
     * Тест метода equals класса Department.
     * Проверяет корректность сравнения объектов подразделений.
     */
    @Test
    @DisplayName("Тест сравнения подразделений")
    void testDepartmentEquals() {
        Department sameDepartment = new Department("Другое название");
        sameDepartment = new Department("IT"); // Новый объект, но с другим ID

        assertNotEquals(itDepartment, sameDepartment,
                "Подразделения с разным ID не должны быть равны");
        assertEquals(itDepartment, itDepartment,
                "Подразделение должно быть равно самому себе");
    }

    /**
     * Тест методов hashCode классов Employee и Department.
     * Проверяет согласованность equals и hashCode.
     */
    @Test
    @DisplayName("Тест хэш-кодов")
    void testHashCode() {
        Employee sameIdEmployee = new Employee(1, "Разное Имя", "Ж",
                hrDepartment, 10000.0, LocalDate.now());

        assertEquals(testEmployee.hashCode(), sameIdEmployee.hashCode(),
                "Хэш-коды сотрудников с одинаковым ID должны совпадать");
        assertEquals(itDepartment.hashCode(), itDepartment.hashCode(),
                "Хэш-код подразделения должен быть консистентным");
    }

    /**
     * Параметризованный тест создания сотрудника с разными данными.
     *
     * @param id идентификатор сотрудника
     * @param name имя сотрудника
     * @param gender пол сотрудника
     * @param salary зарплата сотрудника
     */
    @ParameterizedTest
    @CsvSource({
            "1, 'Иван Иванов', 'М', 50000.0",
            "2, 'Мария Петрова', 'Ж', 45000.0",
            "3, 'Алексей Сидоров', 'М', 55000.0"
    })
    @DisplayName("Параметризованный тест создания сотрудников")
    void testEmployeeParameterizedCreation(int id, String name, String gender, double salary) {
        LocalDate birthDate = LocalDate.of(1990, 1, 1);
        Employee employee = new Employee(id, name, gender, itDepartment, salary, birthDate);

        assertEquals(id, employee.getId(), "ID должен совпадать");
        assertEquals(name, employee.getName(), "Имя должно совпадать");
        assertEquals(gender, employee.getGender(), "Пол должен совпадать");
        assertEquals(salary, employee.getSalary(), 0.001, "Зарплата должна совпадать");
    }

    /**
     * Тест автоматической генерации ID подразделений.
     * Проверяет, что каждый новый отдел получает уникальный ID.
     */
    @Test
    @DisplayName("Тест автоматической генерации ID подразделений")
    void testDepartmentIdAutoIncrement() {
        Department dept1 = new Department("Отдел 1");
        Department dept2 = new Department("Отдел 2");
        Department dept3 = new Department("Отдел 3");

        assertEquals(1, dept1.getId(), "Первый отдел должен иметь ID=1");
        assertEquals(2, dept2.getId(), "Второй отдел должен иметь ID=2");
        assertEquals(3, dept3.getId(), "Третий отдел должен иметь ID=3");

        assertTrue(dept1.getId() < dept2.getId() && dept2.getId() < dept3.getId(),
                "ID должны увеличиваться последовательно");
    }

    /**
     * Тест обработки некорректных данных в конструкторе Department.
     * Проверяет выброс исключения при создании отдела с пустым названием.
     */
    @Test
    @DisplayName("Тест создания отдела с некорректными данными")
    void testDepartmentInvalidCreation() {
        // Тест с null названием
        assertThrows(IllegalArgumentException.class, () -> {
            new Department(null);
        }, "Должно выбрасываться исключение при null названии");

        // Тест с пустой строкой
        assertThrows(IllegalArgumentException.class, () -> {
            new Department("");
        }, "Должно выбрасываться исключение при пустом названии");

        // Тест со строкой из пробелов
        assertThrows(IllegalArgumentException.class, () -> {
            new Department("   ");
        }, "Должно выбрасываться исключение при названии из пробелов");
    }

    /**
     * Тест создания коллекции сотрудников.
     * Проверяет работу со стандартными коллекциями Java.
     */
    @Test
    @DisplayName("Тест работы с коллекциями сотрудников")
    void testEmployeeCollections() {
        List<Employee> employees = new ArrayList<>();
        employees.add(testEmployee);

        Employee secondEmployee = new Employee(2, "Мария Петрова", "Ж",
                hrDepartment, 45000.0,
                LocalDate.of(1985, 8, 22));
        employees.add(secondEmployee);

        assertEquals(2, employees.size(), "В списке должно быть 2 сотрудника");
        assertTrue(employees.contains(testEmployee),
                "Список должен содержать тестового сотрудника");

        // Проверка поиска по ID
        Optional<Employee> found = employees.stream()
                .filter(e -> e.getId() == 1)
                .findFirst();

        assertTrue(found.isPresent(), "Должен найтись сотрудник с ID=1");
        assertEquals(testEmployee, found.get(),
                "Найденный сотрудник должен быть тестовым");
    }

    /**
     * Тест группировки сотрудников по подразделениям.
     * Демонстрирует использование Stream API для обработки данных.
     */
    @Test
    @DisplayName("Тест группировки сотрудников по отделам")
    void testEmployeeGroupingByDepartment() {
        List<Employee> employees = Arrays.asList(
                testEmployee,
                new Employee(2, "Алексей Сидоров", "М", itDepartment,
                        55000.0, LocalDate.of(1992, 3, 10)),
                new Employee(3, "Мария Петрова", "Ж", hrDepartment,
                        45000.0, LocalDate.of(1985, 8, 22))
        );

        Map<Department, List<Employee>> groupedByDept = new HashMap<>();
        for (Employee emp : employees) {
            groupedByDept.computeIfAbsent(emp.getDepartment(),
                    k -> new ArrayList<>()).add(emp);
        }

        assertEquals(2, groupedByDept.size(), "Должно быть 2 группы");
        assertEquals(2, groupedByDept.get(itDepartment).size(),
                "В IT отделе должно быть 2 сотрудника");
        assertEquals(1, groupedByDept.get(hrDepartment).size(),
                "В HR отделе должен быть 1 сотрудник");
    }
}