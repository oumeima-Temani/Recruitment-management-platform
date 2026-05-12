package tn.esprit.spring.project.service;

import tn.esprit.spring.project.models.Role;
import java.util.List;

public interface IRoleService {
    List<Role> getAllRoles();
    Role getRoleById(Integer id);
    Role createRole(Role role);
    Role updateRole(Integer id, Role role);
    void deleteRole(Integer id);
}
