# Dexlicious

Le Pokédex de tout ce que tu manges et bois. Tu scannes un code-barres, la fiche se remplit avec Open Food Facts, tu donnes une note de 1 à 5 étoiles et le produit entre dans ta collection avec un numéro de dex.

Gratuit, sans pub, sans compte. Tout reste sur le téléphone. Le seul appel réseau va à l'API publique Open Food Facts au moment d'un scan (fiche et photo du produit).

## Prérequis

- JDK 17 ou plus (testé avec Temurin 21)
- SDK Android avec la plateforme 37.2 (`platforms;android-37.2`)
- `adb` (platform-tools)

Si ta variable `JAVA_HOME` pointe vers un JDK absent, corrige-la le temps de la session :

```powershell
$env:JAVA_HOME="C:\Program Files\Eclipse Adoptium\jdk-21.0.12.8-hotspot"
```

Le fichier `local.properties` (non versionné) indique le SDK :

```
sdk.dir=C\:\\Users\\<utilisateur>\\AppData\\Local\\Android\\Sdk
```

## Commandes

```powershell
.\gradlew.bat testDebugUnitTest
```

```powershell
.\gradlew.bat lintDebug
```

```powershell
.\gradlew.bat assembleDebug
```

L'APK est produit dans `app\build\outputs\apk\debug\app-debug.apk`.

## Installer sur le téléphone

Avec un câble USB, une fois le débogage USB activé :

```powershell
adb devices; adb install -r app\build\outputs\apk\debug\app-debug.apk
```

Sans câble : copie l'APK sur le téléphone, ouvre-le avec Mes fichiers et autorise l'installation d'applis inconnues pour Mes fichiers.

## Signature

L’APK debug est signé avec le keystore debug standard (`%USERPROFILE%\.android\debug.keystore`).

L’APK release est signé avec ta propre clé, rangée hors du projet dans `%USERPROFILE%\.keystores\dexlicious-release.jks`. Crée-la une fois (keytool demande le mot de passe) :

```powershell
New-Item -ItemType Directory -Force "$env:USERPROFILE\.keystores" | Out-Null; & "C:\Program Files\Eclipse Adoptium\jdk-21.0.12.8-hotspot\bin\keytool.exe" -genkeypair -v -keystore "$env:USERPROFILE\.keystores\dexlicious-release.jks" -alias dexlicious -keyalg RSA -keysize 4096 -validity 10000 -dname "CN=Zoltex"
```

Copie ensuite `keystore.properties.example` en `keystore.properties` à la racine du projet (ignoré par git) et remplis le chemin, l’alias et le mot de passe. Sans ce fichier, `assembleRelease` échoue avec un message clair au lieu de signer avec la clé debug.

```powershell
.\gradlew.bat assembleRelease
```

Pour que les mises à jour s’installent par-dessus sans perdre la collection :

- garde le même `applicationId` (`com.zoltex.dexlicious`) ;
- signe toujours avec la même clé : sauvegarde le `.jks` et son mot de passe ;
- augmente `versionCode` dans `app/build.gradle.kts` à chaque version ;
- si la base Room change, monte sa version et ajoute une migration explicite (le schéma exporté est dans `app/schemas`).

## Langues, thèmes et widget

L’app existe en français, anglais et allemand. La langue se choisit au premier lancement puis dans les réglages. Les réglages proposent aussi quatre couleurs d’accent et un mode sombre, clair ou système. Deux widgets d’écran d’accueil (4×2 et 2×2) affichent le compteur, le dernier produit et un bouton Scanner.

## Pile technique

Kotlin, Jetpack Compose, CameraX, ML Kit Barcode Scanning (modèle embarqué), Room, DataStore, OkHttp, kotlinx.serialization, Coil. Un seul module `:app`, MVVM avec injection manuelle (`AppContainer`).

La télémétrie de ML Kit est coupée dans le manifest (backend `datatransport` retiré), et l'APK ne demande que les permissions `CAMERA`, `INTERNET` et `VIBRATE`.

## Licences

Police Unbounded : SIL Open Font License 1.1, copiée dans `app/src/main/assets/OFL.txt`. Données produits : Open Food Facts (ODbL).
