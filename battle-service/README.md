# pokemon-battle-service (Backend API)

A lightweight HTTP service wrapping the Kotlin battle engine. Both web-pokedex
and the Android app call this service instead of running battle logic locally.

## Why a backend service

- Single source of truth: one engine version, one deploy
- Both platforms are HTTP clients — no native bridges needed
- Easy to version with semver; clients pin to an API version
- Battle logic changes ship server-side without app store releases

## Trade-offs vs. TypeScript port

| | Backend service | TypeScript package |
|---|---|---|
| Offline support | ❌ requires network | ✅ fully local |
| Update deployment | Server only | npm update + rebuild |
| Android integration | HTTP client | Capacitor bridge or parallel impl |
| Latency | ~20–100 ms per turn | <1 ms |
| Infrastructure | Needs server/container | npm publish |

For a Pokémon game, offline is important — this approach works best if the service
is self-hosted on the same device or LAN as Plex/arr stack.

## API

```
POST /battle/start
  Body: { playerTeam: BattlePokemon[], opponentTeam: BattlePokemon[], gen: int }
  Returns: BattleState

POST /battle/turn
  Body: { state: BattleState, playerAction: TurnAction, gen: int }
  Returns: BattleState

POST /battle/switch
  Body: { state: BattleState (phase=pending_switch), newIndex: int }
  Returns: BattleState
```

All types mirror the Kotlin engine's data classes (serialized as JSON via kotlinx.serialization).

## Implementation plan

The service is built on **Ktor** (already a dependency in the main engine) so the
existing Kotlin engine classes can be used directly — no rewrite needed.

```
battle-service/
  src/main/kotlin/com/madmaxlgndklr/battleservice/
    Application.kt     — Ktor entry point, configureRouting()
    BattleRoutes.kt    — POST /battle/start, /battle/turn, /battle/switch
    Serialization.kt   — kotlinx.serialization JSON config
  Dockerfile
  build.gradle.kts
```

## Running

```bash
./gradlew :battle-service:run
# or
docker build -t pokemon-battle-service battle-service/
docker run -p 8090:8090 pokemon-battle-service
```

## Client integration

**web-pokedex** — replace direct engine calls in `lib/battle/BattleEngine.ts`
with `fetch('/battle/...')`. Since the API mirrors the same state machine,
the UI components need no changes.

**Android** — use OkHttp or Ktor client. The existing `SyncRepository` pattern
(fire-and-forget, local-first) applies here too: optimistically update local UI
state while the service validates the turn.
