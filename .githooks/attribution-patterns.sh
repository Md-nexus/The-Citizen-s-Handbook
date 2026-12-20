# Shared patterns for the commit-msg and pre-push hooks. See AGENTS.md section 5.1.
# Sourced, not executed. Matching is case-insensitive (grep -Ei).
# Deliberately avoids bare first names (e.g. "Claude", "Devin", "Cody") so real
# human contributors are not caught; it matches tool and vendor identifiers.

AI_NAMES='anthropic|claude (code|opus|sonnet|haiku|fable|mythos)|chatgpt|openai|gpt-?[0-9]|codex|copilot|gemini|cursor agent|aider|windsurf|\[bot\]|(^|[^[:alnum:]])(ai|llm|bot)([^[:alnum:]]|$)'

# A trailer crediting an AI/agent as co-author.
AI_COAUTHOR_RE="^[[:space:]]*co-authored-by:.*(${AI_NAMES})"
# "Generated with ...", "Written by ..." style attribution lines.
AI_GENERATED_RE="^[[:space:]]*(generated|written|created|authored|made|assisted) (with|by) .*(${AI_NAMES})"
# Robot-emoji signature lines.
AI_EMOJI_RE='^[[:space:]]*🤖'
