# CLAUDE.md - Gender Transform Project

## Projektübersicht

Dieses Projekt ist ein **deutsches Text-Genderungs-System**, das Texte zwischen verschiedenen Gender-Schreibweisen transformiert. Es besteht aus:

1. **Spring Boot Backend** - API für KI-gestützte Texttransformation
2. **Browser Extensions** (Chrome, Firefox, Opera, Safari) - React-basierte Plugins
3. **Android App** - Accessibility-basierte Text-Transformation

## Kernkonzept: Gender-Modi

Das System unterstützt folgende Transformationsmodi:

| Modus | Enum-Wert | Beispiel | Beschreibung |
|-------|-----------|----------|--------------|
| Keine Änderung | `NULLMODUS` | — | Plugin inaktiv, Text bleibt unverändert |
| Generisches Maskulinum | `GENERISCH_MASKULIN` | Lehrer | Traditionelle maskuline Grundform |
| Langform | `LANGFORM` | Lehrerinnen und Lehrer | Beidnennung ausgeschrieben |
| Binnen-I | `BINNEN_I` | LehrerInnen | Großes I als Marker |
| Glottisschlag | `GLOTTISSCHLAG` | Lehrer'innen | Apostroph als Trenner |
| Genderstern | `GENDER_STERN` | Lehrer*innen | Asterisk als Trenner |
| Gender-Doppelpunkt | `GENDER_DOPPELPUNKT` | Lehrer:innen | Doppelpunkt als Trenner |
| **Intelligentes Gendern** | `INTELLIGENT` | Lehrerer/Lehrerin/Lehrer | ⭐ **EMPFOHLEN** - Kreutzer-System |

### Intelligentes Gendern nach Egon W. Kreutzer

Dies ist der **empfohlene Modus** und Nutzer sollen sanft dazu "genudged" werden.

**Konzept:** Drei distinkte Formen statt Überladung des generischen Maskulinums:

| Männlich (neu) | Weiblich | Neutral (Grundform) |
|----------------|----------|---------------------|
| Lehrerer | Lehrerin | Lehrer |
| Fußgängerer | Fußgängerin | Fußgänger |
| Baggerführerer | Baggerführerin | Baggerführer |
| Ärzter | Ärztin | Arzt |
| Bürgerer | Bürgerin | Bürger |

**Vorteile:**
- Keine Sonderzeichen (screenreader-freundlich)
- Kürzer als Langform
- Echte Dreiteilung: männlich, weiblich, neutral
- Neutrale Form für unbekanntes/irrelevantes Geschlecht

**Verwendungsregeln:**
- Eindeutig männlich → männliche Form (-erer)
- Eindeutig weiblich → weibliche Form (-erin)
- Unbekannt/irrelevant/gemischt → neutrale Grundform

---

## Technologie-Stack

### Backend (Spring Boot)
- **Java 21** mit Records, Pattern Matching, Text Blocks
- **Spring Boot 3.3+**
- **Spring WebFlux** (WebClient für OpenRouter)
- **Redis** für Caching
- **OpenRouter API** für KI-Modelle (bevorzugt: Claude)

### Browser Extensions
- **React 18** mit TypeScript
- **Vite** als Build-Tool
- Manifest V3 (Chrome), WebExtensions API (Firefox)
- Gemeinsamer Core-Code für alle Browser

### Android
- **Kotlin**
- **Accessibility Service** für Text-Erkennung
- Material Design 3

---

## Projektstruktur

