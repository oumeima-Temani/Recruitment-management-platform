package tn.esprit.spring.project.repository;

import tn.esprit.spring.project.models.OffreEmploi;
import tn.esprit.spring.project.models.OffreWithCandidatureCount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;


@Repository
public interface OffreEmploiRepository extends JpaRepository<OffreEmploi, Long> {

    OffreEmploi findByTitrePoste(String titrePoste);

    @Query("SELECT new tn.esprit.spring.project.models.OffreWithCandidatureCount(" +
           "o.id, o.titrePoste, o.nomEntreprise, o.ville, o.pays, o.salaire, " +
           "o.typeContrat, o.image, COUNT(c)) " +
           "FROM OffreEmploi o LEFT JOIN Candidature c ON c.offre = o " +
           "GROUP BY o.id " +
           "ORDER BY COUNT(c) DESC")
    List<OffreWithCandidatureCount> findTopOffresByCandidatures();
}
