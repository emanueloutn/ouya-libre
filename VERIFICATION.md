# OuyaLibre 0.10.0-alpha6 verification

Latest startup evidence: [alpha6](docs/STARTUP-0.10.0-alpha6.md). Seeking evidence:
[alpha5](docs/SEEK-0.10.0-alpha5.md), repeated in alpha6 with all 11 HLS/controller checks passing.
Alpha6 also passed two saved-resume checks, five stalled-startup/recovery checks,
and 28 Uqload parser/access-barrier checks (the latter on the host JVM).
The APK signature verifies for API16; ten native libraries match pass1 byte for byte.
These are bounded tests, not a claim of universal playback or full-movie stability.

## Historical search pass1 verification


Current measurements and limitations: [technical report](docs/SEARCH-0.10.0.md).
Device: real OUYA, Android 4.1.2 / API 16 / ARMv7. Public media tests and controlled
fixtures are different evidence. Native sources were preserved in search pass1; later Java player changes are documented above. Native libraries remain unchanged.

The 0.9.7 baseline consists of 20 real searches, each observed for up to 45 seconds,
before search changes. Counts: 16, 0, 15, 1, 13, 15, 14, 19, 11, 18, 7, 11, 12, 12,
12, 14, 22, 28, 2, 5. Heap measurement is Java heap, not total device PSS/native RAM.
Some sources remain pending at the cutoff. Comparison results are recorded in the
separate benchmark report once the after run completes; no doubling is presumed.

Rutube: three public media accesses succeeded; physical playback displayed 390
frames and decoded 646 audio blocks. Dailymotion: three media accesses succeeded,
but native playback returned 403 and showed no frames; it is not an enabled source.

First full regression run: 12 of 14 test suites passed, including all 14 controlled
0.9.7 cases, local H264/audio playback, volume/controller controls and both HLS
recovery cases. Public Drive/Uqload tests resolved and started media, but failed a
fixed 6 second advancement assertion. Those failures were reported during the initial run; some logs were overwritten by later reruns.
A separate rerun isolates and restores each test item's resume state and observes
advancement for up to 30 seconds; it must not be confused with the first run.

The live nested-OK query found one Uqload candidate but its 12 second media check
timed out in this run. Fixture success is not a claim of current live playback.
No real outside-OK Uqload success has been demonstrated.

Search-pass1 complete regression run after the ranking correction (not a full alpha6 suite run): **14/14 suites passed**.
This includes 17 relevance/cache-invalidation/numeric-title checks, 8 infrastructure
checks, all 14 controlled 0.9.7 checks, 12 IPTV storage/import checks, 25 library
preservation/import checks, 12 navigation checks, real search/cancellation, local
H264 controls/volume, MPEG audio/video, both HLS recovery paths and both public
Drive/Uqload physical playback tests. A separate 29-check Drive/web fixture suite
and the five automatic Uqload-discovery checks also passed. Live automatic
Ernst Wolff discovery returned no Uqload links; fixture success is not live proof.

CPU fixture: 40-item sorting improved from **11,659ms to 45ms**. This measures ranking
CPU cost, not media availability or video playback. Initial ranking is now off UI.
The six-query preliminary run was deliberately stopped and excluded from comparison.

Prior release verification below is historical evidence, not a claim that all
remote files remain accessible today.

---

# OuyaLibre 0.9.1 verification

Current update: 19 Drive parsing/access/range checks and 7 real native playback checks passed on OUYA. A publicly linked RGUKT MP4 was used without session or credentials; native playback advanced, displayed 195 frames, decoded 768 audio buffers and sought successfully. IPTV list count was preserved. No test media or user data are included. Search coverage and Drive folder limitations are documented in RELEASE-NOTES.md.

## Retained 0.8.2 verification

Corrects the 0.8.1 subtitle-surface visual regression and adds bounded live-HLS EOF recovery.

The baseline reproduction showed a black screen while the native engine had
already displayed 468 frames. Clearing only the subtitle surface exposed the
running Discovery picture. In the corrected test build, image was visible before
any manual intervention. The corrected signed app was installed over 0.8.1, and
a real 1080p video was opened through the normal history/source-selection flow.
Different visible scenes were captured and the user confirmed visible playback
without pressing Back. Private channel/movie captures are not distributed.

On a real OUYA, a local HTTP server inside the instrumentation process served
an actual encoded TS fragment through a deliberately finite HLS playlist. No
Internet, PC media server, user playlist modifications or catalog fixtures were required.

- Seven checks: real TS fixture, recovery notice after EOF, initial session ends,
  controls visible, two reconnections, bounded attempts, usable final state.
- Five checks in a separate run: real fixture, recovery notice, initial end,
  visible controls, and no reconnection after leaving the player.

These checks establish the recovery lifecycle, not uninterrupted reception from
every IPTV server. Visual checks above cover the confirmed subtitle-overlay bug,
not every possible decoder/source failure. See HARDWARE-OUYA.md
for previous hardware tests and their limitations.
