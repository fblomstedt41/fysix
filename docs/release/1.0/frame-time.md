# Frame time in the stress level (FX_R19.01)

**Within the limit.** 0.18 % of the frames took longer than 16.7 ms (at most 1 % allowed).

## Time between frames

- 8311 frames in 60.0 s after 10 s of warm-up: 138.5 frames a second
- mean 7.22 ms
- 50 th percentile 7.16 ms
- 90 th percentile 8.60 ms
- 95 th percentile 9.48 ms
- 99 th percentile 12.81 ms
- 99.9 th percentile 17.38 ms
- longest 27.26 ms
- frames over 16.7 ms: 15, 0.18 %

## Where a frame's time goes, mean

- the match played on, the picture moved and the particles filled: 3.27 ms
- the panes made into shapes to draw (scene, display): 0.55 ms
- drawing, as the processor sees it (the pipeline's calls): 2.29 ms
- the rest, mostly waiting for the graphics card and the buffer swap: 1.10 ms

## The load held while measuring

- level A, ships and rocks: 200.0 on average, 200 at the fewest (200 asked)
- level B, shots: 2047.0 on average, 2008 at the fewest (2000 asked)
- level C, particles: 20000.0 on average, 20000 at the fewest (20000 asked)
- live shockwaves: 8.00 on average (8 asked)

## Conditions

- drawn at 1920 × 1080 pixels (a window of 960 × 540 points on a display of 2 pixels a point), vertical sync off, no frame cap
- display: Built-in Retina Display, 60 Hz
- graphics: Apple M1, OpenGL 2.1 Metal - 90.5
- system: Mac OS X 26.2 aarch64, 8 processors
- java: OpenJDK 64-Bit Server VM 21.0.11+10-LTS
- the machine's load average when the run started: 23.17, when it ended: 11.42
- program version: 1.0.0+f45614ea3716
- no sound is played; the menus are not shown
- warnings and errors logged: 0
