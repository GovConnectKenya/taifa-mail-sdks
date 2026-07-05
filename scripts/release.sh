#!/usr/bin/env bash
set -euo pipefail

# ============================================================================
# Taifa Mail SDKs: per-package release
# ============================================================================
# Each package publishes independently via a prefixed git tag; the tag push
# triggers the matching job in .github/workflows/release.yml, which runs the
# package tests and publishes to the registry.
#
# Usage:
#   scripts/release.sh <package> <version>
#     package: ts | dotnet | py | java | rust | ruby | php | swift
#     version: X.Y.Z (no leading v)
#
# Examples:
#   scripts/release.sh ts 0.1.0      # -> tag ts-v0.1.0    -> npm
#   scripts/release.sh py 0.1.0      # -> tag py-v0.1.0    -> PyPI
#
# Go has no registry job: its consumers resolve the mirrored repo
# github.com/GovConnectKenya/taifa-mail-go directly; tag v<version> there.
# ============================================================================

GREEN="\033[38;2;0;105;0m"; RED="\033[38;2;134;0;0m"
DIM="\033[2m"; BOLD="\033[1m"; RESET="\033[0m"

die() { printf "\n  ${RED}${BOLD}%s${RESET}\n\n" "$1"; exit 1; }

PKG="${1:-}"
VERSION="${2:-}"
case "$PKG" in
  ts|dotnet|py|java|rust|ruby|php|swift) ;;
  *) die "usage: scripts/release.sh <ts|dotnet|py|java|rust|ruby|php|swift> <version>" ;;
esac
[ -n "$VERSION" ] || die "usage: scripts/release.sh $PKG <version> (e.g. 0.1.0)"
VERSION="${VERSION#v}"

BRANCH="$(git symbolic-ref --short HEAD 2>/dev/null || echo "")"
DEFAULT="$(git symbolic-ref --short refs/remotes/origin/HEAD 2>/dev/null | sed 's#^origin/##' || echo main)"
[ "$BRANCH" = "$DEFAULT" ] || die "Releases must be cut from '$DEFAULT' (on '$BRANCH')."
[ -z "$(git status --porcelain)" ] || die "Working tree is not clean. Commit or stash first."

git fetch --quiet --tags origin || true
if BEHIND="$(git rev-list --count "HEAD..origin/$DEFAULT" 2>/dev/null)" && [ "${BEHIND:-0}" -gt 0 ]; then
  die "Local '$DEFAULT' is $BEHIND commit(s) behind origin. Run 'git pull' first."
fi

TAG="${PKG}-v${VERSION}"
git rev-parse "$TAG" >/dev/null 2>&1 && die "Tag $TAG already exists."

printf "\n  ${BOLD}Release${RESET}  ${GREEN}${BOLD}%s${RESET}  ${DIM}(publishes via GitHub Actions)${RESET}\n\n" "$TAG"
git tag -a "$TAG" -m "Release $TAG"
git push origin "$TAG"
printf "  ${GREEN}tagged + pushed %s${RESET}\n\n" "$TAG"
