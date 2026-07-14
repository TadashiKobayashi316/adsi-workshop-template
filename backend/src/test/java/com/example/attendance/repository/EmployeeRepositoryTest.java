package com.example.attendance.repository;

import com.example.attendance.domain.model.Employee;
import com.example.attendance.domain.enums.Role;
import com.example.attendance.domain.repository.EmployeeRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Test
    @DisplayName("Flywayで投入された管理者ユーザーをemailで取得できる")
    void findByEmail_existingAdmin_returnsEmployee() {
        var result = employeeRepository.findByEmail("admin@example.com");

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("管理者");
        assertThat(result.get().getRole()).isEqualTo(Role.ADMIN);
    }

    @Test
    @DisplayName("存在しないemailで検索するとemptyが返る")
    void findByEmail_nonExisting_returnsEmpty() {
        var result = employeeRepository.findByEmail("nonexistent@example.com");

        assertThat(result).isEmpty();
    }
}
