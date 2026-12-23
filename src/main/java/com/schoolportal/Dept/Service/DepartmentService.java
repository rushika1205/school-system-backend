
package com.school.schoolportal_Department.Dept.Service;

import com.school.schoolportal_Department.Dept.DTO.DepartmentRequest;
import com.school.schoolportal_Department.Dept.DTO.DepartmentUpdateRequest;
import com.school.schoolportal_Department.Dept.Department.Department;
import com.school.schoolportal_Department.Dept.Department.DepartmentRepository;

import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    public DepartmentService(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    // CREATE
    public Department createDepartment(DepartmentRequest request) {

        Department department = new Department();

        department.setDeptName(request.getDeptName());
        department.setDescription(request.getDescription());
        department.setHeadOfDept(request.getHeadOfDept());
        department.setContactEmail(request.getContactEmail());
        department.setTotalStaff(request.getTotalStaff());
        department.setTotalStudents(request.getTotalStudents());
        department.setLocation(request.getLocation());

        return departmentRepository.save(department);
    }

    // GET ALL
    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    // GET BY ID
    public Department getDepartmentById(String id) {

        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Department not found"));
    }

    // PUT - UPDATE ALL FIELDS
    public Department updateDepartment(String id, DepartmentRequest request) {

        Department department = getDepartmentById(id);

        department.setDeptName(request.getDeptName());
        department.setDescription(request.getDescription());
        department.setHeadOfDept(request.getHeadOfDept());
        department.setContactEmail(request.getContactEmail());
        department.setTotalStaff(request.getTotalStaff());
        department.setTotalStudents(request.getTotalStudents());
        department.setLocation(request.getLocation());

        return departmentRepository.save(department);
    }

    // PATCH - UPDATE SELECTED FIELDS
    public Department patchDepartment(
            String id, DepartmentUpdateRequest request) {

        Department department = getDepartmentById(id);

        if (request.getDeptName() != null) {
            department.setDeptName(request.getDeptName());
        }

        if (request.getDescription() != null) {
            department.setDescription(request.getDescription());
        }

        if (request.getHeadOfDept() != null) {
            department.setHeadOfDept(request.getHeadOfDept());
        }

        if (request.getContactEmail() != null) {
            department.setContactEmail(request.getContactEmail());
        }

        if (request.getTotalStaff() != null) {
            department.setTotalStaff(request.getTotalStaff());
        }

        if (request.getTotalStudents() != null) {
            department.setTotalStudents(request.getTotalStudents());
        }

        if (request.getLocation() != null) {
            department.setLocation(request.getLocation());
        }

        return departmentRepository.save(department);
    }

    // DELETE
    public String deleteDepartment(String id) {

        Department department = getDepartmentById(id);

        departmentRepository.delete(department);

        return "Department deleted successfully";
    }
}
