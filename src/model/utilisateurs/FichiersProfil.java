package model.utilisateurs;
import exceptions.ExceptionPersonnalisable;
import java.io.*;
import java.util.HashMap;
import java.util.Map;

// ATTENTION : On enregistre le numéro de la maison (distance entre la maison & le bout de la rue)
// dans la variable double numero.
// Le nom de la rue est enregistré comme "Route de la Mouline" par exemple, mais ce nom est associé à un arc.

public class FichiersProfil
{
    // ATTRIBUTS
    private HashMap<String,Profil> compte;
    public String nomFichier;

    // CONSTRUCTEUR
    public FichiersProfil(String nomFichier)
    {
        this.compte = new HashMap<>();
        this.nomFichier = nomFichier;
    }
    // GETTER n°1
    public Map<String, Profil> getCompte() {return compte;}

    // METHODE n°1 : Remplissage de la HashMap compte pour la première fois
    public void chargerDepuisFichier()
    {
        try (BufferedReader br = new BufferedReader(new FileReader(nomFichier)))
        {
            String ligne;
            while ((ligne = br.readLine()) != null)
            {
                String[] parts = ligne.split(";");
                String idProfil = parts[0].trim();
                String prenom = parts[1].trim();
                String nom = parts[2].trim();
                String mdp = parts[3].trim();
                String type = parts[4].trim();
                Profil p;
                // VERIFICATION DU TYPE D'UTILISATEUR
                if (type.equalsIgnoreCase("USAGER"))
                {
                    p = new Usager(idProfil, prenom, nom, mdp);
                }
                else if (type.equalsIgnoreCase("GESTIONNAIRE"))
                {
                    p = new Gestionnaire(idProfil, prenom, nom, mdp);
                }
                else
                {
                    continue;
                }
                compte.put(idProfil, p); // id comme clé, Profil comme valeur
            }
        }
        catch (IOException e)
        {
            throw new ExceptionPersonnalisable("Erreur de lecture du fichier");
        }

        System.out.println("Profils chargés avec succès depuis " + nomFichier);
    }

    // METHODE n°2 : Sauvegarde dans le fichier texte
    public void sauvegarderProfil(Profil p)
    {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(nomFichier, true)))
        {
            String ligne = p.getIdProfil()+ ";"+ p.getPrenom() + ";" + p.getNom() + ";"+p.getMdp()+";" + p.getType();
            bw.write(ligne);
            bw.newLine();
        }
        catch (IOException e)
        {
            throw new ExceptionPersonnalisable("Erreur d'écriture dans le fichier : " + e.getMessage());
        }
    }
}
