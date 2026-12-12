# TanyMada — Plateforme foncière, agricole et minière de Madagascar

**Cahier de projet — Version 1.0 — Décembre 2026**
*Nom de travail. Document de conception, à valider avec les services compétents.*

## 0. Cadre du projet

### 0.1 Vision
Une carte interactive de Madagascar qui permet à chacun de **comprendre une terre** (ses droits, son potentiel) et de **sécuriser les démarches** qui la concernent, en langage simple (malagasy et français).

### 0.2 Deux domaines
- **Domaine foncier** : situation juridique, régularisation, vente et achat.
- **Valorisation des terres** : agriculture et information géologique et minière.

### 0.3 Principes non négociables
1. La plateforme **informe et prépare** ; seule l'autorité compétente **décide**.
2. Aucune donnée nominative sans authentification et sans droit d'accès.
3. Toute information affiche sa **source**, sa **date** et son **niveau de fiabilité**.
4. Utilisable sur un téléphone modeste avec une connexion faible.

### 0.4 Corrections apportées à l'idée initiale

| Idée initiale | Problème | Solution retenue |
|---|---|---|
| Taper un ID affiche tous les terrains | N'importe qui pourrait espionner le patrimoine d'autrui | Connexion avec CIN vérifiée + code OTP ; chacun ne voit que ses terrains |
| Tous les terrains apparaissent | Les registres ne sont pas tous numérisés ni géoréférencés | Statut « à rattacher » et dépôt de demande de rattachement |
| L'héritier est automatiquement propriétaire | La succession doit être établie ; il peut y avoir indivision | Statut « droit successoral à confirmer », liste des cohéritiers, mutation guidée |
| Titre foncier seulement | Le certificat foncier et les terres non formalisées existent aussi | Statuts : titré, certifié, en cours, non formalisé, litige, domaine public ou privé de l'État |
| L'acheteur voit la même chose que le propriétaire | Atteinte à la vie privée, risque de fraude | Trois niveaux de visibilité : public, acheteur autorisé, propriétaire |
| Afficher les « mines exploitables » du terrain | Les ressources minières appartiennent à la Nation (loi 2023-007) ; posséder le sol ne donne pas le droit d'exploiter | « Indices géologiques » et permis existants, avec renvoi vers le BCMM |
| La plateforme gère la vente | Une validation en ligne ne remplace pas l'acte et la mutation | Dossier de transaction guidé, formalités légales, fonds chez un tiers habilité |
| L'IA légalise le terrain | Risque d'erreur juridique | L'assistant explique et vérifie la complétude ; l'agent décide |
| Précision agricole maximale à partir de cartes | Les cartes nationales sont trop grossières à l'échelle d'une parcelle | Estimation avec indice de confiance ; analyse de sol avant tout dosage |
| Forum de vente libre | Arnaques et fausses annonces | Place de marché fermée : annonces liées à un terrain vérifié |

# Partie 1 — User stories détaillées

## 1.1 Personas

| Persona | Profil | Besoin principal |
|---|---|---|
| P1 Propriétaire / héritier | Détient ou revendique un droit | Voir, comprendre, régulariser |
| P2 Vendeur | Propriétaire qui veut céder | Vendre sans fraude |
| P3 Acheteur | Agriculteur, investisseur, constructeur | Trouver et acheter en sécurité |
| P4 Agent des domaines | Service foncier ou guichet foncier communal | Instruire et valider avec traçabilité |

Un même compte peut cumuler les rôles P1, P2 et P3.

## 1.2 P1 — Propriétaire

**US-101 — Me connecter.** En tant que propriétaire, je veux prouver mon identité pour accéder à mes terrains.
- Critères : CIN + téléphone + OTP ; première activation confirmée auprès d'un agent ou d'un point relais.

**US-102 — Voir mes terrains.** Je veux voir tous mes terrains rattachés sur la carte.
- Critères : carte et liste ; couleur selon le statut ; zoom au clic ; mention « position approximative » si pas de bornage numérisé.

**US-103 — Rattacher un terrain absent.** Je veux déclarer un terrain qui n'apparaît pas.
- Critères : référence du titre ou certificat, photos, localisation ; statut « en vérification ».

