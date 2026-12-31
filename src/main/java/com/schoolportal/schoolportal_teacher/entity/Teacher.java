
package com.schoolportal.schoolportal_teacher.entity;

import java.util.Set;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "teachers")
public class Teacher {

    @Id
    private String id;

    private String name;

    @Indexed(unique = true)
    private String email;

    private String phone;

    private Set<Permission> permissions;

    // Teaching roles
    private String subjects;
    private String assignedClass;
    private String division;

    // Non-teaching roles
    private String department;
    private String position;

    private TeacherRole role;
}
