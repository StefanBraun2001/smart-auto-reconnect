# Smart Auto Reconnect - Detailed Guide

A client-side Fabric mod for MC 26.4 that automatically reconnects you
after an **involuntary** disconnect - a kick, a timeout, a dropped
connection. It never fires when you disconnect yourself via the pause
menu. (Older 26.3 and 26.2 builds remain available on the Releases page for anyone
still on that version.)

## Installation

1. Install Fabric Loader for MC 26.4.
2. Install **Fabric API**.
3. Optionally install **Cloth Config API** - it provides the in-game config
   screen. Without it the mod still runs; use the standalone editor (see
   "Config editor without Cloth Config" below) or edit
   `config/smartautoreconnect.json` by hand.
4. Optionally install **Mod Menu** for an in-game config entry point (it opens
   the Cloth Config screen, so it only helps together with Cloth Config).
5. Drop the mod jar from [Releases](../../../releases) into your `mods/` folder.

## Config editor without Cloth Config

[`tools/config-editor.html`](../tools/config-editor.html) is a single
self-contained HTML file with the same tabs, labels and tooltips as the Cloth
Config screen (dependent settings are hidden until the setting they depend on
is on). Download it from the repository, open it in any browser, then
**Open config...** (or drop the file onto the page) and pick
`config/smartautoreconnect.json` from your Minecraft folder.

- Chrome/Edge can save straight back to the opened file with **Save**.
  Firefox/Safari cannot, so use **Download copy** and replace the original
  file with it.
- The mod only reads the file at startup, so close the game first or restart
  it afterwards.
- Values outside the allowed range are corrected the way the mod does when
  loading; keys the editor does not know are kept as they are.

## What counts as "involuntary"

The mod hooks the exact method the pause-menu **Disconnect** button
calls. If that method didn't run, the disconnect wasn't you clicking the
button - kicks, timeouts, and connection drops all count. Nothing else in
the client calls that method, so there's no ambiguity.

Only direct-connect and server-list multiplayer are in scope. Realms and
LAN worlds are intentionally excluded - there's no meaningful "reconnect"
for either.

## The retry sequence

On an involuntary disconnect (numbers are the defaults - attempts, first
delay and increment are configurable, see the Config reference):

1. Waits 30 seconds, then attempts to reconnect to the same server.
2. If that fails, waits 50 seconds and tries again.
3. Then 70, then 90, then 110 seconds - 5 attempts total.
4. If all 5 fail, gives up and notifies you (toast, and a sound if
   enabled).

Each wait is measured from when the *previous attempt actually
concluded* (success or failure) - not from when it started. A slow or
hanging connection attempt (e.g. a fully unreachable server that takes a
while to time out) doesn't eat into the next attempt's countdown.

## Rapid-disconnect-loop safeguard

Separately from the 5-attempt sequence above, the mod tracks every
involuntary disconnect (not just failed attempts) in a rolling 5-minute
window. If more than 4 happen in that window (threshold and window are
configurable), it aborts the entire retry
sequence outright instead of continuing to retry.

This exists for a specific pattern: reconnecting *succeeds* every time,
but you get kicked again almost instantly, over and over. Because a
successful reconnect normally resets the 5-attempt counter back to zero,
that loop would otherwise never trip the "gave up after 5 attempts"
message - it would just retry forever. A pattern like that usually means
something client-side (a ban, a crash loop, a memory problem) rather than
a normal server-side hiccup, so the mod stops and lets you investigate
instead of hammering the server.

Toggle: **Abort on rapid disconnect loop** (default: on).

## Config reference

Settings are grouped in three tabs (Cloth Config screen or the standalone
editor); the JSON key is given in brackets.

**General**

| Setting | Default | What it does |
|---|---|---|
| Enabled (`enabled`) | On | Master switch for the whole mod. |
| Notification mode (`notificationMode`) | Toast and button | See below. |
| Play sound on give up (`playSoundOnAutoStop`) | On | Plays a sound whenever the mod gives up (out of attempts, or the loop safeguard triggered). |
| Give-up sound (`autoStopSound`) | `smartautoreconnect:auto_stop` | Sound event ID to play, e.g. `minecraft:block.bell.use`. The default is the bundled twin-bell ring. An unknown ID plays nothing. Only used when the sound is on. |

**Retry Attempts** - attempt N waits `first retry + (N-1) * increment` seconds.

| Setting | Default | What it does |
|---|---|---|
| Retry attempts (`retryAttempts`) | 5 | How many times to retry before giving up (minimum 1). |
| Time until first retry (`initialRetryDelaySeconds`) | 30 | Delay before the first attempt, in seconds (minimum 1). |
| Delay increment (`retryDelayIncrementSeconds`) | 20 | Added to the delay of each following attempt, in seconds (minimum 0). The defaults give 30, 50, 70, 90, 110. |

**Reconnect-Loop Safeguard**

| Setting | Default | What it does |
|---|---|---|
| Abort on rapid disconnect loop (`rapidDisconnectGuardEnabled`) | On | See above. |
| Disconnect threshold (`rapidDisconnectLimit`) | 4 | More than this many disconnects inside the time window aborts the sequence (minimum 1). Only used when the safeguard is on. |
| Time window (`rapidDisconnectWindowSeconds`) | 300 | The rolling window the threshold is counted over, in seconds (minimum 1). Only used when the safeguard is on. |

**Notification mode:**
- **Toast only** - on-screen toast notifications at every stage
  (disconnected, attempting, attempt failed, reconnected, gave up).
- **Toast and button** (default) - the same toasts, plus extra widgets on
  the vanilla disconnect screen while relevant:
  - A status label with a live countdown (`Retrying in 47s (attempt
    2/5)...`) and a **Cancel Auto-Reconnect** button, shown whenever an
    attempt is scheduled.
  - A **Reconnect Now** button, shown whenever there's a known server to
    reconnect to. Mid-wait, it skips straight to the next attempt. If the
    sequence already gave up (or was cancelled), it fires a single
    one-off attempt instead - that one doesn't schedule further automatic
    retries if it also fails.

## Cancel keybind

A **Cancel reconnect attempts** keybind is registered but ships
**unbound** - bind it yourself under Controls. It stops an in-progress
retry sequence from anywhere (useful if you know the server's about to go
down for maintenance), and does the same thing the disconnect screen's
Cancel button does.

## Integration with Smart Auto Attack / Smart Auto Mine

If either of those mods is installed and was actively running when the
disconnect happened, they detect a successful *scripted* reconnect from
this mod (via a lightweight reflection-based signal - no hard dependency
either way) and resume automatically after a short settle buffer. This
happens regardless of their own "resume after manual reconnect" setting,
which only governs reconnects *you* trigger yourself - including via this
mod's own Reconnect Now button, which counts as manual from their
perspective.

## Troubleshooting

- **It didn't try to reconnect at all.** Check Enabled is on, and that
  you weren't on a Realm or LAN world. Also check the disconnect was
  actually involuntary - pressing Disconnect yourself never triggers it.
- **It gave up almost immediately after only one or two kicks.** That's
  the rapid-disconnect-loop safeguard. If you're sure it's a normal
  server issue (restart loop, maintenance), turn that setting off, or use
  Reconnect Now once things settle.
- **Auto Attack/Mine didn't resume after a scripted reconnect.** Confirm
  those mods are on a build recent enough to include the signal check,
  and that they were actually enabled at the moment of disconnect.

## License

MIT - see [LICENSE](../LICENSE).
