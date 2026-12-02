package tn.iset.camping.service3rest;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EquipementRepository extends JpaRepository<Equipement, Long> {
    List<Equipement> findByCategorie(String categorie);
}
