class Plombier extends Ouvrier {
    private static final long serialVersionUID = 1L;
    private String zoneIntervention;

    public Plombier(String nom, int matricule, double salaire, int dureeContrat, String zoneIntervention) {
        super(nom, matricule, "Plombier", salaire, dureeContrat);
        this.zoneIntervention = zoneIntervention;
    }

    public String getZoneIntervention() { return zoneIntervention; }
    public void setZoneIntervention(String zoneIntervention) { this.zoneIntervention = zoneIntervention; }

    @Override
    public String getAttributSpecifique() { return zoneIntervention; }

    @Override
    public void setAttributSpecifique(String value) { this.zoneIntervention = value; }
}
