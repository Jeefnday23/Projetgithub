class Macon extends Ouvrier {
    private static final long serialVersionUID = 1L;
    private double tauxHoraire;

    public Macon(String nom, int matricule, double salaire, int dureeContrat, double tauxHoraire) {
        super(nom, matricule, "Macon", salaire, dureeContrat);
        this.tauxHoraire = tauxHoraire;
    }

    public double getTauxHoraire() { return tauxHoraire; }
    public void setTauxHoraire(double tauxHoraire) { this.tauxHoraire = tauxHoraire; }

    @Override
    public String getAttributSpecifique() { return Double.toString(tauxHoraire); }

    @Override
    public void setAttributSpecifique(String value) {
        try { this.tauxHoraire = Double.parseDouble(value); } catch (Exception e) { this.tauxHoraire = 0; }
    }
}
