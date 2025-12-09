package org.example;

import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Основной класс приложения для обработки CSV файла с данными о сотрудниках.
 * Выполняет чтение данных из CSV файла, создание объектов сотрудников и подразделений,
 * а также вывод статистической информации.
 *
 * @author Анастасия
 * @version 1.0
 * @see Employee
 * @see Department
 */
public class Main {

    /**
     * Разделитель полей в CSV файле.
     */
    private static final char CSV_SEPARATOR = ';';

    /**
     * Форматтер для преобразования строки в дату.
     */
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy");

    /**
     * Основной метод приложения.
     * Выполняет загрузку данных из CSV файла и вывод статистики.
     *
     * @param args аргументы командной строки (не используются)
     */
    public static void main(String[] args) {
        // Установка кодировки UTF-8 для консоли
        try {
            System.setOut(new PrintStream(System.out, true, "UTF-8"));
            System.setErr(new PrintStream(System.err, true, "UTF-8"));
        } catch (UnsupportedEncodingException e) {
            System.err.println("Не удалось установить кодировку UTF-8");
        }

        System.out.println("=== ОБРАБОТКА CSV ФАЙЛА С ДАННЫМИ О СОТРУДНИКАХ ===");
        System.out.println("Автор: Анастасия");
        System.out.println("Версия: 1.0");
        System.out.println("=".repeat(60));

        try {
            // Загрузка данных из CSV файла
            List<Employee> employees = loadEmployeesFromCSV("employees.csv");

            // Вывод основной информации
            printEmployeesInfo(employees);

            // Вывод статистики
            printStatistics(employees);

            // Вывод распределения по отделам
            printDepartmentDistribution(employees);

        } catch (FileNotFoundException e) {
            System.err.println("Ошибка: Файл не найден. Убедитесь, что файл employees.csv находится в папке resources.");
        } catch (IOException e) {
            System.err.println("Ошибка ввода-вывода при чтении файла: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Произошла непредвиденная ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Загружает данные о сотрудниках из CSV файла.
     *
     * @param csvFilePath путь к CSV файлу в ресурсах
     * @return список объектов Employee
     * @throws IOException если произошла ошибка при чтении файла
     * @throws FileNotFoundException если файл не найден
     */
    private static List<Employee> loadEmployeesFromCSV(String csvFilePath) throws IOException {
        List<Employee> employees = new ArrayList<>();
        Map<String, Department> departments = new HashMap<>();

        try (InputStream inputStream = Main.class.getClassLoader()
                .getResourceAsStream(csvFilePath)) {

            if (inputStream == null) {
                throw new FileNotFoundException("Файл не найден в ресурсах: " + csvFilePath);
            }

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, "UTF-8"))) {

                // Пропускаем заголовок
                String header = reader.readLine();
                if (header == null) {
                    throw new IOException("CSV файл пустой или не содержит данных");
                }

                System.out.println("Заголовок CSV файла: " + header);

                String line;
                int lineNumber = 1;
                int successfulReads = 0;
                int errorCount = 0;

                while ((line = reader.readLine()) != null) {
                    lineNumber++;

                    // Пропускаем пустые строки
                    if (line.trim().isEmpty()) {
                        continue;
                    }

                    // Разделяем строку по точке с запятой
                    // Используем лимит -1, чтобы сохранить пустые значения
                    String[] fields = line.split(";", -1);

                    // Убираем пробелы из каждого поля
                    for (int i = 0; i < fields.length; i++) {
                        fields[i] = fields[i].trim();
                    }

                    // Диагностика первых нескольких строк
                    if (lineNumber <= 10) {
                        System.out.println("Строка " + lineNumber + " (колонок: " + fields.length + "): " + String.join("; ", fields));
                    }

                    try {
                        Employee employee = parseEmployeeFromCSVLine(fields, departments);
                        employees.add(employee);
                        successfulReads++;
                    } catch (Exception e) {
                        errorCount++;
                        if (errorCount <= 10) {
                            System.err.printf("Ошибка в строке %d (колонок: %d): %s. Строка пропущена.%n",
                                    lineNumber, fields.length, e.getMessage());
                            System.err.println("Содержимое строки: " + line);
                        }
                    }
                }

                if (errorCount > 10) {
                    System.err.printf("... и еще %d ошибок.%n", errorCount - 10);
                }

                System.out.printf("Успешно загружено: %d сотрудников из %d строк%n",
                        successfulReads, lineNumber - 1);
            }
        }

        return employees;
    }

