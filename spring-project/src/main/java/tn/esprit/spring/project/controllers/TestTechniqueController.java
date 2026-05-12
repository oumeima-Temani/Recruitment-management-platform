package tn.esprit.spring.project.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import tn.esprit.spring.project.models.TestTechnique;
import tn.esprit.spring.project.service.TestTechniqueService;

import java.util.List;

@RestController
@RequestMapping("/api/tests")
@CrossOrigin(origins = "*")
public class TestTechniqueController {

    @Autowired
    private TestTechniqueService testService;

    @PostMapping
    public TestTechnique ajouterTest(@RequestBody TestTechnique test) {
        return testService.ajouterTest(test);
    }

    @GetMapping
    public List<TestTechnique> getAllTests() {
        return testService.getAllTests();
    }

    @GetMapping("/{id}")
    public TestTechnique getTestById(@PathVariable Long id) {
        return testService.getTestById(id);
    }

    @PutMapping("/{id}")
    public TestTechnique modifierTest(@PathVariable Long id, @RequestBody TestTechnique test) {
        return testService.modifierTest(id, test);
    }

    @DeleteMapping("/{id}")
    public void supprimerTest(@PathVariable Long id) {
        testService.supprimerTest(id);
    }
}
