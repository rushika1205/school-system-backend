
package com.schoolportal.Dept.Department;

import com.schoolportal.Dept.Department.Department;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface DepartmentRepository
        extends MongoRepository<Department, String> {

    Optional<Department> findByDeptName(String deptName);

    boolean existsByDeptName(String deptName);

    boolean existsByContactEmail(String contactEmail);
}
