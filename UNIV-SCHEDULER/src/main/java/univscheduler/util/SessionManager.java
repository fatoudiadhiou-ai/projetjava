package univscheduler.util;

import univscheduler.model.Utilisateur;

public class SessionManager {
    private static SessionManager instance;
    private Utilisateur utilisateurConnecte;

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) instance = new SessionManager();
        return instance;
    }

    public Utilisateur getUtilisateurConnecte() { return utilisateurConnecte; }
    public void setUtilisateurConnecte(Utilisateur u) { this.utilisateurConnecte = u; }
    public boolean isAdmin() { return utilisateurConnecte != null && utilisateurConnecte.getRole().equals("ADMIN"); }
    public boolean isGestionnaire() { return utilisateurConnecte != null && utilisateurConnecte.getRole().equals("GESTIONNAIRE"); }
    public boolean isEnseignant() { return utilisateurConnecte != null && utilisateurConnecte.getRole().equals("ENSEIGNANT"); }
    public boolean isEtudiant() { return utilisateurConnecte != null && utilisateurConnecte.getRole().equals("ETUDIANT"); }
    public boolean canManage() { return isAdmin() || isGestionnaire(); }
    public void logout() { utilisateurConnecte = null; }
}
