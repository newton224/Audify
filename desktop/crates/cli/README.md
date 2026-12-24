# cli

Newtty Tunes's command line: control a running Newtty Tunes from a terminal or a script. 
It is the same `newtty` binary the app starts from, so there is nothing else to install.

```sh
newtty toggle
newtty current | jq .track.title
newtty search crescent shaped depression | fzf | awk '{print $NF}' | xargs newtty play-next
```

## Commands

| Command | What it does |
|---|---|
| `newtty` | Start Newtty Tunes, or bring the running one to the front |
| `newtty <file\|link>...` | Play files, or open a provider's link, as a file manager's "Open With" does |
| `newtty play` / `pause` / `toggle` | Resume, pause, or switch between the two |
| `newtty play <file\|link>...` | Play now; the rest of the queue carries on after |
| `newtty play -s <query> [-t TYPE]` | Find the best hit of a search and play it now |
| `newtty next` / `prev` | Skip to the next track, or go back to the previous one |
| `newtty seek <0-100\|TIME\|±STEP>` | Jump to a percent of the current track, a time such as `1:30`, or a step such as `+10` |
| `newtty current` | Print what plays now as JSON, or `null` when nothing is loaded |
| `newtty watch [--position]` | Print what plays again on every change, one line of JSON each, until stopped |
| `newtty volume [N\|+N\|-N]` | Print the volume, set it from 0 to 100, or step it |
| `newtty shuffle [on\|off\|toggle]` | Print shuffle, or switch it |
| `newtty repeat [off\|all\|one]` | Print repeat, or set it |
| `newtty add <file\|link>...` | Queue after the tracks queued by hand |
| `newtty play-next <file\|link>...` | Queue right after the current track |
| `newtty add -s <query> [-t TYPE]` | Queue the best hit of a search, the one `search` lists first |
| `newtty search <query> [-t TYPE] [-n N]` | Search the current provider |
| `newtty providers` | List the providers and which one is current |
| `newtty provider [slug]` | Print the current provider, or switch to one that has an account |
| `newtty completions <shell>` | Print a completion script for bash, zsh, fish, elvish or PowerShell |
| `newtty -v` | Print the version |

`TYPE` is `song`, `album`, `artist` or `playlist`; `-s` takes a song unless told otherwise. `newtty <command> --help` describes each one.

Playback commands go to the device that has playback, so while Newtty Tunes steers another device over
Spotify Connect, that device is the one that pauses or skips.

### Queueing

`play`, `add` and `play-next` take files and links together, and play or queue them in the order
given. `play` puts them right after the current track and skips to them, as `play-next` and then
`next` would, so the queue carries on once they end:

- A relative path is taken from the folder the command runs in. A file that does not exist is
  refused before anything is sent.
- A link has to belong to the current provider: a track, an album, a playlist or an artist, whose
  top tracks are queued. A link of another provider is refused with both names, switch first with
  `newtty provider`.
- Everything is fetched before anything is queued. When one item fails, nothing is queued and the
  command says which item it was.

### Seeking

`seek` takes a bare number as a percent, as it always has, a time as `1:30` or `1:02:03`, and a
step from where the track plays as `+10`, `-10` or `-1:30`, in seconds. A step stays inside the
track, so `-10` near the start goes back to it. Bound to keys, as in Hyprland:

```
bind = SUPER, right, exec, newtty seek +10
bind = SUPER, left, exec, newtty seek -10
```

### Searching

The words of a query need no quotes, `newtty search one more time` works as it is. Quote them
when they hold characters the shell reads first, such as `'`, `?`, `&` or `!`:

```sh
newtty play -s "What's Up?"
```

`search` ranks the provider's answers against your library the way the search page does. Each row
ends in the link `add` and `play-next` take:

```
type    title          by         length  link
song    One More Time  Daft Punk  5:20    https://open.spotify.com/track/…
album   Discovery      Daft Punk          https://open.spotify.com/album/…
```

Hits without a link to act on, such as an artist no provider id names, are left out.

### Output

Text is for reading: a bare word for a single value, a table with a header for a list. `current`
is JSON either way.

`--json` prints any answer as one line of JSON for a script, without an envelope:

```sh
newtty volume --json          # 80
newtty providers --json       # [{"slug":"spotify","stored":true,"current":true},…]
newtty search daft punk --json | jq -r '.[0].link'
```

`current` answers:

```json
{
  "state": "playing",
  "track": {
    "id": "…",
    "title": "One More Time",
    "artists": ["Daft Punk"],
    "album": "Discovery",
    "cover": "https://…",
    "duration": 320
  },
  "position": 75,
  "volume": 80,
  "shuffle": false,
  "repeat": "off",
  "provider": "spotify",
  "liked": true,
  "origin": { "kind": "album", "id": "…", "name": "Discovery" }
}
```