```
gender-transform/
├── CLAUDE.md                          # Diese Datei
├── backend/                           # Spring Boot Backend
│   ├── pom.xml
│   └── src/main/java/de/gendertransform/
│       ├── GenderTransformApplication.java
│       ├── api/
│       │   ├── controller/
│       │   │   └── TransformController.java
│       │   ├── dto/
│       │   │   ├── TransformRequest.java
│       │   │   ├── TransformResponse.java
│       │   │   └── NudgeInfo.java
│       │   └── exception/
│       │       └── GlobalExceptionHandler.java
│       ├── domain/
│       │   ├── model/
│       │   │   └── GenderMode.java
│       │   └── service/
│       │       ├── GenderTransformService.java
│       │       ├── RuleEngineService.java
│       │       ├── CacheService.java
│       │       └── NudgingService.java
│       ├── integration/
│       │   ├── openrouter/
│       │   │   ├── OpenRouterClient.java
│       │   │   └── OpenRouterConfig.java
│       │   └── prompt/
│       │       └── PromptBuilder.java
│       └── config/
│           ├── RedisConfig.java
│           └── WebConfig.java
│
├── extension/                         # Browser Extensions
│   ├── package.json
│   ├── vite.config.ts
│   ├── tsconfig.json
│   └── src/
│       ├── popup/                     # React Popup UI
│       │   ├── App.tsx
│       │   ├── index.tsx
│       │   └── components/
│       │       ├── ModeSelector.tsx
│       │       ├── StatusIndicator.tsx
│       │       └── SettingsPanel.tsx
│       ├── content/                   # Content Scripts
│       │   ├── contentScript.ts
│       │   └── domProcessor.ts
│       ├── background/                # Service Worker
│       │   └── serviceWorker.ts
│       ├── shared/                    # Shared Code
│       │   ├── api/
│       │   │   └── transformClient.ts
│       │   ├── types/
│       │   │   └── index.ts
│       │   └── storage/
│       │       └── settings.ts
│       └── manifests/
│           ├── chrome.manifest.json
│           ├── firefox.manifest.json
│           └── safari.manifest.json
│
└── android/                           # Android App
    └── app/src/main/
        ├── kotlin/de/gendertransform/
        │   ├── MainActivity.kt
        │   ├── accessibility/
        │   │   └── GenderAccessibilityService.kt
        │   └── api/
        │       └── TransformApiClient.kt
        └── res/
```

---

## API-Spezifikation

### POST /api/v1/transform

**Request:**
```json
{
  "text": "Die Lehrer und Schüler der Schule...",
  "targetMode": "INTELLIGENT",
  "context": "formal"
}
```

**Response:**
```json
{
  "originalText": "Die Lehrer und Schüler der Schule...",
  "transformedText": "Die Lehrer und Schüler der Schule...",
  "appliedMode": "INTELLIGENT",
  "fromCache": false,
  "processingTimeMs": 230,
  "nudge": {
    "message": "Tipp: Das intelligente Gendern...",
    "suggestedMode": "INTELLIGENT",
    "learnMoreUrl": "https://egon-w-kreutzer.de/intelligentes-gendern"
  }
}
```

### GET /api/v1/modes

Gibt alle verfügbaren GenderModes mit Metadaten zurück.

### GET /api/v1/health

Health-Check Endpoint.

---

## Entwicklungsrichtlinien

### Code-Style

**Java (Backend):**
- Records für DTOs verwenden
- Pattern Matching in switch-Expressions
- Text Blocks für mehrzeilige Strings (Prompts)
- Lombok sparsam einsetzen (@RequiredArgsConstructor, @Slf4j)
- Optional statt null zurückgeben

**TypeScript (Extensions):**
- Functional Components mit Hooks
- Typen explizit definieren (keine `any`)
- Barrel Exports (index.ts) für Module

### Wichtige Konventionen

1. **NULLMODUS** muss immer zuerst geprüft werden (keine API-Calls wenn inaktiv)
2. **Caching** vor KI-Aufruf prüfen (Redis)
3. **Regelbasierte Transformation** für einfache Fälle vor KI
4. **Nudging** für INTELLIGENT-Modus: sanft, nicht aufdringlich (ca. jeder 5. Request)
5. **Prompts** in separaten Dateien/Methoden, gut dokumentiert

### Testing-Strategie

- Unit Tests für Services (Mockito)
- Integration Tests für Controller (@WebMvcTest)
- E2E Tests für Extensions (Playwright)
- Spezielle Testfälle für deutsche Grammatik-Edge-Cases

---

## Entwicklungsworkflow

Der Entwicklungsworkflow folgt dem TDD-Ansatz: Tests werden immer VOR dem Produktionscode geschrieben. Nach jeder Implementierung erfolgen automatisch Code-Reviews.

### Phase 1: Backend-Entwicklung

| Schritt | Agent | Beschreibung |
|---------|-------|--------------|
| 1.1 | `Explore` | Codebase erkunden, bestehende Strukturen verstehen |
| 1.2 | `Plan` | Implementierungsplan erstellen |
| 1.3 | `backend-test-writer` | **Tests ZUERST schreiben** (TDD) |
| 1.4 | `backend-test-reviewer` | Tests auf Qualität prüfen |
| 1.5 | `spring-boot-backend-dev` | Produktionscode implementieren |
| 1.6 | `spring-boot-reviewer` | Code-Review (automatisch) |
| 1.7 | `codex-backend-reviewer` | Zweite Meinung (automatisch) |

