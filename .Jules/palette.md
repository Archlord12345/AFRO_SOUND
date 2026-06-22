## 2025-05-15 - [Accessibility Improvement: Playback Controls]
**Learning:** In localized applications, icons like 'Skip Previous' may have incorrect or inconsistent labels (e.g., 'Suivant' instead of 'Précédent'). Additionally, static ARIA labels on toggle buttons (Play/Pause) can be confusing for screen reader users.
**Action:** Always verify that 'Skip' and 'Navigation' icons have the correct localized descriptions. Implement dynamic `contentDescription` for all toggle states to provide accurate feedback.
