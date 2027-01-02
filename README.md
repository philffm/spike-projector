# Spike

**Projector tools: every place remembers its picture.** Correct the keystone once per place. When the projector comes back, press OK and the picture fits again.

- Restores the four picture corners and the Bluetooth speaker of a place
- Suggests the place from Wi-Fi strength and tilt, and learns from what you confirm
- Asks where it is after the projector has moved
- Shows every place with its own colour and one of 18 icons, suggested from the name
- Automatic and manual correction, with undo; an optional floor plan
- No account, no ads, no analytics. Places stay on the projector

Works with XGIMI (tested: G0035, Android 14). Other brands can join through a driver, see [docs/drivers.md](docs/drivers.md). On a projector it doesn't know, Spike changes nothing.

## Install

**[Download spike.apk](https://github.com/philffm/spike-projector/releases/latest/download/spike.apk)** · [Website](https://philffm.github.io/spike-projector/) · [All releases](https://github.com/philffm/spike-projector/releases)

1. **Install the APK.** Open it from a USB stick, or load it with a downloader app. Allow unknown apps when the projector asks.
2. **Switch on USB debugging.** Press OK seven times on the build number, then find it in developer options. Only do this on a network you trust.
3. **Open Spike** and choose "Always allow" when the projector asks.
4. **Save your first place.** Correct the picture, choose Save place and type a name.

![Spike asks where the projector is after a move](site/img/screenshot-1-moved.jpg)

## Help test

Have another XGIMI model, or found a bug? Tell us what works in the [Google Group](https://groups.google.com/g/spike-projector-tools) or open an [issue](https://github.com/philffm/spike-projector/issues).

## Develop

| | |
|---|---|
| `app/` | the projector app; `app/build.sh` needs only the Android SDK. `app/build.sh play` builds the Google Play version: Google's rating dialog instead of the donate page |
| `tool/` | the preset tool, shared by the app, `./kst` and Home Assistant; `Projector.java` is the driver interface |
| `tests/` | `tests/run.sh`, checks that need no projector |
| `play/` | store text, privacy policy, declarations, graphics |
| `site/` | landing page, built by `tools/build_site.py` |

Release signing reads `~/.gradle/spike-signing.properties` (`storeFile`, `keyAlias`, `password`). Without it a local debug key is used.

## Support

[byphil.eu/donate?for=spike](https://byphil.eu/donate?for=spike)

AGPL-3.0. Spike is independent and not affiliated with XGIMI.
