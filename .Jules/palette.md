## 2026-07-15 - Dynamic Accessibility Labels in Media Players
**Learning:** Screen reader users benefit from dynamic labels that reflect the action to be performed (e.g., 'Mettre en pause' when playing) rather than just the current state or a static icon name. This applies to Play/Pause, Shuffle, and Repeat toggles.
**Action:** Always use conditional logic for contentDescription and onClickLabel on toggle components to describe the resulting action.

## 2026-07-15 - Localized Label Consistency
**Learning:** Found a recurring error where 'Skip Previous' was labeled as 'Suivant' (Next) or 'Reculer' (Step back). 'Précédent' is the standard and most intuitive term for French users in a media context.
**Action:** Audit media controls for consistent localization across different player sizes (Main vs Mini).
