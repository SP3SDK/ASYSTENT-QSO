# Budowanie wersji testowej

Katalog główny zawiera źródła i gotowy interfejs w assets/index.html. Do modyfikacji użyj base.html, patch.py oraz cw/ui.html i cw/worker.js. Generator patch.py wymaga Python 3. Zawarty silnik cw/engine.js zbudowano z GGMorse przez Emscripten 3.1.64. Odtworzenie silnika wymaga em++ w PATH i polecenia (cd cw && bash build.sh). Potem wykonaj python3 patch.py.

## Android
Na Linuxie potrzebne są JDK 17+, Android SDK Platform 35, build-tools 34.0.0, zip i R8 z D8. Wskaż JAVA_HOME, ANDROID_HOME oraz R8_JAR. Ustaw KEYSTORE i PASSFILE na lokalne pliki własnego klucza i hasła. Uruchom bash build.sh. Nigdy nie umieszczaj kluczy w repozytorium. Obcy klucz nie zaktualizuje istniejącego APK podpisanego przez autora.

## Windows x64
Projekt używa Electron 39.2.7 i Temurin JRE 17.0.19+10 dla Windows x64, NSIS 3.11, JDK 17+, Bash i Python 3. Do produkcji należy zaktualizować środowiska do wspieranych i powtórzyć testy.

1. Z oficjalnego wydania https://github.com/electron/electron/releases/tag/v39.2.7 pobierz electron-v39.2.7-win32-x64.zip. SHA-256 3464537fa4be6b7b073f1c9b694ac2eb1f632d6ec36f6eeac9e00d8a279f188c. Rozpakuj zawartość do pack, zmień nazwę electron.exe na Asystent-QSO.exe. Usuń z paczki domyślną aplikację resources/default_app.asar.
2. Pobierz OpenJDK17U-jre_x64_windows_hotspot_17.0.19_10.zip z https://github.com/adoptium/temurin17-binaries/releases/tag/jdk-17.0.19%2B10. SHA-256 79a598e1fbb4e16582d92c4ee22280a3c4d72fd52606e1e46b1223c0fe53b0da. Rozpakuj do pack/resources/app/jre tak, by istniał bin/java.exe. Zachowaj wszystkie informacje licencyjne i katalog legal.
3. Uruchom bash win/build.sh z katalogu głównego. Polecenie generuje stronę Windows, kompiluje adapter SSTV i tworzy instalator. Przed szerszą dystrybucją sprawdź licencje, podpisz pliki Authenticode i przetestuj instalację, aktualizację i odinstalowanie na czystym Windows.

Testy interfejsu wymagają Playwright i Chromium. Przykład — python3 transfer.py. Testy CW używają próbki generowanej przez python3 make_sample.py. Testy SSTV w tests/CheckLive.java i tests/CheckPD.java uruchamia się z klasami Robot36 i JDK. Przed publikacją autor powinien wybrać warunki licencji własnego kodu oraz potwierdzić uprawnienia do redystrybucji baz i materiałów graficznych.
