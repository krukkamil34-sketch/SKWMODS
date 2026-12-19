# SKW MODS

Mod Fabric (tylko po stronie klienta) dla Minecrafta 1.21.4 - 1.21.11.

## Funkcje
Keystrokes 2.0, Combo Counter, Hit Color, Armor HUD, Potion HUD, Target HUD,
Toggle Sprint, Zoom, FPS + RAM HUD, Custom Crosshair, koordynaty, efekty cząsteczkowe,
Fullbright, Damage Tint, Low Fire, Clear Water, animacja totemu, kompas, zegar, biom, ostrzeżenie o zużyciu,
licznik strzał i totemów, animacje rąk i przedmiotów, aury i cząsteczki (Orbit, Soul, Galaxy, świetliki), poświata przedmiotów, presety, tryb screenshota (F8), Freelook (przytrzymaj Lewy Alt), własny kursor z edytorem, obrys postaci, dynamiczna kamera, efekty skrzyń i portali, ping, czas w świecie, pogoda, Kill Effects, animacja screenshota.

### Nowe w 1.1.0 (48 funkcji, kategorie w menu)
- **Gracz:** Player Chams, Player Outline, Fake Shadow, Mirror Player, Player Silhouette, Animated Skin, Dissolve Effect, Spawn Animation.
- **Świat:** Colored Fog, Sun Rays, Underwater Bubbles, Lava Glow, Custom Nether Sky, End Sky Customizer, Ambient Particles, Block Highlight.
- **Animacje:** Smooth Inventory, Smooth Hotbar Switching, Menu Transition, Animated Buttons, Smooth Health Change, Smooth Boss Bar, Animated Chat Messages (plus Animowany XP).
- **Przedmioty:** Item Enchantment Color, Item Rarity Border, Item Name Background, Custom Item Tooltip, Animated Item Tooltip, Item Durability Bar Color, Custom Map Frame, Custom Book GUI.
- **HUD:** Direction HUD, World Age HUD, Light Level HUD, Chunk Border HUD, Entity Counter, Block Counter, FPS Graph, Memory Graph.
- **Specjalne:** Retro Mode, Pixel Filter, Vignette Customizer, Color Blind Modes, CRT Effect, Night Vision Tint, Screenshot Border, Cinematic Bars.

Nowe menu: kategorie z ikonami, suwaki (przeciągaj), opisy funkcji w stopce, siła/kolor/tryb dla każdego efektu.

**Ograniczenia:** efekty świata i filtry ekranu to nakładki GUI i cząsteczki, nie shadery, dzięki czemu działają
we wszystkich wersjach 1.21.4-1.21.11. Mgła, niebo, Color Blind i Retro nie zmieniają renderu silnika.

## Sterowanie
- prawy Shift: menu
- C (przytrzymaj): zoom

## Budowanie
GitHub Actions buduje plik .jar dla każdej wersji. Pobierz go z zakładki Actions -> Artifacts.
Wymagane: Fabric Loader i Fabric API.

### Kill Sound i Hit Sound
Dźwięk po zabiciu i przy trafieniu. Własne pliki `.wav` lub `.ogg` wrzucasz do `config/skwmods/sounds/kill` oraz
`config/skwmods/sounds/hit` (mp3 trzeba najpierw zamienić na ogg lub wav). W menu wybierasz konkretny plik albo
losowy, ustawiasz głośność i możesz odtworzyć próbkę. Bez plików gra wbudowany, wygenerowany dźwięk.
