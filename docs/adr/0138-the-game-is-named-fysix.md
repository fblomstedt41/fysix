# 0138 The game is named Fysix

**Status:** in force. 2026-12-21. Release 1.0, after the first release candidate. Replaces the name in `0131`, answer 3 and row REL.31, and the names of the program, the zip, the player's folder and the log in `0136`. Changes no `api` package and no file format. Written in English at the customer's request.

## Context

The customer chose "Fysix 2" as the release's name on 2026-12-21 (`0131`, answer 3), and the first release candidate was built under it (`c64ec9ef`, `Fysix2-1.0.0-macos-arm64.zip`). Later the same day, after the repository on GitHub was made one branch and the README was rewritten in English, the customer wrote in the chat, unasked:

> "Döp spelet till Fysix, det behöver inte heta Fysix2, för detta är den kompletta förstsa versionen"

It is copied word for word, as `0009` says. It is the customer's decision, given without a question from the builder; the builder chose what it covers, below.

## Decision

Everything a player sees, or that the release hands out, says **Fysix**:

| What | Before | Now |
|---|---|---|
| The main menu's title, the window's title | Fysix 2 | Fysix |
| The credits | "Fysix 2: … byggt efter Fysix." | "Fysix: … byggt på nytt efter originalet från 2007–2010." (and in English) |
| The licence and the credits' copyright | © 2026 Fysix 2 | © 2026 Fysix |
| The program | `Fysix2.app`, bundle name "Fysix 2", identifier `net.force2dev.fysix2` | `Fysix.app`, "Fysix", `net.force2dev.fysix` |
| The release zip | `Fysix2-1.0.0-macos-arm64.zip` | `Fysix-1.0.0-macos-arm64.zip` |
| The player's folder | `~/.fysix2` | `~/.fysix` |
| The log | `logs/fysix2.0.log`, `fysix2.1.log` … | `logs/fysix.0.log`, `fysix.1.log` … |
| The shipped levels' builder | Fysix 2 | Fysix |
| The README, the handbooks, the release notes, the play session, the gate report | Fysix 2 | Fysix |

What stays, because no player sees it and renaming it would touch every file for no player's sake:

- the Java packages `net.force2dev.fysix2.*`, the Gradle project `fysix2` and the resource `fysix2/version.txt` inside the jar;
- the folder `fysix2` the repository lies in on the builder's machine (the repository on GitHub is already `fysix`);
- the decision records, wave reports and audits written before this, which keep the name they were written under;
- the test levels and old-version example files whose builder is "Fysix 2".

## Consequences

- **A new release candidate.** The program's name, the zip's name, the bundle and the main menu's picture change, so the first candidate (`c64ec9ef`) no longer is the release. The package is built and checked again, and the play session is played on the new one (`docs/release/1.0/spelpass.md`, `grindrapport.md`).
- **The player's folder.** `~/.fysix2`, from the builder's and the customer's earlier runs, is no longer read: the game starts as for a new player. No migration is made, since nothing has been released under the old name; the folder can be deleted by hand.
- **The reference images** that show the main menu's title or the credits are drawn again and reviewed by `bildgranskare`, in a `golden` commit of their own.
- **The bundle identifier** changes, so macOS treats `Fysix.app` as a new program: the first start asks for "Open Anyway" again (handbook, "Starting the game the first time").
