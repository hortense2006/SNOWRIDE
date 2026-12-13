package model.utilisateurs;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * les mots de passe ne sont jamais écrits en clair dans profils.txt
 * on garde « sha256$sel$empreinte » : le sel est aléatoire pour chaque compte
 * les anciens mots de passe en clair restent acceptés puis sont convertis à la connexion
 */
public class MotDePasse {

    private static final String PREFIXE = "sha256$";
    public static final int LONGUEUR_MIN = 6;

    // transforme un mot de passe en empreinte salée
    public static String hacher(String mdp) {
        byte[] sel = new byte[16];
        new SecureRandom().nextBytes(sel);
        String selTexte = Base64.getEncoder().encodeToString(sel);
        return PREFIXE + selTexte + "$" + empreinte(selTexte, mdp);
    }

    // vrai si le mot de passe saisi correspond à celui enregistré
    public static boolean verifier(String saisi, String enregistre) {
        if (saisi == null || enregistre == null) {
            return false;
        }
        if (!estHache(enregistre)) {
            return enregistre.equals(saisi); // ancien compte en clair
        }
        String[] parties = enregistre.split("\\$");
        if (parties.length != 3) {
            return false;
        }
        // comparaison en temps constant
        return MessageDigest.isEqual(parties[2].getBytes(StandardCharsets.UTF_8),
                empreinte(parties[1], saisi).getBytes(StandardCharsets.UTF_8));
    }

    // vrai si la valeur enregistrée est déjà une empreinte
    public static boolean estHache(String enregistre) {
        return enregistre != null && enregistre.startsWith(PREFIXE);
    }

    // null si le mot de passe convient, sinon la raison du refus
    public static String verifierRegles(String mdp) {
        if (mdp.length() < LONGUEUR_MIN) {
            return "le mot de passe doit faire au moins " + LONGUEUR_MIN + " caractères";
        }
        if (!mdp.matches(".*[0-9].*") || !mdp.matches(".*[a-zA-Z].*")) {
            return "le mot de passe doit contenir au moins une lettre et un chiffre";
        }
        return null;
    }

    // outil : empreinte sha 256 du sel suivi du mot de passe
    private static String empreinte(String sel, String mdp) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] h = md.digest((sel + mdp).getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(h);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("sha 256 indisponible", e);
        }
    }
}
