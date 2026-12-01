# Design Identity — CrumbRatio (`io.appfactory.crumbratio`)

## 1. Visual Archetype & Brand Mood
- **Archetype**: *Editorial Ink* — **Hearth Bakery & Stone-Milled Flour Journal**
- **Brand Mood**: Warm, tactile, and unhurried — evoking a flour-dusted oak proofing bench, a cast-iron Dutch oven lid lifting to reveal a blistered caramelized ear, and a hand-inked artisan baker's formula ledger.
- **Anti-Slop Guarantee**: Zero neon gradients, zero generic Material purple, zero cluttered dashboard cards. Every metric is formatted with tabular monospace alignment, generous warm-parchment whitespace, crisp 1dp hairline dividers, and tactile rotary/wheel feedback.

## 2. Color System (`ui/theme/Color.kt`)
Optional Material You dynamic color is available in Settings (disabled by default so the Hearth Bakery identity is unmistakable on first launch).

### Light Palette — *Einkorn Flour & Caramelized Crust*
| Token | Hex | Usage |
|---|---|---|
| `background` | `#FAF5EC` | Warm einkorn flour parchment canvas |
| `surface` | `#FAF5EC` | Primary sheet & scaffold surface |
| `surfaceContainerLowest` | `#FFFDF9` | Elevated formula ledger cards |
| `surfaceContainerLow` | `#F5EFE3` | Secondary info bands & table headers |
| `surfaceContainer` | `#EFE7D8` | Chip containers, step cards, bottom nav |
| `surfaceContainerHigh` | `#E6DCC9` | Input fields & pressed tactile states |
| `primary` | `#B45309` | Caramelized crust amber (primary CTAs, hydration arc) |
| `onPrimary` | `#FFFDF9` | High-contrast cream ink on amber (`>= 4.6:1`) |
| `primaryContainer` | `#FDE6C4` | Active tab indicator, warm highlight badges |
| `onPrimaryContainer` | `#3F1B00` | Deep roasted crust text on primaryContainer |
| `secondary` | `#881337` | Rye-berry burgundy (levain/preferment & fold alerts) |
| `onSecondary` | `#FFFDF9` | Crisp contrast on burgundy |
| `secondaryContainer` | `#FADCE5` | Pro badge & preferment accent pill |
| `onSecondaryContainer` | `#3A0616` | Deep burgundy ink |
| `tertiary` | `#3D6B4F` | Sourdough starter sage (fermentation ready / optimal DDT) |
| `onTertiary` | `#FFFFFF` | Contrast ink on sage |
| `tertiaryContainer` | `#D7ECDD` | Optimal dough temp / fold completed pill |
| `onTertiaryContainer` | `#0F2E1C` | Deep botanical ink |
| `onBackground` / `onSurface` | `#1F1713` | Dark hearth espresso ink (`> 13:1` on `#FAF5EC`) |
| `onSurfaceVariant` | `#5E5046` | Stone-milled grain secondary labels (`>= 5.8:1`) |
| `outline` | `#8B7B6E` | Input borders & active hairlines |
| `outlineVariant` | `#DDD2C0` | Crisp 1dp editorial ledger dividers |
| `error` | `#B3261E` | Over-fermentation / extreme water temp warning |

### Dark Palette — *Cast-Iron Dutch Oven Espresso*
| Token | Hex | Usage |
|---|---|---|
| `background` | `#1A1412` | Cast-iron Dutch-oven espresso |
| `surface` | `#1A1412` | Primary dark scaffold |
| `surfaceContainerLowest` | `#120E0C` | Recessed dial wells & canvas backdrops |
| `surfaceContainerLow` | `#221B18` | Ledger cards |
| `surfaceContainer` | `#2A211E` | Bottom navigation & secondary cards |
| `surfaceContainerHigh` | `#352A26` | Interactive inputs & chips |
| `primary` | `#F5A65B` | Golden crust amber glow (`>= 7.5:1` on `#1A1412`) |
| `onPrimary` | `#3D1900` | Deep espresso ink on golden amber |
| `primaryContainer` | `#6E3204` | Warm roasted amber container |
| `onPrimaryContainer` | `#FFE0BE` | Light cream ink |
| `secondary` | `#F08CA8` | Softened rye-berry rose (`>= 6.5:1` on `#1A1412`) |
| `onSecondary` | `#4E081F` | Deep wine ink |
| `secondaryContainer` | `#66102B` | Burgundy badge container |
| `onSecondaryContainer` | `#FFD9E3` | Light rose ink |
| `tertiary` | `#85C79B` | Luminous starter sage |
| `onTertiary` | `#0C331D` | Deep forest ink |
| `tertiaryContainer` | `#234B33` | Completed stage pill |
| `onTertiaryContainer` | `#CFEFD9` | Pale sage ink |
| `onBackground` / `onSurface` | `#F4EBE1` | Warm flour-white ink (`> 12:1` on `#1A1412`) |
| `onSurfaceVariant` | `#C7B8AA` | Muted stone grain secondary ink (`>= 7.2:1`) |
| `outline` | `#918174` | Visible borders in dark mode |
| `outlineVariant` | `#3E332D` | Hairline dividers |
| `error` | `#F2B8B5` | Soft legible warning |

