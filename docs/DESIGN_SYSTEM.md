# PayMesh Ink — design system

Named system for PayMesh (by Mousam Mohan). Principles adapted from
@zeeuiux carousel notes; identity and values are PayMesh's own.

## One thing first
Amount is the largest element on home. One primary action per screen
(Scan and pay on home, Continue in the tutorial, Pay on confirm screens).

## Spacing
4 / 8 / 12 / 16 / 24 / 32 only. Screen padding 24, section gaps 16–24,
row gaps 8–12. Touch targets 48dp minimum (44+ rule).

## Type — few sizes
44 amount (tabular numbers) · 30 headline · 20 title · 16 title/body ·
15 body · 13 secondary · 12 label. Hierarchy by grey, not more sizes:
primary text, secondary grey, tertiary muted. Amounts tabular and
right-aligned in lists.

## Colour — one job each
- Ink `#0B0F14` hero and primary surfaces in both themes
- Ivory `#F4F1EA` text on ink
- Champagne `#C8A96A` accent only: icon, ring, untested dot
- Green only confirmed, amber only waiting/review, red only error
- Light: `#F7F7F5` background, white surface, `#E2E5E8` hairline
- Dark: `#070A0E` background, `#0E141B` surface, `#24303C` hairline
No lime fills, no gradients, no glass, no identical card twins:
hero panel, scan panel, plain hairline rows, list with dividers.

## Icons
One outlined line-icon family, 20–25dp, never filled cartoon glyphs,
never emoji. Familiar bottom tabs: Home, Queue, Scan, History, Settings.

## Radius
8 / 12 / 16 / 24 / 32. Hero and tutorial stage 32, scan panel 24,
rows and banners 16, chips and buttons pill/12.

## States
Empty (recent, queue, history), waiting, confirmed, unverified,
failed, disabled-until-route-tested, and confirm-before-pay/dial
screens are all designed, not left to defaults. Manual confirmation
is labelled unverified, never success.
