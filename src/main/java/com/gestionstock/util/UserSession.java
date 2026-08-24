package com.gestionstock.util;

import com.gestionstock.model.Utilisateur;

public class UserSession {

    private static UserSession instance;
    private Utilisateur utilisateurConnecte;

    private UserSession() {}

    public static synchronized UserSession getInstance() {
        if (instance == null) {
            instance = new UserSession();
        }
        return instance;
    }

    public Utilisateur getUtilisateurConnecte() {
        return utilisateurConnecte;
    }

    public void setUtilisateurConnecte(Utilisateur utilisateurConnecte) {
        this.utilisateurConnecte = utilisateurConnecte;
    }

    public void deconnecter() {
        utilisateurConnecte = null;
        instance = null;
    }

    public boolean estAdmin() {
        return utilisateurConnecte != null && utilisateurConnecte.getRole() != null
                && utilisateurConnecte.getRole().name().equals("ADMIN");
    }
}