### Phase 2: Frontend-Entwicklung (Browser Extensions)

| Schritt | Agent | Beschreibung |
|---------|-------|--------------|
| 2.1 | `Explore` | Codebase erkunden |
| 2.2 | `Plan` | Implementierungsplan erstellen |
| 2.3 | `frontend-e2e-test-writer` | **Tests ZUERST schreiben** (TDD) |
| 2.4 | `react-frontend-developer` | React-Komponenten implementieren |
| 2.5 | `react-code-reviewer` | Code-Review (automatisch) |
| 2.6 | `codex-frontend-reviewer` | Zweite Meinung (automatisch) |
| 2.7 | `frontend-test-executor` | Tests ausführen |
| 2.8 | `accessibility-screen-reader-auditor` | WCAG AA prüfen (automatisch) |

### Phase 3: Mobile Build (Android)

| Schritt | Agent | Beschreibung |
|---------|-------|--------------|
| 3.1 | `capacitor-android-builder` | Android-App mit Capacitor erstellen |

### Hilfs-Agents

| Agent | Verwendung |
|-------|------------|
| `general-purpose` | Komplexe, multi-step Aufgaben |
| `claude-code-guide` | Fragen zu Claude Code Features |

---

## Umgebungsvariablen

```properties
# Backend (application.yml oder Environment)
OPENROUTER_API_KEY=sk-or-...
OPENROUTER_MODEL=anthropic/claude-sonnet-4
REDIS_HOST=localhost
REDIS_PORT=6379
```

---

## Build & Run

### Backend
```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

### Extension (Development)
```bash
cd extension
npm install
npm run dev          # Startet Vite Dev Server
npm run build:chrome # Baut Chrome Extension
npm run build:firefox # Baut Firefox Extension
```

### Extension laden
- **Chrome:** chrome://extensions → "Entpackte Erweiterung laden" → `dist/chrome`
- **Firefox:** about:debugging → "Temporäres Add-on laden" → `dist/firefox/manifest.json`

---

## Offene Aufgaben / Roadmap

### Phase 1: Backend MVP
- [ ] Spring Boot Projekt aufsetzen
- [ ] GenderMode Enum mit allen Modi
- [ ] TransformController mit Basic Endpoint
- [ ] OpenRouterClient Integration
- [ ] PromptBuilder für alle Modi
- [ ] Basis-Tests

### Phase 2: Chrome Extension
- [ ] Vite + React Setup
- [ ] Popup UI mit ModeSelector
- [ ] Content Script für DOM-Manipulation
- [ ] API Client für Backend
- [ ] Settings Persistence (chrome.storage)

### Phase 3: Optimierung
- [ ] Redis Caching implementieren
- [ ] RuleEngineService für häufige Begriffe
- [ ] NudgingService für INTELLIGENT-Empfehlung
- [ ] Rate Limiting

### Phase 4: Weitere Browser
- [ ] Firefox Extension Port
- [ ] Safari Extension (Xcode Wrapper)
- [ ] Opera (Chrome-kompatibel)

### Phase 5: Android
- [ ] Accessibility Service
- [ ] Overlay oder Clipboard-Lösung
- [ ] Material Design UI

---

## Wichtige Links

- [Intelligentes Gendern (Kreutzer)](https://egon-w-kreutzer.de/intelligentes-gendern)
- [OpenRouter API Docs](https://openrouter.ai/docs)
- [Chrome Extension Manifest V3](https://developer.chrome.com/docs/extensions/mv3/)
- [Spring Boot Docs](https://docs.spring.io/spring-boot/docs/current/reference/html/)

---

## Hinweise für Claude Code

Bei der Arbeit an diesem Projekt beachte:

1. **Sprache:** Code-Kommentare auf Englisch, UI-Texte und Prompts auf Deutsch
2. **Das intelligente Gendern ist der bevorzugte Modus** - bei Unklarheiten diesen priorisieren
3. **Deutsche Grammatik ist komplex** - bei Transformationen Edge-Cases bedenken (Artikel, Pronomen, Deklination)
4. **Performance wichtig** - Caching und Regelengine vor KI-Aufrufen
5. **Datenschutz beachten** - Keine Texte unnötig speichern, DSGVO-konform

Bei Fragen zur Architektur oder Implementierung: Diese CLAUDE.md als Referenz nutzen.
