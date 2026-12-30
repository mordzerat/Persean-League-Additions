# Contributing to Persean League Additions

Help is welcome: bug reports, ideas, texts, artwork and code.

## Before your first change

1. Read the [contributor agreement](CONTRIBUTOR-AGREEMENT.md). In short: what you contribute belongs
   to Persean League Additions for good and cannot be taken back. You are named as a contributor, and you may keep
   using your own work in any way you like.
2. Add your line to [CONTRIBUTORS.md](CONTRIBUTORS.md) in your first pull request. It is your
   signature; without it a change cannot be accepted, and the check "Signature" stays red.

For a larger change, open an issue first, so that nobody works for nothing.

## Report a bug

Say what you did, what happened and what you expected. Include your Persean League Additions and
Starsector versions, your other mods, and the error from `starsector-core/starsector.log`. Remove
personal folder names from the log first. For a problem in battle, name the ship, its loadout and the
enemy fleet, and say whether you or the AI flew the ship.

## Set up and check

You need Python 3.10 or newer, JDK 17 and Starsector 0.98.5a-RC10. The mod loads directly from the
repository folder, and nothing has to be built. Run the check from that folder and put in the path to
your own game:

```powershell
python -B tests/check_mod.py "C:\Program Files (x86)\Fractal Softworks\Starsector\starsector-core"
```

It checks every ship, loadout, weapon, picture and mission against the installed game, then runs the
Alcazar's sales script and the game's own military market rules with a simulated campaign, and
checks when the Girandole's AI uses its ship system. It does not start Starsector. GitHub does not
run it, because it needs the installed game. Run it yourself before you open a pull request.

## What a change needs

- Hull, loadout and weapon IDs stay the same. Saved games depend on them.
- New League ships are sold on League markets only, and the Alcazar only under a League commission.
- Every ship keeps an individual blueprint and stays out of the blueprint packages.
- If you change a ship or a loadout, fly it and watch the AI fly it.
- It covers one topic, and the pull request says what changes for the player.
- It contains no passwords, keys, private addresses or folders of your computer.
- It contains no files from Starsector or other mods. Load those from the installed game instead.
- Parts from someone else are named with their source and license, and so are parts an AI tool wrote.

Code counts only in a pull request. Please do not post code in issues or comments; it cannot be used
from there.
