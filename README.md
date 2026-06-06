# LAB 19 : Room, MVVM, Repository, ViewModel, LiveData et RecyclerView

Application Android moderne de gestion de notes personnelles. Elle illustre une implémentation propre de l'architecture **MVVM** (Model-View-ViewModel) combinée à la bibliothèque **Room** pour la persistance locale des données.

## Voila la Demonstration:

https://github.com/user-attachments/assets/b26f3f5b-8e2d-43d9-a7be-645f3878f9a8


## 🎯 Objectifs de l'application

- **Simplicité** : Interface claire pour saisir rapidement des notes (titre + contenu).
- **Fiabilité** : Les notes sont sauvegardées localement sur l'appareil via SQLite, sans risque de perte à la fermeture de l'app.
- **Standards modernes** : Exemple pédagogique de l'architecture recommandée par Google (séparation des couches, composants Architecture).
- **Performance** : Les opérations base de données s'exécutent hors du thread principal grâce à un `ExecutorService`, ce qui évite les blocages de l'interface.

## ✨ Fonctionnalités principales

| Action | Déclencheur | Comportement |
|--------|-------------|--------------|
| **Ajouter une note** | Bouton « Save » | Valide les champs, insère en base, vide le formulaire |
| **Afficher la liste** | Automatique | `LiveData` met à jour le `RecyclerView` dès qu'une note change |
| **Consulter une note** | Clic court sur une carte | Affiche le titre dans un `Toast` |
| **Supprimer une note** | Appui long sur une carte | Supprime l'entrée correspondante en base |
| **Tout effacer** | Bouton flottant « Clear All » | Vide la table `notes_table` |

L'interface repose sur **Material Design 3** (toolbar, champs de saisie, cartes, FAB étendu) avec une palette de couleurs personnalisée.

---

## 📁 Arborescence des fichiers du projet

Structure des fichiers sources utiles (hors dossiers `build/`, `.gradle/` et `.idea/`) :

```text
Lab19/
├── README.md
├── build.gradle.kts              # Configuration Gradle racine
├── settings.gradle.kts           # Modules du projet
├── gradle.properties
├── gradlew / gradlew.bat         # Wrapper Gradle
│
├── gradle/
│   ├── libs.versions.toml        # Versions centralisées des dépendances
│   └── wrapper/
│       └── gradle-wrapper.properties
│
└── app/
    ├── build.gradle.kts          # Dépendances Room, Lifecycle, Material…
    ├── proguard-rules.pro
    │
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   │
        │   ├── java/com/example/roommvvm/
        │   │   │
        │   │   ├── ui/                          # Couche Vue (interface)
        │   │   │   ├── MainActivity.java        # Écran principal, observers LiveData
        │   │   │   └── NoteAdapter.java         # Adapter RecyclerView
        │   │   │
        │   │   ├── viewmodel/                   # Couche ViewModel
        │   │   │   └── NoteViewModel.java       # Pont UI ↔ données, survit à la rotation
        │   │   │
        │   │   └── data/                        # Couche Modèle
        │   │       ├── NoteRepository.java      # Source unique de vérité
        │   │       └── local/                   # Persistance Room
        │   │           ├── Note.java            # Entité (@Entity)
        │   │           ├── NoteDao.java         # Requêtes SQL (@Dao)
        │   │           └── NoteDatabase.java    # Instance singleton Room
        │   │
        │   └── res/
        │       ├── layout/
        │       │   ├── activity_main.xml        # Toolbar, formulaire, RecyclerView, FAB
        │       │   └── note_item.xml            # Carte d'une note (titre + contenu)
        │       ├── values/
        │       │   ├── colors.xml
        │       │   ├── strings.xml
        │       │   └── themes.xml               # Thème Material 3
        │       ├── values-night/themes.xml      # Thème mode sombre
        │       ├── drawable/                    # Icônes launcher
        │       ├── mipmap-*/                    # Icônes application (densités)
        │       └── xml/
        │           ├── backup_rules.xml
        │           └── data_extraction_rules.xml
        │
        ├── test/                                # Tests unitaires (exemple)
        └── androidTest/                           # Tests instrumentés (exemple)
```

