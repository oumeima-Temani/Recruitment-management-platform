package tn.esprit.spring.project.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.esprit.spring.project.models.Candidature;
import tn.esprit.spring.project.models.ResultatTest;

public interface ResultatTestRepository extends JpaRepository<ResultatTest, Long> {

   List<ResultatTest> findAllByCandidature(Candidature candidature);

}
