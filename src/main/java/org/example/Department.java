package org.example;

/**
 * Класс, представляющий сущность "Подразделение".
 * Содержит информацию о подразделении компании.
 * Идентификатор подразделения генерируется автоматически.
 *
 * @author Анастасия
 * @version 1.0
 */
public class Department {

    /**
     * Счетчик для автоматической генерации идентификаторов.
     */
    private static int nextId = 1;

    /**
     * Уникальный идентификатор подразделения.
     */
    private int id;

    /**
     * Название подразделения.
     */
    private String name;

    /**
     * Конструктор для создания объекта Department.
     * Идентификатор генерируется автоматически.
     *
     * @param name название подразделения
     * @throws IllegalArgumentException если name равен null или пустой строке
     */
    public Department(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Название подразделения не может быть пустым");
        }
        this.id = nextId++;
        this.name = name.trim();
    }

    /**
     * Возвращает уникальный идентификатор подразделения.
     *
     * @return идентификатор подразделения
     */
    public int getId() {
        return id;
    }

    /**
     * Возвращает название подразделения.
     *
     * @return название подразделения
     */
    public String getName() {
        return name;
    }

    /**
     * Возвращает строковое представление объекта Department.
     * Формат: Department{id=X, name='...'}
     *
     * @return строковое представление подразделения
     */
    @Override
    public String toString() {
        return String.format("Department{id=%d, name='%s'}", id, name);
    }

    /**
     * Сравнивает текущее подразделение с указанным объектом.
     * Два подразделения считаются равными, если у них совпадают id.
     *
     * @param obj объект для сравнения
     * @return true если подразделения равны, false в противном случае
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Department that = (Department) obj;
        return id == that.id;
    }

    /**
     * Возвращает хэш-код подразделения на основе его id.
     *
     * @return хэш-код подразделения
     */
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    /**
     * Сбрасывает счетчик идентификаторов.
     * Используется только в тестовых целях.
     */
    public static void resetIdCounter() {
        nextId = 1;
    }
}