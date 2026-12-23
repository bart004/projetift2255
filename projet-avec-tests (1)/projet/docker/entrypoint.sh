#!/bin/sh
# - Avec des arguments : exécute la commande (docker run planification historique E1001).
# - Sans argument et avec un terminal (docker run -it) : menu interactif.
# - Sans argument et SANS terminal (bouton Run de Docker Desktop) : le menu ne peut rien lire;
#   le conteneur reste donc actif et on utilise l'onglet « Exec » / « Terminal » avec la commande planif.
PLANIF="$(dirname "$0")/planif"
[ -x "$PLANIF" ] || PLANIF=planif

if [ "$#" -gt 0 ]; then
  exec "$PLANIF" "$@"
fi
if [ -t 0 ]; then
  exec "$PLANIF"
fi

cat <<'MSG'
=====================================================================
Planification de session : le conteneur est démarré, sans terminal.
Pour l'utiliser dans Docker Desktop :
  Containers > (ce conteneur) > onglet « Exec » (ou « Terminal »), puis tapez :
      planif            (menu interactif)
      planif aide       (liste des commandes)
      planif cours chercher logiciel
      planif valider E1001 IFT2015 HIVER
En ligne de commande :  docker exec -it <nom-du-conteneur> planif
=====================================================================
MSG
trap 'exit 0' TERM INT
tail -f /dev/null &
wait $!
