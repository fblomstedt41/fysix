#!/bin/sh
# Claude Code PreToolUse hook for Bash: refuses git commands that skip the hooks.
# Exit status 2 blocks the tool call and shows the message to the agent.
#
# This guards against slips, not against determined evasion. It errs on the side of blocking:
# a commit message that itself contains " -n " is refused too; put the message in a file.
input=$(cat)

# git accepts any unambiguous prefix of a long option, so --no-v... is enough to skip the hooks.
if printf '%s' "$input" | grep -Eq 'git[^|;&]*(commit|push)[^|;&]*--no-v'; then
  blocked=1
fi
# For commit, -n is the short form, alone or inside a cluster such as -nm or -an.
if printf '%s' "$input" | grep -Eq 'git[^|;&]*commit[^|;&]*[[:space:]]-[a-mo-zA-Z]*n[a-zA-Z]*([[:space:]]|\\"|"|$)'; then
  blocked=1
fi
if [ -n "$blocked" ]; then
  echo "Blocked: commits and pushes in this repository must run the hooks (FX_R18.22)." >&2
  echo "Fix what the hook reports instead of skipping it." >&2
  exit 2
fi

# The hooks path must stay where it is. git treats the key without regard to case.
if printf '%s' "$input" | grep -Eiq 'core\.hookspath'; then
  if ! printf '%s' "$input" | grep -Eiq 'core\.hookspath[[:space:]]+tools/hooks([[:space:]]|\\"|"|$)'; then
    echo "Blocked: core.hooksPath must stay tools/hooks (FX_R18.22)." >&2
    exit 2
  fi
fi
exit 0
