# IPTV România — prototip Android TV / Android

## Funcționalitate
- Ecran principal nativ cu 20 de canale identificate pe pagina principală Cool-TV.
- Fiecare canal are patru acțiuni Server 1–4.
- Selectarea unui server deschide pagina canalului în WebView și încearcă să apese automat butonul serverului cu același număr.
- Dacă site-ul își schimbă structura și apăsarea automată nu funcționează, pagina rămâne deschisă pentru selectarea manuală a serverului.
- Player ExoPlayer pentru URL-uri media directe HTTPS autorizate (.m3u8, .mp4, .mpd).

## Important
Paginile publice consultate afișează butoane Server 1–4, dar nu expun în mod clar URL-uri media directe. Prin urmare, butoanele din aplicație deschid pagina canalului și încearcă selectarea serverului în pagina furnizorului; ele nu reprezintă linkuri directe către fluxurile video. Disponibilitatea și funcționarea serverelor depind de Cool-TV și de platformele terțe. Nu extragem fluxuri protejate și nu ocolim restricții de acces.

Cool-TV declară că agregă embed-uri găzduite de platforme terțe și că nu garantează drepturile sau funcționarea tuturor linkurilor. Folosește numai fluxuri pe care ai dreptul să le accesezi.

## Construire
1. Deschide proiectul în Android Studio.
2. Așteaptă sincronizarea Gradle.
3. Rulează pe telefon / Android TV sau alege Build > Build APK(s).

Acesta este cod sursă de prototip, nu APK compilat sau semnat.

## Generare APK automat în GitHub Actions
Proiectul include workflow-ul `.github/workflows/android-apk.yml`.

1. Creează un repository GitHub nou.
2. Încarcă în repository toate fișierele și folderele din acest proiect (inclusiv folderul ascuns `.github`).
3. Deschide fila **Actions** din repository și alege workflow-ul **Build Android APK**.
4. Apasă **Run workflow**. Poți și să faci push pe ramura `main` pentru a porni automat compilarea.
5. După terminare, deschide rularea reușită și descarcă artifact-ul **IPTV-Romania-debug-APK**.
6. Dezarhivează artifact-ul; fișierul rezultat este `app-debug.apk`. Transferă-l pe Android TV/telefon și instalează-l. Este un APK debug, nu unul semnat pentru distribuție în Play Store.

Nu pot porni eu workflow-ul în contul tău GitHub sau publica fișierul în contul tău. Compilarea se execută în GitHub Actions după ce încarci proiectul.
