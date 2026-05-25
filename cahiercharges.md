# Cahier des Charges Technique – Application TAC
**Sid Ahmed FERROUDJ – M1 Informatique – 2025/2026**

Ce tableau regroupe l’ensemble des fonctionnalités implémentées pour l’application **The Ymir Index**. Il sert de preuve de conformité vis-à-vis des exigences de l'UE.

---

| **Catégorie** | **Fonctionnalité** | **Description (résumé technique)** | **État** |
|--------------|--------------------|------------------------------------|----------------|
| **Architecture & API** | GET all & GET by ID | Récupération asynchrone via Retrofit. Gestion des endpoints `/characters` et `/characters/:id`. | ☑ |
| | Architecture MVVM | Clean Architecture avec séparation stricte (Data, Domain, UI). | ☑ |
| **UI – Interface Utilisateur** | Liste (portrait) | `LazyColumn` optimisée avec chargement d'images via Coil. | ☑ |
| | Grille (paysage) | `LazyVerticalGrid` adaptative (4 colonnes) déclenchée par l'orientation. | ☑ |
| | Écran détail | Layout adaptatif affichant l'intégralité des métadonnées du personnage. | ☑ |
| | Thème personnalisé | Design System basé sur Material3 avec palette de bleus/gris et police SF Pro. | ☑ |
| **Favoris & Partage** | Favoris (Toggle) | Gestion du statut favori avec mise à jour réactive de l'interface. | ☑ |
| | Persistance favoris (Room) | Stockage permanent dans la base SQLite locale via Room. | ☑ |
| | Partage élément | Implémentation d'un Intent `ACTION_SEND` pour partager les infos du personnage. | ☑ |
| **Offline complet** | Détection offline | `ConnectivityObserver` temps réel avec bandeau d'alerte UI. | ☑ |
| | Cache des données | Stratégie "Offline-first" : la base Room sert de source unique de vérité. | ☑ |
| | Refresh auto | Re-synchronisation automatique avec l'API dès le rétablissement du réseau. | ☑ |
| **Recherche & Tri** | Recherche locale | Filtrage dynamique sur le nom et les alias via `derivedStateOf`. | ☑ |
| | Tri 1 (Alphabétique) | Tri croissant (A-Z) des personnages. | ☑ |
| | Tri 2 (ID / Date) | Tri par défaut basé sur l'ordre original de l'API. | ☑ |
| | Persistance tri (DataStore) | Sauvegarde du choix de tri via `Preferences DataStore`. | ☑ |
| **Import & Export JSON** | Export JSON | Sérialisation Moshi et export vers le stockage public via `ContentResolver`. | ☑ |
| | Import JSON | Parsing de fichier externe et fusion avec la base de données locale. | ☑ |
| **États & Erreurs** | États UI complets | Gestion des états `Loading`, `Success`, `Empty` et `Error` (Resource wrapper). | ☑ |
| | Bouton Réessayer | Mécanisme de "Retry" sur les écrans d'erreur et Snackbar. | ☑ |
| **APK & Icône** | Icône personnalisée | Icône adaptative (Vector Asset) créée spécifiquement pour le projet. | ☑ |
| | APK Release | APK signé généré, optimisé et prêt pour le déploiement. | ☑ |
| **Vidéo** | Vidéo démonstration | Démonstration complète respectant le scénario imposé. | ☑ |

---

# ✔ Légende
- ☑ : Implémenté et validé