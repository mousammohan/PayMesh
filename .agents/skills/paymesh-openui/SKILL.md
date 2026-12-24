---
name: paymesh-openui
description: Apply OpenUI component design principles to PayMesh Android Compose screen development and review.
---

Use [OpenUI for Compose](https://github.com/thesysdev/openui/tree/main/packages/kotlin-lang) as a design reference. The upstream [OpenUI agent skill](https://github.com/thesysdev/skills/tree/main/skills/openui) covers generated interfaces. PayMesh uses a local, statically compiled component library.

1. Specify each component's typed Kotlin state, allowed user actions, and empty or unavailable states. Map those actions explicitly to the controller. Keep Telecom calls out of composition.
2. Reuse PayMeshTheme, PayMeshBackground, Obsidian Amber colors, and Material accessibility semantics. Check large text, a narrow portrait viewport and landscape scrolling.
3. Display raw incoming handles only where Android permits it. Show CALLER_WARNING for every incoming call. Never use phone numbers as authentication.
4. Render only standard in-call controls for live calls. Never infer a financial prompt from a call state. Keep tone presses transient and never include them in saved state, analytics, or previews.
5. Verify the system Phone fallback separately. Build and test voice and noSms, including release shrinking. Keep the runtime offline without a model, external renderer, or network permission.
