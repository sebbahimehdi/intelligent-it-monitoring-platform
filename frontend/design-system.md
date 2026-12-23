# INTEL-IT interface system

Generated with the local UI UX Pro Max design-system search, then adapted to the supplied Network Operations Center reference and the existing Gateway contracts.

## Decisions

- **Product pattern:** real-time operations console. Show a timestamped connection state, preserve labels for unavailable data, and pause scene motion under reduced-motion preferences.
- **Style:** graphite technical dashboard with restrained depth. Use opaque charcoal panels and fine borders; reserve translucency for the top navigation and small overlays. Avoid neon bloom and decorative scan effects.
- **Layout:** compact horizontal navigation, four KPI summaries, a wide topology/incident workspace, and compact activity panels below. At tablet widths the workspace stacks; at phone widths the navigation remains horizontally scrollable and the topology retains a usable touch surface.
- **Typography:** system sans for readable UI; tabular numerals and monospace only for IDs, addresses, and technical values.
- **Charts:** show an explicit empty/error state when the data source is absent. Label time ranges and status in text; never encode the only meaning through color.
- **Three.js:** lazy-load the R3F scene; cap device pixel ratio; use custom low-poly device geometry, a small number of lights, user-controlled camera orbit/zoom, and a reset control. Moving packets are labeled as illustrative.
- **Accessibility:** keyboard-operable controls and links, visible focus rings, descriptive icon labels, text alongside color statuses, and `prefers-reduced-motion` handling.

## Semantic tokens

| Token | Value | Use |
|---|---|---|
| `--bg-canvas` | `#0a0b0d` | App and scene background |
| `--bg-surface` | `#121418` | Panels and navigation surface |
| `--border-hairline` | `#23272f` | Panel outlines and separators |
| `--text-primary` | `#f3f4f6` | Headings and primary values |
| `--text-muted` | `#8b929e` | Supporting text |
| `--accent-healthy` | `#4ade80` | Healthy/ready state |
| `--accent-anomaly` | `#f97316` | Warning and anomaly state |
| `--accent-baseline` | `#93c5fd` | Baseline and normal links |

## Source searches

Local UI UX Pro Max searches used: `cybersecurity network monitoring noc dark dashboard` (design-system), `dark technical enterprise SaaS cybersecurity monitoring` (style), `dark dashboard chart legends color contrast compact` (chart), `keyboard interaction reduced motion responsive accessible targets` (UX), and `Three.js React Three Fiber accessible dashboard scene performance` (React stack).

The generated style recommendation was Glassmorphism; the reference and accessibility/performance needs led to using only subtle translucent chrome over solid graphite panels.
