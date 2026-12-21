#!/bin/sh
# Points git at the hooks in this directory. Run once after cloning.
set -e
cd "$(git rev-parse --show-toplevel)"
git config core.hooksPath tools/hooks
echo "git hooks installed (core.hooksPath = tools/hooks)"
