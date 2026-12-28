package pl.visuals;

import static pl.visuals.Config.Option.*;

import java.util.EnumMap;
import java.util.Map;

/** Krotkie opisy funkcji pokazywane w menu. Przyblizenia sa nazwane wprost. */
final class Info {
    private static final Map<Config.Option, String> TEXT = new EnumMap<>(Config.Option.class);

    private static void d(Config.Option o, String text) {
        TEXT.put(o, text);
    }

    static {
        d(KILLSOUND, "Dźwięk po zabiciu przeciwnika. Własne pliki .wav/.ogg wrzucasz do config/skwmods/sounds/kill.");
        d(HITSOUND, "Dźwięk przy każdym potwierdzonym trafieniu. Pliki .wav/.ogg wrzucasz do config/skwmods/sounds/hit.");
        d(CHAMS, "Własny kolor postaci: pulsujący obrys w wybranym kolorze (widać w trzeciej osobie).");
        d(PLAYEROUTLINE, "Stały obrys postaci w wybranym kolorze.");
        d(FAKESHADOW, "Dodatkowy cień pod graczem z cząsteczek (trzecia osoba).");
        d(MIRROR, "Element HUD: stylizowana postać z odbiciem, pozuje jak Ty (kucanie, bieg, obrażenia).");
        d(SILHOUETTE, "Kolorowa sylwetka: obrys plus powłoka cząsteczek zmieniająca kolor z wysokością.");
        d(ANIMSKIN, "Świecące, mrugające oczy i pas blasku wędrujący po ciele (nakładka cząsteczek).");
        d(DISSOLVE, "Postać rozsypuje się w pył po śmierci.");
        d(SPAWNANIM, "Pierścień cząsteczek i błysk przy wejściu do świata oraz odrodzeniu.");
        d(COLORFOG, "Kolorowa mgła jako nakładka na ekran, gęstsza przy ziemi (nie zmienia mgły silnika).");
        d(SUNRAYS, "Promienie słońca w dzień na otwartym niebie, bez deszczu (nakładka).");
        d(BUBBLES, "Dodatkowe bąbelki wokół głowy pod wodą.");
        d(LAVAGLOW, "Poświata na krawędziach ekranu i iskry, gdy jesteś blisko lawy.");
        d(NETHERSKY, "Kolorowa zorza w górnej części ekranu w Netherze (nakładka).");
        d(ENDSKY, "Kolorowe niebo z migoczącymi gwiazdami w Endzie (nakładka).");
        d(AMBIENT, "Delikatne cząsteczki otoczenia dobrane do wymiaru lub wybranego trybu.");
        d(BLOCKHL, "Krawędzie i zaznaczona ściana bloku w wybranym kolorze (cząsteczki).");
        d(SMOOTHINV, "Płynne otwieranie ekwipunku i skrzyń (lekkie przybliżenie).");
        d(SMOOTHHOTBAR, "Zaznaczenie slotu płynnie przesuwa się po hotbarze.");
        d(MENUTRANS, "Przejście przy otwieraniu menu i ekranów gry.");
        d(BTNANIM, "Animowane przyciski: ramka, poświata i linia po najechaniu kursorem.");
        d(SMOOTHHP, "Biała smuga na sercach pokazuje utracone zdrowie i znika płynnie.");
        d(SMOOTHBOSS, "Płynny pasek najbliższego bossa (Wither, Smok Endu) pod paskiem z gry.");
        d(CHATANIM, "Animowany znacznik przy czacie po nowej wiadomości.");
        d(ENCHCOLOR, "Kolor slotu zależny od najwyższego enchantu (hotbar i ekwipunek).");
        d(RARITYBORDER, "Ramka slotu zależna od rzadkości przedmiotu.");
        d(NAMEBG, "Własne tło i gradient pod nazwą trzymanego przedmiotu.");
        d(TOOLTIP, "Opis przedmiotu z gradientem nazwy, linią i paskiem wytrzymałości.");
        d(TOOLTIPANIM, "Przesuwający się blask na nazwie w opisie przedmiotu.");
        d(DURABAR, "Własne kolory paska wytrzymałości (hotbar i ekwipunek).");
        d(MAPFRAME, "Ramka z pozycją i kierunkiem, gdy trzymasz mapę.");
        d(BOOKGUI, "Nowy wygląd ksiąg: ciemne tło, poświata, ramka i zakładka.");
        d(DIRHUD, "Element HUD: duży kierunek N/E/S/W, stopnie i pasek.");
        d(WORLDAGE, "Element HUD: wiek świata w dniach i godzinach.");
        d(LIGHT, "Poziom światła: B = blok, N = niebo. Czerwony 0 oznacza spawn mobów.");
        d(CHUNKS, "Numer chunka, pozycja w chunku i granice z cząsteczek.");
        d(ENTCOUNT, "Licznik widocznych encji, mobów i przedmiotów.");
        d(BLOCKCOUNT, "Ile sztuk trzymanego bloku masz w ekwipunku.");
        d(FPSGRAPH, "Wykres FPS z ostatnich sekund oraz min i średnia.");
        d(MEMGRAPH, "Wykres użycia pamięci RAM.");
        d(SPEEDO, "Element HUD: prędkość pozioma w blokach na sekundę (w pojeździe liczy się pojazd).");
        d(LOOKAT, "Element HUD: nazwa bloku albo moba, na który patrzysz.");
        d(FOODHUD, "Element HUD: poziom głodu i nasycenia.");
        d(RETRO, "Styl retro: odcień, linie skanowania i ciemne rogi.");
        d(PIXELFILTER, "Siatka pikseli nałożona na obraz (siła = grubość komórek).");
        d(VIGNETTE, "Regulowane przyciemnienie rogów i krawędzi.");
        d(COLORBLIND, "Paleta moda bezpieczna dla daltonistów. Nie przekolorowuje świata gry.");
        d(CRT, "Efekt starego monitora: linie, jasny pas i rozjazd barw.");
        d(NVTINT, "Własny odcień ekranu przy noktowizji.");
        d(SCREENBORDER, "Ramka do screenshotów, w trybie F8 (HUD ukryty) lub zawsze.");
        d(CINEMATIC, "Czarne paski filmowe w wybranych proporcjach (przysłaniają dół HUD).");
    }

    static String of(Config.Option o) {
        return TEXT.getOrDefault(o, "");
    }
}
