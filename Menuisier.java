class Menuisier extends Ouvrier {
    private static final long serialVersionUID = 1L;
    private String typeBois; // ex : "chene", "teck", etc.

    public Menuisier(String nom, int matricule, double salaire, int dureeContrat, String typeBois) {
        super(nom, matricule, "Menuisier", salaire, dureeContrat);
        this.typeBois = typeBois;
    }

    public String getTypeBois() { return typeBois; }
    public void setTypeBois(String typeBois) { this.typeBois = typeBois; }

    @Override
    public String getAttributSpecifique() { return typeBois; }

    @Override
    public void setAttributSpecifique(String value) { this.typeBois = value; }
}
