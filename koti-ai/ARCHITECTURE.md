# Koti AI: public-web and GitHub prototype

## Product direction
Koti AI should work without user-supplied API keys, personal bots, or paid model endpoints. It reads public pages directly where access is allowed and keeps source links visible.

## Public source access
- General web search: fetch public search-result pages and extract result links.
- Public websites: open only pages that permit automated access; respect robots rules, terms, rate limits, and copyright.
- Wikipedia and public documentation: ordinary public pages.
- GitHub: read public repository files through their public raw-file URLs. The Android prototype accepts `owner/repo/path/to/file`.
- X, Discord, and Telegram: no claim of universal access. Public pages may be unavailable to automated readers, and private spaces are out of scope. No bots or credentials are required for the initial prototype.

## GitHub coding scope
The first Android prototype is read-only for GitHub. It can fetch a public source file so a later code assistant can inspect it. It cannot commit, push, open pull requests, or modify private repositories. Those actions require explicit write authorization and must not be simulated.

## Model honesty
This APK does not contain a trained language model. Without a local model or a model service, it cannot genuinely reason over arbitrary code, write reliable code, or fine-tune its own neural-network weights. The prototype provides public search and source retrieval only. A future coding assistant needs an actual model runtime; generated patches must be reviewed and tested before applying.

## Knowledge and learning
A persistent knowledge base is a separate feature and is not yet implemented in this prototype. The planned 1,000 steps are bounded evidence-processing and evaluation operations, not full neural-network training in one minute. Any stored claim must retain its source URL and retrieval time.

## Current limitations
- Search engines and sites may block automated requests, change markup, or rate-limit traffic.
- Search results are not a substitute for reading and cross-checking the original sources.
- GitHub public file reading is read-only and currently targets the main or master branch.
- No X/Discord/Telegram private access, no universal scraping, no model-weight training, and no cloud knowledge database.
