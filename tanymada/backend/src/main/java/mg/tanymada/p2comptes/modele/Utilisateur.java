package mg.tanymada.p2comptes.modele;

/**
 * PERSONNE 2 — un utilisateur (table « utilisateur »).
 * Les noms des attributs sont les MÊMES que dans frontend/src/common/types.ts
 * (le front les reçoit tels quels en JSON).
 */
public class Utilisateur {

    private String id;
    private String nom;
    private String cin;
    private String telephone;
    private String role;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getCin() { return cin; }
    public void setCin(String cin) { this.cin = cin; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