**US-104 — Consulter le dossier foncier.** Je veux l'historique et les pièces.
- Critères : chronologie, documents datés et sourcés ; alertes « non muté », « non borné », « non titré », « litige ».

**US-105 — Régulariser.** Je veux être guidé pour mettre mon terrain en règle.
- Critères : liste des pièces selon ma situation ; dépôt en ligne ; suivi ; motif de rejet clair ; indication des étapes qui exigent ma présence.

**US-106 — Hériter.** En tant qu'héritier, je veux faire reconnaître mon droit.
- Critères : déclaration des cohéritiers, pièces de succession, aucun acte de vente possible tant que les droits ne sont pas établis.

**US-107 — Connaître le potentiel.** Je veux savoir quoi cultiver.
- Critères : 5 cultures conseillées, calendrier, eau, sol, risques (cyclone, sécheresse, érosion), indice de confiance.

**US-108 — Information minière.** Je veux savoir si des indices ou permis concernent la zone.
- Critères : indices géologiques, permis connus, avertissement légal.

## 1.3 P2 — Vendeur

Hérite de US-101 à US-108.

**US-201 — Publier une annonce.** Critères : terrain titré ou certifié, sans litige connu ; accord des cotitulaires ; prix et photos.

**US-202 — Choisir la visibilité.** Critères : localisation approximative en public ; pièces partagées seulement sur demande acceptée, pour une durée limitée.

**US-203 — Traiter les demandes.** Critères : messagerie interne, profil vérifié de l'acheteur, numéro masqué.

**US-204 — Réserver.** Critères : un seul dossier de vente actif par terrain ; annonce marquée « réservée ».

**US-205 — Retirer.** Critères : retrait possible tant qu'aucun engagement signé ne l'interdit ; action historisée.

## 1.4 P3 — Acheteur

**US-301 — Explorer.** Je veux une carte thématique sans posséder de terrain. Critères : couches cultures vivrières, industrielles ou de transformation, d'exportation, géologie et mines ; légende et dégradés.

**US-302 — Filtrer.** Critères : région, district, surface, prix, usage (agriculture, mine, construction), statut, eau, accès routier.

**US-303 — Comparer** jusqu'à 3 terrains. Critères : statut, prix à l'hectare, potentiel, risques.

**US-304 — Vérifier.** Critères : synthèse foncière publique ; accès détaillé avec accord du vendeur.

**US-305 — Acheter.** Critères : checklist des étapes, offre, engagement, formalités, paiement tracé, mutation, mise à jour de la carte.

**US-306 — Être averti des restrictions.** Critères : contrôle d'éligibilité ; un étranger n'accède pas directement à la propriété foncière (le bail emphytéotique est la voie prévue).

## 1.5 P4 — Agent des domaines

**US-401** — File de dossiers triée par ancienneté, type et circonscription.
**US-402** — Contrôle des pièces : accepter, rejeter avec motif, demander un complément.
**US-403** — Saisie et correction des parcelles (géométrie, statut, source).
**US-404** — Double validation : un agent instruit, un second approuve les actes sensibles.
**US-405** — Gel d'un terrain en cas de litige ou d'opposition.
**US-406** — Journal d'audit infalsifiable de chaque consultation et modification.
**US-407** — Tableau de bord : délais, volumes, blocages.

# Partie 2 — Fonctionnalités détaillées

## 2.1 Carte interactive
- Couches activables : parcelles, statuts, cultures, sols, relief, climat, hydrographie, géologie, permis, aires protégées.
- Détail progressif : région, district, commune, parcelle.
- Couleurs doublées par des motifs et des libellés (accessibilité).
- Une couche « potentiel » n'est jamais présentée comme une preuve de droit.

## 2.2 Dossier foncier
Fiche d'identité de la parcelle, chronologie, coffre documentaire, alertes, suivi des demandes.

## 2.3 Assistant de régularisation
1. Questions simples sur la situation.
2. Orientation vers la procédure (certificat, titre, mutation, succession, bornage).
3. Liste des pièces et contrôle de lisibilité.
4. Transmission à l'agent compétent.

