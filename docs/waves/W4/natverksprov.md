# Technical trial, wave W4: two simulations that exchange controls

Date: 2026-12-01. Written by the builder. The plan (`docs/genomforandeplan.md`, W4) asks for a trial of the network: two simulations that exchange controls, to show that the interfaces are enough for W10.

## What was tried

`session/src/test/java/net/force2dev/fysix2/session/LockstepTrialTest.java` plays a duel of one minute (7,200 steps) as two players on two machines would:

- **Each side has its own simulation**, made from the same level, data and seed. It knows its own player's controls and nothing else of the other side.
- **Each side sends its player's controls for a step three steps ahead**, as a pair of the step number and a `PlayerInput`. Nothing else is sent: no positions, no events.
- **A pretend network** delivers each message after 1 to 6 steps, drawn with a seed. So messages arrive late, and out of order, and some later than the three steps of delay.
- **A side plays a step only when it has both players' controls for it**, and plays every step it can at once. Otherwise it waits.
- **The test compares the state sum** (`Simulation.stateHash()`) of both sides after every step with that of a third simulation fed the same controls in order.

## Result

Both sides had exactly the single simulation's state sum after every one of the 7,200 steps, and each side had to wait for late controls at times. The test runs in 0.4 s and is part of `./gradlew quick`.

## What it shows, and what it does not

- **It shows** that the simulation's way in (`Simulation.step(TickInput, …)`), the controls (`PlayerInput`), the step number and the state sum are enough to keep two machines in step, as long as both have every player's controls for a step before they play it. No other interface was needed.
- **It does not show** a real network: no sockets, no lost messages, no time synchronisation, no machine that falls behind and must catch up in real time, no hosts on different processors or operating systems. Comparing state sums between platforms was placed in W4 by `docs/adr/0034`; with one platform at hand it is moved to W10 (`0055`).
- **Waiting is visible to a player**: a side that has not received the other's controls cannot play the step. W10 must choose between waiting (lockstep), as here, or predicting and rolling back.
