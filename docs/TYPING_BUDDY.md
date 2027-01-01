# Typing Buddy (fork feature)

A small black cat that lives on the keyboard, hops to the last tapped key,
points at it with one long arm, and reacts to typing speed:

- Normal typing: the cat taps along happily (HELPING).
- Fast typing (11+ taps in 3 s): the cat gets mad, "SLOW DOWN!!" (ANNOYED).
- Very fast typing (18+ taps in 3 s): "my tiny arms..." (CRYING).
- No typing for 3.5 s: the cat just watches (IDLE).
- No typing for 9 s: the cat falls asleep, "Zzz" (SLEEPING).

## Why this is app code, not a theme

Borno/Kiebord themes (`.bornothemepack`, `.bornoextheme`, schema v2) are
declarative styling only: background color/gradient/image, key colors,
pressed colors, strokes, shadows, corner radius, pill shape, custom
functional-key icons, per-key color overrides, and suggestion-strip
colors. See `docs/THEME_GUIDE.md` and
`core/theme/.../ThemeSpecModels.kt` (`KeyboardThemeSpec`).

There is no theme field for an animated character, a mascot overlay,
key-press coordinates, typing-speed reactions, speech bubbles, or sounds.
A moving, reacting cat therefore has to live in the keyboard app itself,
which is what this fork adds. The companion static theme
"Cute Bilai" (lavender keys, cat in the background artwork) covers the
look inside stock Borno, without the movement.

## Where the code lives

- `feature/ime/.../ui/buddy/TypingBuddyState.kt` — pure-Kotlin mood logic
  (`TypingBuddyTracker`, `BuddyMood`, speech lines). No Android types.
- `feature/ime/.../ui/buddy/TypingBuddyView.kt` — the cat, drawn with
  Compose Canvas (original artwork, no image assets). Decorative only:
  no pointer input, so taps reach the keys underneath.
- `feature/ime/.../ui/KeyboardRootView.kt` — wiring: every unified key
  tap feeds the tracker, the tapped key's center is resolved from the
  existing cell-coordinates map (same map gesture typing uses), an idle
  timer drives IDLE/SLEEPING, and the cat overlay hops to the key with a
  260 ms animation. Normal (non-floating) mode only for now.
- `feature/ime/src/test/.../ui/buddy/TypingBuddyTrackerTest.kt` — unit
  tests for the mood ladder.

## Known limits / next steps

- Not yet compiled or device-tested; build via the existing GitHub
  Actions workflow (`.github/workflows/publish.yml`, workflow_dispatch)
  on a fork, or locally with JDK 17 + Android SDK 36 + NDK
  26.2.11394342 + Rust/cargo-ndk for the native engine.
- No settings toggle yet (cat is always on in normal mode).
- Floating keyboard mode does not show the cat yet.
- Cat vertical offset is approximate until checked on a real device
  (popup headroom differs by orientation/layout).
- App name/package are still upstream Kiebord; rename before installing
  alongside Borno/Kiebord so they do not clash.
- License: GPL-3.0, same as upstream. Keep attribution to Codepotro /
  Jayed Ahsan Saad. Footer credit for this fork's work: Tasfiqul Alam Pabel.
