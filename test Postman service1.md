

GET (lecture)

\#	URL	Attendu

1	**/activities**	200, count: 20

2	**/activities/1**	200, plongée à Tabarka

3	**/activities/999**	404, « Activité introuvable »

4	**/activities/abc**	404, « Activité introuvable »

5	**/regions**	200, \["Bizerte","Douz","Hammamet","Tabarka","Tozeur"]

6	**/activities?region=Tabarka**	200, count: 4 (ids 1 à 4)

7	**/activities?region=tabarka**	200, count: 4 (la casse est ignorée)

8	**/activities?categorie=culture**	200, count: 8

9	**/activities?meteo=pluvieux**	200, count: 6

10	**/activities?region=Tabarka\&meteo=pluvieux**	200, count: 1 (la dégustation)

11	/activities?difficulte=difficile	200, count: 1 (kitesurf)

12	/activities?prixMax=10	200, count: 9

13	/activities?region=Douz\&categorie=sport	200, count: 1 (quad)

14	/activities?region=Bizerte\&meteo=venteux	200, count: 3

15	/activities?region=Paris	200, count: 0, liste vide

16	/activities?meteo=neige	400, « meteo : une valeur parmi... »

17	/activities?prixMax=abc	400, « prixMax : nombre attendu »

18	/inconnu	404, « Ressource inconnue »



