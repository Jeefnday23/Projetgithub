import java.io.Serializable;

abstract class Ouvrier implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String nom;
    protected int matricule;
    protected String specialite;
    protected double salaire;
    protected int dureeContrat; // en mois

    public Ouvrier(String nom, int matricule, String specialite, double salaire, int dureeContrat) {
        this.nom = nom;
        this.matricule = matricule;
        this.specialite = specialite;
        this.salaire = salaire;
        this.dureeContrat = dureeContrat;
    }

    public String getNom() { return nom; }
    public int getMatricule() { return matricule; }
    public String getSpecialite() { return specialite; }
    public double getSalaire() { return salaire; }
    public int getDureeContrat() { return dureeContrat; }

    public void setNom(String nom) { this.nom = nom; }
    public void setMatricule(int matricule) { this.matricule = matricule; }
    public void setSpecialite(String specialite) { this.specialite = specialite; }
    public void setSalaire(double salaire) { this.salaire = salaire; }
    public void setDureeContrat(int dureeContrat) { this.dureeContrat = dureeContrat; }

    // Retourne l'attribut spécifique sous forme de chaîne pour affichage
    public abstract String getAttributSpecifique();
    public abstract void setAttributSpecifique(String value);

    public String toString() {
        return String.format("[%d] %s - %s", matricule, nom, specialite);
    }
}
