package tn.iset.camping.data;

import tn.iset.camping.model.Hebergement;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.TreeSet;


public class HebergementData {

    private static final List<Hebergement> HEBERGEMENTS = new ArrayList<>();

    // Bloc exécuté une seule fois, au chargement de la classe
    static {
        // Tabarka
        HEBERGEMENTS.add(new Hebergement(1, "Camping Pinède de Tabarka", "camping", "Tabarka",
                "Route de la plage", "78 100 001", 20.0, 60, 5, 10));
        HEBERGEMENTS.add(new Hebergement(2, "Dar El Morjane", "maison_hotes", "Tabarka",
                "Quartier du port", "78 100 002", 90.0, 12, 1, 12));
        HEBERGEMENTS.add(new Hebergement(3, "Maison des jeunes de Tabarka", "maison_jeunes", "Tabarka",
                "Avenue de l'environnement", "78 100 003", 15.0, 80, 1, 12));

        // Bizerte
        HEBERGEMENTS.add(new Hebergement(4, "Camping Rimel", "camping", "Bizerte",
                "Plage Rimel", "72 100 004", 18.0, 50, 6, 9));
        HEBERGEMENTS.add(new Hebergement(5, "Dar Sidi Salem", "maison_hotes", "Bizerte",
                "Vieux port", "72 100 005", 110.0, 10, 1, 12));
        HEBERGEMENTS.add(new Hebergement(6, "Maison des jeunes de Bizerte", "maison_jeunes", "Bizerte",
                "Corniche", "72 100 006", 14.0, 70, 1, 12));

        // Hammamet
        HEBERGEMENTS.add(new Hebergement(7, "Camping Yasmine", "camping", "Hammamet",
                "Zone touristique Sud", "72 100 007", 25.0, 40, 4, 10));
        HEBERGEMENTS.add(new Hebergement(8, "Dar Hammamet Medina", "maison_hotes", "Hammamet",
                "Médina", "72 100 008", 130.0, 8, 1, 12));
        HEBERGEMENTS.add(new Hebergement(9, "Maison des jeunes de Hammamet", "maison_jeunes", "Hammamet",
                "Avenue de la République", "72 100 009", 16.0, 90, 1, 12));

        // Douz (désert : ouvert d'octobre à avril, trop chaud l'été)
        HEBERGEMENTS.add(new Hebergement(10, "Campement des dunes", "camping", "Douz",
                "Porte du désert", "75 100 010", 45.0, 30, 10, 4));
        HEBERGEMENTS.add(new Hebergement(11, "Dar Douz", "maison_hotes", "Douz",
                "Centre-ville", "75 100 011", 80.0, 14, 9, 5));
        HEBERGEMENTS.add(new Hebergement(12, "Maison des jeunes de Douz", "maison_jeunes", "Douz",
                "Route de Kebili", "75 100 012", 12.0, 60, 1, 12));

        // Tozeur
        HEBERGEMENTS.add(new Hebergement(13, "Camping de l'oasis", "camping", "Tozeur",
                "Palmeraie", "76 100 013", 30.0, 35, 10, 4));
        HEBERGEMENTS.add(new Hebergement(14, "Dar Tozeur", "maison_hotes", "Tozeur",
                "Quartier Ouled El Hadef", "76 100 014", 120.0, 10, 1, 12));
        HEBERGEMENTS.add(new Hebergement(15, "Maison des jeunes de Tozeur", "maison_jeunes", "Tozeur",
                "Avenue Abou El Kacem Chebbi", "76 100 015", 13.0, 75, 1, 12));
    }

    // Renvoie tous les hébergements (liste en lecture seule)
    public static List<Hebergement> getTous() {
        return Collections.unmodifiableList(HEBERGEMENTS);
    }

    // Renvoie l'hébergement qui a cet id, ou null s'il n'existe pas
    public static Hebergement trouverParId(int id) {
        for (Hebergement h : HEBERGEMENTS) {
            if (h.getId() == id) {
                return h;
            }
        }
        return null;
    }

    // Renvoie la liste des régions, sans doublon et triée par ordre alphabétique
    public static List<String> getRegions() {
        TreeSet<String> regions = new TreeSet<>();
        for (Hebergement h : HEBERGEMENTS) {
            regions.add(h.getRegion());
        }
        return new ArrayList<>(regions);
    }
}