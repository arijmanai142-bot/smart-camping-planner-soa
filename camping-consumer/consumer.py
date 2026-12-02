import json
import tkinter as tk
from tkinter import ttk
from urllib.request import urlopen
from urllib.error import HTTPError, URLError
from urllib.parse import quote


ESB = "http://localhost:8090"
REGIONS = ["Tabarka", "Bizerte", "Hammamet", "Douz", "Tozeur"]
CATEGORIES = ["tente", "couchage", "cuisine", "eclairage"]




def appeler_esb(chemin):
    """Envoie un GET à l'ESB et renvoie la réponse JSON.
    En cas de problème, lève une Exception avec un message clair."""
    url = ESB + chemin
    afficher("GET " + url)
    try:
        with urlopen(url, timeout=30) as reponse:
            texte = reponse.read().decode("utf-8")
    except HTTPError as e:
        detail = e.read().decode("utf-8", errors="replace")
        raise Exception("Erreur HTTP " + str(e.code) + " : " + detail)
    except URLError:
        raise Exception("Impossible de joindre l'ESB (" + ESB + "). Est-il démarré ?")
    except TimeoutError:
        raise Exception("L'ESB n'a pas répondu à temps.")

    if texte.strip() == "":
        return None
    return json.loads(texte)


def lire_champs(avec_dates):
    """Lit la région (et les dates) saisies. Renvoie None si un champ est vide."""
    r = region.get().strip()
    a = date_arrivee.get().strip()
    d = date_depart.get().strip()
    if r == "":
        afficher("Veuillez saisir une région.")
        return None
    if avec_dates and (a == "" or d == ""):
        afficher("Veuillez saisir les deux dates.")
        return None
    return quote(r), quote(a), quote(d)



def chercher_hebergements():
    champs = lire_champs(True)
    if champs is None:
        return
    r, a, d = champs
    titre("HÉBERGEMENTS (service SOAP)")
    try:
        liste = appeler_esb("/hebergements/" + r + "/" + a + "/" + d)
    except Exception as e:
        afficher("  " + str(e))
        return

    if not liste:
        afficher("  Aucun hébergement disponible pour ces dates.")
        return
    for h in liste:
        afficher("  - " + str(h.get("nom")) + " (" + str(h.get("type")) + ")")
        afficher("      " + str(h.get("prixNuitTnd")) + " TND/nuit, capacité "
                 + str(h.get("capacite")) + ", tél. " + str(h.get("telephone")))
        afficher("      " + str(h.get("adresse")))


def chercher_meteo():
    champs = lire_champs(True)
    if champs is None:
        return
    r, a, d = champs
    titre("MÉTÉO (API publique Open-Meteo)")
    try:
        meteo = appeler_esb("/meteo/" + r + "/" + a + "/" + d)
    except Exception as e:
        afficher("  " + str(e))
        return

    jours = meteo["daily"]
    for i in range(len(jours["time"])):
        afficher("  " + jours["time"][i]
                 + " : min " + str(jours["temperature_2m_min"][i]) + "°C"
                 + ", max " + str(jours["temperature_2m_max"][i]) + "°C"
                 + ", pluie " + str(jours["precipitation_sum"][i]) + " mm"
                 + ", vent " + str(jours["wind_speed_10m_max"][i]) + " km/h")


def chercher_activites():
    champs = lire_champs(False)
    if champs is None:
        return
    r = champs[0]
    titre("ACTIVITÉS (service REST)")
    try:
        resultat = appeler_esb("/activites/" + r)
    except Exception as e:
        afficher("  " + str(e))
        return

    if resultat["count"] == 0:
        afficher("  Aucune activité pour cette région.")
        return
    for act in resultat["activities"]:
        afficher("  - " + str(act.get("nom")) + " (" + str(act.get("categorie")) + ")")
        afficher("      " + str(act.get("dureeHeures")) + " h, " + str(act.get("difficulte"))
                 + ", " + str(act.get("prixTnd")) + " TND, météo : "
                 + ", ".join(act.get("meteoAdaptee", [])))


def chercher_equipements():
    c = categorie.get().strip()
    if c == "":
        afficher("Veuillez saisir une catégorie.")
        return
    titre("ÉQUIPEMENTS (service REST Spring Boot)")
    try:
        liste = appeler_esb("/equipements/" + quote(c))
    except Exception as e:
        afficher("  " + str(e))
        return

    if not liste:
        afficher("  Aucun équipement pour la catégorie " + c + ".")
        return
    for eq in liste:
        afficher("  - " + str(eq.get("nom")) + " (" + str(eq.get("categorie")) + ") : "
                 + str(eq.get("prixParJour")) + " TND/jour")


def planifier_sejour():
    """Appelle les 4 endpoints l'un après l'autre."""
    effacer()
    chercher_hebergements()
    chercher_meteo()
    chercher_activites()
    chercher_equipements()




def afficher(texte):
    zone.insert(tk.END, texte + "\n")
    zone.see(tk.END)
    fenetre.update()


def titre(texte):
    afficher("")
    afficher("===== " + texte + " =====")


def effacer():
    zone.delete("1.0", tk.END)



fenetre = tk.Tk()
fenetre.title("Smart Camping Planner")


tk.Label(fenetre, text="Région :").grid(row=0, column=0, sticky="w", padx=5, pady=3)
region = ttk.Combobox(fenetre, values=REGIONS)
region.current(0)
region.grid(row=0, column=1, sticky="w", padx=5)


tk.Label(fenetre, text="Date d'arrivée (AAAA-MM-JJ) :").grid(row=1, column=0, sticky="w", padx=5, pady=3)
date_arrivee = tk.Entry(fenetre)
date_arrivee.insert(0, "2026-12-01")
date_arrivee.grid(row=1, column=1, sticky="w", padx=5)


tk.Label(fenetre, text="Date de départ (AAAA-MM-JJ) :").grid(row=2, column=0, sticky="w", padx=5, pady=3)
date_depart = tk.Entry(fenetre)
date_depart.insert(0, "2026-12-03")
date_depart.grid(row=2, column=1, sticky="w", padx=5)

tk.Label(fenetre, text="Catégorie d'équipement :").grid(row=3, column=0, sticky="w", padx=5, pady=3)
categorie = ttk.Combobox(fenetre, values=CATEGORIES)
categorie.current(0)
categorie.grid(row=3, column=1, sticky="w", padx=5)


boutons = tk.Frame(fenetre)
boutons.grid(row=4, column=0, columnspan=3, sticky="w", padx=5, pady=5)
tk.Button(boutons, text="Hébergements", command=chercher_hebergements).pack(side="left", padx=2)
tk.Button(boutons, text="Météo", command=chercher_meteo).pack(side="left", padx=2)
tk.Button(boutons, text="Activités", command=chercher_activites).pack(side="left", padx=2)
tk.Button(boutons, text="Equipements", command=chercher_equipements).pack(side="left", padx=2)
tk.Button(boutons, text="Planifier le séjour", command=planifier_sejour).pack(side="left", padx=2)
tk.Button(boutons, text="Effacer", command=effacer).pack(side="left", padx=2)


zone = tk.Text(fenetre, width=100, height=28)
zone.grid(row=5, column=0, columnspan=3, padx=5, pady=5)

fenetre.mainloop()
