# D5 — Écarts entre les scénarios B3 et les tests automatisés

Les tests sont exécutés sans framework externe : compilation Java puis lancement de `SmokeTest` par `./test.sh`. Chaque test suit la structure AAA (préparer les données, exécuter l'action, vérifier le résultat), même si les trois phases sont parfois regroupées dans le test de fumée historique.

| Scénario B3 | Couverture dans le projet | Écart / décision |
|---|---|---|
| 5.1 Plan conforme de quatre cours | Partiellement | Le projet teste la validation d'un plan sain et les cinq contraintes actuelles. Les données exactes IFT 2015/2905/3225/3155 et les libellés/icônes de l'interface ne sont pas disponibles dans cette application CLI. |
| 5.2 Cible au-dessus du plafond d'échange | Couvert au niveau règle | Ajout d'un test avec un étudiant `ECHANGE` : cible 16, maximum 15, résultat ROUGE. Le service actuel ne possède pas d'opération dédiée de modification de cible ni de message UI exact; seule la règle métier est testée. |
| 5.3 Charge au-dessus du plafond | Couvert | Ajout d'un test de `RegleCharge` : 15 crédits = 45 h, plafond 44 h, avertissement ORANGE et raison calculée. |
| 5.4 Plafond incompatible avec le temps plein | Couvert au niveau règle | Test de la borne 30 h : 3 cours / 27 h, sous 12 crédits. |
| 5.5 Temps partiel sous 12 crédits | Couvert au niveau règle | Test de 9 crédits, état ORANGE et mention des prêts/bourses et du permis d'études. |
| 5.6 Préalable manquant | Couvert | Le test existant vérifie le rouge préalable et la validation de demande refusée. |
| 5.7 Chevauchement | Couvert | Tests de chevauchement partiel, absence de chevauchement bout à bout et refus à l'ajout. |
| 5.8 Cours non reconnu DIRO | Partiellement | Le modèle calcule les crédits reconnus et expose `marqueDIRO`; l'affichage catalogue exact du scénario n'est pas présent dans la CLI. |
| 5.9 Approbation par étudiant d'échange | Non couvert | Aucun endpoint/contrôle d'autorisation pour changer le statut du plan n'est implémenté dans les services actuels. |
| 5.10 Quatrième demande en attente | Couvert | Le test existant vérifie le plafond de trois demandes et le refus de la suivante. |
| 5.11 Expiration selon le délai de chaque encadrant | Non couvert | `ServiceDemandes` applique actuellement un délai fixe de 24 h; les délais individuels des encadrants ne sont pas pris en charge. |
| 5.12 Relance dans les 24 h | Non couvert | Le modèle possède `estRelance`, mais `ServiceDemandes.envoyer` ne crée ni ne lie une relance. Aucun test ne prétend valider cette règle. |
| 5.13 Alerte filtrée selon les demandes | Partiellement | Les tests vérifient le destinataire d'une alerte. Le flux d'acceptation d'une candidature qui rend une activité complète n'existe pas dans les services actuels. |
| 5.14 Règle sans source | Non couvert | Le chargement du programme ne valide pas actuellement la présence d'une source pour chaque règle. |
| 5.15 Activité incomplète | Non couvert | Le chargeur actuel ne met pas en œuvre le filtrage/signalement demandé pour une activité sans crédits. |

## Correction d'un test antérieur

Le test historique qui attendait `CREDITS = ORANGE` pour un plan de 6 crédits était imprécis : dans le code actuel, `RegleCredits` contrôle le maximum de crédits, tandis que le minimum de temps plein relève de `RegleTempsPlein`. L'attente a été corrigée en conséquence et un test distinct de temps partiel a été ajouté.

## Déterminisme

Les scénarios de demandes utilisent des dates fixes (`Date` construite à partir d'un timestamp constant). Les tests n'appellent aucun service externe et ne dépendent pas de l'heure réelle.
