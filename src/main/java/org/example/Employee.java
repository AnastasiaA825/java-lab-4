package org.example;

import java.time.LocalDate;

/**
 * Класс, представляющий сущность "Сотрудник".
 * Содержит информацию о сотруднике: идентификатор, имя, пол,
 * подразделение, зарплату и дату рождения.
 *
 * @author Анастасия
 * @version 1.0
 * @see Department
 */
public class Employee {

    /**
     * Уникальный идентификатор сотрудника.
     */
    private int id;

    /**
     * Полное имя сотрудника.
     */
    private String name;

    /**
     * Пол сотрудника (например, "М" или "Ж").
     */
    private String gender;

    /**
     * Подразделение, в котором работает сотрудник.
     */
    private Department department;

    /**
     * Зарплата сотрудника в рублях.
     */
    private double salary;

    /**
     * Дата рождения сотрудника.
     */
    private LocalDate birthDate;

    /**
     * Конструктор для создания объекта Employee.
     *
     * @param id уникальный идентификатор сотрудника
     * @param name полное имя сотрудника
     * @param gender пол сотрудника
     * @param department подразделение сотрудника
     * @param salary зарплата сотрудника
     * @param birthDate дата рождения сотрудника
     * @throws IllegalArgumentException если переданные параметры некорректны
     */
    public Employee(int id, String name, String gender, Department department,
                    double salary, LocalDate birthDate) {
        this.id = id;
        this.name = name;
        this.gender = gender;
        this.department = department;
        this.salary = salary;
        this.birthDate = birthDate;
    }

    /**
     * Возвращает уникальный идентификатор сотрудника.
     *
     * @return идентификатор сотрудника
     */
    public int getId() {
        return id;
    }

    /**
     * Возвращает полное имя сотрудника.
     *
     * @return имя сотрудника
     */
    public String getName() {
        return name;
    }

    /**
     * Возвращает пол сотрудника.
     *
     * @return пол сотрудника
     */
    public String getGender() {
        return gender;
    }

    /**
     * Возвращает подразделение сотрудника.
     *
     * @return объект подразделения
     */
    public Department getDepartment() {
        return department;
    }

    /**
     * Возвращает зарплату сотрудника.
     *
     * @return зарплата в рублях
     */
    public double getSalary() {
        return salary;
    }

    /**
     * Возвращает дату рождения сотрудника.
     *
     * @return дата рождения
     */
    public LocalDate getBirthDate() {
        return birthDate;
    }

    /**
     * Возвращает строковое представление объекта Employee.
     * Формат: Employee{id=X, name='...', gender='X', department=..., salary=XXX.XX, birthDate=...}
     *
     * @return строковое представление сотрудника
     */
    @Override
    public String toString() {
        return String.format("Employee{id=%d, name='%s', gender='%s', " +
                        "department=%s, salary=%.2f, birthDate=%s}",
                id, name, gender, department.getName(), salary, birthDate);
    }

    /**
     * Сравнивает текущего сотрудника с указанным объектом.
     * Два сотрудника считаются равными, если у них совпадают id.
     *
     * @param obj объект для сравнения
     * @return true если сотрудники равны, false в противном случае
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Employee employee = (Employee) obj;
        return id == employee.id;
    }

    /**
     * Возвращает хэш-код сотрудника на основе его id.
     *
     * @return хэш-код сотрудника
     */
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}