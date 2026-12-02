package tn.iset.camping.model;

public class Hebergement {
    private int id;
    private String nom;
    private String type;          // camping, maison_hotes, maison_jeunes
    private String region;
    private String adresse;
    private String telephone;
    private double prixNuitTnd;   // prix d'une nuit par personne, en dinars
    private int capacite;         // nombre de places
    private int moisOuverture;    // 1 = janvier ... 12 = décembre
    private int moisFermeture;

    // Constructeur vide : obligatoire pour JAXB (conversion objet <-> XML)
    public Hebergement() {
    }

    // Constructeur complet : pratique pour créer les données d'exemple
    public Hebergement(int id, String nom, String type, String region,
                       String adresse, String telephone, double prixNuitTnd,
                       int capacite, int moisOuverture, int moisFermeture) {
        this.id = id;
        this.nom = nom;
        this.type = type;
        this.region = region;
        this.adresse = adresse;
        this.telephone = telephone;
        this.prixNuitTnd = prixNuitTnd;
        this.capacite = capacite;
        this.moisOuverture = moisOuverture;
        this.moisFermeture = moisFermeture;
    }

    // Indique si l'hébergement est ouvert pendant un mois donné
    public boolean estOuvertEn(int mois) {
        if (moisOuverture <= moisFermeture) {
            // saison normale, ex : de mai (5) à octobre (10)
            return mois >= moisOuverture && mois <= moisFermeture;
        }
        // saison à cheval sur l'année, ex : d'octobre (10) à avril (4)
        return mois >= moisOuverture || mois <= moisFermeture;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public double getPrixNuitTnd() { return prixNuitTnd; }
    public void setPrixNuitTnd(double prixNuitTnd) { this.prixNuitTnd = prixNuitTnd; }

    public int getCapacite() { return capacite; }
    public void setCapacite(int capacite) { this.capacite = capacite; }

    public int getMoisOuverture() { return moisOuverture; }
    public void setMoisOuverture(int moisOuverture) { this.moisOuverture = moisOuverture; }

    public int getMoisFermeture() { return moisFermeture; }
    public void setMoisFermeture(int moisFermeture) { this.moisFermeture = moisFermeture; }
}
