#!/usr/bin/env bash
# Fail if any commit in the given revision range carries AI/agent attribution.
# Usage: check-commits.sh <rev-list args...>   e.g.  base..head
# Uses the same patterns as the local hooks (.githooks/attribution-patterns.sh).
set -u

root="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
# shellcheck source=../../.githooks/attribution-patterns.sh
. "$root/.githooks/attribution-patterns.sh"

if ! commits="$(git rev-list "$@" 2>/dev/null)"; then
  echo "check-commits: could not resolve range '$*'; checking HEAD only." >&2
  commits="$(git rev-parse HEAD)"
fi

bad=0
while read -r commit; do
  [ -z "$commit" ] && continue
  body="$(git show -s --format=%B "$commit")"
  ident="$(git show -s --format='%an <%ae>%n%cn <%ce>' "$commit")"
  if printf '%s\n' "$body" | grep -Eiq "$AI_COAUTHOR_RE|$AI_GENERATED_RE|$AI_EMOJI_RE" \
     || printf '%s\n' "$ident" | grep -Eiq "${AI_NAMES}"; then
    echo "AI/agent attribution found in commit $(git rev-parse --short "$commit"):"
    git show -s --format='    %s' "$commit"
    bad=1
  fi
done <<< "$commits"

if [ "$bad" -ne 0 ]; then
  echo
  echo "Commits in this repository must not credit AI tools (see AGENTS.md section 5.1)."
  echo "Remove the attribution lines (e.g. git rebase -i, then reword) and push again."
  exit 1
fi
echo "No AI/agent attribution found."
