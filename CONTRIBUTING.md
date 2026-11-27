# Contributing

PicClip is currently a single-owner project in early development. External PRs are not expected yet, but the rules below already apply to every change (including the owner's agent-built changes):

- Conventional commits: `feat:`, `fix:`, `docs:`, `test:`, `refactor:`, `chore:`.
- Every push must keep CI green (unit tests + debug build).
- No secrets, keys, or personal data in the repo. Ever.
- New clipboard/screenshot behavior must be checked against docs/TECHNICAL_FEASIBILITY.md; if reality differs, fix the doc in the same commit.
- UI strings go in both `values/strings.xml` and `values-ar/strings.xml`.
- Update docs/TESTING.md with what was actually verified.
