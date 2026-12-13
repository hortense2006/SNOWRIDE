package model.utilisateurs;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Fonctionnalités commune au gestionnaire et à l'utilisateur
 * Connexion/déconnexion du gestionnaire ou de l'utilisateur
 * -> gestion des tentatives de connexion, de la session active,
 * de la vérification de l'identifiant et du mot de passe
 * -> Création de compte*/
public class Authentification {
    // ATTRIBUTS
    private Map<String,Profil> profils;
    private final FichiersProfil f;
    private int nbTentatives;
    private Profil profilActif;
    private static final int MAX_TENTATIVES = 3;
    private final String nomFichier;

    // CONSTRUCTEUR
    public Authentification(String nomFichier,Profil profilActif) {
        this.nomFichier = nomFichier;
        this.f = new FichiersProfil(nomFichier);
        this.f.chargerDepuisFichier();
        this.profils = f.getCompte();
        this.profilActif = profilActif;
        this.nbTentatives = 0;
    }
    // GETTER n°1
    public Profil getProfilActif() {
        return profilActif;
    }
    // GETTER n°2
    public boolean estConnecte(){
        return profilActif != null;
    }
    // METHODE n°1 : vérification de l'identifiant
    public boolean checkId(String PrenomPropose)
    {
        for (Profil p : f.getCompte().values())
        {
            if (p.getPrenom().equalsIgnoreCase(PrenomPropose))
            {
                this.profilActif = p;
                return true;
            }
        }

        return false;
    }

    // METHODE n°2 : Vérifier le mot de passe
    public boolean checkMdp(String mdpPropose)
    {
        if(MotDePasse.verifier(mdpPropose, profilActif.getMdp()))
        {
            profilActif.setEstConnecte(true);
            return true;
        }
        else
        {
            return false;
        }
    }
    // METHODE n°3 : Connexion
    public boolean connexion(String id, String password)
    {
        if (limitesTentatives())
        {
            return false;
        }

        if (connecter(id, password))
        {
            reinitialiserTentatives();
            // un ancien mot de passe en clair est remplacé par son empreinte
            if (!MotDePasse.estHache(profilActif.getMdp()))
            {
                profilActif.setPassword(MotDePasse.hacher(password));
                sauvegarderProfils();
            }
            return true;
        }
        else
        {
            this.profilActif = null;
            nbTentatives++;
            return false;
        }
    }
    // METHODE n°4
    public void deconnexion(){
        if (profilActif != null)
        {
            profilActif.setEstConnecte(false);
            this.profilActif = null;
        }
        reinitialiserTentatives();
    }
    // METHODE n°5
    public Profil creerCompte(Profil user)
    {
        String id = UUID.randomUUID().toString();
        Profil p;

        if (user instanceof Usager)
        {
            p = new Usager(id, user.getPrenom(), user.getNom(), MotDePasse.hacher(user.getMdp()));
        }
        else if (user instanceof Gestionnaire)
        {
            p = new Gestionnaire(id, user.getPrenom(), user.getNom(), MotDePasse.hacher(user.getMdp()));
        }
        else
        {
            throw new IllegalArgumentException("Type de profil inconnu");
        }

        f.sauvegarderProfil(p);
        profils.put(id, p);

        return p;
    }
    // METHODE n°6
    public boolean limitesTentatives(){
        return nbTentatives >= MAX_TENTATIVES;
    }
    // METHODE n°7
    private void reinitialiserTentatives(){
        this.nbTentatives = 0;
    }

    // getter n°3 : tous les comptes chargés
    public Map<String, Profil> getProfils() {
        return profils;
    }
    // methode n°8 : enregistre les profils et les préférences après une modification
    public void sauvegarderProfils() {
        f.reecrireFichier(profils.values());
        FichiersPreferences.sauvegarder(profils.values());
    }

    // methode n°9 : vrai si un compte utilise déjà cet identifiant (le prénom sert d'identifiant)
    public boolean identifiantExiste(String prenom) {
        for (Profil p : profils.values()) {
            if (p.getPrenom().equalsIgnoreCase(prenom.trim())) {
                return true;
            }
        }
        return false;
    }
    // methode n°10 : nombre d'essais restants avant le retour à l'accueil
    public int getTentativesRestantes() {
        return MAX_TENTATIVES - nbTentatives;
    }
    // outil : essaie tous les comptes qui ont ce prénom, au cas où deux comptes le partagent
    private boolean connecter(String prenom, String password) {
        for (Profil p : profils.values()) {
            if (p.getPrenom().equalsIgnoreCase(prenom.trim())) {
                profilActif = p;
                if (checkMdp(password)) {
                    return true;
                }
            }
        }
        profilActif = null;
        return false;
    }
}
