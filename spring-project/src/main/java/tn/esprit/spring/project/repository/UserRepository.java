package tn.esprit.spring.project.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import tn.esprit.spring.project.models.ERole;
import tn.esprit.spring.project.models.Role;
import tn.esprit.spring.project.models.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

  Optional<User> findByUsername(String username);
  Boolean existsByUsername(String username);
  Boolean existsByEmail(String email);
  @Query("SELECT u FROM User u LEFT JOIN FETCH u.roles WHERE u.id = :id")
  Optional<User> findByIdWithRoles(@Param("id") Long id);
  Optional<User> findByEmail(String email);
  //filtrer les utilisateurs par le rôle passé en paramètre.
  List<User> findByRoles_Name(ERole role);
  //filtrer les utilisateurs où la collections `roles` contient au moins un Role.name = role
  // la propriété 'domaineExpert' (chaîne) == domaineExpert
  List<User> findByRoles_NameAndDomaineExpert(ERole role, String domaineExpert);



}