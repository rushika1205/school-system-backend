package com.schoolportal.schoolportal_teacher.service;

import com.schoolportal.schoolportal_teacher.entity.Permission;
import com.schoolportal.schoolportal_teacher.entity.TeacherRole;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

@Service 
public class RolePermissionService {
    private final Map<TeacherRole,Set<Permission>>rolePermissions =new EnumMap<>(TeacherRole.class);
    public RolePermissionService(){
        rolePermissions.put(TeacherRole.TEACHING,Set.of(
            Permission.MANAGE_SUBJECTS,
            Permission.MANAGE_CLASSES,
            Permission.MANAGE_TIMETABLES,
            Permission.MANAGE_ATTENDANCE,
            
            Permission.MANAGE_STUDENT_RECORDS,
            Permission.VIEW_OWN_PROFILE
        ));

        rolePermissions.put(TeacherRole.NON_TEACHING,Set.of(
             Permission.MANAGE_DEPARTMENT,
            Permission.MANAGE_POSITIONS,
            Permission.MANAGE_STAFF_RECORDS,
            Permission.MANAGE_FEE_COLLECTION,
            Permission.VIEW_OWN_PROFILE


        ));
    }

    public Set<Permission> getPermissionsByRole(TeacherRole role){
        return rolePermissions.getOrDefault(role,Set.of());
    }

    public boolean hasPermission(TeacherRole role,Permission permission){
        return getPermissionsByRole(role).contains(permission);
    }
     
}
