## 2026-07-10 - Dynamic Accessibility Labels for Media Controls
**Learning:** In media player apps, static accessibility labels for toggle buttons (Play/Pause, Shuffle, Repeat) are confusing. Screen readers should announce the action that will be performed or the state that will be reached.
**Action:** Always use conditional logic for contentDescription in Compose: 'if (isPlaying) "Mettre en pause" else "Lancer la lecture"'.

## 2026-07-10 - Standardized French Media Labels
**Learning:** The 'Skip Previous' action was inconsistently labeled as 'Suivant' or 'Reculer' in this codebase.
**Action:** Standardize on 'Précédent' for the 'Skip Previous' button in French localizations.
