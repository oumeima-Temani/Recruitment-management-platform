package tn.esprit.spring.project.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tn.esprit.spring.project.models.TestTechnique;
import tn.esprit.spring.project.repository.TestTechniqueRepository;

import java.util.List;

@Service
public class TestTechniqueService {

    @Autowired
    private TestTechniqueRepository testRepo;

    public TestTechnique ajouterTest(TestTechnique test) {
        return testRepo.save(test);
    }

    public List<TestTechnique> getAllTests() {
        return testRepo.findAll();
    }

    public TestTechnique getTestById(Long id) {
        return testRepo.findById(id).orElse(null);
    }

    public void supprimerTest(Long id) {
        testRepo.deleteById(id);
    }

    public TestTechnique modifierTest(Long id, TestTechnique nouveauTest) {
        TestTechnique ancien = getTestById(id);
        if (ancien == null) return null;

        ancien.setTitre(nouveauTest.getTitre());
        ancien.setDescription(nouveauTest.getDescription());
        ancien.setNiveau(nouveauTest.getNiveau());
        ancien.setDureeMinutes(nouveauTest.getDureeMinutes());
        ancien.setLienTest(nouveauTest.getLienTest());
        return testRepo.save(ancien);
    }
}
