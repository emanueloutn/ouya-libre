# Instrumentation on the real OUYA

Build the product first (`build.ps1`), using the existing signing key. The product
APK does not contain test classes or fixture catalog entries. Build the separate
suite with Python 3 and the Android SDK/JDK already used for the app:

```powershell
python tools/build-test-suite.py --sdk E:/SDK --jdk "C:/Program Files/Android/Android Studio/jbr"
adb install -r build/test-suite/test.apk
adb shell am instrument -w org.ouyalibre.tv.bench010.tests/org.ouyalibre.tv.SearchRankerTest
```

The suite is signed with the existing ignored `signing/prototype.keystore`; it
never generates a replacement key. The script accepts existing password environment
variables `OUYALIBRE_KEYSTORE_PASSWORD` and `OUYALIBRE_KEY_PASSWORD` (the prototype
default is retained). Do not commit signing keys.

Legacy standalone main runners call `System.exit(0)`. For instrumentation only,
the builder changes that call to `return` in temporary test copies so the wrapper
can execute the subsequent suites; source files in the repository are not rewritten.
The JDK compiler and dex/signing commands must finish successfully. Build logs are
kept under `build/test-suite`. In the Codex Windows sandbox, javac additionally
printed an archive-close AccessDenied exception after emitting classes and returning
zero; dexing, signature checks and actual device execution were performed separately.
Do not treat a nonzero tool exit or a runtime `FAIL` as success.

Useful runners: SearchRankerTest, SearchInfrastructureTest, PureRegressionTest,
LegacyExtraRegressionTest, NestedOkTest, AutomaticUqloadTest, IptvDeviceTest,
LinkLibraryTest, ListNavigationTest, SearchUiTest, Playback08Test, LiveRecoveryTest,
DrivePlaybackTest, UqloadPlaybackTest, NewProviderTest and NewProviderPlaybackTest.
The software-codec path uses `-e software true`; recovery cancellation uses
`-e cancel true`. Some runners use local media on `/sdcard/Download` and previously
captured public HTML under `/data/local/tmp`; those fixtures are not live evidence
or bundled app search results. Keep each result's fixture/live status explicit.

The two public playback runners temporarily reset and then restore the test item's
saved resume position/history, and observe advancement for up to 30 seconds. They
also check actual displayed frames/audio and seeking. The initial fixed-six-second
failures are different observations and must be reported separately.

Cold benchmark (takes approximately fifteen minutes):

```powershell
adb shell am instrument -w -e label after-010-r2 -e cold true -e seconds 45 -e start 0 -e end 20 org.ouyalibre.tv.bench010.tests/org.ouyalibre.tv.SearchBenchmarkTest
```

Use a new label for every run: JSONL rows append under the target app's private
files directory. `cold` clears only the separate search-metadata cache before the
run; it does not clear user data. Each query has a 45-second observation cutoff,
so pending sources do not mean a completed full search. Do not install another
APK or start another instrumentation during the benchmark. `SortCostTest` measures
CPU sorting with fixture items only, not real search coverage.


HLS seek regression runners: `HlsWindowPlaybackTest` and `HlsResumePlaybackTest`
require `-e page <public VOD page URL>`. They start actual video playback and must
not run while someone is watching. During alpha5 validation they targeted a
separate candidate package, preserving the installed pass1 app. Both runners
restore their own test resume/history after finishing; they require a long public
VOD and verify displayed-picture counts after seeks, not only the clock.
`HlsSeekWindowTest` checks VOD segment selection and rejects unsupported playlist
features. JVM results are pure-logic evidence, not physical Android results.
