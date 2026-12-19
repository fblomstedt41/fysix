# 0122 Everything built lies in one folder, on `main`

**Status:** in force. 2026-12-19, waves W9 and W9b, before their gates. Written in English at the customer's request. Changes no code, no `api` package and no file format. It replaces `0111`'s "on the branch `w9b` from `w9`" and `0120`'s way of working ("made on `w9` … merged into `w9b`"). `0120`'s order of the gates stands.

## Context

W9 was built on the branch `w9`, in the builder's folder `fysix2-w9`. W9b was built on the branch `w9b` from it, in the folder `fysix2-w9b` (`0111`). `main`, in the folder `fysix2`, held the game up to W8. The three were one line: all of `main` was in `w9`, and all of `w9` in `w9b`. The builder kept them apart so that the customer's playtest build of W9 would not change while W9b was built (`0111`, the proposal the customer answered).

The customer found three folders hard to follow, and asked twice whether they should be merged. The builder set out what a merge does and what it gives up, and asked. The question and the answer below are copied word for word from the chat, as `0009` says.

## The answer

> Q: "Ska jag flytta fram `main` till allt som är byggt och ta bort mapparna `fysix2-w9` och `fysix2-w9b`?"
>
> A: "slå ihop allt"

Before it, the builder had told the customer in the chat:

- no code changes: `main` becomes exactly the code of `fysix2-w9b`;
- the branches `w9` and `w9b` stay in git with their history;
- there are still two protocols, W9's and W9b's, and W9 is signed first;
- what is given up: W9 can no longer be played without W9b's additions (some new menu choices, and the hardest bot flies with more cunning);
- the builder checks W9's protocol against the merged build.

- **Decides:** everything built lies on `main`, in the one folder `fysix2`. The folders `fysix2-w9` and `fysix2-w9b` are removed.
- **Does not decide:** anything about a gate. No gate is passed or signed by this. No requirement changes status. The order of the gates is `0120`'s: W9's first.
- **Without the customer's own check:** the customer answered on the builder's account of the branches.

## What was done

- `main` was moved forward, without a merge commit, from `0e3e6201` (the W8 gate report) to `b653bb1a`, the tip of `w9b-gate`. No file differs from that commit.
- The folders `fysix2-w9` and `fysix2-w9b` were removed. `fysix2-w9` held one recording, `flygningar/uppdrag-20261211-210052-1.replay`. It was copied to `fysix2/flygningar/` first. `flygningar/` is not in git.
- The branch `w9` stays at `f6249d33`, W9 as its gate report describes it. The branch `w9b` points at the same commit as `main` did after the move. The branch `w9b-gate` was deleted: `main` holds all of it.

## Consequences

- **Where to play.** Both playtests are played in the folder `fysix2`. W9's protocol was read against `w9`, last at `226b2d88`. W9b adds menu rows, rule sets and tools, so the protocol's routes through the menus must be checked against the merged build before it is played. That check is the builder's next step, and its result is written into the protocol.
- **W9 is judged with W9b's additions in it.** A sound, a picture or a mission the customer rates in W9's playtest is rated in the build that also has side thrusters, the hard bot's slings and the rest. The answers name the commit played, as the protocols ask.
- **How `0120` is kept.** The formats still freeze in `0120`'s order: W9's versions at W9's gate, W9b's at W9b's gate, which comes after. A change W9's gate asks for is now made on `main`, before either freeze. If it touches level format 9, `LevelV9ToV10` and the version 10 files are brought up to it in the same commit.
- **Recordings.** A recording plays back only in the build that made it. The recordings already in `fysix2/flygningar/` were made by earlier builds.
- **The gate suites** are still run in a clean worktree outside the editor, as the W9b gate report says.