### Rôle de chaque fichier clé

| Fichier | Rôle |
|---------|------|
| `Note.java` | Modèle de données : table `notes_table` avec `noteId` (clé auto-générée), `noteTitle`, `noteContent`. |
| `NoteDao.java` | Interface d'accès SQL : `insert`, `delete`, `clearAll`, `fetchAllNotes` (triées par ID décroissant). |
| `NoteDatabase.java` | Singleton Room (version 2) ; une seule instance partagée dans toute l'app. |
| `NoteRepository.java` | Abstraction entre ViewModel et DAO ; exécute les écritures sur un thread dédié. |
| `NoteViewModel.java` | Expose `LiveData<List<Note>>` à l'UI ; ne contient aucune référence à `Activity`. |
| `MainActivity.java` | Observe les notes, gère les clics et délègue toute logique métier au ViewModel. |
| `NoteAdapter.java` | Lie chaque `Note` à une carte `note_item.xml` dans le `RecyclerView`. |

---

## 🌳 Architecture MVVM (flux logique)

```text
📱 Couche Vue (UI)
│   ├── MainActivity        → observe LiveData, capture les saisies utilisateur
│   └── NoteAdapter         → affiche la liste dans le RecyclerView
│
└── 🧠 Couche ViewModel
    │   └── NoteViewModel   → prépare les données, survit aux changements de configuration
    │
    └── 🗄️ Couche Modèle (Data)
        │   └── NoteRepository   → source unique de vérité (Single Source of Truth)
        │
        └── 💾 Base locale (Room)
            ├── NoteDatabase   → instanciation Room (singleton)
            ├── NoteDao        → requêtes SQL
            └── Note          → entité / table SQLite
```

### Principe de séparation des responsabilités

- **Vue** (`MainActivity`, layouts XML) : affichage et interactions utilisateur uniquement. Elle ne touche jamais directement à la base de données.
- **ViewModel** (`NoteViewModel`) : conserve les données liées à l'écran pendant une rotation. Il délègue les opérations au Repository.
- **Modèle** (`NoteRepository` + Room) : gère la persistance, le threading et expose les données via `LiveData`.

Cette séparation facilite les tests, la maintenance et le respect des bonnes pratiques Android.

---

## 📖 Explication complète du fonctionnement

### Que se passe-t-il quand une note est ajoutée ?

1. L'utilisateur saisit un **titre** et une **description** dans les champs `TextInputEditText`.
2. Il clique sur le bouton **Save**.
3. `MainActivity.saveNewNote()` vérifie que les champs ne sont pas vides.
4. Un objet `Note(title, description)` est créé (sans `noteId` : Room le génère automatiquement).
5. `mainViewModel.insertNote(note)` est appelé.
6. Le **ViewModel** transmet la demande au **Repository** : `repository.insertNote(note)`.
7. Le **Repository** lance l'insertion sur un **thread secondaire** via `ExecutorService` :
   ```java
   databaseExecutor.execute(() -> notesDao.insertNote(note));
   ```
8. **Room** écrit la ligne dans la table SQLite `notes_table`.
9. La requête `fetchAllNotes()` est observée via **LiveData** : Room détecte le changement et publie la nouvelle liste.
10. L'**observer** dans `MainActivity` reçoit la liste mise à jour :
    ```java
    mainViewModel.fetchAllNotes().observe(this, notes -> notesAdapter.setNotes(notes));
    ```
11. `NoteAdapter.notifyDataSetChanged()` rafraîchit le **RecyclerView** — la nouvelle note apparaît en haut (tri `ORDER BY noteId DESC`).

> **Point important** : l'UI ne met jamais à jour manuellement la liste après une insertion. C'est **LiveData + Room** qui propagent le changement automatiquement.

### Que se passe-t-il lors de la suppression ?

1. L'utilisateur effectue un **appui long** sur une carte de note.
2. `NoteAdapter` déclenche le listener → `mainViewModel.deleteNote(note)`.
3. Le Repository exécute `notesDao.deleteNote(note)` en arrière-plan (Room identifie la note par son `noteId`).
4. LiveData notifie l'observer → la liste se met à jour sans action supplémentaire de l'Activity.

