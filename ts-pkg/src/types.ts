// Core domain types shared across the engine.
// These mirror the types in web-pokedex's lib/types.ts that the engine depends on.

export interface HeldItem {
  id: number
  name: string
  displayName: string
  effectSummary: string
}