    /**
     * Парсит строку CSV и создает объект Employee.
     *
     * @param line массив строк с данными сотрудника
     * @param departments карта существующих подразделений
     * @return объект Employee
     * @throws IllegalArgumentException если данные строки некорректны
     */
    private static Employee parseEmployeeFromCSVLine(String[] line,
                                                     Map<String, Department> departments) {
        // Проверяем количество столбцов
        if (line.length < 6) {
            throw new IllegalArgumentException("Недостаточно данных в строке. Ожидается 6 столбцов, получено: " + line.length);
        }

        try {
            // Поля в CSV: id; name; gender; BirtDate; Division; Salary
            // Нам нужно: id, name, gender, department, salary, birthDate

            int id = Integer.parseInt(line[0]);
            String name = line[1];
            String gender = line[2];

            // Внимание! Порядок полей в CSV:
            // 0: id, 1: name, 2: gender, 3: BirtDate, 4: Division, 5: Salary

            // Исправляем: берем дату из 3-го поля, отдел из 4-го, зарплату из 5-го
            LocalDate birthDate = LocalDate.parse(line[3], DATE_FORMATTER);
            String departmentName = line[4];
            double salary = Double.parseDouble(line[5]);

            // Получаем или создаем подразделение
            Department department = departments.computeIfAbsent(
                    departmentName, Department::new);

            return new Employee(id, name, gender, department, salary, birthDate);

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректный числовой формат: " + e.getMessage() +
                    ". Строка: " + String.join(";", line));
        } catch (Exception e) {
            throw new IllegalArgumentException("Ошибка парсинга данных: " + e.getMessage() +
                    ". Строка: " + String.join(";", line));
        }
    }

    /**
     * Выводит основную информацию о загруженных сотрудниках.
     *
     * @param employees список сотрудников
     */
    private static void printEmployeesInfo(List<Employee> employees) {
        System.out.println("\n=== ОСНОВНАЯ ИНФОРМАЦИЯ ===");
        System.out.printf("Всего сотрудников: %d%n", employees.size());

        if (!employees.isEmpty()) {
            System.out.println("\nПервые 5 сотрудников:");
            System.out.printf("%-5s | %-20s | %-15s | %-10s | %-12s%n",
                    "ID", "Имя", "Отдел", "Зарплата", "Дата рождения");
            System.out.println("-".repeat(80));

            for (int i = 0; i < Math.min(5, employees.size()); i++) {
                Employee emp = employees.get(i);
                System.out.printf("%-5d | %-20s | %-15s | %-10.2f | %-12s%n",
                        emp.getId(),
                        emp.getName(),
                        emp.getDepartment().getName(),
                        emp.getSalary(),
                        emp.getBirthDate().format(DATE_FORMATTER));
            }

            if (employees.size() > 5) {
                System.out.println("... и еще " + (employees.size() - 5) + " сотрудников");
            }
        }
    }

    /**
     * Выводит статистику по сотрудникам.
     *
     * @param employees список сотрудников
     */
    private static void printStatistics(List<Employee> employees) {
        if (employees.isEmpty()) {
            System.out.println("\nНет данных для статистики.");
            return;
        }

        System.out.println("\n=== СТАТИСТИКА ===");

        double totalSalary = 0;
        double maxSalary = Double.MIN_VALUE;
        double minSalary = Double.MAX_VALUE;
        Employee highestPaid = null;
        Employee lowestPaid = null;

        Map<String, Integer> genderCount = new HashMap<>();
        Map<String, Double> genderSalarySum = new HashMap<>();

        for (Employee emp : employees) {
            double salary = emp.getSalary();
            totalSalary += salary;

            // Поиск максимальной и минимальной зарплаты
            if (salary > maxSalary) {
                maxSalary = salary;
                highestPaid = emp;
            }
            if (salary < minSalary) {
                minSalary = salary;
                lowestPaid = emp;
            }

            // Статистика по полу
            genderCount.put(emp.getGender(),
                    genderCount.getOrDefault(emp.getGender(), 0) + 1);
            genderSalarySum.put(emp.getGender(),
                    genderSalarySum.getOrDefault(emp.getGender(), 0.0) + salary);
        }

        double averageSalary = totalSalary / employees.size();

        System.out.printf("Средняя зарплата: %.2f руб.%n", averageSalary);
        System.out.printf("Максимальная зарплата: %.2f руб. (%s)%n",
                maxSalary, highestPaid != null ? highestPaid.getName() : "не определено");
        System.out.printf("Минимальная зарплата: %.2f руб. (%s)%n",
                minSalary, lowestPaid != null ? lowestPaid.getName() : "не определено");

        System.out.println("\nРаспределение по полу:");
        for (String gender : genderCount.keySet()) {
            int count = genderCount.get(gender);
            double avgGenderSalary = genderSalarySum.get(gender) / count;
            System.out.printf("  %s: %d чел. (%.2f руб. средняя)%n",
                    gender, count, avgGenderSalary);
        }
    }

    /**
     * Выводит распределение сотрудников по отделам.
     *
     * @param employees список сотрудников
     */
    private static void printDepartmentDistribution(List<Employee> employees) {
        if (employees.isEmpty()) return;

        System.out.println("\n=== РАСПРЕДЕЛЕНИЕ ПО ОТДЕЛАМ ===");

        Map<Department, Integer> deptCount = new HashMap<>();
        Map<Department, Double> deptSalarySum = new HashMap<>();

        for (Employee emp : employees) {
            Department dept = emp.getDepartment();
            deptCount.put(dept, deptCount.getOrDefault(dept, 0) + 1);
            deptSalarySum.put(dept,
                    deptSalarySum.getOrDefault(dept, 0.0) + emp.getSalary());
        }

        System.out.printf("%-5s | %-20s | %-10s | %-15s%n",
                "ID", "Отдел", "Сотрудников", "Средняя зарплата");
        System.out.println("-".repeat(65));

        deptCount.entrySet().stream()
                .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                .forEach(entry -> {
                    Department dept = entry.getKey();
                    int count = entry.getValue();
                    double avgSalary = deptSalarySum.get(dept) / count;
                    System.out.printf("%-5d | %-20s | %-10d | %-15.2f руб.%n",
                            dept.getId(), dept.getName(), count, avgSalary);
                });
    }
}