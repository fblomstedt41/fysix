# Gränssnitt

De gränssnitt som modulerna möts genom. Ett fryst gränssnitt ändras bara med en beslutsnotering (`docs/adr/`) och nya referensfiler. Källan är alltid Javadoc i koden; det här är översikten.

| Gränssnitt | Modul | Status | Syfte |
|---|---|---|---|
| `Simulation` | sim.api | utkast, fryses W1 | `step(TickInput, EventSink)` tar ett steg på 1/120 s; `view()`, `tick()`, `stateHash()` |
| `TickInput` | sim.api | utkast, fryses W1 | Stegets nummer, reglage per spelarplats, kommandon |
| `PlayerInput` | sim.api | utkast, fryses W1 | Sväng −1…1, gas 0…1, knappar, önskad riktning |
| `Command` | sim.api | utkast, fryses W1 | Ändring av världen som inte är reglage; spelas in |
| `SimEvent`, `EventSink` | sim.api | utkast, fryses W1 | Händelser ut ur simuleringen, i ordning |
| `WorldView` | sim.api | utkast, fryses W1 | Skrivskyddad vy; har i dag bara `tick()` |
| `SimConstants` | sim.api | utkast, fryses W1 | 120 steg per sekund |
| `FormatVersion` | format.api | gäller | Filformatens versionsnummer |
| `RenderStage` | client-gdx | utkast, fryses W2 | Ett steg i ritkedjan; ritar i det mål kedjan har bundit |
| `RenderPipeline.InterfacePainter` | client-gdx | utkast, fryses W2 | Ritar gränssnittet sist, ovanpå den färdiga bilden |
| `FrameContext`, `Ring` | client-gdx (flyttar till client-core i W1) | utkast, fryses W2 | Bildrutans storlek och vågfronter, högst åtta |

## Kommer

| Gränssnitt | Modul | Våg |
|---|---|---|
| `LevelCodec`, `Migration`, `Validator` | format.api | W1 |
| `InputSource`, `ReplayHeader` | session | W1 |
| `SceneBuilder` (ritlista ur `WorldView`) | client-core | W2 |
| `InputMapper` | client-core | W3 |
| `AudioPort` | client-core | W3 |
| `Transport` | net | W10 |

## Ritkedjan

```
WorldStage → DistortionStage → GlowStage → present(…, gränssnitt)
  världen      böjer bilden       glöd        kopierar till målet, ritar sedan gränssnittet
```

Varje steg ritar till en bild i minnet och läser föregående stegs bild. Två bilder används växelvis. `RenderPipeline.standard(...)` sätter ihop kedjan; programmet och bildtesterna använder samma. Gränssnittet ritas av `present` efter världens alla steg och förvrängs därför aldrig.

Bildtesterna beskrivs i `docs/adr/0006-bildtester.md`. Det som måste avgöras innan gränssnitten fryses står i `docs/adr/0007`.
