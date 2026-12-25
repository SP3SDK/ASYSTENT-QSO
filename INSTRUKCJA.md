# Asystent QSO 1.2.1 — instrukcja testera

## 1. Instalacja

**Android 8 lub nowszy.** Zaktualizuj Android System WebView. W wersji 1.1 wejdź w Dziennik → Eksport CSV i zapisz kopię. Otwórz Asystent-QSO-1.2.1.apk. Wybierz aktualizację i zachowaj poprzednie dane. Jeśli Android zgłasza niezgodność podpisu, zatrzymaj instalację i zgłoś błąd. Nie usuwaj poprzedniego programu. Po instalacji sprawdź liczbę wpisów, notatki i zdjęcia.

**Windows 10 lub 11 x64.** Zamknij poprzednią wersję. Sprawdź pochodzenie instalatora i sumę SHA-256. W PowerShell użyj polecenia poniżej w folderze z pobranym plikiem i porównaj wynik z SHA256SUMS.txt.

```powershell
Get-FileHash .\Asystent-QSO-Setup-1.2.1.exe -Algorithm SHA256
```

Instalator nie jest podpisany certyfikatem Authenticode. Windows może wyświetlić ostrzeżenie o nieznanym wydawcy. Nie wyłączaj zabezpieczeń. W razie wątpliwości przerwij instalację. Uruchom kreator instalacji, wybierz opcjonalny skrót i otwórz Asystenta z menu Start. Program i środowiska uruchomieniowe instalują się lokalnie dla bieżącego użytkownika. Przygotuj około 1 GB wolnego miejsca. Deinstalator zostawia dane użytkownika.

## 2. Pierwsze QSO

1. W profilu podaj znak i lokator lub wybierz QTH na mapie. Wybierz kategorię pozwolenia i pasma. Wskazówki nie zastępują warunków pozwolenia i aktualnych przepisów.
2. Ustaw pasmo, częstotliwość i emisję. Wpisz znak korespondenta. Jeżeli jest w dzienniku, dotknij przycisku historii. Wyczyść filtry, by wrócić do pełnej listy.
3. Sprawdź znak w lokalnej bazie lub wpisz QTH samodzielnie. Przy kilku miejscowościach wybierz właściwy powiat. Odległość do centrum miejscowości lub pola lokatora jest przybliżona. W Windows ekran kompasu podaje azymut. W Androidzie trzymaj urządzenie płasko, z dala od metalu.
4. Potwierdź znak, uzupełnij raporty i notatki. Opcjonalnie dołącz zdjęcie, a na telefonie pozycję GPS. Naciśnij „Zapisz QSO”. Czas jest zapisywany w UTC.
5. Otwórz Dziennik, rozwiń dzień i wpis. Wybierz edycję, jeśli chcesz dopisać szczegóły. Wpisy bez częstotliwości wymagają jej podania przy edycji.

## 3. Odbiór CW

Wybierz emisję CW → Nasłuch CW. Ustaw radio tak, aby słychać było jeden możliwie czysty ton. Zbliż telefon do głośnika lub wybierz wejście audio na komputerze. Pozostaw puste pole tonu dla automatyki. Możesz również podać częstotliwość słyszanego tonu, np. 700 Hz. To nie jest częstotliwość radiowa w MHz.

Wybierz „Rozpocznij nasłuch” i potwierdź mikrofon. Obserwuj poziom dźwięku, ton, tempo WPM i tekst. Przy zakłóceniach zawęź filtr w radiu. Zatrzymaj odbiór po krótkiej pauzie na końcu wiadomości, popraw treść i skopiuj ją lub dodaj do notatek. Zapisz QSO osobno. Sam odbiór nie oznacza nawiązania łączności. Zamknięcie okna kończy sesję. Niezapisany tekst może zniknąć przy zmianie formularza.

## 4. SSTV

Ustaw częstotliwość i wejdź do SSTV. Sprawdź pasmo i emisję, wybierz źródło audio na komputerze, dodaj notatkę i zaakceptuj nasłuch przed początkiem transmisji. Po pełnym odbiorze sprawdź Galerię i Dziennik. Aby zachować osobny plik PNG, użyj przycisku przy obrazie. W danej chwili włączaj tylko jeden dekoder.

## 5. Telefon → komputer → telefon

- Przed wyjazdem na obu urządzeniach wykonaj osobne kopie CSV. Nadaj im różne nazwy z datą.
- W komputerze wybierz Dziennik → Eksport CSV. Skopiuj oryginalny plik kablem USB. W telefonie wybierz Import CSV i sprawdź liczbę wpisów. Po wyjeździe powtórz operację w przeciwnym kierunku.
- CSV Asystenta zachowuje identyfikatory. Te same wpisy są pomijane. Gdy jedno ID ma dwie wersje, rozwiń „Porównaj różnice”. Program pokazuje do 100 konfliktów i zachowuje lokalną treść. W razie potrzeby ręcznie edytuj wpis. Brak rekordu w pliku nie usuwa go z urządzenia.
- Limit CSV to 10 MB. Nie zapisuj pliku ponownie w Excelu przed importem. CSV nie przenosi zdjęć, PNG SSTV ani dokładnych współrzędnych GPS. Nie jest pełną kopią całej aplikacji.
- Do wymiany z innym programem użyj ADIF. Import obsługuje tekstowe .adi i .adif do 5 MB i 3000 QSO na plik. Wybierz znak własny, sprawdź podgląd i zaznacz nowe wpisy. Porównanie uwzględnia znaki, minutę UTC, pasmo i emisję. Import obejmuje podstawowe pola. Dane QSL i załączniki nie są przenoszone.
- Eksport ADIF obejmuje wszystkie, wybrane, nowe QSO lub zakres dat. Notatki są opcjonalne. Polskie znaki są upraszczane. Same odbiory SSTV są pomijane.

## 6. Baza UKE i zgłaszanie błędów

Profil → Baza znaków UKE → Aktualizuj bazę UKE → Pobierz. Wymaga internetu. Przed aktualizacją w terenie sprawdź dostęp do sieci. QTH z pozwolenia może różnić się od bieżącego miejsca nadawania.

Uwagi prześlij na sp3sdk@gmail.com. Podaj wersję 1.2.1, system i opis kroków. 73! SP3SDK
