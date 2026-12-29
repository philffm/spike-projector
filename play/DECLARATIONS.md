# Play Console declarations (draft)

## Main risk
Spike connects to the projector's own debugging service on 127.0.0.1:5555 with a key the user approves on screen, and calls a private vendor interface from there. Reviewers may refuse this. Explain it openly in the review notes.

## Review access
Reviewers have no projector. The demo screens need a visible entry point before submission; today they open only with an intent extra (`--es demo home`).

## Data safety
- Nothing is collected or shared by the developer.
- Stored on the projector only: place names, picture corners, tilt, Wi-Fi identifiers with signal strength, Bluetooth speaker name and address.
- Wi-Fi identifiers are read through debugging, without Android's location permission. Declare this in the review notes.
- Deletion: More > Delete everything. Uninstalling alone keeps the saved places.

## Before submission
App bundle, TV-only device setting, published privacy policy, a test on a second projector.
