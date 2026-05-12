package tn.esprit.spring.project.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import tn.esprit.spring.project.models.Projet;
import tn.esprit.spring.project.repository.ProjetRepository;

@Service
public class ProjetService {
    @Autowired
    private ProjetRepository projetRepository;

    public List<Projet> getAllProjets() {
        return projetRepository.findAll();
    }

    public Optional<Projet> getProjetById(Long id) {
        return projetRepository.findById(id);
    }
    
    public Projet saveProjet(Projet projet) {
        return projetRepository.save(projet);
    }
    
    public void deleteProjet(Long id) {
        projetRepository.deleteById(id);
    }
    
}
