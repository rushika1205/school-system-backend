package com.School.schoolportal_teacher.entity;
import java.util.Set;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Document(collection = "teachers")
public class Teacher {
    @Id
    private String id;
    private String name;
    @Indexed(unique = true)
    private String email;
    private String phone;
    private TeacherRole role;

    private Set<Permission> permissions;
//teaching roles
    private String subjects;
    private String assignedClass;
    private String division;

    //non teaching roles
    private String department;
    private String position;
    // Teacher properties and methods

    public Teacher() {
    }
}