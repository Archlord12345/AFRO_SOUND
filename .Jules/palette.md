## 2025-05-24 - Dynamic Media Control Accessibility
**Learning:** For stateful media controls (Play/Pause, Shuffle, Repeat), static accessibility labels are less helpful than dynamic ones that describe the next action (e.g., 'Mettre en pause' when playing). Careful localization of directional controls is also critical, as 'Skip Previous' was mislabeled in multiple places.
**Action:** Use conditional logic for contentDescription on toggle buttons and always verify 'Précédent'/'Suivant' consistency. Add onClickLabel to Modifier.clickable for custom components like expandable cards.
