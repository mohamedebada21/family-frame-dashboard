# Family Frame portfolio walkthrough

## Purpose

Turn an older touchscreen Android photo frame into a useful household dashboard with calendar, meals, tasks, clocks, weather, and prayer information.

## Demonstrate in three minutes

1. Show the family dashboard and create an invented task or meal.
2. Switch to the combined clock, weather, and prayer screen.
3. Change clock style or size and weather temperature units.
4. Export a dashboard backup, then explain which settings it excludes.
5. If demonstrating on the frame, show audio separately and state the tested hardware.

Use sample family entries and a non-personal photo for any public recording.

## Code and documentation map

| Area | Entry point |
| --- | --- |
| Dashboard implementation | [family-calendar.html](../family-calendar.html) |
| Device installation | [SETUP.md](../SETUP.md) |
| Deployment script | [scripts/install.sh](../scripts/install.sh) |
| Regression checks | [tests/check-dashboard.cjs](../tests/check-dashboard.cjs) |
| Input/security checks | [tests/security.cjs](../tests/security.cjs) |
| Legacy-device audio relay | [Android relay](../android-relay/README.md) |
| Troubleshooting | [Troubleshooting guide](TROUBLESHOOTING.md) |

## Engineering decisions to explain

- Why a local web interface suits a constrained Android device.
- How legacy TLS and media support affect weather and radio playback.
- Which data is local and how backup/import works.
- Why foreground audio and prayer alerts require real-device validation.
- The tradeoff of keeping the dashboard in one HTML file: simple deployment, but increasing maintenance complexity.

## Validation

From the repository root, with Node.js installed:

```sh
node tests/check-dashboard.cjs
node tests/security.cjs
```

These are mocked checks. A separate device review must cover touch layout, weather updates, audio, restart behavior, and the intended network environment. This documentation update does not report a new test run.

## Known scope

The documented tested frame is a 102KZ running Android 6.0.1 at 1280×800. Prayer location is Queens; changing the weather city does not change it. Calendar/phone synchronization is not implemented. See the [README](../README.md) for the full limits.

## Next presentation improvements

Add an actual device photo and a short screen recording, plus a dated device-check record. Use real evidence instead of invented screenshots or performance claims.