## 3. Typography Pairing (`ui/theme/Type.kt`)
All fonts are bundled locally in `app/src/main/res/font/` (100% SIL OFL, zero runtime network downloads):
- **Display & Editorial Headings**: **Newsreader** (`newsreader_regular`, `newsreader_semibold`, `newsreader_bold`, `newsreader_italic`) — classic high-contrast editorial serif for formula titles, section headers, and hero hydration readouts.
- **UI Body & Labels**: **Plus Jakarta Sans** (`plus_jakarta_sans_regular`, `plus_jakarta_sans_medium`, `plus_jakarta_sans_semibold`, `plus_jakarta_sans_bold`) — clean geometric warmth for readable step instructions and buttons.
- **Gram, Percentage & Timer Tables**: **DM Mono** (`dm_mono_regular`, `dm_mono_medium`) with `fontFeatureSettings = "tnum"` on every weight (`g`), baker's percentage (`%`), temperature (`°C` / `°F`), and countdown (`mm:ss`).

## 4. Signature Interactive Canvas & Micro-Interactions
- **Interactive Canvas Hydration & Flour-Blend Radial Composition Wheel** (`HydrationCompositionWheel.kt`):
  - Custom Compose `Canvas` displaying concentric stone-mill rings: outer segmented ring for flour blend breakdown (Bread, Whole Wheat, Rye, Einkorn/Spelt, 00 Tipo) and inner luminous amber hydration arc (`50%–100%+`) with preferment contribution notch and tactile drag/tap-to-inspect segments.
  - Smooth spring-animated sweep (`animateFloatAsState`), center tabular hydration percentage readout, and subtle `HapticFeedbackType.TextHandleMove` when crossing 5% hydration detents or switching scaling presets.
- **Tactile Bake Stage Progress Rail**: Animated numeric countdown (`AnimatedContent`) with `HapticFeedbackType.LongPress` when marking a stretch-and-fold complete.

## 5. Native Android Superpowers
1. **Jetpack Glance Home Screen Widget** (`ActiveBakeGlanceWidget`): Displays the active bake's formula name, current fermentation stage, next fold countdown, and one-tap deep link to the Fold Timer.
2. **Local Fold Notifications with Inline Actions** (`BakeTimerNotificationManager` + `BakeNotificationActionReceiver`): Posts non-intrusive fold reminders with inline **"Mark Fold Done"** and **"+15 min"** notification actions that update Room state directly without even unlocking the screen.
3. **Static App Shortcuts** (`res/xml/shortcuts.xml`): Instant launcher jumps to **Quick Scale Dough**, **DDT Water Temp**, and **Start Bake**.

## 6. Layout, Accessibility & Resilience Standards
- **Edge-to-Edge**: `enableEdgeToEdge()` with proper `Scaffold` insets and `navigationBarsPadding()` / `imePadding()`.
- **Zero Friction Launch**: Opens directly into the live **Scale & Formula** workbench preloaded with *Country Sourdough Boule* (75% true hydration) — no login wall, no forced carousel, plus a dismissible 1-card quick-start banner on first run.
- **150% Font Scale & Rotation Resilience**: All nav labels, metric chips, and ledger rows use `maxLines` + `TextOverflow.Ellipsis`, scrollable `LazyColumn` / `verticalScroll` containers, and `ViewModel`-hoisted state so rotation and 1.5× font scaling never clip or lose data.
- **Touch Targets**: Minimum `48.dp` on all buttons, steppers, and checkboxes; explicit `contentDescription` on every icon button; stable `Modifier.testTag(...)` on all primary navigation items, controls, and tier toggles.
