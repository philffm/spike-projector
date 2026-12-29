# Play Console declarations (draft)

## Main risk
Spike connects to the projector's own debugging service on 127.0.0.1:5555 with a key the user approves on screen, and calls a private vendor interface from there. Reviewers may refuse this. Explain it openly in the review notes.

## Review access
Reviewers have no projector. Without debugging the app opens on its setup or approval screen; "Look around with sample places" there opens a demo of every screen. Nothing needs a login.

## Data safety
- Nothing is collected or shared by the developer.
- Stored on the projector only: place names, picture corners, tilt, Wi-Fi identifiers with signal strength, Bluetooth speaker name and address.
- Wi-Fi identifiers are read through debugging, without Android's location permission. Declare this in the review notes.
- Deletion: More > Delete everything. Uninstalling alone keeps the saved places.

## Before submission
`app/build.sh play` builds the TV-only bundle `app/spike-play.aab`. Privacy policy: https://philffm.github.io/spike-projector/privacy.html

Still open: a test on a second projector.
