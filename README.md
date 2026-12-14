# CC-Surveliance

Watch missiles without having to go to the missile and connect the camera, go back and connect it to a monitor, missile explodes, and repeat that again, and again. 

CC-Surveliance is a Minecraft 1.21.1 NeoForge mod for wireless in-world cameras, standalone video receivers, and optional CC:Tweaked integration.

## Planned features

- **Camera block:** captures a view of the Minecraft world and broadcasts it wirelessly.
- **Receiver block:** receives and displays the camera feed on its own built-in screen.
- **Wireless connections:** cameras and receivers communicate without physical cables or manual physical pairing.
- **CC:Tweaked integration:** when CC:Tweaked is installed, the same receiver block is exposed as a Lua peripheral for camera selection and telemetry.

## Architecture

There is one video rendering system and one receiver block. The receiver renders its own screen; the CC:Tweaked peripheral controls that receiver and does not render a second copy of the video. CC:Tweaked is optional: the camera, receiver, wireless transmission, and standalone display must work without it.

## Development

- Minecraft: 1.21.1
- Mod loader: NeoForge
- Java: 21
- Mod ID: `ccsurveillance`
- Package: `com.ccsurveillance`
- License: MIT

Implementation will be developed in milestones, starting with the project foundation and core block registrations before the video capture and streaming pipeline.
