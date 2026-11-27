#!/usr/bin/env bash
# Publishes docs/wiki/* to the GitHub wiki of this repository.
# One-time setup: GitHub only creates the wiki git repo after the first page exists, so open
# https://github.com/<owner>/<repo>/wiki once and save any page (e.g. "Home"); it gets overwritten here.
set -euo pipefail
cd "$(dirname "$0")/.."
REMOTE=$(git remote get-url origin | sed 's/\.git$//').wiki.git
TMP=$(mktemp -d)
git clone -q "$REMOTE" "$TMP"
find "$TMP" -mindepth 1 -maxdepth 1 ! -name .git -exec rm -rf {} +
cp -r docs/wiki/* "$TMP/"
rm -f "$TMP/README.md"
# Links in docs/wiki use Page.md (works when browsing the repo); the GitHub wiki wants bare Page.
sed -i -E 's/\]\(([A-Z][A-Za-z-]*)\.md(#[^)]*)?\)/](\1\2)/g' "$TMP"/*.md
cd "$TMP"
git add -A
if git diff --cached --quiet; then echo "wiki already up to date"; exit 0; fi
git commit -q -m "Sync wiki from docs/wiki ($(git -C "$OLDPWD" rev-parse --short HEAD))"
git push -q
echo "wiki published: ${REMOTE%.wiki.git}/wiki"
