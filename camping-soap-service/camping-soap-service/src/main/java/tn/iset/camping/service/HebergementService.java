package tn.iset.camping.service;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import tn.iset.camping.data.HebergementData;
import tn.iset.camping.exception.HebergementException;
import tn.iset.camping.model.Hebergement;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Service SOAP : recherche d'hébergements (camping, maison d'hôtes, maison de jeunes).
 */
@WebService(serviceName = "HebergementService", targetNamespace = "http://camping.iset.tn/")
public class HebergementService {

    private static final List<String> TYPES = List.of("camping", "maison_hotes", "maison_jeunes");
    private static final int SEJOUR_MAX_NUITS = 30;

    // Opération 1 : liste des régions disponibles
    @WebMethod
    @WebResult(name = "region")
    public List<String> listerRegions() {
        return HebergementData.getRegions();
    }

    // Opération 2 : un hébergement à partir de son id
    @WebMethod
    @WebResult(name = "hebergement")
    public Hebergement getHebergement(@WebParam(name = "id") int id) throws HebergementException {
        Hebergement h = HebergementData.trouverParId(id);
        if (h == null) {
            throw new HebergementException("Hébergement introuvable : id " + id);
        }
        return h;
    }

    // Opération 3 : recherche par région, type (facultatif) et dates du séjour
    @WebMethod
    @WebResult(name = "hebergement")
    public List<Hebergement> rechercherHebergements(
            @WebParam(name = "region") String region,
            @WebParam(name = "type") String type,
            @WebParam(name = "dateArrivee") String dateArrivee,
            @WebParam(name = "dateDepart") String dateDepart) throws HebergementException {

        // 1) Vérifier la région
        String regionTrouvee = verifierRegion(region);

        // 2) Vérifier le type (facultatif : vide = tous les types)
        String typeCherche = null;
        if (type != null && !type.isBlank()) {
            typeCherche = type.trim().toLowerCase();
            if (!TYPES.contains(typeCherche)) {
                throw new HebergementException("Type inconnu : " + type + ". Valeurs possibles : " + TYPES);
            }
        }

        // 3) Vérifier les dates
        LocalDate arrivee = lireDate(dateArrivee, "dateArrivee");
        LocalDate depart = lireDate(dateDepart, "dateDepart");
        if (arrivee.isBefore(LocalDate.now())) {
            throw new HebergementException("dateArrivee ne peut pas être dans le passé");
        }
        if (!depart.isAfter(arrivee)) {
            throw new HebergementException("dateDepart doit être après dateArrivee");
        }
        if (ChronoUnit.DAYS.between(arrivee, depart) > SEJOUR_MAX_NUITS) {
            throw new HebergementException("Le séjour ne peut pas dépasser " + SEJOUR_MAX_NUITS + " nuits");
        }

        // 4) Filtrer les hébergements
        List<Hebergement> resultat = new ArrayList<>();
        for (Hebergement h : HebergementData.getTous()) {
            boolean bonneRegion = h.getRegion().equals(regionTrouvee);
            boolean bonType = typeCherche == null || h.getType().equals(typeCherche);
            if (bonneRegion && bonType && ouvertPendantSejour(h, arrivee, depart)) {
                resultat.add(h);
            }
        }
        return resultat;
    }

    // Renvoie la région avec la bonne écriture (la casse est ignorée), sinon erreur
    private String verifierRegion(String region) throws HebergementException {
        if (region == null || region.isBlank()) {
            throw new HebergementException("La région est obligatoire");
        }
        for (String r : HebergementData.getRegions()) {
            if (r.equalsIgnoreCase(region.trim())) {
                return r;
            }
        }
        throw new HebergementException("Région inconnue : " + region
                + ". Régions disponibles : " + HebergementData.getRegions());
    }

    // Transforme un texte AAAA-MM-JJ en date, sinon erreur
    private LocalDate lireDate(String valeur, String nomChamp) throws HebergementException {
        if (valeur == null || valeur.isBlank()) {
            throw new HebergementException(nomChamp + " est obligatoire (format AAAA-MM-JJ)");
        }
        try {
            return LocalDate.parse(valeur.trim());
        } catch (DateTimeParseException e) {
            throw new HebergementException(nomChamp + " invalide : " + valeur + " (format attendu AAAA-MM-JJ)");
        }
    }

    // Vrai si l'hébergement est ouvert pour chaque nuit du séjour
    private boolean ouvertPendantSejour(Hebergement h, LocalDate arrivee, LocalDate depart) {
        for (LocalDate jour = arrivee; jour.isBefore(depart); jour = jour.plusDays(1)) {
            if (!h.estOuvertEn(jour.getMonthValue())) {
                return false;
            }
        }
        return true;
    }
}
