# Journal de Développement – Projet TAC
**Sid Ahmed FERROUDJ – M1 Informatique – 2025/2026**

Ce journal ne suit **pas** les séances de TD.  
Il est organisé par **fonctionnalités développées** dans l'application, afin de refléter le progrès réel du projet.

Pour chaque fonctionnalité implémentée (ou partiellement implémentée), une entrée est ajoutée selon le modèle ci-dessous.

---

# 📝 Modèle d'entrée (feature-based)

## Nom de la fonctionnalité
*(ex : “Récupération via API – GET all”, “Écran de détail”, “Favoris – Toggle”, etc.)*

**Objectif :**  
Décrire en 1–2 phrases ce que la fonctionnalité devait accomplir.

**Travail réalisé :**  
- Décrire précisément ce qui a été fait dans cette fonctionnalité  
- Architecture, classes, logique, UI, etc.  
- Difficultés rencontrées

**Usage de l’IA :**  
- **Quand / pourquoi** j'ai utilisé l’IA  
- **Pour quelle partie** (code, debug, documentation, idée d’UI…)  
- **Comment j’ai validé** la suggestion (tests, refactor, compréhension…)  
- **Ce que j’ai adapté** par rapport à ce que l’IA a proposé  
*(si IA non utilisée → écrire : “Pas d’usage de l’IA pour cette fonctionnalité.”)*

**État :**  
- ☐ En cours  
- ☑ Terminé  
- ☐ À revoir / améliorer

**Commits associés :**  
- `xxxxxxx`  
*(optionnel mais fortement recommandé)*

---

# 📌 Remarque
Chaque entrée correspond **à une fonctionnalité**, pas à une date ou à une séance.  
Ce journal sera mis à jour progressivement au fur et à mesure du développement.


---

# 📅 Entrée du Journal (Projet)

## Initialisation Architecture MVVM & Couche Model (Fake Data)

**Objectif :**
Mettre en place les fondations de l'architecture (Clean Architecture) et créer une couche de données simulée (Fake) qui imite parfaitement la structure de l'API réelle. L'objectif est de pouvoir développer l'UI et le ViewModel indépendamment de la connexion réseau, pour faciliter l'intégration de Retrofit dans un second temps (principe Open/Closed).

**Travail réalisé :**
- **Révision Théorique :** Avant de coder, j'ai révisé le pattern MVVM et validé ma compréhension via un quiz interactif généré sur le cours.
- **Architecture :** Mise en place de la structure des dossiers (`data`, `domain`, `ui`) pour respecter la séparation des responsabilités.
- **Couche Domain :**
    - Création de la Data Class `AoTCharacter` en se basant sur la structure JSON réelle de l'API (gestion des listes, types nullables).
    - Création de l'interface `CharacterRepository` pour définir le contrat de données.
- **Couche Data :**
    - Implémentation de `FakeCharacterRepository`. Au lieu d'inventer des données, j'ai utilisé de vraies données de l'API (Mikasa, Levi, Armin...) codées en dur pour avoir un rendu réaliste dès le début.

**Usage de l’IA :**
- **Quand / pourquoi :** Au début pour la validation des concepts, et pendant le codage pour la génération de données répétitives (boilerplate).
- **Pour quelle partie :**
    - **Révision :** J'ai fourni le PDF du cours à l'IA et demandé de générer un "Quick Quiz" sur le cycle de vie et le MVVM pour m'assurer que j'étais prêt.
    - **Génération de données (Fake Repo) :** J'ai donné le JSON brut de l'API (endpoints `/characters`) à l'IA et demandé de générer le code Kotlin pour instancier la liste d'objets dans le FakeRepo. Cela m'a permis d'avoir des données de test riches et exactes sans tout taper à la main.
- **Ce que j’ai adapté :** J'ai dû ajuster certains types de données (notamment `age` passé de `Int` à `String` et `species` en `List<String>`) 

**État :**
- ☑ En cours (Model & Repo faits, ViewModel & UseCase à suivre)

**Commits associés :**
- `feat(arch): setup clean architecture folders and domain model`
- `feat(data): implement FakeRepository with real json data`


---
## Implémentation UI (Liste), ViewModel & Logique Métier

**Objectif :**
Connecter la couche de données (créée précédemment) à l'interface utilisateur via un ViewModel réactif. L'objectif est d'avoir une application fonctionnelle qui affiche la liste des personnages avec images et détails, en simulant un chargement asynchrone pour préparer le terrain à l'API.

**Travail réalisé :**
- **Couche Domain (Use Case) :**
    - Implémentation de `GetCharactersUseCase`.
    - Ajout d'une règle métier simple : tri alphabétique de la liste avant envoi au ViewModel.
- **Couche UI (ViewModel) :**
    - Création du `AOTCharacterViewModel`.
    - Mise en place du pattern "Backing Property" (`_characters` mutable privé vs `characters` immutable public) pour sécuriser l'état.
    - Utilisation des **Coroutines** (`viewModelScope.launch`) pour appeler le Repository, anticipant le comportement asynchrone de la future API.
