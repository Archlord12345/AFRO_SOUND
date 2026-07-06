## 2025-05-14 - Dynamic Media Control Labels
**Learning:** Static accessibility labels on media toggle buttons (Play, Shuffle, Repeat) fail to inform screen reader users of the action that will be performed upon interaction. Dynamic labels that reflect the target state (e.g., "Mettre en pause" when playing) are essential for a predictable UX.
**Action:** Always implement conditional `contentDescription` attributes for interactive state toggles to announce the action rather than just the current icon name.

## 2025-05-14 - Directional Label Accuracy
**Learning:** Hardcoded labels for directional controls (Previous/Next) are prone to translation or copy-paste errors (e.g., "Suivant" used for both). This completely breaks navigation for non-visual users.
**Action:** Audit all directional UI controls for label-icon parity, especially in localized interfaces.
