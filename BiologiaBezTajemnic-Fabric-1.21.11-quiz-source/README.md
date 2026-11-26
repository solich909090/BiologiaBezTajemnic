# Biologia bez tajemnic — Fabric 1.21.11

Autor: Filip Solich  
Minecraft Java: 1.21.11  
Loader: Fabric  
Java: 21

## Funkcje
- `/biologia quiz` — uruchamia pięciopytaniowy quiz.
- `/biologia odpowiedz a` — odpowiada na aktualne pytanie (a, b, c lub d).
- `/biologia wynik` — pokazuje wynik ostatniego quizu.
- `/biologia temat plazience`
- `/biologia temat nicienie`
- `/biologia temat pasozyty`
- `/biologia temat choroby`

Quiz obejmuje płazińce, nicienie, przystosowania pasożytów i profilaktykę. Materiał jest napisany własnymi słowami, a nie skopiowany z podręcznika.

## Budowanie pliku JAR
1. Zainstaluj JDK 21 i Gradle (lub otwórz projekt w IntelliJ IDEA).
2. W folderze projektu uruchom `gradle build`.
3. Gotowy plik JAR będzie w `build/libs/`.
4. Włóż JAR do folderu `mods` razem z Fabric API.
5. Uruchom Minecraft 1.21.11 z Fabric.

## Uwaga
To jest kod źródłowy projektu, nie gotowy, przetestowany plik JAR. Wersje zależności w `gradle.properties` mogą wymagać aktualizacji, jeśli repozytorium Fabric opublikuje nowsze wydania.
