# 0.10.0 alpha development (in progress)

Restore point: `codex/restore-before-0.10.0-d6e2e9d`.
Development branch: `codex/0.10.0-alpha-search`.
Local 0.9.7 preserved on upstream 0.9.1 in `5819d29`.

## Baseline

20 real OUYA searches, 45 second observation window each, saved before search changes.
Counts: 16, 0, 15, 1, 13, 15, 14, 19, 11, 18, 7, 11, 12, 12, 12, 14, 22, 28, 2, 5.
This is a bounded observation, not necessarily completed searches. Accessibility does
not certify codecs, actual playback, relevance of every hit or media rights.
Raw measurements are retained separately; there is no after measurement yet.

## First functional stage

Unicode letter/number title normalization; literal title filtering remains.
Unknown language is admitted for Spanish queries by default and remains visibly unknown.
Known non-Spanish language is excluded for these queries. A strict setting requires
Spanish metadata or an explicit Spanish title; neither proves the audio language.
Requested trailers/reviews can be returned; unrequested related clips remain excluded.
Candidates and initial visible results are ranked by title, requested language and year.
Navigation still freezes result ordering. Probe exceptions now appear in diagnostics.
No changes to PlayerActivity, EngineVideoView or native LibVLC.

## Research references / licensing boundary

Research only; no external implementation incorporated into product code.

| Project | License observed | Compatibility / decision |
|---|---|---|
| bolknote/0W-Tube | MIT | minSdk 23; do not import application into API 16 |
| ByteBudda/RUTUBE-api | no declared license | public endpoint facts only; no copied code |
| searxng/searxng | AGPL-3.0 | protocol research only; no copied engine parsers |
| yt-dlp/yt-dlp | Unlicense (check individual files) | architecture/protocol research; no Python/JS runtime |
| VKCOM/vk-api-schema | MIT | schema reference; schema does not establish guest access |
| Chocobozzz/PeerTube | AGPL-3.0 | public REST interface; existing independent client preserved |
| TeamNewPipe/NewPipeExtractor | GPL-3.0 | architecture reference only; no GPL code embedded |

References were inspected through their current public GitHub repositories.
Rutube search HTTP request from host timed out; no operational claim or default
provider activation follows from source-code research alone.

## Pending

This checkpoint is not a completed 0.10.0 release. Full build/regressions, proven new
providers, cache/modes, expanded discovery, detailed diagnostics, after benchmark,
outside-OK Uqload evidence and delivery documents remain pending.
