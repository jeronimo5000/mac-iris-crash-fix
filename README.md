# Mac Iris Crash Fix

Experimental client-side Fabric workaround for macOS OpenGL crashes during Iris/Sodium renderer teardown in Minecraft 26.4.

## Status

The original 0.1.0 JAR worked in one reported test on an Apple Silicon Mac (M5 Max, Minecraft 26.4, Iris 1.12.4, Sodium 0.9.4), resolving an End-entry crash. Other scenarios, hardware and versions have not been independently integration-tested. This is not an official fix or a guarantee against crashes.

## Requirements

- Minecraft Java Edition 26.4 (26.4.1 accepted by metadata but not separately tested)
- Fabric Loader 0.20.1 or later
- Java 25 or later
- Sodium 0.9.4 (metadata allows later 0.9.x)
- Iris 1.12.4 or compatible later 1.12.x
- macOS with an active OpenGL renderer; client only

## Installation

1. Duplicate your Minecraft profile and back up your world. Test in a disposable world first.
2. Install compatible versions of Fabric, Sodium and Iris.
3. Download Mac-Iris-CrashFix-0.1.0.jar from Releases and place it in the profile's mods folder. Do not unzip it.
4. Choose OpenGL, initially with GLA disabled to isolate the test.
5. Remove the JAR if crashes or other problems occur.

## What it does

A Mixin runs at the start of SodiumWorldRenderer.deleteRendererState(). On macOS, with an active GL context and on the render thread, it finishes pending GL operations and drains Minecraft's deferred GPU tasks before Sodium continues teardown. A guard prevents recursion. No game worlds are modified by the mod.

## Build and verification

Run bash build.sh using Java 21+ and Python 3. The included test-api sources are hand-written stand-ins used only by the simulated test harness; actual third-party implementations are not distributed. The original JAR was checked against a clean rebuild, with all entries matching byte-for-byte before the license and documentation were added. Simulated tests are not native integration tests.

## Attribution and AI disclosure

The workaround was inspired by the investigation documented by GitHub user they-are-pi and contributors in [Iris issue #3529](https://github.com/IrisShaders/Iris/issues/3529). This independent, unofficial implementation and documentation were substantially generated with AI, and the original binary was tested in-game by the requester. The mod does not use generative AI at runtime.

The original source is released under the MIT license. This does not relicense any upstream software or investigation. Not affiliated with Iris, Sodium, Mojang or Apple.
