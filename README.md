# Ticket Reader

Prosta aplikacja na Androida (Kotlin + Jetpack Compose). Pokazuje wybrane zdjęcie
biletu/karnetu na środku ekranu i **pamięta je nawet po całkowitym zamknięciu aplikacji**.
Pod zdjęciem jest przycisk **„Zmień zdjęcie"**, który otwiera systemowy Photo Picker.

Aplikacja zapisuje **własną, prywatną kopię** wybranego zdjęcia, więc bilet wyświetli się
po restarcie nawet wtedy, gdy usuniesz oryginał z galerii.

## Jak pobrać gotową aplikację (APK) na telefon — bez Android Studio

Aplikację buduje automatycznie GitHub Actions po każdym pushu na branch roboczy.

1. Wejdź w zakładkę **Actions** w tym repozytorium i poczekaj, aż workflow **„Build APK"**
   zakończy się na zielono (kilka minut).
2. Na telefonie otwórz w przeglądarce stronę najnowszego wydania:
   **https://github.com/PoprostuAdiren/Ticket-Reader/releases/latest**
   (albo: zakładka **Releases** → wydanie „Ticket Reader (najnowszy build)").
3. Pobierz plik **`app-debug.apk`**.
4. Otwórz pobrany plik. Gdy telefon zapyta — zezwól przeglądarce/menedżerowi plików na
   **„Instalowanie nieznanych aplikacji"**, a następnie kliknij **Zainstaluj**.
5. Uruchom **Ticket Reader**, kliknij **„Zmień zdjęcie"** i wybierz bilet.

> APK jest w wersji *debug* (podpisany kluczem debugowym) — to normalne dla aplikacji
> instalowanej poza sklepem Google Play.

## Jak ustawić własną ikonę aplikacji (przez przeglądarkę, bez Android Studio)

1. W repozytorium na GitHubie wejdź do folderu `app/src/main/res/mipmap-xxxhdpi/`.
2. Kliknij **Add file → Upload files**.
3. Przeciągnij swój obrazek **przemianowany dokładnie na `ic_launcher.png`**
   (zalecane: kwadrat PNG, np. 512×512 px). Plik o tej samej nazwie nadpisze placeholder.
4. Zatwierdź commit na branch roboczy — GitHub Actions zbuduje nowe APK z Twoją ikoną.

## Szczegóły techniczne

- Język: **Kotlin**, UI: **Jetpack Compose** (Material 3), jeden ekran.
- Pakiet: `com.example.ticketreader`, `minSdk 24`, `target/compileSdk 35`.
- Wybór zdjęcia: **Android Photo Picker** (`ActivityResultContracts.PickVisualMedia`).
- Trwałość: kopia w prywatnej pamięci aplikacji (`filesDir`) + ścieżka w `SharedPreferences`.
- Wyświetlanie obrazu: **Coil 3**.
