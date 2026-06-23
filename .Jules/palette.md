## 2025-06-23 - [Dynamic Accessibility Labels]
**Learning:** In highly stateful media applications (e.g., music players), static `contentDescription` for control buttons (Shuffle, Repeat, Play/Pause) can be misleading or unhelpful for screen reader users. The label should reflect the *next action* or the *current state change* that will occur upon interaction.
**Action:** Always use conditional logic for `contentDescription` on toggleable or state-dependent icons (e.g., `if (isPlaying) "Pause" else "Play"`) to ensure accessibility matches the visual state and user expectations.
