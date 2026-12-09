# 0090 The W8 gate's physics fixes

**Status:** being written, 2026-12-10, wave W8. Written in English at the customer's request. Changes no `api` package and no file format.

## Context

At W8's gate the flight-lab judge (`flyglabb-domare`, report of 2026-12-10 on `a67ae68`) found one Obstacle (H1), one Defect (B1) and eight notes (N1–N8). This round fixes H1 and B1 and three of the notes (N5, N6, N8). The other notes go to the play test as questions (last section). For each fix: the test was written first and seen to fail on the code as it was; the code was then changed until it passed. A fault planted afterwards was planted alone, its file put back with `git checkout`, and `git status` was clean after each.

## B1. The shield pulse inside a zone that forbids firing (Defect)

**What the judge found.** Inside a zone that forbids firing, the cannon and the laser fire nothing, but the shield pulse went: the judge's probe pushed a ship 30 e away to 46.9 e/s and hurt it by 2.25. `Abilities.pulse` asked only `rules.weapons`; `Combat.fire` also asks the zone. Bastionerna, a shipped duel level, has four such shelters, which its description calls a place where no one can shoot.

**What was done.** The zone's ban now lives in one place, `Combat.fireForbidden(slot)`, which `Combat.fire` and `Abilities.pulse` both ask. A ship inside a zone that forbids firing sends no pulse: its shield is kept and nothing is pushed or hurt. A pulse sent from outside such a zone still reaches a ship inside it, as a shot fired from outside does; the ban is on the one who fires, where it stands.

**The builder's reading, open to the customer.** Chapter 6 lists the pulse among the weapons, and FX_R07.03.09 names the zone's "eldförbud"; ADR `0080` already withholds the pulse where the rules let no weapon fire. So the pulse is read as a weapon, and the ban holds it too. If the customer wants the pulse allowed in a shelter, it is the one condition in `Abilities.pulse` to take out, and ADR `0080` should then say so.

**Test.** `JumpAndPulseTest.theShieldPulseIsNotSentInsideAZoneThatForbidsFiringAsNoWeaponFiresThere` (FX_R07.03.09): the judge's case, two fighters 30 e apart inside a square zone with the ban; no `ShieldPulsed`, the shield kept, the other not pushed and not hurt. The same zone without the ban lets the pulse go and push the other. Seen to fail on the code before the fix ("no pulse where no weapon fires: expected 0 but was 1"). The judge's probe (`NoFire`) after the fix: the pulse inside the shelter, 0 `ShieldPulsed`, the other ship not hurt and at rest.

## N6. Taking a flag or a crystal through a thin wall (Note)

**What the judge found.** A ship took an object by distance alone (`TeamPlay.touch`): a crystal 5.5 e beyond a wall, the Fighter's centre 6.5 e before it, was taken through walls 1 e and 3 e thick, not through 5 e.

**What was done.** Touching now also takes a clear line: no wall edge, nor a closed door's, may cross the straight line between the ship's centre and the object's (`Walls.edgeCrosses`, the test the tether's hook uses). It holds for every touch of `TeamPlay`: taking a flag or a crystal, and returning one's own dropped flag. The ball is not touched; it is hooked, and the hook already asked for sight. The other half of N6, that taking costs the ship no speed (a ship at 450 e/s that takes the flag keeps 450), is not changed: FX_R09.08's "gör bäraren tyngre" holds from the step after, and a real catch would be a design change for the customer to ask for.

**Test.** `TakingObjectsTest.aCrystalOrAFlagBeyondAWallIsNotTakenThroughIt` (FX_R04.18, which `pågår`: no object passes a wall, and a taken object is carried to the ship's side). In Samlarkamp and Erövra flaggan, the judge's geometry: with no wall the object is taken within a second; behind walls 0.1, 1 and 3 e thick it is not. Seen to fail on the code before the fix ("collect: not through a wall 0.1 e thick: expected [] but was [k]"). Fault planted after: the wall asked only for crystals. Caught ("flag: not through a wall 0.1 e thick: expected [] but was [f1]"). The judge's probe (`Touch`) after the fix: the crystal is not taken through 1, 3 or 5 e.
