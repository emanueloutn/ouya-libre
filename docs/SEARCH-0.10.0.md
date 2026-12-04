# Search architecture / Búsqueda 0.10.0 alpha

Development build, Android 4.1.2 / API 16 / ARMv7. This document describes implemented
behavior; it does not certify every proposed provider or every video codec.

## Preserved baseline

Remote main `d6e2e9d` (0.9.1) was cloned and the tested local 0.9.7 changes were
preserved in `5819d29`, tagged `codex/baseline-0.9.7`. Restore tag:
`codex/restore-before-0.10.0-d6e2e9d`. Work happens on
`codex/0.10.0-alpha-search`, without rewriting main.

At search pass1, PlayerActivity, EngineVideoView and native LibVLC were unchanged.
Later controller/seeking/startup fixes are documented in [alpha6 startup](STARTUP-0.10.0-alpha6.md)
and [HLS seeking](SEEK-0.10.0-alpha5.md). Native libraries and decoder configuration remain unchanged. The compact 16sp/12sp rows, 54dp height, sidebar, stable IDs, deferred
updates during scrolling, frozen ordering during navigation and IPTV return position
remain. Existing source and library data formats remain readable. The unwanted manual
library workflow is not promoted as a replacement for automatic discovery.

## Pipeline

1. Source selection and deterministic priority: Archive, SepiaSearch, Rutube, then
   other catalogs, automatic Uqload discovery and general web engines.
2. Source-specific independent pagination, bounded literal query expansion, metadata
   cache lookup. Source failures do not abort other providers.
3. Unicode title normalization and relevance sorting before expensive checks. Literal
   meaningful title terms remain required. Explicit release-year agreement improves
   rank; a missing year is not proof of a different film.
4. Language gate: Spanish metadata/title first; unknown language may be included and
   remains labeled unknown. Strict Spanish is optional. Known non-Spanish metadata
   is excluded for explicit Spanish queries. No Latin dubbing is inferred from the
   publishing site's language.
5. Deduplicate candidates, resolve public media, inspect bounded references and probe
   a small media sample. Uqload `.com`/`.vc` aliases share identity; the publisher URL
   remains intact. PeerTube videos sharing an instance remain distinct.
6. Publish checked results progressively. Ordering freezes once the user browses.

Requested trailers/reviews can pass both the main relevance gate and the OK.ru,
web and SepiaSearch parser gates; unrequested related clips remain excluded. Trusted cross-language title lookup is not yet implemented: expansion
does not fabricate translations or alternative movie names.

## Modes and limits

| Mode | Web variants | Checks per source/page | Per-candidate budget |
|---|---:|---:|---:|
| Quick | up to 2 | 16 | 12 seconds |
| Wide (default) | up to 3 | 36 | 18 seconds |
| Deep | up to 6 when distinct/useful | 60 | 25 seconds |

Quick omits web engines, indirect Drive search and the slower automatic Uqload
search; these remain in wide/deep modes. Existing catalog expansion retains its
provider-specific bounds. Metadata work has a separate 24/36/50 second deadline.
There are two metadata workers and three probe workers, at most one queued next probe
per source, 150 visible/pending results, and cancellation by generation plus thread
interruption. Network reads already in progress may take their bounded timeout to
finish; old generations cannot repopulate the UI.

SQLite cache: at most 48 metadata entries, at most 200,000 characters per entry,
10 minute expiry. Keys include source, exact query, page and mode. Resolved stream
URLs and access proofs are not saved by the cache. Cached page metadata is checked
again before inclusion. This database is separate from IPTV, favorites and history.
The cache does not implement cross-engine HTTP single-flight, learned provider
ranking or automatic rate-limit cooldown; concurrency and duplicate media checks
are bounded but those further optimizations remain pending.

## Discovery and evidence

The 0.9.7 domain-independent Uqload anchor/iframe/description discovery is retained.
`EmbedDiscovery` additionally reads declared Open Graph video properties, JSON-LD
VideoObject content/embed URLs, video/source tags and canonical URLs, without
executing scripts. JSON traversal is limited to depth 5, 30 list members, six scripts
of at most 100KB and six unique references. LinkSource retains depth 2 and a visited
set, with bounded iframe and media alternatives. Net limits text responses to 4MB;
the stricter Uqload publishing-page reader remains limited to 1MB. Password/CAPTCHA
pages are rejected before discovery. No account, DRM, CAPTCHA or regional restriction
is bypassed, and TLS certificate validation is retained.

Container evidence comes from sampled bytes (ISO-BMFF or MPEG-TS) and HLS traversal,
not just the extension. Details distinguish engine, publisher, host and container.
The UI explicitly says this access check does not certify codec or physical playback.
HLS checks reject protected SAMPLE-AES/KEYFORMAT manifests, inspect at most two eligible
alternatives and retain the existing <=1080 limit. New universal codec certification
and automatic 360/480/720 rendition selection are not implemented. Native playback
statistics and hardware tests are reported separately from access checks.

## Measured ranking correction

The first implementation recalculated normalized titles and query scores inside
the sort comparator. A real-device CPU fixture measured 11,659ms to sort 40 items
on the UI thread. That defect was corrected: compiled patterns and query contexts
are cached, scores invalidate on title/language/query changes, and comparisons use
precomputed integers. The same fixture measured 45ms. Initial source ranking and
new child scoring run in workers; UI result publication reuses cached scores.
The caches are transient and do not change saved-library formats.

A preliminary six-query search run was deliberately force-stopped to correct this
measured regression. Its generic instrumentation 'Process crashed' termination is
the result of that explicit test-runner stop. It is retained as an aborted experiment,
not mixed with the subsequent full comparison.

