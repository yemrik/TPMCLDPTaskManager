# TaskManager – TP01 MCLDP (Design Patterns + MVC)

Gestionnaire de tâches en console (Java 11+, aucune dépendance externe).

| Couche | Paquetage | Rôle |
|---|---|---|
| Modèle | `model`, `model.creator`, `model.facade` | logique métier, stockage, patrons Factory Method / Facade / Observer (sujet) |
| Vue | `view` | `ConsoleView`, observateurs `TaskListView` et `ActivityLogView` |
| Contrôleur | `controller` | `TaskController` |

## Patrons
- **Factory Method** (création) : `TaskCreator` + `SimpleTaskCreator`, `UrgentTaskCreator`, `RecurringTaskCreator`
- **Facade** (structure) : `TaskManagerFacade`
- **Observer** (comportement) : `TaskObserver`, `TaskModel` (sujet), `TaskListView`, `ActivityLogView`

## Compiler et lancer
```
mkdir out
javac -d out $(find src -name "*.java")
java -cp out com.taskmanager.Main
java -cp out com.taskmanager.SelfTest     # 17 tests automatiques
```
Avec Maven : `mvn compile`.
