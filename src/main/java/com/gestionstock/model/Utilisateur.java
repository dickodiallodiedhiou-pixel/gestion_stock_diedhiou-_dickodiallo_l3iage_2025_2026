package com.gestionstock.model;

import com.gestionstock.model.enums.RoleUtilisateur;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.util.Objects;

    @Entity
    @Table(name = "utilisateurs")
    public class Utilisateur {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(unique = true, nullable = false, length = 150)
        private String email;

        @Column(nullable = false, length = 100)
        private String nom;

        @Column(name = "mot_de_passe_hash", nullable = false)
        private String motDePasseHash;

        @Enumerated(EnumType.STRING)
        @Column(nullable = false)
        private RoleUtilisateur role;

        @CreationTimestamp
        @Column(name = "date_creation", updatable = false)
        private LocalDate dateCreation;

        @Column(nullable = false)
        private boolean actif = true;

        // Constructeur par défaut (requis par JPA)
        public Utilisateur() {
        }

        // Constructeur tout paramètre (sans id et date)
        public Utilisateur(String email, String nom, String motDePasseHash, RoleUtilisateur role, boolean actif) {
            this.email = email;
            this.nom = nom;
            this.motDePasseHash = motDePasseHash;
            this.role = role;
            this.actif = actif;
        }

        // Getters et Setters
        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getNom() {
            return nom;
        }

        public void setNom(String nom) {
            this.nom = nom;
        }

        public String getMotDePasseHash() {
            return motDePasseHash;
        }

        public void setMotDePasseHash(String motDePasseHash) {
            this.motDePasseHash = motDePasseHash;
        }

        public RoleUtilisateur getRole() {
            return role;
        }

        public void setRole(RoleUtilisateur role) {
            this.role = role;
        }

        public LocalDate getDateCreation() {
            return dateCreation;
        }

        public void setDateCreation(LocalDate dateCreation) {
            this.dateCreation = dateCreation;
        }

        public boolean isActif() {
            return actif;
        }

        public void setActif(boolean actif) {
            this.actif = actif;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            Utilisateur that = (Utilisateur) o;
            return Objects.equals(id, that.id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public String toString() {
            return "Utilisateur{" +
                    "id=" + id +
                    ", email='" + email + '\'' +
                    ", nom='" + nom + '\'' +
                    ", role=" + role +
                    ", actif=" + actif +
                    '}';
        }
    }

