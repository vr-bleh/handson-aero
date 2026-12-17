> [!IMPORTANT]
> **This is an add-on made with AI.**
> The code was written by **Claude**, an AI model by Anthropic, directed by the owners of this repository, and first
> written by **etho111** (with Claude) inside Hands On 0.17 to 0.20, then moved here. Treat it as AI-written: it has
> not had a line-by-line human review.
>
> - **Needs:** [Hands On](https://github.com/vr-bleh/handson) 0.21+, Sable 2.0+ and Create Simulated 1.3+ (both come
>   with Create Aeronautics), NeoForge 1.21.1. Visor is Hands On's, not this add-on's.
> - **Contains:** only this add-on's own code. No code, jars or art from Sable, Simulated or Aeronautics.
> - **Testing:** automated tests build a real Sable ship and check that it is found, followed as it falls, and held;
>   it also loads with the whole 59-mod pack and hooks Simulated's handle code. Not yet tried by a person in VR on
>   a ship, on a server, or with two players.
> - **License:** PolyForm Noncommercial 1.0.0 (see `LICENSE`)
> - **Modified:** December 2026

# Hands On: Aeronautics

Hands On works on the plain world. This add-on teaches it about ships (Sable sub-levels, as Create Aeronautics
builds them) so your hands can hold them.

- **Handles:** squeeze grip on a Create Simulated handle on a ship. Create's two clicks become one pull, shared by
  weight: the heavier of you and the ship hardly moves, so you hang from a heavy ship, and with your feet on
  something (and not on that ship) you win and only the ship moves. Your weight hangs on a ship you hang from.
  Holding the use button on a handle with the crosshair does the same, aimed along your main hand's pointer in VR.
  This replaces Create Simulated's own handle-holding with Hands On's.
- **Shoving:** a VR hand moving into a ship you are not standing on pushes it at that point, limited by your Strength
  stat (set in Hands On).

## How it works
- `HandsOnAero` registers a `SableFrames` with Hands On (`Ships.use`). From then on Hands On can ask it where a ship
  point is in the world, whether you are standing on a ship, and to hold a handle.
- `SableFrames` adds a physics link between your hand and the handle's bar before each Sable physics step (a spring
  and damper with a force cap from your Strength), removes it after, and shoves ships by your hand's speed.
- `HandleClick` (client) moves you towards a handle you hold by the share of the pull that is yours (the server
  sends that share from the ship's mass: `Hold.sendHeft`).
- `mixin.CreateHandleMixin` stops Simulated's own handle hold and starts ours instead. Written for Simulated 1.3.3.

## License
[PolyForm Noncommercial 1.0.0](LICENSE): free to use, change and share for non-commercial purposes; no selling or
paid use. Keep the `Required Notice:` line at the top of `LICENSE` with any copy, and please credit
"Hands On: Aeronautics by FEARmedusa55, etho111 / vr-bleh".

## Tests
`gradlew runGameTestServer` runs them. It needs Create, Sable, the Aeronautics bundle and Hands On in `run/mods/` first.

## Build
Java 21. Put these in `libs/` (not included): the Hands On jar (`handson-0.21.0.jar` or newer), Visor 0.6.1, Sable 2.0.6
and its `sable-companion-common`, and `simulated-neoforge-1.21.1-1.3.3.jar` (inside Create Aeronautics' bundled jar,
under `META-INF/jarjar/`). `gradlew build` makes the jar.
