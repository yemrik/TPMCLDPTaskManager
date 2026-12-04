# TaskManager – TP01 MCLDP (Design Patterns + MVC)

Gestionnaire de tâches en console (Java 11+, aucune dépendance externe).

| Couche | Paquetage | Rôle |
|---|---|---|
| Modèle | `model`, `model.creator`, `model.export` | logique métier, stockage, export, patrons Factory Method / Adapter / Observer (sujet) |
| Bibliothèque externe (simulée) | `com.thirdparty.csv` | `CsvFileWriter`, classe tierce qu'on ne modifie pas |
| Vue | `view` | `ConsoleView`, observateurs `TaskListView` et `ActivityLogView` |
| Contrôleur | `controller` | `TaskController` |

## Patrons
- **Factory Method** (création) : `TaskCreator` + `SimpleTaskCreator`, `UrgentTaskCreator`, `RecurringTaskCreator`
- **Adapter** (structure, adaptateur objet) : `TaskExporter` (interface cible), `CsvExportAdapter` (adaptateur), `CsvFileWriter` (service adapté, bibliothèque tierce), `TaskModel` (client). Le modèle exporte la liste des tâches sans connaître la bibliothèque CSV, dont l'interface (lignes de `String[]`, chemin de fichier) ne correspond pas à la sienne.
- **Observer** (comportement) : `TaskObserver`, `TaskModel` (sujet), `TaskListView`, `ActivityLogView`

## Compiler et lancer
```
mkdir out
javac -d out $(find src -name "*.java")
java -cp out com.taskmanager.Main
java -cp out com.taskmanager.SelfTest     # 22 tests automatiques
```
Avec Maven : `mvn compile`.
