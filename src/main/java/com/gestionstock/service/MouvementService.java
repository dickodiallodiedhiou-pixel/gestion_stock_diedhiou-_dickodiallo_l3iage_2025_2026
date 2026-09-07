package com.gestionstock.service;
import com.gestionstock.model.Mouvement;
import com.gestionstock.model.enums.TypeMouvement;
import java.time.LocalDateTime;
import java.util.List;
public interface MouvementService {
    List<Mouvement> findWithFilters(TypeMouvement type, LocalDateTime debut, LocalDateTime fin);
    void enregistrerMouvement(Mouvement mouvement);
}
