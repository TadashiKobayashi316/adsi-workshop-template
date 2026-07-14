package com.example.attendance.domain.repository;

import com.example.attendance.domain.enums.Role;
import com.example.attendance.domain.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    Optional<Employee> findByEmail(String email);

    Optional<Employee> findByEmployeeCode(String employeeCode);

    long countByRoleAndActiveTrue(Role role);

    @Query("SELECT e FROM Employee e WHERE " +
            "(:keyword IS NULL OR e.name LIKE %:keyword%) AND " +
            "(:role IS NULL OR e.role = :role) AND " +
            "(:active IS NULL OR e.active = :active)")
    List<Employee> search(@Param("keyword") String keyword,
                          @Param("role") Role role,
                          @Param("active") Boolean active);
}
