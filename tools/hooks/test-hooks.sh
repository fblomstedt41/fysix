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
expect accept 'Merge branch main\n'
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
check_block 0 '{"tool_input":{"command":"git commit -m \"feat: x\""}}'
check_block 0 '{"tool_input":{"command":"git config core.hooksPath tools/hooks"}}'
check_block 0 '{"tool_input":{"command":"./gradlew quick"}}'

rm -f "$tmp"
exit $fail
