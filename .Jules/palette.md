## 2024-06-25 - Dynamic Accessibility Labels in Media Controls
**Learning:** Static accessibility labels for toggle buttons (like Play/Pause) provide poor feedback to screen reader users as they don't reflect the current state or the action that will occur. Additionally, incorrect labels on navigation controls (e.g., "Suivant" instead of "Précédent") can be highly confusing.
**Action:** Always use conditional logic for `contentDescription` on toggle buttons and verify that navigation icon labels match their actual function.
