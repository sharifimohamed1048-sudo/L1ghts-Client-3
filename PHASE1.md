# L1ghts Client – Phase 1: Research & Architecture

## 1. Kompatibilität
- **"Minecraft 1.26.3" existiert nicht.** Seit 2026 nutzt Minecraft Jahres-Versionierung: 26.1, 26.1.2, 26.2 ...
- Verifiziert (Fabric-Blog/Docs, CurseForge): 26.1 ist unobfuskiert, braucht **Java 25**, **Gradle 9.4+**,
  **Loom 1.15** (Plugin-ID `net.fabricmc.fabric-loom`), Fabric Loader **0.18.4+**, Fabric API **0.148.0+26.1.2** (für 26.1/26.1.1/26.1.2).
- Keine Mappings mehr: Mojang-Namen (KeyMapping statt KeyBinding, Identifier statt ResourceLocation).
- Nicht verifiziert: Fabric-API-Build für 26.2/26.3. Bitte genaue Spielversion prüfen.
- Alle Mods für <=1.21.11 sind inkompatibel.

## 2. HugoSMP-Datenquellen (Stand der Recherche)
- Keine öffentliche API oder Doku gefunden.
- Es existiert die Community-Mod "HugoSMP Tweaks" (clientseitig, MC 1.21.4–1.21.11), die Preise pro Item im Auction House
  und in Tooltips anzeigt. Das spricht dafür, dass sich Preise aus den GUI-Slots/Tooltips lesen lassen.
- Ob und wie Sell-/Order-Menüs aufgebaut sind, ist **nicht belegt** und muss im Spiel geprüft werden.
- Offen, nur ingame klärbar: Menü-Titel, Slot-Layout, Tooltip-Format (Preis, Verkäufer, Restzeit), Paginierung, Befehle.
- Historie: nur das, was der Client selbst beobachtet. Vor dem ersten Scan gibt es keine Vergangenheitsdaten.
- Regeln: passiv, nur Lesen sichtbarer Container-Inhalte, keine Pakete, keine Automatik.
  Prüfe die HugoSMP-Regeln, ob automatisiertes Durchblättern erlaubt ist (sonst nur Daten erfassen, die der Spieler selbst öffnet).

## 3. Architektur (Pakete unter dev.l1ghts.client)
- `core` Config, Logging, Secrets (API-Keys nur aus Config-Datei/Umgebungsvariable, nie im Code)
- `data` SQLite (Preise, Listings, Snapshots), Export/Import, eigener Worker-Thread
- `capture` Screen-Reader (liest ContainerScreen-Slots/Tooltips, Parser pro Menütyp)
- `market` Statistik (Median, Durchschnitt, Liquidität, Verkaufsrate aus verschwundenen Listings)
- `craft` Rezept-Graph aus Vanilla-RecipeManager, Profit/ROI
- `meta` Meta-Discovery (Graphsuche über Kauf→Craft→Verkauf, Budget-/Reservefilter)
- `invest` Bewertung STRONG BUY…AVOID, strikt getrennt: Historie vs. Prognose
- `ai` LLM-Provider-Interface (OpenAI-kompatibel, Anthropic, lokal/Ollama), Tool-Calling, Rechen-Engine (BigDecimal)
- `ui` Theme-System, Komponenten, Sidebar, Screens; Hotkey Right Shift
- Threading: Datenbank, Analyse und HTTP nie auf dem Render-Thread.

## 4. Nächste Schritte
Phase 2 beginnt mit dem Capture-Prototyp. Dafür brauche ich echte Daten: Screenshots der Menüs
(/ah, Sell, Orders) samt Item-Tooltips, oder die Menü-Titel und Slot-Layouts.

## Update (Phase 2, Schritt 1) – Erkenntnisse aus den Screenshots
- Zielversion 26.3 (Fabric Loader >=0.20.1, Fabric API 0.165.0+26.3; Loom-Version für 26.3 prüfen).
- 26.3 nutzt SDL statt GLFW: Keycodes geändert -> Hotkey wird per Namen ("key.keyboard.right.shift") aufgelöst.
- Menüs (Screenshots): /ah "AUKTIONEN" (36 Item-Slots + Button-Leiste: Refresh, Suche, Seite zurück, Filter, Seite vor, Orange, Grün +),
  /order "ORDERS" (gleiches Layout), /sell "Items verkaufen" (Slots + Bestätigen-Button), "SELLMULTI" (9 Kategorie-Icons).
- Preise stehen vermutlich in der Lore der Items (nicht belegt!). Daher ScreenDumper: schreibt die Slots + Tooltip-Zeilen
  jeder geöffneten Seite nach config/l1ghts/dumps/*.json. Auf Basis dieser echten Daten werden die Parser gebaut.