Limites : réponses fondées sur une base de textes et de procédures validée, avec référence ; en cas de doute, renvoi vers un agent. Aucune décision automatique.

## 2.4 Conseiller agricole « en 30 secondes »
- **Résumé** : « Ce terrain convient surtout à… »
- **Détail** : eau, irrigation, sol, pente, saison, intrants.
- **Score** par culture : climat, sol, relief, eau, accès au marché (pondérations à valider par des agronomes).
- Quantités d'engrais ou d'amendement **uniquement après analyse de sol**.
- Sources à étudier : services agricoles et météorologiques nationaux, institut de cartographie (FTM), organismes de recherche (FOFIFA), jeux ouverts (SoilGrids, FAO, relief SRTM). agribusiness.mg sert de référence à étudier ; toute réutilisation de ses données demande une autorisation.

## 2.5 Module géologie et mines
Indices géologiques, permis miniers (données à obtenir auprès du BCMM), aires protégées, avertissement permanent, orientation vers les démarches officielles. Aucune promesse de gisement ni de rentabilité.

## 2.6 Place de marché sécurisée
Annonces vérifiées, demandes d'accès, messagerie, réservation unique, signalement. Étapes : offre, vérification, engagement, formalités légales, paiement, mutation, clôture. La plateforme **ne détient pas les fonds** : banque, notaire ou autre tiers habilité selon le montage validé juridiquement.

## 2.7 Fonctionnalités propres au projet
*Propositions de conception ; leur nouveauté sur le marché reste à vérifier.*

| Fonction | Description |
|---|---|
| **Fanilo** (feu du terrain) | Vert, orange, rouge : situation juridique expliquée en une phrase, sans valeur de certificat |
| **Sentinelle** | SMS au titulaire dès qu'une demande, une annonce ou une modification vise son terrain |
| **Verrou anti-double-vente** | Un terrain ne peut avoir qu'un dossier de cession actif |
| **Passeport de la terre** | Fiche QR vérifiable, datée, sans donnée sensible |
| **Témoins du fokontany** | Signalement des limites et oppositions pendant une période définie, vérifié par l'agent |
| **Louer plutôt que vendre** | Mise en relation location ou métayage, pour éviter de perdre sa terre |
| **Saisons en images** | Calendrier cultural illustré et audio en malagasy |
| **Mode relais** | Un agent communal assiste une personne sans smartphone, avec consentement enregistré |

## 2.8 Exigences transversales

| Domaine | Exigence |
|---|---|
| Données personnelles | Conformité à la loi 2014-038 : finalité, minimisation, droits d'accès |
| Actes électroniques | Étudier les lois 2014-024, 2014-025 et 2014-026 ; validité de chaque acte à confirmer |
| Sécurité | Chiffrement, MFA pour les agents, contrôle d'accès par rôle et circonscription |
| Accessibilité | Malagasy et français, icônes, audio |
| Réseau faible | Application web progressive, cache, envoi différé, SMS |
| Performance | Objectif : premier affichage utile en moins de 5 s en 3G |

## 2.9 Feuille de route

| Phase | Durée indicative | Contenu |
|---|---|---|
| Prototype | 1 à 2 mois | Carte, données fictives, 4 parcours |
| MVP | 3 à 4 mois | Une commune pilote : comptes, dossiers, agent, conseil agricole |
| V2 | 4 à 6 mois | Annonces, accès contrôlés, Sentinelle |
| V3 | Après accords | Transactions, partenaires de paiement, extension |

**Indicateurs** : dossiers complets au premier dépôt, délai d'instruction, utilisateurs comprenant leur statut (test), annonces rejetées pour fraude.

**Risques majeurs** : accès aux registres officiels, qualité des données, cadre juridique, corruption interne, exclusion numérique. Le prototype n'utilise que des données fictives.

# Partie 3 — Architecture technique et Git

## 3.1 Choix techniques
Un **monolithe modulaire** : plus simple qu'une architecture en microservices pour une petite équipe.

