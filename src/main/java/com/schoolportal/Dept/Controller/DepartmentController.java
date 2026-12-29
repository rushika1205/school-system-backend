
package com.school.schoolportal_Department.Dept.Controller;

import com.school.schoolportal_Department.Dept.DTO.DepartmentRequest;
import com.school.schoolportal_Department.Dept.DTO.DepartmentUpdateRequest;
import com.school.schoolportal_Department.Dept.Department.Department;
import com.school.schoolportal_Department.Dept.Service.DepartmentService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @PostMapping
    public Department createDepartment(
            @RequestBody DepartmentRequest request) {

        return departmentService.createDepartment(request);
    }

    @GetMapping
    public List<Department> getAllDepartments() {

        return departmentService.getAllDepartments();
    }

    @GetMapping("/{id}")
    public Department getDepartmentById(@PathVariable String id) {

        return departmentService.getDepartmentById(id);
    }

    @PutMapping("/{id}")
    public Department updateDepartment(
            @PathVariable String id,
            @RequestBody DepartmentRequest request) {

        return departmentService.updateDepartment(id, request);
    }

    @PatchMapping("/{id}")
    public Department patchDepartment(
            @PathVariable String id,
            @RequestBody DepartmentUpdateRequest request) {

        return departmentService.patchDepartment(id, request);
    }

    @DeleteMapping("/{id}")
    public String deleteDepartment(@PathVariable String id) {

        return departmentService.deleteDepartment(id);
    }
}
