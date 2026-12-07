# Suivi des expéditions — Examen Design Patterns

Application Java 21 : estimation du coût des tronçons, suivi des expéditions et contrôle du rôle `AGENT`. Le projet utilise Strategy, Adapter, Decorator, State, Observer et deux aspects AspectJ.

## Lancer le projet

Dans un terminal avec Java 21 et Maven (`mvn -v` doit afficher Java 21). Sur le poste de l’examen, si `mvn` n’est pas reconnu ou si un autre JDK est sélectionné, utiliser les installations locales pour ce terminal PowerShell :

```powershell
$env:JAVA_HOME = "$env:USERPROFILE\.jdks\ms-21.0.7"
$maven = Get-ChildItem "$env:USERPROFILE\.m2\wrapper\dists\apache-maven-3.9.16-bin" -Recurse -Filter mvn.cmd | Select-Object -First 1
$env:Path = "$env:JAVA_HOME\bin;$($maven.DirectoryName);$env:Path"
mvn -v
```

```powershell
mvn clean compile exec:java
mvn clean compile javafx:run
```

La première commande exécute les scénarios de `Main.java`. La seconde ouvre l’interface. Utiliser le build Maven : une compilation `javac` seule n’applique pas les aspects.

**Exemple JavaFX :** créer le colis de 2 kg, ajouter A → B (100 km, Standard et les deux options), puis B → C (40 km, Express et sans option). « Estimer » affiche **44,80 DH**. Essayer d’expédier en `LECTEUR`, puis choisir `AGENT` pour expédier et confirmer la livraison. Le rôle est un sélecteur de démonstration, pas une authentification.

Conception : [diagramme PlantUML](docs/diagramme.puml) · Rapport : [Word](docs/Rapport_Examen_Design_Patterns.docx) · [PDF](docs/Rapport_Examen_Design_Patterns.pdf).

## Étapes Git (PowerShell)

Le dossier existe déjà et `origin` est configuré. Exécuter **un bloc après chaque étape**, après 15 à 20 minutes de travail réel depuis le commit précédent. Ne pas exécuter les blocs d’un coup et ne pas antidater les commits. Le dernier bloc contient le push.

```powershell
Set-Location -LiteralPath 'C:\Users\Chaimae\Desktop\S5\Distributed system and micro services\examen-dp'
git status --short --branch
git remote -v
```

**1. Colis, sites, tronçons et Strategy** — vérifier les invariants et recalculer les deux exemples de tarif à la main.

```powershell
git add -- src/main/java/net/chaimae/model/Colis.java src/main/java/net/chaimae/model/Site.java src/main/java/net/chaimae/model/Troncon.java src/main/java/net/chaimae/strategy/PolitiqueTarifaire.java src/main/java/net/chaimae/strategy/TarifStandard.java src/main/java/net/chaimae/strategy/TarifExpress.java
git commit -m "feat(tarifs): définir le modèle et les stratégies" -m "Valider les mesures et proposer les tarifs standard et express."
```

**2. Adapter et Decorator** — relire l’arrondi au gramme, la conversion en DH et le chaînage des deux options.

```powershell
git add -- src/main/java/net/chaimae/legacy/AncienCalculateur.java src/main/java/net/chaimae/adapter/CalculateurAdapter.java src/main/java/net/chaimae/decorator/OptionTarifaire.java src/main/java/net/chaimae/decorator/SuiviRenforce.java src/main/java/net/chaimae/decorator/ManutentionSpeciale.java
git commit -m "feat(tarifs): adapter le calculateur et cumuler les options" -m "Convertir grammes et centimes et décorer le tarif de chaque tronçon."
```

**3. Expédition, State et Observer** — vérifier les transitions, la continuité de l’itinéraire et le désabonnement.

```powershell
git add -- src/main/java/net/chaimae/model/Expedition.java src/main/java/net/chaimae/state/EtatExpedition.java src/main/java/net/chaimae/state/Preparation.java src/main/java/net/chaimae/state/EnTransit.java src/main/java/net/chaimae/state/Livree.java src/main/java/net/chaimae/observer/ObservateurExpedition.java
git commit -m "feat(expedition): gérer les transitions et les abonnés" -m "Valider le parcours et notifier uniquement les changements réussis."
```

**4. AspectJ et démonstration** — lancer `mvn clean compile exec:java` et vérifier les traces et refus.

```powershell
git add -- pom.xml src/main/java/net/chaimae/Main.java src/main/java/net/chaimae/aspects/ContexteUtilisateur.java src/main/java/net/chaimae/aspects/JournalisationAspect.java src/main/java/net/chaimae/aspects/SecuriteAspect.java
git commit -m "feat(aop): journaliser et protéger les opérations sensibles" -m "Tisser les aspects avec Maven et vérifier le modèle en console."
```

**5. JavaFX** — utiliser le scénario de la section « Lancer le projet ».

```powershell
git add -- src/main/java/net/chaimae/ui/ExpeditionFx.java
git commit -m "feat(javafx): ajouter l'écran d'expédition" -m "Saisir les tronçons, estimer le coût et suivre les changements d'état."
```

**6. Documentation** — relire le diagramme et les rapports avant d’envoyer.

```powershell
git add -- README.md docs/diagramme.puml docs/Rapport_Examen_Design_Patterns.docx docs/Rapport_Examen_Design_Patterns.pdf
git commit -m "docs: livrer le diagramme UML et le rapport" -m "Présenter les choix de conception et les résultats observés."
git log -6 --format="%h %ai %s"
git push -u origin main
```

Rendre le dépôt public à la fin de l’épreuve et déposer le code et le PDF dans Classroom selon les consignes.