### Que se passe-t-il lors du « Clear All » ?

1. Clic sur le **ExtendedFloatingActionButton**.
2. `mainViewModel.clearAllNotes()` → `notesDao.clearAllNotes()` (`DELETE FROM notes_table`).
3. LiveData renvoie une liste vide → le RecyclerView se vide instantanément.

### Que se passe-t-il lors de la rotation de l'écran ?

1. Android **détruit et recrée** l'`Activity` (changement de configuration).
2. Le **ViewModel** (`NoteViewModel`), lié au cycle de vie via `ViewModelProvider`, **est conservé** : il n'est pas recréé.
3. Le `LiveData` existant est **ré-observé** dans la nouvelle instance de `MainActivity`.
4. Les notes restent affichées sans rechargement manuel ni perte de données en mémoire.

### Que se passe-t-il après fermeture complète de l'app ?

Les données **restent présentes** sur l'appareil. Elles sont stockées de façon persistante dans le fichier SQLite `notes_database`, géré par Room. Au prochain lancement, `fetchAllNotes()` recharge automatiquement toutes les notes sauvegardées.

---

## 🔄 Schéma du flux de données

```text
Utilisateur
    │
    ▼
MainActivity ──observe──► LiveData<List<Note>> ◄── NoteViewModel
    │                            ▲                      │
    │ insert / delete            │                      │
    └────────────────────────────┼──────────────────────┘
                                 │
                          NoteRepository
                                 │
                    ┌────────────┴────────────┐
                    ▼                         ▼
              NoteDao (lecture)      ExecutorService (écriture)
                    │                         │
                    └────────────┬────────────┘
                                 ▼
                          SQLite (Room)
```

- **Lectures** : `fetchAllNotes()` retourne un `LiveData` observé en permanence.
- **Écritures** (insert, delete, clear) : toujours déléguées à un thread d'arrière-plan pour ne pas bloquer le thread UI.

---

## 🛠️ Stack technique

| Composant | Technologie |
|-----------|-------------|
| Langage | Java |
| Base de données | [Room Persistence Library](https://developer.android.com/training/data-storage/room) |
| Architecture | ViewModel, LiveData, Repository pattern |
| Interface | RecyclerView, MaterialCardView, CoordinatorLayout, Material 3 |
| Concurrence | `ExecutorService` (single thread) pour les opérations d'écriture |
| SDK | Compile SDK 36 |

### Dépendances principales (via `app/build.gradle.kts`)

- `androidx.room:room-runtime` — ORM SQLite
- `androidx.lifecycle:lifecycle-viewmodel` — ViewModel
- `androidx.lifecycle:lifecycle-livedata` — observation réactive
- `com.google.android.material:material` — composants Material Design 3

---

## ⚙️ Installation et lancement

1. **Cloner** ce dépôt sur votre machine locale.
2. Ouvrir le dossier du projet dans **Android Studio** (Flamingo ou version plus récente recommandée).
3. Attendre la synchronisation **Gradle** des dépendances.
4. Vérifier que le **SDK Android** approprié est installé (Compile SDK : 36).
5. Lancer l'application sur un **émulateur** ou un **appareil physique** (API 24+).

---

## 💡 Concepts clés à retenir 

| Concept | Dans ce projet |
|---------|----------------|
| **Entity** | `Note` — représente une ligne de la table |
| **DAO** | `NoteDao` — définit les requêtes SQL de manière type-safe |
| **Database** | `NoteDatabase` — point d'entrée Room (singleton) |
| **Repository** | `NoteRepository` — cache la source de données à la couche supérieure |
| **ViewModel** | `NoteViewModel` — données UI-aware, indépendant de l'Activity |
| **LiveData** | Observable cycle-aware ; met à jour l'UI quand la DB change |
| **RecyclerView** | Liste performante des notes avec `NoteAdapter` |

---
## Realise par 
NIAMA NAFTAOUI

