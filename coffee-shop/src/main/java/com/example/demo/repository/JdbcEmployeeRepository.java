package com.example.demo.repository;

import com.example.demo.model.Employee;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * EmployeeRepository implemented with JdbcTemplate.
 * BeanPropertyRowMapper maps column password_hash to the field passwordHash automatically.
 */
@Repository
public class JdbcEmployeeRepository implements EmployeeRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcEmployeeRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Employee> findAll() {
        return jdbcTemplate.query("SELECT * FROM employee ORDER BY id",
                new BeanPropertyRowMapper<>(Employee.class));
    }

    @Override
    public Optional<Employee> findById(Long id) {
        List<Employee> list = jdbcTemplate.query("SELECT * FROM employee WHERE id = ?",
                new BeanPropertyRowMapper<>(Employee.class), id);
        return list.stream().findFirst();
    }

    @Override
    public Optional<Employee> findByUsername(String username) {
        List<Employee> list = jdbcTemplate.query("SELECT * FROM employee WHERE username = ?",
                new BeanPropertyRowMapper<>(Employee.class), username);
        return list.stream().findFirst();
    }

    @Override
    public boolean existsByUsername(String username, Long excludeId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM employee WHERE LOWER(username) = LOWER(?) AND id <> ?",
                Integer.class, username, excludeId == null ? -1L : excludeId);
        return count != null && count > 0;
    }

    @Override
    public void insert(Employee e) {
        jdbcTemplate.update(
                "INSERT INTO employee (name, surname, role, salary, username, password_hash) VALUES (?, ?, ?, ?, ?, ?)",
                e.getName(), e.getSurname(), e.getRole(), e.getSalary(), e.getUsername(), e.getPasswordHash());
    }

    @Override
    public void update(Employee e) {
        jdbcTemplate.update(
                "UPDATE employee SET name = ?, surname = ?, role = ?, salary = ?, username = ?, password_hash = ? WHERE id = ?",
                e.getName(), e.getSurname(), e.getRole(), e.getSalary(), e.getUsername(), e.getPasswordHash(), e.getId());
    }

    @Override
    public void deleteById(Long id) {
        jdbcTemplate.update("DELETE FROM employee WHERE id = ?", id);
    }
}