| Couche | Technologie |
|---|---|
| Front | React, TypeScript, PWA |
| Carte | MapLibre GL JS, tuiles vectorielles |
| API | Django, Django REST Framework, GeoDjango |
| Base | PostgreSQL + PostGIS |
| Tâches | Celery + Redis |
| Documents | Stockage objet compatible S3, chiffré |
| Assistant | Recherche documentaire (RAG) sur corpus validé |
| Déploiement | Docker, Nginx, GitHub Actions |

## 3.2 Vue d'ensemble

```
[Citoyen PWA]   [Console agent]   [SMS]
        \             |            /
              [Nginx / HTTPS]
                     |
        [API Django - modules métier]
   comptes | parcelles | dossiers | marché
   agriculture | mines | audit | assistant
       /            |              \
 [PostGIS]   [Stockage chiffré]  [Redis/Celery]
                                      |
                [SMS, partenaires, sources de données]
```

## 3.3 Modèle de données principal

| Entité | Champs clés |
|---|---|
| Personne | id, CIN (chiffrée), nom, téléphone |
| Parcelle | id, géométrie, surface, commune, statut, source |
| Droit | personne, parcelle, type, quote-part, début, fin |
| Document | parcelle, type, empreinte SHA-256, statut |
| Demande | type, demandeur, parcelle, étape, agent |
| Annonce | parcelle, prix, visibilité, statut |
| Transaction | annonce, acheteur, étape ; une seule active par parcelle |
| ProfilNaturel | zone, sol, climat, pente, confiance, date |
| Audit | acteur, action, objet, horodatage, hachage chaîné |

Le CIN sert à vérifier l'identité ; la clé interne reste un identifiant aléatoire. Les droits sont une table distincte pour gérer indivision et héritage.

## 3.4 API (extrait)

| Méthode | Route | Accès |
|---|---|---|
| POST | /api/v1/auth/otp | Public |
| GET | /api/v1/me/parcels | Titulaire |
| GET | /api/v1/parcels/{id}/summary | Selon visibilité |
| POST | /api/v1/requests | Authentifié |
| PATCH | /api/v1/agent/requests/{id} | Agent habilité |
| GET | /api/v1/layers/{theme} | Public |
| POST | /api/v1/listings | Titulaire éligible |

## 3.5 Architecture du dépôt

```
tanymada/
├── apps/
│   ├── web/            # React : citoyen
│   └── agent/          # React : console agent
├── services/api/
│   ├── config/
│   └── modules/        # accounts, parcels, cases, market,
│                       # agriculture, mining, audit, assistant
├── data/
│   ├── pipelines/      # import et nettoyage géographique
│   └── fixtures/       # données fictives uniquement
├── infra/              # docker, nginx, sauvegardes
├── docs/               # user stories, API, décisions
├── tests/e2e/
├── .github/workflows/
├── .env.example
├── docker-compose.yml
└── README.md
```

## 3.6 Stratégie Git
- `main` : version stable, protégée.
- `develop` : intégration.
- `feature/US-102-carte-parcelles`, `fix/...`, `release/x.y`, `hotfix/...` (le hotfix part de `main` puis revient dans `develop`).
- Commits conventionnels : `feat(parcels): afficher les terrains du titulaire`.
- Pull request : une relecture au minimum, tests et lint au vert.
- Versions : `v0.1.0` prototype, `v1.0.0` pilote.
- Jamais de secrets ni de données réelles dans Git.

## 3.7 Qualité et exploitation
CI : lint, tests unitaires, tests d'autorisation, analyse des dépendances, build. Environnements : local, recette, production. Sauvegardes quotidiennes chiffrées et test de restauration mensuel.

# Annexe — Références à vérifier
- Loi 2005-019 : statuts des terres.
- Loi 2022-013 : propriété foncière privée non titrée — https://www.assemblee-nationale.mg
- Loi 2023-007 : Code minier — https://cnlegis.gov.mg/uploads/L2023-007-VF.pdf
- Loi 2014-038 : données personnelles — https://cnlegis.gov.mg
- Loi 2026-007 : titres fonciers au nom d'étrangers depuis l'indépendance (à prendre en compte dans les statuts).

Ces références doivent être relues par un juriste avant tout usage réel.
