<div align="center">

<img src="docs/icon.svg" width="96" alt="Icône Dexlicious">

# Dexlicious

**Collection personnelle des aliments et boissons scannés, pour Android™.**

Chaque produit scanné est identifié par son code-barres, noté, puis ajouté à une collection numérotée. Sans compte, sans publicité : les données restent sur l'appareil.

[![Version](https://img.shields.io/github/v/release/zoltex999/dexlicious?label=version&color=FFAE7A)](https://github.com/zoltex999/dexlicious/releases)
![Android 8+](https://img.shields.io/badge/Android-8%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4?logo=jetpackcompose&logoColor=white)
![Open Food Facts](https://img.shields.io/badge/données-Open%20Food%20Facts-FF8714)
[![Licence](https://img.shields.io/badge/licence-PolyForm%20NC-lightgrey)](LICENSE.md)

<br>

<a href="https://github.com/zoltex999/dexlicious/releases/latest/download/Dexlicious.apk"><img src="docs/install.svg" width="350" alt="Installer Dexlicious"></a>

<br>

<img src="docs/store/strip.png" width="100%" alt="Scanne ce que tu manges, note chaque trouvaille et complète ton dex">

</div>

---

## Fonctionnalités

<table>
<tr><td width="56" align="center"><img src="docs/icons/scan.svg" width="32" alt=""></td><td><b>Scan</b><br>Lecture du code-barres hors ligne avec ML Kit. Nom, marque et photo sont récupérés depuis Open Food Facts.</td></tr>
<tr><td width="56" align="center"><img src="docs/icons/star.svg" width="32" alt=""></td><td><b>Notation</b><br>Note de 1 à 5 étoiles, commentaire, type (boisson ou snack) et goût (sucré ou salé).</td></tr>
<tr><td width="56" align="center"><img src="docs/icons/grid.svg" width="32" alt=""></td><td><b>Collection</b><br>Chaque produit reçoit un numéro de dex. Affichage en grille ou en liste, trois tailles de cartes.</td></tr>
<tr><td width="56" align="center"><img src="docs/icons/filter.svg" width="32" alt=""></td><td><b>Recherche et filtres</b><br>Par nom, type, goût, note minimale et marque, avec plusieurs ordres de tri.</td></tr>
<tr><td width="56" align="center"><img src="docs/icons/medal.svg" width="32" alt=""></td><td><b>Paliers</b><br>Un palier est signalé à 10, 25, 50 et 100 produits, puis à chaque centaine.</td></tr>
<tr><td width="56" align="center"><img src="docs/icons/pen.svg" width="32" alt=""></td><td><b>Saisie manuelle</b><br>Pour un produit sans code-barres ou absent d'Open Food Facts, avec photo prise dans l'app.</td></tr>
<tr><td width="56" align="center"><img src="docs/icons/theme.svg" width="32" alt=""></td><td><b>Apparence</b><br>Quatre couleurs d'accent et un mode sombre, clair ou système.</td></tr>
<tr><td width="56" align="center"><img src="docs/icons/globe.svg" width="32" alt=""></td><td><b>Langues</b><br>Français, anglais et allemand, choisis au premier lancement puis dans les réglages.</td></tr>
<tr><td width="56" align="center"><img src="docs/icons/widget.svg" width="32" alt=""></td><td><b>Widgets</b><br>Deux widgets d'écran d'accueil : compteur, dernier produit et accès direct au scan.</td></tr>
</table>

## Confidentialité

<img src="docs/icons/lock.svg" width="32" alt="" align="left">

Aucun compte, aucune publicité, aucune télémétrie : celle de ML Kit est désactivée. Le seul appel réseau est adressé à l'API publique d'Open Food Facts lors d'un scan. Permissions demandées : caméra, internet et vibration.

## Installation

1. Télécharger `Dexlicious.apk` depuis la [dernière release](https://github.com/zoltex999/dexlicious/releases/latest) sur le téléphone (Android 8 ou plus récent).
2. Ouvrir le fichier et autoriser l'installation quand Android le demande.
3. Choisir la langue, puis autoriser la caméra au premier scan.

Une nouvelle version s'installe par-dessus la précédente sans perte de données. L'app ne se met jamais à jour automatiquement.

## Compilation

Prérequis : JDK 17 ou supérieur et SDK Android 37.2.

```powershell
.\gradlew.bat assembleDebug
```

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

Pour un APK release, copier `keystore.properties.example` en `keystore.properties` (ignoré par git) et y renseigner la clé de signature. Sans ce fichier, `assembleRelease` refuse de signer. Utiliser toujours la même clé et incrémenter `versionCode` permet d'installer les mises à jour sans perte de données.

## Stack technique

Kotlin, Jetpack Compose, CameraX, ML Kit Barcode Scanning, Room, DataStore, OkHttp, kotlinx.serialization, Coil.

## Licences

Code sous [PolyForm Noncommercial 1.0.0](LICENSE.md) : libre de l'étudier, le modifier et le redistribuer, sauf pour un usage commercial.

Police [Unbounded](app/src/main/assets/OFL.txt) sous SIL Open Font License 1.1. Données produits © Open Food Facts, sous licence ODbL.

Android est une marque de Google LLC. Le robot Android est reproduit ou modifié à partir d'une ressource créée et partagée par Google, utilisée selon les conditions de la licence Creative Commons Attribution 3.0.
