<div align="center">

<img src="docs/icon.svg" width="96" alt="Icône Dexlicious">

# Dexlicious

**Le Pokédex de tout ce que tu manges et bois.**

Scanne un code-barres, note le produit de 1 à 5 étoiles, et il rejoint ta collection avec son numéro de dex. Gratuit, sans pub, sans compte : tout reste sur ton téléphone.

![Version](https://img.shields.io/badge/version-1.3-FFAE7A)
![Android 8+](https://img.shields.io/badge/Android-8%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4?logo=jetpackcompose&logoColor=white)
![Open Food Facts](https://img.shields.io/badge/données-Open%20Food%20Facts-FF8714)

</div>

---

## Pourquoi

Les applis de nutrition comptent tes calories. Dexlicious, elle, collectionne : chaque chips, soda ou snack testé devient une carte numérotée (#001, #002…), comme un dex qu'on complète.

## Fonctionnalités

- 📷 **Scan instantané** : ML Kit lit le code-barres hors ligne, Open Food Facts remplit le nom, la marque et la photo.
- ⭐ **Note et commentaire** : 1 à 5 étoiles, un mot sur le goût, boisson ou snack, sucré ou salé.
- 🗂️ **Ta collection** : en grille ou en liste, trois tailles de cartes, recherche et filtres par type, goût, note et marque.
- 🏆 **Paliers** : 10, 25, 50, 100… une petite fête à chaque cap.
- ✍️ **Saisie manuelle** : un produit sans code-barres ou inconnu d'Open Food Facts ? Prends ta photo et remplis la fiche.
- 🎨 **À ton goût** : quatre couleurs (abricot, menthe, framboise, myrtille), mode sombre, clair ou système.
- 🌍 **Trois langues** : français, anglais, allemand, choisies au premier lancement.
- 🧩 **Widgets** : ton compteur et ton dernier produit sur l'écran d'accueil, avec un bouton Scanner.

## Vie privée

Aucun compte, aucune pub, aucune télémétrie (celle de ML Kit est coupée). Le seul appel réseau part vers l'API publique d'Open Food Facts au moment d'un scan. Permissions : caméra, internet, vibration.

## Compiler

JDK 17+ et le SDK Android 37.2.

```powershell
.\gradlew.bat assembleDebug
```

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

Pour un APK release : copie `keystore.properties.example` en `keystore.properties` (ignoré par git) et indique ta clé. Sans ce fichier, `assembleRelease` refuse de signer. Garde toujours la même clé et augmente `versionCode` : les mises à jour s'installent alors par-dessus sans perdre la collection.

## Licences

Police [Unbounded](app/src/main/assets/OFL.txt) sous SIL Open Font License 1.1. Données produits © Open Food Facts, sous ODbL.
