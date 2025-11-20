class Electricien extends Ouvrier {
    private static final long   

            serialVersionUID = 1L;
    private String niveauTension; // ex : "basse", "haute"

    public Electricien(String nom, int matricule, double salaire, int dureeContrat, String niveauTension) {
        super(nom, matricule, "Electricien", salaire, dureeContrat);
        this.niveauTension = niveauTension;
    }

    public String getNiveauTension() { return niveauTension; }
    public void setNiveauTension(String niveauTension) { this.niveauTension = niveauTension; }

    @Override
    public String getAttributSpecifique() { return niveauTension; }

    @Override
    public void setAttributSpecifique(String value) { this.niveauTension = value; }
}
    pà)fkos