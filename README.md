# SKW MODS

Mod Fabric (tylko po stronie klienta) dla Minecrafta **1.21 - 1.21.11** (12 wersji: 1.21, 1.21.1, 1.21.2, 1.21.3, 1.21.4, 1.21.5, 1.21.6, 1.21.7, 1.21.8, 1.21.9, 1.21.10, 1.21.11).

## Funkcje
Keystrokes 2.0, Combo Counter, Hit Color, Armor HUD, Potion HUD, Target HUD,
Toggle Sprint, Zoom, FPS + RAM HUD, Custom Crosshair, koordynaty, efekty cząsteczkowe,
Fullbright, Damage Tint, Low Fire, Clear Water, animacja totemu, kompas, zegar, biom, ostrzeżenie o zużyciu,
licznik strzał i totemów, animacje rąk i przedmiotów, aury i cząsteczki (Orbit, Soul, Galaxy, świetliki), poświata przedmiotów, presety, tryb screenshota (F8), Freelook (przytrzymaj Lewy Alt), własny kursor z edytorem, obrys postaci, dynamiczna kamera, efekty skrzyń i portali, ping, czas w świecie, pogoda, Kill Effects, animacja screenshota.

### Nowe w 1.2.0
- **Wersje 1.21, 1.21.1, 1.21.2, 1.21.3** (poza dotychczasowymi 1.21.4 - 1.21.11). Każda wersja ma własny plik .jar.
- **Odporność na błędy:** błąd w jednym efekcie lub elemencie HUD nie wyrzuca już z gry. Po trzech błędach tylko ta funkcja jest pomijana do restartu, a reszta moda działa dalej. Konfiguracja zapisuje się atomowo, więc awaria w trakcie zapisu jej nie psuje.
- **Ulubione:** gwiazdka przy każdej funkcji i przycisk „Ulubione” obok wyszukiwarki.
- **Własne klawisze:** w ustawieniach każdej funkcji wiersz „Klawisz” (kliknij i naciśnij klawisz, PPM czyści). Klawisz włącza i wyłącza funkcję w grze.
- **Styl HUD:** Klasyczny, Szkło, Akcent, Bez tła (Ustawienia albo edytor HUD).
- **Nowe elementy HUD:** Speedometer, Looking At, Food & Saturation.
- **Edytor HUD:** panel narzędzi przeskakuje na przeciwną stronę niż wybrany element, przeciąganie przyciąga się do środka i krawędzi z liniami pomocniczymi.
- **Nowe motywy:** Neon, Sunset, Gold, Mono.
- Poprawki: nazwa trzymanego przedmiotu nie dubluje się już z tą z gry przy „Item Name Background”, dekoracje slotów poprawnie poruszają się razem z animacją otwarcia ekwipunku.

### Nowe w 1.1.0 (48 funkcji, kategorie w menu)
- **Gracz:** Player Chams, Player Outline, Fake Shadow, Mirror Player, Player Silhouette, Animated Skin, Dissolve Effect, Spawn Animation.
- **Świat:** Colored Fog, Sun Rays, Underwater Bubbles, Lava Glow, Custom Nether Sky, End Sky Customizer, Ambient Particles, Block Highlight.
- **Animacje:** Smooth Inventory, Smooth Hotbar Switching, Menu Transition, Animated Buttons, Smooth Health Change, Smooth Boss Bar, Animated Chat Messages (plus Animowany XP).
- **Przedmioty:** Item Enchantment Color, Item Rarity Border, Item Name Background, Custom Item Tooltip, Animated Item Tooltip, Item Durability Bar Color, Custom Map Frame, Custom Book GUI.
- **HUD:** Direction HUD, World Age HUD, Light Level HUD, Chunk Border HUD, Entity Counter, Block Counter, FPS Graph, Memory Graph.
- **Specjalne:** Retro Mode, Pixel Filter, Vignette Customizer, Color Blind Modes, CRT Effect, Night Vision Tint, Screenshot Border, Cinematic Bars.

Nowe menu: kategorie z ikonami, suwaki (przeciągaj), opisy funkcji w stopce, siła/kolor/tryb dla każdego efektu.

**Ograniczenia:** efekty świata i filtry ekranu to nakładki GUI i cząsteczki, nie shadery, dzięki czemu działają
we wszystkich wersjach 1.21 - 1.21.11. Mgła, niebo, Color Blind i Retro nie zmieniają renderu silnika.

## Sterowanie
- prawy Shift: menu
- C (przytrzymaj): zoom

## Budowanie
GitHub Actions buduje plik .jar dla każdej wersji i testuje start gry. Gotowe jary z gałęzi `main` trafiają do zakładki **Releases** (po jednym pliku na wersję Minecrafta, np. `SKW-MODS-1.2.0+1.21.1.jar`).
Wymagane: Fabric Loader i Fabric API.

### Kill Sound i Hit Sound
Dźwięk po zabiciu i przy trafieniu. Własne pliki `.wav` lub `.ogg` wrzucasz do `config/skwmods/sounds/kill` oraz
`config/skwmods/sounds/hit` (mp3 trzeba najpierw zamienić na ogg lub wav). W menu wybierasz konkretny plik albo
losowy, ustawiasz głośność i możesz odtworzyć próbkę. Bez plików gra wbudowany, wygenerowany dźwięk.
