## 2025-05-15 - Media Control Accessibility Fixes
**Learning:** Found a critical accessibility bug where the "Previous" track button was labeled "Suivant" (Next) in French. Also, static labels for toggleable media controls (Play/Pause, Shuffle, Repeat) do not inform users of the state change that will occur.
**Action:** Always verify that navigation button labels match their icon/action. Use conditional logic for `contentDescription` on toggle buttons (e.g., `if (isActive) "Deactivate..." else "Activate..."`) to provide clear feedback to screen reader users about the next action.
