#!/bin/sh
# Proves that the hooks reject what they should. Run by hand or at a wave gate:
#   tools/hooks/test-hooks.sh
set -e
root="$(git rev-parse --show-toplevel)"
hook="$root/tools/hooks/commit-msg"
tmp=$(mktemp)
fail=0

expect() { # expect <accept|reject> <message>
  printf '%b' "$2" > "$tmp"
  if (cd "$root" && sh "$hook" "$tmp") >/dev/null 2>&1; then got=accept; else got=reject; fi
  if [ "$got" = "$1" ]; then
    echo "ok   $1: $(printf '%b' "$2" | head -1)"
  else
    echo "FAIL expected $1, got $got: $(printf '%b' "$2" | head -1)"
    fail=1
  fi
}

expect accept 'feat(sim): add gravity\n\nKrav: FX_R04.05\n'
expect accept 'build: bump gradle\n\nKrav: inga\n'
expect accept 'feat: two requirements\n\nKrav: FX_R04.05, FX_R06.04.01\n'
expect reject 'Merge branch main\n'
expect accept 'Revert "feat(sim): add gravity"\n\nThis reverts commit 0123abc.\n'
expect reject 'added some stuff\n\nKrav: inga\n'
expect reject 'feat(sim): no requirement line\n'
expect reject 'feat(sim): unknown requirement\n\nKrav: FX_R99.99\n'
expect reject 'feat(sim): malformed requirement\n\nKrav: R04.05\n'
expect reject 'feat(sim): this first line is much too long to be a useful summary of a commit, really\n\nKrav: inga\n'

block="$root/tools/hooks/claude-block-no-verify.sh"
check_block() { # check_block <0|2> <json>
  set +e; printf '%s' "$2" | sh "$block" >/dev/null 2>&1; got=$?; set -e
  if [ "$got" = "$1" ]; then echo "ok   exit $1: $2"; else echo "FAIL expected exit $1, got $got: $2"; fail=1; fi
}
check_block 2 '{"tool_input":{"command":"git commit --no-verify -m x"}}'
check_block 2 '{"tool_input":{"command":"git commit -n -m x"}}'
check_block 2 '{"tool_input":{"command":"git push --no-verify"}}'
check_block 2 '{"tool_input":{"command":"git config core.hooksPath /dev/null"}}'
check_block 2 '{"tool_input":{"command":"git commit -m x -n"}}'
check_block 2 '{"tool_input":{"command":"git commit -nm x"}}'
check_block 2 '{"tool_input":{"command":"git commit -an"}}'
check_block 2 '{"tool_input":{"command":"git commit --no-verif -m x"}}'
check_block 2 '{"tool_input":{"command":"git push --no-v"}}'
check_block 2 '{"tool_input":{"command":"git config core.hookspath /dev/null"}}'
check_block 2 '{"tool_input":{"command":"git -c core.hooksPath=/dev/null commit -m x"}}'
check_block 0 '{"tool_input":{"command":"git commit -m \"feat: x\""}}'
check_block 0 '{"tool_input":{"command":"git commit -F message.txt"}}'
check_block 0 '{"tool_input":{"command":"git commit -am \"feat: x\""}}'
check_block 0 '{"tool_input":{"command":"git push -n origin main"}}'
check_block 0 '{"tool_input":{"command":"git config core.hooksPath tools/hooks"}}'
check_block 0 '{"tool_input":{"command":"./gradlew quick"}}'

# pre-commit: the refusals that happen before the build is run. A throwaway clone is used so the
# real working tree is never touched. The path where the hook goes on to run ./gradlew quick is
# exercised by every real commit.
clone=$(mktemp -d)
git clone -q "$root" "$clone/repo"
precommit="$root/tools/hooks/pre-commit"
refuses() { # refuses <description> <expected text>
  out=$( (cd "$clone/repo" && sh "$precommit") 2>&1 ) && got=accept || got=reject
  if [ "$got" = reject ] && printf '%s' "$out" | grep -q "$2"; then
    echo "ok   pre-commit refuses: $1"
  else
    echo "FAIL pre-commit should refuse: $1 (got $got: $(printf '%s' "$out" | head -1))"
    fail=1
  fi
}
echo "stray" > "$clone/repo/stray.txt"
refuses "an untracked file" "untracked files"
rm "$clone/repo/stray.txt"
echo "" >> "$clone/repo/README.md"
refuses "an unstaged change" "unstaged changes"
(cd "$clone/repo" && git checkout -q README.md)
# One planted file per marker of an unresolved conflict; the refusal names the file.
for marker in '<<<<<<< HEAD' '=======' '>>>>>>> w9-a' '||||||| merged common ancestors'; do
  printf '# Notes\n\nkept\n%s\nlost\n' "$marker" > "$clone/repo/conflicted.md"
  (cd "$clone/repo" && git add conflicted.md)
  refuses "a staged file with the conflict marker '$marker'" "conflicted.md"
  (cd "$clone/repo" && git rm -q --cached conflicted.md && rm conflicted.md)
done
api=$(cd "$clone/repo" && git ls-files | grep -E '/api/[^/]+\.java$' | head -1)
echo "// touched" >> "$clone/repo/$api"
(cd "$clone/repo" && git add "$api")
refuses "a changed api package without a decision record" "no decision record"
rm -rf "$clone"

for hook in pre-commit commit-msg pre-push; do
  if [ -x "$root/tools/hooks/$hook" ]; then echo "ok   $hook is executable"; else echo "FAIL $hook is not executable"; fail=1; fi
done
if [ "$(git -C "$root" config core.hooksPath)" = "tools/hooks" ]; then
  echo "ok   core.hooksPath is tools/hooks"
else
  echo "FAIL core.hooksPath is not tools/hooks; run tools/hooks/install.sh"; fail=1
fi

rm -f "$tmp"
exit $fail
