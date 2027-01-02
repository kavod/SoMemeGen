# SoMemeGen

SoMemeGen est un soundboard Android pour importer et lancer ses mèmes sonores préférés.

## Fonctionnalités

- Import de fichiers audio depuis le stockage de l’appareil.
- Copie privée des fichiers dans l’application pour une lecture hors ligne.
- Grille de boutons avec lecture, arrêt et suppression.
- Conservation de la bibliothèque après redémarrage.
- Interface française adaptée aux thèmes clair et sombre.

Aucun compte, aucune publicité et aucune permission réseau ne sont nécessaires.

## Compilation

Prérequis : JDK 17 et SDK Android 34.

```bash
./gradlew assembleDebug
```

L’APK de débogage est généré dans `app/build/outputs/apk/debug/app-debug.apk`.

## Tests

```bash
./gradlew testDebugUnitTest
```

## Licence

Ce projet est distribué sous licence GNU GPL v3. Voir `LICENSE`.
