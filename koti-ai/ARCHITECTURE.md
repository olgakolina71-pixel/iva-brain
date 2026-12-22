# Koti AI research and learning architecture

This document defines the intended next version of the Android prototype. It is a design contract, not a claim that the features are already implemented.

## Request pipeline

1. Preserve the raw user request and conversation context.
2. Resolve intent and extract topic, entities, time range, language, and desired depth.
3. If two materially different interpretations remain, ask one short clarification. Otherwise search immediately.
4. Build a search plan and run source adapters in parallel.
5. Normalize results into records: source, canonical URL/id, author/channel when public, publication time, excerpt, retrieval time, and permissions.
6. Deduplicate, rank by relevance and freshness, group corroborating claims, and flag contradictions.
7. Generate a grounded synthesis with source links and uncertainty labels.
8. Save eligible knowledge and provenance to persistent storage.
9. Prepare training examples from reviewed, source-grounded material; run 1,000 lightweight learning/evaluation iterations where feasible.
10. Evaluate before promoting any model update. Never silently overwrite a working model.

## Source adapters and access boundaries

- General web: a search provider/API and page reader; use robots, terms, rate limits, and source attribution.
- Wikipedia: MediaWiki search and page APIs.
- X: official API or an explicitly authorized integration; access and quotas depend on credentials and plan.
- Discord: bot access only to servers/channels where the bot is installed and granted permission. There is no universal search over private Discord.
- Telegram: Bot API for chats/channels where the bot has access; public-channel access may require a separately authorized client/API integration. No private-chat harvesting.
- Additional sources: RSS feeds, public documentation, news APIs, and user-provided URLs.

A source that is not configured or authorized must be shown as unavailable, not simulated.

## What “1,000 learning steps” means

For the first release, one step is a bounded operation over collected evidence: normalize, deduplicate, extract a claim, attach provenance, compare evidence, create a question-answer training pair, or run an evaluation. A minute is a target budget, not a guarantee; the number of records and network latency affect completion.

These steps do not mean that a large language model is fully trained in one minute. Knowledge-base updates and model-weight training are separate systems. Model-weight updates require a suitable training pipeline, compute, curated data, validation, versioning, and rollback.

## Persistent knowledge

Store:
- normalized facts/claims and their source references;
- timestamps and freshness;
- confidence and contradiction state;
- topic/entity relationships;
- user-approved corrections and feedback;
- training/evaluation examples and model version.

Do not store secrets, private conversations, or content the integration is not authorized to access. Retain source provenance and allow stale or disputed knowledge to be invalidated.

## Answer contract

Answers should distinguish:
- directly supported facts;
- claims reported by one source;
- conflicting evidence;
- inference or uncertainty.

Show links to sources. Never claim to have searched X, Discord, or Telegram unless the relevant adapter actually returned results.

## First implementation milestones

1. Replace the Wikipedia-only prototype with a source-adapter interface and multi-source research backend.
2. Add general web search and Wikipedia adapters.
3. Add optional X, Discord, and Telegram adapters after the user configures authorized credentials/access.
4. Add persistent knowledge storage and provenance.
5. Add the 1,000-step ingestion/evaluation queue with progress reporting and time budget.
6. Add a separate, validated fine-tuning pipeline only after enough curated examples exist.
7. Rebuild and test the APK against the deployed backend.
