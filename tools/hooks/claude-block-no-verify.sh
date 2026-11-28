#!/bin/sh
# Claude Code PreToolUse hook for Bash: refuses git commands that skip the hooks.
# Exit status 2 blocks the tool call and shows the message to the agent.
input=$(cat)
if printf '%s' "$input" | grep -Eq 'git[^|;&]*(commit|push)[^|;&]*(--no-verify|[[:space:]]-n([[:space:]]|\\"|$))'; then
  echo "Blocked: commits and pushes in this repository must run the hooks (FX_R18.22)." >&2
  echo "Fix what the hook reports instead of skipping it." >&2
  exit 2
fi
if printf '%s' "$input" | grep -Eq 'core\.hooksPath'; then
  if ! printf '%s' "$input" | grep -Eq 'core\.hooksPath[[:space:]]+tools/hooks|tools/hooks/install\.sh'; then
    echo "Blocked: core.hooksPath must stay tools/hooks (FX_R18.22)." >&2
    exit 2
  fi
fi
exit 0
