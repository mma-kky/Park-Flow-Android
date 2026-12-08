# Park Flow design rules

Read this before any UI change. Theme files: `app/src/main/java/com/example/ui/theme/`
(Color.kt, Type.kt, Spacing.kt, Theme.kt). Shared components: `ui/components/ParkFlowComponents.kt`
and `ui/components/ParkFlowCards.kt`.

## Style
- Anchor: Material 3, light theme only (dark theme is not implemented yet).
- Brand: Primary #0EA5E9 (accents, strokes, icons on navy), Primary Action #0369A1 (filled buttons,
  selected states, text links), Navy #0C3D70 (hero cards, booking code), Light Blue #EAF7FF (icon tiles,
  info banners), Background #F7FAFC, Surface #FFFFFF, Text #142438 / #64748B, Border #E2E8F0.
- Status: Success #15803D, Warning #B45309, Error #B91C1C. Text on soft status backgrounds uses the
  dark variants (SuccessGreenDark, WarningAmberDark, ErrorRedDark). Colour never carries meaning alone:
  every status has a text label.
- Never put white text on #0EA5E9 (contrast 2.77). Use #0369A1 for filled surfaces with white text.

## Typography
- Plus Jakarta Sans for UI (Regular, Medium, SemiBold, Bold). Space Grotesk only for technical values
  (plate number, slot code, booking code, timers) through `ParkFlowTextStyles`.
- Use `MaterialTheme.typography.*` or `ParkFlowTextStyles.*`. No raw `.sp` in screens.
- Copy is Indonesian, sentence case ("Konfirmasi pemesanan", not "Konfirmasi Pemesanan").

## Spacing, shape, size
- Spacing via `MaterialTheme.spacing`: xxs 4, xs 8, sm 12, md 16, lg 20, xl 24, xxl 32.
- Shapes via `ParkFlowShape` (chip 8, control 12, card 16, sheet 20 top, pill).
- Sizes via `ParkFlowDimens` (TouchTarget 48, ButtonHeight 52, IconTile 40, ContentMaxWidth 600,
  FormMaxWidth 520). Screen content is centred and capped at ContentMaxWidth.

## Motion
- Durations from `ParkFlowMotion`: Short 150, Medium 220, Long 300 ms. Functional motion only
  (state changes, press feedback, list item placement). The only repeating animation is the
  loading skeleton shimmer.

## Bans
- No decorative gradients, no `Color(0x…)` outside ui/theme, no card inside card, no blur.
- No QR code on the ticket. The active-parking cost is always labelled as an estimate.
- No business logic in UI files: screens call the existing ViewModel callbacks only.

## Every async surface
- Loading: `ParkFlowLoadingList` (skeleton). Error: `ParkFlowErrorState` with retry.
  Empty: `ParkFlowEmptyOrErrorState` with a real next action.

## Accessibility
- 48 dp touch targets, `contentDescription` on icon-only buttons (decorative icons use null),
  headings marked with `semantics { heading() }`, map slots expose role and state.
