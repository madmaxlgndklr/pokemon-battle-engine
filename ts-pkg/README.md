# @madmaxlgndklr/pokemon-battle-engine (TypeScript)

TypeScript port of the Kotlin battle engine, packaged as an npm library so both
web-pokedex and the Android app can share a single source of truth for battle logic.

## Why TypeScript

JavaScript/TypeScript is the common denominator across platforms:
- **web-pokedex** imports directly as an npm package — zero overhead
- **Android** can consume it via a Capacitor plugin or a bundled WebView bridge;
  alternatively, Kotlin bindings can call the same algorithm with matching test
  coverage to verify parity

## Package structure

```
ts-pkg/
  src/
    index.ts          — public API barrel
    BattleEngine.ts   — turn resolution, state machine, confirmSwitch, AI
    DamageEngine.ts   — damage formula, full calc / range calc
    StatConfig.ts     — stat formulas, natures, IV/EV configs
    TypeChart.ts      — type effectiveness table (all gens)
    HeldItemEffect.ts — held item effect ADT
    types.ts          — shared HeldItem interface
  package.json
  tsconfig.json
```

## Usage (web-pokedex)

```typescript
import {
  buildBattlePokemon,
  startBattle,
  resolveTurn,
  confirmSwitch,
  aiPickAction,
  Natures,
} from '@madmaxlgndklr/pokemon-battle-engine'

const state = startBattle(playerTeam, opponentTeam)
const next = resolveTurn(playerAction, aiAction, state, gen)
```

The web-pokedex currently imports identical logic from `lib/battle/`. Swapping to
this package requires changing the import paths — no logic changes.

## Android integration plan

Two approaches in order of preference:

1. **Capacitor plugin** — bundle the JS engine, call it from Kotlin via a Capacitor
   bridge. Keeps Kotlin UI code and moves only the pure logic to TypeScript.

2. **Parallel Kotlin bindings** — keep the existing Kotlin engine, share test vectors
   (JSON fixtures) between both implementations so any divergence surfaces in CI.
   Less maintenance but more duplication.

## Build

```bash
cd ts-pkg
npm install
npm run build   # outputs to ts-pkg/dist/
npm test
```
