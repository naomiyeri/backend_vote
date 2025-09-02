package com.example.backend_Vote.controller;

import com.example.backend_Vote.entity.Filiere;
import com.example.backend_Vote.repository.FiliereRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/filieres")
@CrossOrigin(origins = "http://localhost:4200")
public class FiliereController {

    @Autowired
    private FiliereRepository filiereRepository;

    // Obtenir toutes les filières actives
    @GetMapping
    public ResponseEntity<List<Filiere>> obtenirToutesLesFilieres() {
        List<Filiere> filieres = filiereRepository.findByStatusTrue();
        return ResponseEntity.ok(filieres);
    }

    // Obtenir une filière par ID
    @GetMapping("/{id}")
    public ResponseEntity<Filiere> obtenirFiliere(@PathVariable Long id) {
        return filiereRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Créer une nouvelle filière (admin seulement)
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Filiere> creerFiliere(@RequestBody Filiere filiere) {
        if (filiereRepository.existsByCode(filiere.getCode())) {
            return ResponseEntity.badRequest().build();
        }
        
        filiere.setStatus(true);
        Filiere savedFiliere = filiereRepository.save(filiere);
        return ResponseEntity.ok(savedFiliere);
    }

    // Mettre à jour une filière (admin seulement)
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Filiere> mettreAJourFiliere(@PathVariable Long id, @RequestBody Filiere filiere) {
        return filiereRepository.findById(id)
                .map(existingFiliere -> {
                    existingFiliere.setNom(filiere.getNom());
                    existingFiliere.setDescription(filiere.getDescription());
                    existingFiliere.setCode(filiere.getCode());
                    existingFiliere.setStatus(filiere.getStatus());
                    return ResponseEntity.ok(filiereRepository.save(existingFiliere));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Supprimer une filière (admin seulement)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> supprimerFiliere(@PathVariable Long id) {
        return filiereRepository.findById(id)
                .map(filiere -> {
                    filiere.setStatus(false);
                    filiereRepository.save(filiere);
                    return ResponseEntity.ok().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}




