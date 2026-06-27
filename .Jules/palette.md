## 2026-06-27 - Dynamic Accessibility Labels for Media Controls
**Learning:** Static accessibility labels for media controls (Play/Pause, Shuffle, Repeat) can be misleading if they don't reflect the current state. Using conditional logic (e.g., `if (isPlaying) "Pause" else "Play"`) ensures that screen reader users are informed of the *action* that will be performed or the *current state* accurately.
**Action:** Always prefer dynamic `contentDescription` for toggle-like interactive elements.
