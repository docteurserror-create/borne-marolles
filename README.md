# Borne d'accueil · Cabinet dentaire de Marolles

Borne d'arrivée des patients (tablette) et écran de suivi pour l'accueil. Sans abonnement.

- **Borne patient** : https://docteurserror-create.github.io/borne-marolles/
- **Écran accueil** : https://docteurserror-create.github.io/borne-marolles/accueil.html (code du cabinet requis)
- **Application Android** : onglet *Releases* de ce dépôt → `Borne-Marolles.apk`

## Fonctionnement
- Le patient tape prénom + nom, choisit son praticien, indique s'il s'agit d'une première visite.
- La borne ne peut qu'**ajouter** une arrivée : elle ne lit jamais la liste.
- L'accueil voit les arrivées en direct (mise à jour toutes les 5 s, bip à chaque nouvelle arrivée), avec le code du cabinet.
- Les arrivées sont **effacées chaque nuit** (aucun historique conservé).
- Données hébergées sur Supabase (projet `borne-marolles`, région Paris). Aucune donnée patient dans ce dépôt.

## Installation
**Android (application)** : télécharger `Borne-Marolles.apk` depuis *Releases*, l'ouvrir, autoriser l'installation. Au lancement, accepter l'épinglage de l'écran.

**Android (sans application)** : ouvrir la borne dans Chrome → ⋮ → *Ajouter à l'écran d'accueil*. Verrouiller avec *Paramètres → Sécurité → Épinglage d'application*.

**iPad / iPhone** : ouvrir la borne dans Safari → *Partager* → *Sur l'écran d'accueil*. Verrouiller avec *Réglages → Accessibilité → Accès guidé*.

## Modifier les praticiens
Liste dans `config.js` (et la contrainte `praticien` de la table `arrivees` côté base).