`state` is `playing`, `paused`, `loading` or `idle`. Times are whole seconds, the volume a percent.
`provider` is the slug `newtty providers` lists, `local` for a file. `origin` is what the track was
queued from, `null` when it was queued on its own; its `kind` is `album`, `playlist`, `artist`,
`radio`, `liked` or `local`.

### Watching

`watch` prints what plays as `current` does, then again on every change of the track, the state,
the volume, shuffle or repeat, one line of JSON each, for a status bar to follow without asking
every second. `--position` also prints a line every second while a track plays, for a clock.

```sh
newtty watch | jq --unbuffered -r '.track.title // ""'
newtty watch --position > nowplaying.json    # read by a stream overlay
```

A line is `null` while nothing is loaded. It runs until stopped, and ends with code 0 when Newtty Tunes
quits. With nothing reading its lines any more, as after `| head -1`, it ends at its next line, as
`tail -f` does, so within a second with `--position` and at the next change without.

### Exit codes

| Code | Meaning |
|---|---|
| 0 | Done |
| 1 | Newtty Tunes refused the command, or did not answer |
| 2 | The command line is wrong; nothing was sent |
| 3 | Newtty Tunes is not running |

A command never starts Newtty Tunes: with none running it exits with 3.

### Completions

```sh
newtty completions bash > ~/.local/share/bash-completion/completions/newtty
newtty completions zsh > "${fpath[1]}/_newtty"
newtty completions fish > ~/.config/fish/completions/newtty.fish
```

## How it works

A command starts a second, short-lived `newtty` process. It reads the command line, sends the
command to the running Newtty Tunes over the instance socket, prints the answer and exits. It never
opens a window, a log file or a runtime.

```
newtty next                                     running Newtty Tunes
───────────                                     ──────────────
cli::parse  → CommandType::Remote               single::serve reads one line
single::connect, wire::exchange   ── request ─▶ state::Control::answer
                                                  → Playback, Queue, Session, Library
print, exit with its code         ◀── reply ───
```

The socket is the one that keeps Newtty Tunes to a single instance. It lives where only your account
can reach it:

| Platform | Socket |
|---|---|
| Linux | `$XDG_RUNTIME_DIR/newtty.sock`, or `$XDG_RUNTIME_DIR/app/<id>/` in Flatpak |
| macOS | the per-user temporary folder |
| Windows | the named pipe `newtty.sock`, open to your account only |

A debug build uses `newtty-dev.sock`, so it never talks to an installed Newtty Tunes.

A Flatpak Newtty Tunes is reached from inside its sandbox, so run commands through it:
`flatpak run <id> next`.

### Protocol

One line of JSON each way: the request, then the reply. A watch is the one exception: its reply
comes again on every change, on the same connection, until the command line hangs up.

```
→ {"v":1,"body":{"playback":"next"}}
→ {"v":1,"body":{"playback":{"volume":{"by":5}}}}
→ {"v":1,"body":{"queue":{"add":[{"search":{"text":"one more time","kind":"song"}}]}}}
→ {"v":1,"body":{"watch":{"position":false}}}
← {"v":1,"body":"done"}
← {"v":1,"body":{"value":{"volume":80}}}
← {"v":1,"body":{"failed":{"no-account":"Deezer"}}}
```

`v` is `wire::VERSION`. A line of another version is refused before its body is read, so an older
or newer Newtty Tunes never misreads a command. Bump it on any change an older Newtty Tunes would misread.
The types of `body` are `commands::Request` and `wire::Reply`; they are the contract, so a field
is added, never renamed or removed, without a bump.

A line that does not start with `{` is the older hand-off of files and links, one per line, which
a file manager's launch still uses.

## Layout

| File | What it holds |
|---|---|
| `args.rs` | The clap command line, kept apart from the protocol types and turned into a `CommandType` |
| `commands.rs` | `CommandType`, and the `Request` sent over the socket |
| `wire.rs` | The envelope, `Reply`, the answer types and `Failure` |
| `run.rs` | Sending a request, printing the answer, exit codes |
| `item.rs` | Telling paths from links, and `file://` URIs |

Outside this crate:

- `crates/state/src/control.rs` carries a `Request` out against the app's state.
- `crates/newtty/src/single.rs` is the socket, `crates/newtty/src/console.rs` the Windows
  console, and `main.rs` calls `cli::parse` before anything else starts.

The crate knows nothing of GPUI or of the app's state, so it can be built and read on its own.

### Adding a command

1. Add the variant to its group in `commands.rs`, with a `///` naming the command it stands for.
2. Add the subcommand to `Sub` in `args.rs` and map it in `into_command`.
3. Carry it out in `state::Control`. Go through `Playback` for anything that plays, read the
   `shown_*` values, and answer only once the work is done.
4. If it answers with something new, add a `wire::Value` and print it in `run::show` and
   `run::json`.
5. List it in the table above.

## Backlog

- **Messages through Fluent.** Errors, table headers, statuses and `--help` are in English in
  the code for now. They move to `assets/i18n/en-US/main.ftl`, in the language the running
  Newtty Tunes uses or, for `--help` with none running, the system's.
