package model.utilisateurs;
import exceptions.ExceptionPersonnalisable;
import model.ChargerFichiers;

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
                String nom = parts[1].trim();
                String prenom = parts[2].trim();
                String mdp = parts[3].trim();

                Profil p = new Profil(idProfil,nom,prenom,mdp);
                compte.put(idProfil, p); // id comme clé, Profil comme valeur
            }
        }
        catch (IOException e)
        {
            throw new ExceptionPersonnalisable("Erreur de lecture du fichier");
        }

        System.out.println("Profils chargés avec succès depuis " + nomFichier);
    }

    // METHODE n°2 : lecture après une première ouverture
    public void chargerDepuisBuffer(BufferedReader br) throws IOException
    {
        try (br)
        {
            String ligne;
            while ((ligne = br.readLine()) != null)
            {
                String[] parts = ligne.split(";");

                if (parts.length != 7)
                {
                    System.out.println("Ligne ignorée : format invalide");
                    continue;
                }
                String idProfil = parts[0].trim();
                String prenom = parts[1].trim();
                String nom = parts[2].trim();
                String mdp = parts[3].trim();

                Profil p = new Profil(idProfil,prenom,nom,mdp);
                compte.put(idProfil, p); // id comme clé, Profil comme valeur
            }
        }
        catch (IOException e)
        {
            throw new ExceptionPersonnalisable("Erreur de lecture du fichier");
        }

        System.out.println("Profils chargés avec succès depuis " + nomFichier);
    }

    // METHODE n°3 : Sauvegarde dans le fichier texte
    public void sauvegarderProfil(Profil p)
    {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(nomFichier, true)))
        {
            String ligne = p.getIdProfil()+ ";"+ p.getPrenom() + ";" + p.getNom() + ";"+p.getMdp();
            bw.write(ligne);
            bw.newLine();
        }
        catch (IOException e)
        {
            throw new ExceptionPersonnalisable("Erreur d'écriture dans le fichier : " + e.getMessage());
        }
    }
}
