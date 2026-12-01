# CrumbRatio (`io.appfactory.crumbratio`) — Product & Engineering Spec

- **Slug**: `crumb-ratio`
- **Cluster**: Artisan Baking, Sourdough & Culinary Math
- **Tagline**: Offline sourdough & bread baker's percentage calculator, DDT water-temp math & fermentation fold scheduler.
- **Primary ASO Keyword**: `sourdough baker percentage calculator offline`
- **Secondary ASO Keywords**: `bread hydration calculator levain`, `sourdough fermentation timer schedule`, `dough recipe scaler no ads android`, `pizza dough calculator offline`

## Design Archetype & Visual Identity
Hearth Bakery & Stone-Milled Flour Journal — warm einkorn flour (#FAF5EC) / cast-iron Dutch-oven espresso (#1A1412) surfaces, caramelized crust amber (#B45309) & rye-berry burgundy (#881337), editorial Fraunces serif headings paired with DM Mono gram/percentage tables, and an interactive Canvas Hydration & Flour-Blend Radial Composition Wheel.

## Native Android Superpower
Glance Widget ('Active Bake Stage & Next Fold Timer') + Notification Actions ('Mark Fold Done' / '+15 min') + App Shortcuts ('Quick Scale Dough', 'DDT Water Temp', 'Start Bake').

## Core Hardware / Algorithmic Engine
Pure-Kotlin Baker's Percentage Engine (true total-hydration decomposition across multi-flour blends + levain/poolish/biga preferment hydration + inclusions), Desired Dough Temperature (DDT) water-temp formula (ambient, flour, starter, friction factor), reverse-scheduled bake timeline engine, Room DB (exportSchema = true) with 25+ bundled classic formulas.

## Free Tier Features (Generous, 100% Offline, Zero Ads)
- Live Baker's Percentage & True Hydration Calculator supporting multiple flours, active sourdough starter/levain, salt & inclusions
- Instant Dough Scaling by total weight, loaf count, or target pan/banneton size with zero ads or sign-up
- Desired Dough Temperature (DDT) water-temperature calculator for consistent fermentation
- 25+ bundled offline formulas (Country Boule, Ciabatta, Neapolitan Pizza, Brioche, Focaccia, Rye)
- Interactive Bulk-Fermentation & Stretch-and-Fold step timer with local notifications

## Pro Tier Features (Local `Free <-> Pro Preview` Toggle via `EntitlementRepository`)
- Reverse-Time Bake Planner ('I want bread out of the oven at 8:00 AM' auto-computes starter feed, autolyse, folds & cold retard)
- Ambient-Temperature Fermentation Rate Estimator & Starter Feeding Ratio Tracker (1:1:1 to 1:5:5)
- Crumb & Bake Journal with photo timeline, ambient temp/humidity notes, and side-by-side formula comparison
- Printable Kitchen Recipe & Schedule Card PDF/PNG Export + JSON Recipe Pack Sharing
- AI Sourdough & Crumb Troubleshooter (Gemini via Firebase AI Logic in src/play/, offline rule engine in src/foss/): diagnoses fermentation timing, hydration adjustments, and crumb issues from your formula & ambient temp.

## PRO Tier AI Feature (Firebase AI Logic / Gemini in `src/play/`, Offline Heuristic in `src/foss/`)
AI Sourdough & Crumb Troubleshooter (Gemini via Firebase AI Logic in src/play/, offline rule engine in src/foss/): diagnoses fermentation timing, hydration adjustments, and crumb issues from your formula & ambient temp.

## Required Maestro E2E Flows
- `.maestro/launch-and-scale-formula.yaml`
- `.maestro/ddt-calculator-and-fold-timer.yaml`
- `.maestro/pro-preview-and-reverse-schedule.yaml`