- **Couche UI (Compose) :**
    - Création de l'écran `CharacterListScreen` avec `LazyColumn` pour l'affichage performant de la liste.
    - Intégration de la librairie **Coil** (`AsyncImage`) pour charger les images depuis les URLs du FakeRepo.
    - Choix du pattern **Stateful/Tunneling** pour les composants conteneurs (passage du ViewModel aux sous-composants) afin de simplifier la gestion des événements.
- **Configuration & Polish :**
    - Ajout de la permission `INTERNET` dans le Manifest (correction d'un crash au lancement).
    - Personnalisation de l'icône de l'application et du nom d'affichage ("AoT Catalog").

**Usage de l’IA :**
- **Quand / pourquoi :** Principalement pour de la clarification architecturale et de l'aide sur les outils Android Studio (Assets).
- **Pour quelle partie :**
    - **Compréhension :** J'ai demandé un "Rafraîchissement MVVM" sous forme de questions/réponses pour valider ma compréhension du flux de données avant de coder.
    - **Architecture UI :** Discussion sur les différentes méthodes pour consommer le ViewModel (Stateful vs Stateless/Hoisting). J'ai utilisé l'IA pour comparer les deux approches et j'ai choisi l'approche "Stateful" pour les composants majeurs.
    - **Assets :** Demande d'aide pour la procédure d'ajout d'une icône personnalisée (Image Asset Studio).
- **Ce que j’ai adapté :**
    - J'ai adapté le code de l'UI pour qu'il gère correctement les listes de chaînes (ex: affichage des espèces avec `joinToString`) et les statuts colorés, plutôt que de copier un code générique.

**État :**
- ☑ Terminé

**Commits associés :**
- `feat(ui): implement character list with MVVM, Coil images and custom app icon`

---

> **Prochaine étape technique :** Appel API réel via Retrofit/Moshi. Je prévois de créer un `NetworkCharacterRepository` implémentant l'interface existante et de l'injecter dans le ViewModel. Grâce à l'architecture mise en place, le ViewModel et l'UI ne devraient nécessiter aucune modification.

---
## Implémentation complète de l'Appel API (Liste & Détail)

**Objectif :**
Remplacer les données statiques (Fake Data) par les données réelles de l'API "Attack on Titan" via Retrofit. Mettre en place la logique pour récupérer à la fois la liste complète des personnages et les détails d'un personnage spécifique lors d'un clic.

**Travail réalisé :**
- **Couche Data (Réseau) :**
    - Intégration de **Retrofit** et **Moshi** pour la gestion réseau.
    - Création de l'interface `AoTApi` avec deux endpoints :
        - `getAllCharacters` (pour la liste, avec pagination).
        - `getCharacterById` (pour le détail d'un item).
    - Création de `RetrofitInstance` (Singleton) pour centraliser la configuration HTTP.
    - Implémentation de `NetworkCharacterRepository` qui remplace le `FakeCharacterRepository`. Il renvoie désormais les vraies données de l'API.
- **Couche Domain :**
    - Ajout du Use Case `GetCharacterByIdUseCase` pour permettre la récupération d'un personnage unique.
- **Couche UI (Validation technique) :**
    - Implémentation d'une logique de test ("Spike Solution") : au clic sur un élément de la liste, l'application appelle le endpoint `getCharacterById` et affiche le nom récupéré via un **Toast**. Cela valide techniquement que les deux endpoints (Liste et Item) fonctionnent correctement avant de construire l'écran de détail complet.
- **Résultat :** Une `LazyColumn` fluide qui affiche tous les personnages (avec images via Coil). Au clic, une requête réseau asynchrone récupère les détails précis du personnage sélectionné.

**Usage de l’IA :**
- **Résolution de dépendances :** Aide pour identifier les conflits de version et les imports manquants (notamment pour Retrofit et Coil).
- **Débogage :** Identification de la cause d'un crash au lancement (oubli de la permission `INTERNET` dans le Manifest).

**État :**
- ☑ Terminé (Backend prêt, UI Liste prête, Navigation vers Détail à venir)

**Commits associés :**
- `feat(data): implement full network layer with retrofit and repository`
- `feat(ui): connect list click to api fetch logic`

---

## Navigation centralisée, ViewModel partagé & Gestion du bouton BACK

**Objectif :**  
Mettre en place une navigation sécurisée et centralisée entre les écrans Liste et Détail, tout en évitant les appels réseau redondants et en garantissant une gestion correcte du bouton BACK.

**Travail réalisé :**  
- **Navigation :**
  - Mise en place d’un `NavHost` centralisé dans `MainActivity`.
  - Définition des routes via une **Sealed Class** pour sécuriser la navigation.
- **Flux de données :**
  - Les écrans consomment désormais directement l’état exposé par le ViewModel.
  - Suppression des appels réseau multiples : un seul appel principal est effectué, l’état sélectionné est conservé.
- **Gestion du BACK :**
  - Utilisation explicite de `popBackStack()` :
    - BACK depuis le détail → retour à la liste.
    - BACK depuis la liste → sortie de l’application.
- **Conformité au cours :**
  - Implémentation alignée avec les recommandations vues en TD (navigation centralisée, back stack maîtrisé).

**Usage de l’IA :**
- **Quand / pourquoi :** Utilisation ponctuelle pour consolider la compréhension des concepts avancés.
- **Pour quelle partie :**
  - Demande d’explication sur les **sealed classes** et leur intérêt pour la navigation Compose.
  - Expliquer la partie  **gestion dynamique de la taille de grille** : expliquer l’exemple fournie en TD (branche GitLab « grille dynamique »).
- **Validation :**
  - Comparaison directe avec l’exemple du TD.
  - Tests sur différentes tailles et orientations d’écran et j'ai pris 2 pour portrait et 4 pour landscape
- **Ce que j’ai adapté :**
  - Adaptation des principes du TD à l’architecture MVVM du projet, sans reprise directe du code.

**État :**
- ☑ Terminé

**Commits associés :**
- `passage à un seul appel reseau : les écrans consomme le viewmodel désormais`  
- ` ajuster pour navigation centralisé et sécurisée`
- `gestion button back pour la navigation`
- `gestion button back`

---
##  Persistance locale avec Room + Mode Offline

**🎯 Objectif :**  
Activer le mode hors-ligne en stockant les données dans Room. Le repository ne dépend plus directement de l’API pour l’affichage : toutes les lectures passent désormais par la base locale.

---

### ✅ Travail réalisé

#### 1. Mise en place de Room
- Création de `AppDatabase` avec `@Database(...)`
- Ajout de `@TypeConverters(Converters::class)`
- Création du `CharacterDao` :
  - `getAllCharacters(): Flow<List<AoTCharacter>>`
  - `getCharacterById(id: Int): AoTCharacter?`
  - `insertCharacters(characters: List<AoTCharacter>)`
  - `deleteAllCharacters()`

#### 2. Gestion du problème `List<String>` dans Room
- Problème initial : Room ne supporte pas `List<String>`.
- Solution mise en place : **TypeConverter**
  - `fromList(list: List<String>?): String` → stockage
  - `toList(data: String?): List<String>` → lecture
- Ajout de `@TypeConverters(Converters::class)` dans la DB.

#### 3. Repository : passage en mode offline-first
- `getCharacters()` retourne maintenant `dao.getAllCharacters()` **(Flow)**
- `refreshCharacters()` appelle l’API → insère en DB → met à jour le Flow automati­quement
- `getCharacterById(id)` :
  1. Cherche dans la DB
  2. Si rien trouvé → fallback API

> 👉 La DB devient la *source de vérité* pour l’app.

---

### ⚙️ Ajustements logiques côté UI / ViewModels

- **Injection du repository + use cases dans MainActivity**
- **CharacterListViewModel** :
  - observe les données locales via `getCharactersUseCase().collect { ... }`
  - déclenche `refreshCharacters()` pour synchro avec l’API
- **CharacterDetailViewModel** : utilise la logique local-first du repository

---

### 🪲 Problèmes rencontrés & solutions

| Problème | Solution |
|----------|-----------|
| Room ne prend pas `List<String>` | Ajout d’un `TypeConverter` |
| App dépendait trop de l’API | Repository refactor → base locale + fallback réseau |
| Refresh silencieux | `Flow` met à jour automatiquement les ViewModels |

> ⚠️ Remarque : la sérialisation avec des virgules fonctionne, mais JSON pourrait être plus fiable si les contenus deviennent complexes.

---

### 🧪 Validation & Tests

- ✔️ Lancement avec réseau → DB remplie
- ✔️ Redémarrage sans réseau → les données s’affichent (offline OK)
- ✔️ Navigation détail → récupère d’abord le local, API seulement en fallback

---

### 🔜 Prochaines étapes (idées)

- Gestion d’erreurs réseau dans l’UI
- Ajout d’un cache avec date de dernière mise à jour
- Passage à JSON pour les listes au lieu du simple `joinToString(",")`

---

**📌 Conclusion :**  
L’app est désormais fonctionnelle **offline**, les données sont persistées localement via Room, et toute la lecture passe par le repository → architecture plus propre, scalable et testable.

---
## ✨ Personnalisation du thème & Amélioration UI (Liste, Grille, Détail + Orientation)

## 🎯 Objectif
Apporter une identité visuelle propre à l’application, conformément aux consignes du projet :
- Créer un **thème personnalisé** : couleurs, palettes, typographie
- Améliorer l’UI des écrans Liste / Grille avec une présentation plus lisible
- Refaire l’écran de Détail et ajouter des actions utiles
- Implémenter une logique adaptative : **portrait = liste / paysage = grille**

---

## 💡 Travail réalisé

### 1️⃣ Thème personnalisé (couleurs + police)
- Remplacement du thème Material par défaut
- Palette choisie :
  - `#27374D` (primary)
  - `#526D82` (secondary)
  - `#9DB2BF` (tertiary)
  - `#DDE6ED` (background clair)
- Ajout de la police **SF Pro (Apple)** dans `res/font`
- Mise à jour des fichiers :
  - `Color.kt` → nouvelle palette
  - `Theme.kt` → application des couleurs au MaterialTheme
  - `Type.kt` → typographie personnalisée avec SF Pro

**Impact technique :**  
L’ensemble de l’application utilise maintenant un thème cohérent, non fourni par défaut, validant la contrainte du sujet.

---

### 2️⃣ Améliorations UI : Liste & Grille
- Refonte visuelle des items (espacement, images fixes, actions plus claires)
- Alignement uniforme du texte et des icônes
- Grille dynamique (`2` colonnes portrait / `4` colonnes paysage)
- Maintien des données via le **ViewModel partagé** (évite les rechargements)

**Fichiers modifiés :**  
`CharacterListScreen.kt`, `CharacterGridScreen.kt`

---

### 3️⃣ Écran de détail : nouveau design + boutons d’actions
- Refonte complète du header avec image + overlay
- Ajout de trois boutons :
  - ❤️ **Favoris** (état local, pas de persistance pour l’instant)
  - 🌐 **Wiki** → ouvre Fandom via Intent
  - 📤 **Partager** → partage texte via Intent (placeholder)
- Mise en page en sections : Basic Info / Background / Tags

**Fichier concerné :**  
`CharacterDetailScreen.kt`

---

### 4️⃣ Navigation adaptative : portrait = liste / paysage = grille
- Création de `CharacterAdaptiveScreen.kt`
- Le route “Home” s’adapte automatiquement à l’orientation
- La route “Grid” reste accessible **manuellement** dans le menu
- Aucun changement de route sur rotation → évite les problèmes de BackStack

**Architecture choisie :**  
> “Un seul écran logique, deux affichages différents selon `LocalConfiguration.orientation`.”

**Fichiers principaux :**
- `MainActivity.kt`
- `AppNavigation.kt`
- `CharacterAdaptiveScreen.kt` (nouveau)

---

## 🧠 Usage de l’IA
- Aide pour comprendre comment on change les couleurs (fonctionemment theme)
---

## 📌 État
- ☑ Terminé et fonctionnel
- 📍 Améliorations possibles : persistance des favoris + toast de confirmation

---

## 📝 Commits associés
- feat(navigation): ajout de l’écran adaptatif (portrait=liste, paysage=grille)...
- style: refonte visuelle – nouveaux couleurs, nouvelle police, nouvelle icône


---

---
## Persistance des favoris côté backend (Room + Repository + ViewModel)

**Objectif :**  
Rendre le système de favoris **persistant** et fiable : lorsqu’un personnage est marqué comme favori, cette information doit être stockée en base, conservée lors des rafraîchissements API et accessible depuis les différents écrans (liste, détail, favoris).

**Travail réalisé :**  
- **Évolution de la base locale (Room) :**
  - Mise à jour de `CharacterDao` :
    - `getFavoriteCharacters()` pour récupérer les favoris sous forme de `Flow<List<AoTCharacter>>`.
    - `getFavoriteIds()` pour récupérer uniquement les `id` des personnages favoris.
    - `updateFavoriteStatus(id, isFavorite)` pour mettre à jour le statut favori d’un personnage.
  - L’entité `AoTCharacter` utilise désormais réellement le champ `isFavorite` pour la persistance.
- **Mise à jour du contrat du Repository :**
  - Ajout de la méthode :
    - `suspend fun toggleFavorite(id: Int, isFavorite: Boolean)` dans `CharacterRepository`.
  - Toutes les implémentations du repository doivent désormais gérer les favoris de façon cohérente.
- **Implémentation dans `NetworkCharacterRepository` :**
  - `toggleFavorite(id, isFavorite)` délègue à `dao.updateFavoriteStatus(id, isFavorite)`.
  - Dans `refreshCharacters()` :
    - Récupération des `favoriteIds` via `dao.getFavoriteIds()`.
    - Fusion des données API avec l’état des favoris :
      - Si l’`id` d’un personnage est dans `favoriteIds` → `apiChar.copy(isFavorite = true)`.
      - Sinon → insertion telle quelle.
    - Insertion finale via `dao.insertCharacters(charactersToInsert)` sans perdre l’état des favoris.
- **Intégration avec la logique de présentation :**
  - Le ViewModel s’appuie sur la DB comme *source de vérité* :
    - Les personnages sont obtenus via un `Flow` exposé par le repository.
    - Le champ `isFavorite` reflète directement l’état stocké en base (et donc durable).

**Usage de l’IA :**  
-  rappel technique  pour confirmer la signature correcte de certaines méthodes DAO et les options d’annotation liées à `@Query` et `OnConflictStrategy`.  
- Vérification  de compatibilités  entre les versions de Room et Kotlin/Coroutines afin d’éviter des warnings au build.  .

**État :**  
- ☑ Terminé

**Commits associés :**  
- `feat(data): implement full network layer with retrofit and repository`  
- `feat: ajout de la gestion des favoris dans le CharacterDao et le repository` *(incluse dans les commits réseau/Room existants, mais étendue ici pour la persistance des favoris)*


---
## Recherche, tri et écran Favoris (UI + ViewModel + Préférences utilisateur)

**Objectif :**  
Améliorer l’expérience utilisateur en ajoutant :  
- une **barre de recherche** (par nom ou alias),  
- un **tri configurable** (par défaut, A→Z, Z→A),  
- un **écran Favoris** dédié,  
- la **persistance** du tri via un `PreferencesManager`.

**Travail réalisé :**  
- **Gestion des préférences de tri (`PreferencesManager`) :**
  - Création de `PreferencesManager` dans la couche `data.local` pour stocker le `SortOrder`.
  - Exposition d’un `sortOrderFlow` permettant au ViewModel de réagir aux changements de tri sauvegardés.
  - Ajout d’une méthode `saveSortOrder(newOrder: SortOrder)` pour enregistrer le tri choisi par l’utilisateur sur le disque.
- **Évolution du `CharacterListViewModel` :**
  - Ajout des états :
    - `_searchText` / `searchText` (`State<String>`) pour la recherche.
    - `_sortOrder` pour le tri (enum `SortOrder { DEFAULT, NAME_ASC, NAME_DESC }`).
  - Propriété dérivée `characters` :
    - Filtrage des personnages selon la recherche :
      - match sur `name`,
      - ou sur les `alias` via `any { it.contains(query, ignoreCase = true) }`.
    - Application du tri :
      - `DEFAULT` → tri par `id`.
      - `NAME_ASC` → tri par `name` croissant.
      - `NAME_DESC` → tri par `name` décroissant.
  - Propriété dérivée `favoriteCharacters` :
    - Filtrage sur `isFavorite == true`.
    - Réutilisation de la même logique de recherche + tri que pour la liste complète.
  - Méthodes publiques :
    - `onSearchTextChange(text: String)` pour mettre à jour le texte de recherche.
    - `onSortOrderChange(newOrder: SortOrder)` qui appelle `preferencesManager.saveSortOrder(newOrder)`.
    - `toggleFavorite(character: AoTCharacter)` qui délègue à `repository.toggleFavorite(character.id, !character.isFavorite)`.
  - Initialisation :
    - `loadTitans()` collecte les données via `GetCharactersUseCase` (Flow Room) et appelle `refreshTitans()` pour lancer le rafraîchissement réseau.
    - Un `collectLatest` sur `preferencesManager.sortOrderFlow` permet de restaurer et appliquer automatiquement le tri sauvegardé.
- **Nouvel écran `CharacterFavoritesScreen` :**
  - Utilise `viewModel.favoriteCharacters` comme source de données.
  - Affiche uniquement les personnages dont `isFavorite == true`.
  - Applique la même logique de recherche/tri que l’écran principal pour rester cohérent.
- **Navigation & intégration UI :**
  - Mise à jour de `AppNavigation` :
    - Ajout d’une route dédiée pour l’écran Favoris.
    - Intégration propre dans le graphe de navigation existant.
  - Mise à jour de `MainActivity` :
    - Intégration de la recherche et du tri dans l’interface (barre de recherche, menu de tri, accès à l’écran Favoris).
    - Connexion des actions UI vers le ViewModel (`onSearchTextChange`, `onSortOrderChange`, navigation vers Favoris).

**Usage de l’IA :**  
- Aide pour rappeler  le fonctionnement `derivedStateOf` lors du filtrage d'une liste
- Rappel la syntaxe pour  `PreferencesManager`, (en demandant un example minimal ) afin d’éviter des erreurs liées aux flows et aux DataStores.  


**État :**  
- ☑ Terminé

**Commits associés :**  
- `chore: mise à jour des dépendances et configuration pour les fonctionnalités de recherche/tri`  
- `feat: ajout du PreferencesManager pour sauvegarder les paramètres de recherche et de tri`  
- `feat: implémentation de la logique de recherche et de tri dans le CharacterListViewModel`  
- `feat: ajout de l'écran Favoris et intégration dans la navigation`  
- `feat: intégration des actions de recherche et tri dans l'interface (MainActivity)`



---

## Mode Offline – Détection réseau, Bandeau & États vides

**Objectif :**  
Assurer un fonctionnement cohérent de l’application en **mode offline** :  
- détecter l’état de connexion réseau (online/offline),  
- afficher les données locales lorsque le réseau est indisponible,  
- rafraîchir automatiquement les données au retour du réseau,  
- informer clairement l’utilisateur (bandeau),  
- et afficher un **message explicite** lorsqu’aucune donnée locale n’est disponible (plutôt qu’un écran vide).

**Travail réalisé :**  
- **Détection de la connectivité (couche data) :**
  - Création de l’`enum class ConnectivityStatus { Available, Unavailable, Losing, Lost }` pour représenter les différents états réseaux qui m’intéressent.
  - Définition de l’interface `ConnectivityObserver` avec une méthode unique `fun observe(): Flow<ConnectivityStatus>`.
  - Implémentation de `NetworkConnectivityObserver` basée sur `ConnectivityManager` et `callbackFlow` :
    - Enregistrement d’un `NetworkCallback` qui émet `Available`, `Losing`, `Lost` ou `Unavailable` selon les événements Android.
    - Utilisation de `distinctUntilChanged()` pour éviter de spammer l’UI avec des états identiques.

- **Intégration dans le `CharacterListViewModel` :**
  - Injection d’un `ConnectivityObserver` dans le constructeur du ViewModel.
  - Création de la propriété `networkStatus` en tant que `StateFlow<ConnectivityStatus>` via `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ConnectivityStatus.Unavailable)`.
  - Dans le `init` :
    - Lancement d’une coroutine qui observe `networkStatus` et appelle `refreshTitans()` dès que l’état passe à `ConnectivityStatus.Available` (rafraîchissement automatique au retour du réseau).
    - Conservation de la logique existante de `loadTitans()` pour consommer les données locales (Room) et ne pas dépendre directement du réseau.

- **Bandeau Offline (UI commune) :**
  - Création d’un composable `OfflineBanner()` dans `ui.common` :
    - `Surface` pleine largeur, hauteur réduite (32 dp), couleur `MaterialTheme.colorScheme.error`.
    - Affichage d’une icône `WifiOff` + texte `"Offline Mode - Showing cached data"`.
  - Intégration dans le `Scaffold` principal :
    - Affichage conditionnel du bandeau (`if (isOffline) OfflineBanner()`), en fonction de l’état réseau exposé par le ViewModel (via `networkStatus`).

- **Composant générique d’état vide :**
  - Création de `EmptyStateMessage(...)` avec paramètres :
    - `title`, `message`, `icon`, `color`, et un `onRetry: (() -> Unit)?` optionnel pour les actions.
  - Mise en page centrée (icône, titre, message, bouton éventuel), réutilisable sur plusieurs écrans.

- **Utilisation des états vides dans l’UI (Grille, Favoris, Détail) :**
  - **`CharacterGridScreen` :**
    - Si la liste `characters` est vide, affichage d’un `EmptyStateMessage` :
      - Titre : `"Connection Failed"`.
      - Message : `"No characters found.\nPlease check your internet connection."`.
      - Icône : `Icons.Default.Warning`.
      - Couleur : `MaterialTheme.colorScheme.error`.
    - Sinon, affichage normal de la grille (`LazyVerticalGrid`).
  - **`CharacterFavoritesScreen` :**
    - Si `favorites` est vide, usage de `EmptyStateMessage` :
      - Titre : `"No Favorites Yet"`.
      - Message : `"Mark characters as favorites to see them here."`.
      - Icône : `Icons.Default.FavoriteBorder`.
      - Couleur : `MaterialTheme.colorScheme.tertiary`.
    - Sinon, affichage d’une `LazyColumn` avec les favoris.
  - **Route Détail sans sélection :**
    - Ajout d’un écran de type “placeholder” pour la route `Detail` sans ID :
      - Utilise `EmptyStateMessage` avec un message du type *"Select a character from the list to view details."*.
      - Évite un écran vide si la route est atteinte sans paramètre.


**État :**  
- ☑ Terminé

**Commits associés :**  
- `feat(data): ajouter un observateur de connectivité réseau basé sur Flow`  
- `feat(ui): ajouter un bandeau offline et un composant générique d’état vide`  
- `feat(ui): afficher des messages explicites lorsqu’aucune donnée n’est disponible`  
- `feat(core): gérer le mode offline avec refresh automatique et bandeau d’état`

----

## Gestion des états et erreurs (Resource, onLoading, onError, onData)

**Objectif :**  
Mettre en place une gestion claire et unifiée des **états de chargement** et des **erreurs** dans toute l’application, en respectant les consignes du sujet :  
- `onLoading` : indicateur explicite lorsque les données sont en cours de chargement,  
- `onData` : différencier données présentes / données vides,  
- `onError` : remonter des messages exploitables (timeout, offline, erreur API, etc.) plutôt qu’un simple crash ou un écran vide.

---

**Travail réalisé :**

### 1️⃣ Abstraction des états avec `Resource<T>`

- Création d’une sealed class générique `Resource<T>` dans la couche remote :
  - `Loading<T>(data: T? = null)`
  - `Success<T>(data: T)`
  - `Error<T>(message: String, val errorType: ErrorType, data: T? = null)`
- Définition de `ErrorType` pour typer les erreurs :
  - `TIMEOUT` → *"Le serveur met trop de temps"*  
  - `API_ERROR` → erreurs HTTP type 4xx/5xx  
  - `NETWORK` → *"Pas d’internet / problème de connexion"*  
  - `UNKNOWN` → le reste (erreurs inattendues)
- Objectif : encapsuler dans un seul type le trio **onLoading / onData / onError**, et permettre à la couche UI de réagir proprement selon le type d’erreur.

---

### 2️⃣ Adaptation des repositories à `Resource`

- Mise à jour de `CharacterRepository` :
  - `suspend fun refreshCharacters(): Resource<Int>`  
    → retourne désormais le **résultat de l’opération** (succès ou erreur) + le nombre de personnages rafraîchis.
- Implémentation dans `NetworkCharacterRepository` :
  - Récupération de toutes les pages (1..11) comme avant, accumulation dans `allCharacters`.
  - En cas de succès :
    - Préserve les favoris via `favoriteIds` (comme déjà en place).
    - Insère la liste finale en base (`dao.insertCharacters(charactersToInsert)`).
    - Retourne `Resource.Success(allCharacters.size)`.
  - En cas d’échec :
    - Capture de l’exception dans `lastException`.
    - Classification de l’erreur :
      - `SocketTimeoutException` → `ErrorType.TIMEOUT`
      - `IOException` → `ErrorType.NETWORK`
      - `HttpException` → `ErrorType.API_ERROR`
      - Sinon → `ErrorType.UNKNOWN`
    - Construction d’un message adapté :
      - TIMEOUT → `"Server took too long."`
      - NETWORK → `"Check your internet connection."`
      - API_ERROR → `"Server Error."`
      - UNKNOWN → `localizedMessage` si dispo, sinon `"Unknown error"`.
    - Retour d’un `Resource.Error(message, errorType)`.
  - Cas limite : si aucune donnée n’est insérée et pas d’exception critique → `Resource.Success(0)` (rafraîchissement sans nouveaux éléments).
- Implémentation dans `FakeCharacterRepository` :
  - `refreshCharacters()` retourne simplement `Resource.Success(1)` pour signaler que tout va bien dans le contexte des données statiques.

---

### 3️⃣ Gestion `onLoading` et `onError` dans le `CharacterListViewModel`

- Ajout de deux états dans le ViewModel :
  - `_isLoading` / `isLoading: State<Boolean>`
  - `_errorMessage` / `errorMessage: State<String?>`
- Refonte de `refreshTitans()` :
  - Avant l’appel au repository :
    - `_isLoading.value = true`
    - `_errorMessage.value = null` (on nettoie les anciennes erreurs).
    - Calcul d’un `startTime` pour mesurer la durée du refresh.
  - Appel de `val result = repository.refreshCharacters()`.
  - Mesure de la durée (`duration = System.currentTimeMillis() - startTime`).
  - Traitement du `Resource` :
    - `Resource.Success` :
      - Si `data != null && data > 0` → message de succès du type :
        - `"Success: Loaded X Characters in Y ms"`.
      - Sinon (`0`) → `"Success: No new characters"`.
      - Le message est stocké dans `_errorMessage` pour être affiché via un snackbar (même canal que les erreurs).
    - `Resource.Error` :
      - Construction d’un message utilisateur + petit conseil :
        - `NETWORK` → ajout de `" (Try turning on Wi-Fi)"`
        - `TIMEOUT` → ajout de `" (Retry later)"`
        - autres → message brut.
      - Stockage dans `_errorMessage`.
    - `Resource.Loading` n’est pas utilisé ici en retour (le chargement est géré côté ViewModel via `_isLoading`).
  - À la fin : `_isLoading.value = false`.
- Ajout d’une méthode `clearError()` pour remettre `_errorMessage` à `null` après affichage.

---

### 4️⃣ Intégration côté UI : chargement, erreurs et données vides

- **Chargement (`onLoading`) :**
  - Dans `MainActivity`, consommation de `isLoading` via `val isLoading by sharedViewModel.isLoading`.
  - Affichage d’une `LinearProgressIndicator` juste sous la `TopAppBar` lorsque `isLoading == true` :
    - Couleur secondaire du thème → feedback visuel discret mais clair à chaque refresh.
- **Erreurs et messages de feedback (`onError`) :**
  - Création d’un `SnackbarHostState` dans le `Scaffold` principal.
  - Observation de `errorMessage` dans un `LaunchedEffect(errorMessage)` :
    - Si un message non nul est présent → `snackbarHostState.showSnackbar(msg)`.
    - Une fois affiché → appel à `sharedViewModel.clearError()` pour ne pas ré-afficher en boucle.
  - Résultat : toute erreur de `refreshCharacters` (timeout, problème réseau, erreur API, etc.) ou message de succès est remontée sous forme de snackbar au niveau de l’UI.
- **Données vides / absentes (`onData` vide) :**
  - Dans `CharacterListScreen` et `CharacterGridScreen` :
    - Si la liste `characters` est vide :
      - Affichage d’un `EmptyStateMessage` avec :
        - Titre : `"Connection Failed"`
        - Message : `"No characters found.\nPlease check your internet connection."`
        - Icône : `Icons.Default.Warning`
        - Couleur : `MaterialTheme.colorScheme.error`
        - `onRetry` prêt à être branché sur un futur `refresh`.
    - Sinon, affichage normal de la `LazyColumn` ou `LazyVerticalGrid`.
  - Ce comportement complète le mode offline déjà implémenté :  
    - Si des données locales existent → elles restent affichées.  
    - Si aucune donnée n’est disponible → l’utilisateur voit un message explicite, jamais un écran totalement vide.

---

**Usage de l’IA :**  
  - confirmer les types d’exceptions les plus couramment utilisés pour distinguer `SocketTimeoutException`, `IOException` et `HttpException` dans un contexte Retrofit.
---

**État :**  
- ☑ Terminé

**Commits associés :**  
- `feat(core): ajouter Resource et ErrorType pour la gestion des états`  
- `refactor(data): faire retourner Resource par refreshCharacters et classifier les erreurs`  
- `feat(ui): gérer les états de chargement et d’erreur avec barre de progression et snackbar`

---

## Favoris : Import / Export JSON

**Objectif :** Permettre à l’utilisateur d’exporter et de réimporter ses **personnages favoris** au format JSON, en s’appuyant sur un stockage local partagé (via le système de fichiers Android). L'idée est de permettre une sauvegarde ou un transfert des favoris entre différents appareils.

**Travail réalisé :** ### 1️⃣ Parseur JSON dédié (Moshi)
- **Fichier :** `data/local/JsonParser.kt`
- Création d’une classe utilitaire `JsonParser` pour la sérialisation de la liste d'objets `AoTCharacter`.
- Configuration de **Moshi** avec `KotlinJsonAdapterFactory` pour le support des Data Classes.
- Utilisation de `adapter.indent("  ")` pour produire un fichier JSON lisible à l'œil nu (*pretty printed*).

### 2️⃣ Extension du contrat de dépôt : `restoreFavorites`
- **Fichier :** `domain/model/CharacterRepository.kt`
- Ajout de la méthode `suspend fun restoreFavorites` pour réinjecter les données importées.
- **Implémentation :** On force l'attribut `isFavorite = true` sur tous les personnages importés avant de les insérer en base de données. Grâce à la stratégie `OnConflictStrategy.REPLACE` de Room, les doublons d'IDs sont automatiquement mis à jour.

### 3️⃣ ViewModel : Logique de flux via ContentResolver
- **Fichier :** `ui/list/CharacterListViewModel.kt`
- **Export :** Filtrage de la liste actuelle pour ne garder que les favoris, conversion en JSON et écriture asynchrone (`Dispatchers.IO`) dans un `OutputStream` via le `ContentResolver`.
- **Import :** Lecture du fichier via un `InputStream`, désérialisation de la liste et mise à jour de la base de données locale.
- Gestion des retours utilisateurs via l'état `_errorMessage` pour afficher le succès ou l'échec dans un Snackbar.

### 4️⃣ UI : Intégration des ActivityResultContracts
- **Fichier :** `ui/list/CharacterFavoritesScreen.kt`
- Utilisation de `rememberLauncherForActivityResult` avec les contrats `CreateDocument` (Export) et `OpenDocument` (Import).
- Mise en place d'un en-tête d'écran avec boutons d'action (`Download`/`Upload`) pour déclencher les sélecteurs de fichiers système.


**État :** - ☑ Terminé

**Commits associés :** - `feat(data): ajouter un parseur JSON pour l'import et l'export`
- `feat(data): evoluer le viewmodel pour permettre l'import et l'export`
- `feat(ui): permettre l’import/export JSON des favoris depuis l’écran favoris`


---
## 🧾 Refonte HMI & Optimisation de l'Expérience Utilisateur (UI/UX)

**Objectif :** Réaliser une refonte complète de l'interface et de l'expérience utilisateur pour garantir une navigation fluide, une identité visuelle forte et une gestion robuste des fonctionnalités de maintenance (vider le cache, rafraîchir les données).

**Travail réalisé :**
- **Identité Visuelle & Thème :** Création d'une palette de couleurs personnalisée (nuances de bleus et gris) et mise à jour des icônes adaptatives (*mipmap*) pour un branding cohérent.
- **Adaptabilité (Responsive UI) :** - Implémentation d'une grille dynamique passant de 2 colonnes (portrait) à 4 colonnes (paysage).
    - Optimisation de l'affichage des listes et des écrans de détails pour exploiter toute la largeur disponible en mode paysage.
- **Maintenance & Data Layer :** - Ajout de la fonction `clearAllData()` dans le repository pour permettre la réinitialisation de la base de données locale.
    - Intégration d'actions de "Retry" dans le ViewModel pour faciliter la reprise après une erreur de chargement.
- **Navigation & Écran "About" :** - Création d'une route dédiée `About` intégrant les crédits, les liens externes (Wiki) et les boutons de maintenance système.
    - Standardisation du bouton "BACK" pour une navigation prévisible entre les différents niveaux de l'application.

**Usage de l’IA :**
- **Théorie des couleurs :** Consultation pour comprendre la structure des thèmes **Material 3** (palettes tonales) et recommandation de générateurs de palettes comme [Coolors.co](https://coolors.co/).
- **Identité Visuelle :** Génération par IA d'un concept visuel pour l'icône de l'application (style héraldique), ensuite transformé en **icônes adaptatives** via Android Studio.

**État :**
- ☑ Terminé

**Commits associés :**
- `refactor(thème): mise à jour palette couleur et cohérence UI`
- `chore(branding): rafraîchissement des icônes et métadonnées`
- `feat(about): création écran About + actions data`
- `feat(grid): adaptation paysage / grille dynamique`
- `refactor(detail): nettoyage ViewModel + interface détail`