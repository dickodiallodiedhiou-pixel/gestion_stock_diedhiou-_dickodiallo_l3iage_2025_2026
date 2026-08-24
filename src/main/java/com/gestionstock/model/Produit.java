package com.gestionstock.model;

import jakarta.persistence.*;

@Entity
@Table(name = "produits")
public class Produit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, length = 150)
    private String nom;

    @Column(name = "quantite_stock", nullable = false)
    private int quantiteStock;

    @Column(name = "quantite_min", nullable = false)
    private int quantiteMin;

    @Column(nullable = false)
    private double prix;

    @Column(name = "prix_promo", nullable = true)
    private Double prixPromo; // Utilisation du type Wrapper Double pour gérer la valeur NULL

    @ManyToOne
    @JoinColumn(name = "categorie_id")
    private Categorie categorie;

    @ManyToOne
    @JoinColumn(name = "fournisseur_id")
    private Fournisseur fournisseur;

    public Produit() {
    }

    // Constructeur sans prix promo
    public Produit(String nom, int quantiteStock, int quantiteMin, double prix, Categorie categorie, Fournisseur fournisseur) {
        this.nom = nom;
        this.quantiteStock = quantiteStock;
        this.quantiteMin = quantiteMin;
        this.prix = prix;
        this.categorie = categorie;
        this.fournisseur = fournisseur;
    }

    // Constructeur complet avec prix promo
    public Produit(String nom, int quantiteStock, int quantiteMin, double prix, Double prixPromo, Categorie categorie, Fournisseur fournisseur) {
        this.nom = nom;
        this.quantiteStock = quantiteStock;
        this.quantiteMin = quantiteMin;
        this.prix = prix;
        this.prixPromo = prixPromo;
        this.categorie = categorie;
        this.fournisseur = fournisseur;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public int getQuantiteStock() {
        return quantiteStock;
    }

    public void setQuantiteStock(int quantiteStock) {
        this.quantiteStock = quantiteStock;
    }

    public int getQuantiteMin() {
        return quantiteMin;
    }

    public void setQuantiteMin(int quantiteMin) {
        this.quantiteMin = quantiteMin;
    }

    public double getPrix() {
        return prix;
    }

    public void setPrix(double prix) {
        this.prix = prix;
    }

    public Double getPrixPromo() {
        return prixPromo;
    }

    public void setPrixPromo(Double prixPromo) {
        this.prixPromo = prixPromo;
    }

    public Categorie getCategorie() {
        return categorie;
    }

    public void setCategorie(Categorie categorie) {
        this.categorie = categorie;
    }

    public Fournisseur getFournisseur() {
        return fournisseur;
    }

    public void setFournisseur(Fournisseur fournisseur) {
        this.fournisseur = fournisseur;
    }

    @Override
    public String toString() {
        return "Produit{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", quantiteStock=" + quantiteStock +
                ", quantiteMin=" + quantiteMin +
                ", prix=" + prix +
                ", prixPromo=" + prixPromo +
                ", categorie=" + categorie +
                ", fournisseur=" + fournisseur +
                '}';
    }
}