## Diagnostics

Each source reports received candidates, checks, final results, title/language drops,
candidate duplicates and resolver errors, including the last actual exception.
Existing web and Uqload reports retain their query/page/discovery errors. Item metadata
now retains its finding engine separately from the host and publisher. Counters are
measured at the coordinator gate; they cannot recover records that a provider's
remote API or legacy parser removed earlier. Full per-HTTP-stage accounting and
separate iframe/description/codec counters remain pending. Missing measurements
must not be interpreted as zero failures.

## Provider findings (2026-12-02)

| Provider | Evidence / decision |
|---|---|
| Rutube | Public search JSON returned 40 candidates. Three resolved media passed access checks; one real playback displayed 390 frames and decoded 646 audio blocks on OUYA. Enabled. |
| Dailymotion | Public catalog returned 40 candidates; three media access checks passed. Native playback received HTTP 403 and displayed no frames. Adapter isolated from enabled search/configuration; not operational playback. |
| Google Videos | Real OUYA response required JavaScript; no new specialized engine enabled. Existing Google web source retained. |
| Bing Videos | Real public response contained video metadata, but the sampled query's links were all YouTube. No demonstrated extra resolvable result; specialized engine not enabled. Existing Bing source retained. |
| Brave Videos | Real OUYA request returned HTTP 429. No specialized engine enabled; existing Brave source retained. |
| Yandex Video | Real response received, but no validated static result-to-media parser. Not enabled. |
| VK Video | Public guest-token/catalog approach inspected in 0W-Tube. No guest-token client/API16 playback validation completed here; not enabled. Official API schema alone does not demonstrate anonymous playback. |
| Dzen | Public page/API approach inspected in 0W-Tube; no validated adapter yet. |
| Odysee | Current yt-dlp reference uses LBRY JSON-RPC proxy/resolve. No independently validated API16 adapter yet. |
| Rumble | Public embed JSON approach identified in current extractor; search/playback not validated here. |
| Bilibili | Current extractor includes login/region-dependent paths; no validated anonymous API16 adapter here. |
| YouTube | No independently validated API16 media resolver; no modern browser, external service or arbitrary player JavaScript introduced. |
| Streamtape, DoodStream, Vidmoly, VOE, FileMoon, YourUpload | No compatible anonymous adapter demonstrated in this work. Not enabled; this is an unvalidated status, not a claim that every public video is impossible. |

All previous sources remain: OK.ru, Uqload, Archive, PeerTube, SepiaSearch, public
Drive, RTVCPlay, NASA, Google, Bing, Brave, DuckDuckGo and user-supplied sources.
Fixed engines/catalogs have individual switches; custom PeerTube source management
remains in Sources. A provider being retained does not guarantee its external API
or every file is currently available.

## Outside-OK Uqload validation

Real external searches attempted: `"uqload" "Big Buck Bunny"`,
`"jvlfy5m8fwrn" -site:ok.ru`, `"uqload.vc" "Sintel"`.
These did not yield a usable authorized publishing page with a live Uqload link
outside OK.ru. An additional live automatic `Ernst Wolff` query inspected six
detail pages but extracted zero Uqload links: OK.ru returned 16 candidates with
unrecognized metadata on one detail page, Brave returned 429, Google required
JavaScript, Bing returned no candidate pages and DuckDuckGo returned 202.
Results included API documentation, illustrative IDs and resolver
projects; those are not real playback proof. No IDs were invented and no test file
was uploaded to manufacture a result. The existing fixture checks across unrelated
domains demonstrate parser behavior only. A real outside-OK success remains unproven.

## Research and licenses

No third-party implementation was copied into the new production classes. Public
protocol facts were implemented independently in Java. Existing dependency notices
remain unchanged.

| Reference | Observed license / compatibility boundary |
|---|---|
| [0W-Tube](https://github.com/bolknote/0W-Tube) | MIT; minSdk 23, so application/dependencies cannot be imported wholesale into API 16. |
| [RUTUBE-api](https://github.com/ByteBudda/RUTUBE-api) | No declared license found; endpoint research only, no copied code. |
| [SearXNG engines](https://github.com/searxng/searxng/tree/master/searx/engines) | AGPL-3.0; public-interface research only, no parser copied. |
| [yt-dlp extractors](https://github.com/yt-dlp/yt-dlp/tree/master/yt_dlp/extractor) | Repository Unlicense, with individual/vendored exceptions to check; no implementation imported. Rutube, Dailymotion, Rumble, LBRY and Bilibili references inspected. |
| [VK API schema](https://github.com/VKCOM/vk-api-schema) | MIT; schema reference, not proof of public guest access. |
| [PeerTube](https://github.com/Chocobozzz/PeerTube) | AGPL-3.0; existing independent public REST client retained. |
| [NewPipeExtractor](https://github.com/TeamNewPipe/NewPipeExtractor) | GPL-3.0; architecture reference only, no dependency or GPL Java code embedded. |

Public interface references: [Rutube search](https://rutube.ru/api/search/video/?query=Big%20Buck%20Bunny&page=1&limit=10),
[Dailymotion public API](https://api.dailymotion.com/videos?search=Big%20Buck%20Bunny&fields=id,title,url,duration,language&limit=10),
[Uqload API documentation](https://uqload.vc/api.html). Uqload's documented direct-link
API requires an account/premium conditions; it is not used by this app's anonymous
public-player resolver. Published example API keys/IDs are not credentials or
working media proofs for this implementation.
