# Planification de session

Application en ligne de commande (Java 17+, sans dépendance externe) avec cinq fonctions :
historique des demandes, échéances, validation d'un choix de cours, recherche/détail d'un cours,
ajout d'un cours à une session (avec validation).

## Avec Docker

```
docker build -t planification .

# Menu interactif
docker run -it --rm planification

# Commandes directes
docker run --rm planification aide
docker run --rm planification historique E1001
docker run --rm planification echeances HIVER
docker run --rm planification cours chercher logiciel
docker run --rm planification cours detail IFT2015
docker run --rm planification valider E1001 IFT2015 HIVER
docker run --rm planification ajouter  E1001 IFT2015 HIVER
```

### Dans Docker Desktop

Le bouton **Run** de Docker Desktop démarre le conteneur sans terminal : le menu ne peut pas lire de saisie.
Le conteneur reste donc actif en attente. Ouvre-le dans **Containers**, onglet **Exec** (ou **Terminal**), puis tape :

```
planif                              # menu interactif
planif cours chercher logiciel      # ou n'importe quelle commande
```

Autre option : `docker compose run --rm planification` (le fichier `docker-compose.yml` active le terminal,
comme `docker run -it`, et garde les données dans un volume).

Les données sont dans `/data` (des exemples sont inclus dans l'image). Les modifications faites par
`ajouter` sont perdues avec `--rm`; pour les garder, monte un dossier ou un volume :

```
docker run --rm -v planif-data:/data planification ajouter E1001 IFT2015 HIVER     # volume nommé
docker run --rm -v "$PWD/data:/data" planification historique E1001                # tes propres fichiers
```

Code de sortie : 0 = succès, 1 = cours refusé ou introuvable, 2 = commande invalide ou erreur.

## Sans Docker

```
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name '*.java')
DATA_DIR=data java -cp out App.Main aide
```

Tests automatisés (compilation propre et exécution en une commande) : `./test.sh`

Le détail de la couverture B3 et des écarts est dans `D5-ecarts-tests.md`. Le script utilise un dossier temporaire et ne modifie pas `out`.

## Données (`DATA_DIR`, un tableau JSON par fichier, fichier absent = liste vide)

| Fichier | Contenu |
|---|---|
| `programmes.json` | `code, nom, creditsMinParSession, creditsMaxRegulier, creditsMaxEchange, coursReconnuMin, source, aValider` |
| `activites.json` | `id, titre, type, statut, source` |
| `demandes.json` | `id, matricule, creeLe, echeance, statut, motifDeRefus, estRelance` |
| `plans.json` | `matricule, session, cibleDeCredits, plafondDeChargeHeures, statut, cours[]` |
| `etudiants.json` | `matricule, statut, coursSuivis[], interets[], codeProgramme` |
| `echeances.json` | `type, date, session` |
| `alertes.json` | `destinataire, message, creeLe, lue` |

Dates : `2026-12-20T12:00:00Z` (l'ancien format `1/1/1976` est encore lu).

## Formats de `source`

- **Programme** (blocs de cours, séparés par `|`) : `nom;coursMin;ID1,ID2,...`
  ex. `Fondements;2;IFT1015,IFT1025,IFT2015|Maths;1;MAT1978,MAT1400`
- **Activité de type COURS** : `credits;SESSIONS;PREALABLES;CRENEAUX;reconnuDIRO`
  ex. `3;AUTOMNE,HIVER;IFT1015,IFT1025;1:480-600,3:480-600;true`
  (créneau = `jour:débutMinute-finMinute`, jour 1 = lundi … 7 = dimanche, minutes depuis minuit)
