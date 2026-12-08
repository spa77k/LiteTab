# LiteTab

**English** | [日本語](README.ja.md)

LiteTab is a small Paper plugin that does two things: it shows a configurable tablist header and footer, and it gives players a group prefix/suffix with priority-based tablist sorting. It is meant as a lightweight alternative to larger tablist plugins.

## Features

- Tablist header and footer built with MiniMessage.
- Multiple header/footer frames that cycle as a simple animation, one frame per refresh.
- Group prefix, suffix, and name colour.
- Priority-based sorting through scoreboard teams; lower priority values appear higher in the tab list.
- Built-in placeholders for player, server, world, ping, TPS, and group values.
- Optional PlaceholderAPI support. Any PlaceholderAPI placeholder can be used in the configured strings.
- Accepts both MiniMessage and legacy colour codes (`&` and `§`, including `&#RRGGBB`).
- `/litetab reload` for changing the configuration without restarting the server.

## Why lightweight

- No NMS, packets, or reflection. Only the Paper API is used.
- No runtime dependencies beyond Paper. PlaceholderAPI is optional.
- Exactly one repeating sync task, and it does nothing while the server is empty.
- The last header, footer, and team values are cached per player, so the API is only called when something actually changes.
- Configuration is parsed once per load and legacy codes are converted up front.
- Header and footer are sent with `sendPlayerListHeaderAndFooter`; no scoreboard objectives or fake entries are needed for them.

## Requirements

- Server: Paper 1.21.4 or later
- Java: 21 or later
- Optional: PlaceholderAPI 2.11.6 or later

## Installation

1. Put `litetab-1.0.0.jar` into the server's `plugins/` directory.
2. Start or restart the server.
3. Edit `plugins/LiteTab/config.yml` if needed, then run `/litetab reload`.

## Commands

| Command | Description | Permission |
|---|---|---|
| `/litetab reload` | Reload `config.yml` and re-apply the tablist to everyone. Also works from the console. | `litetab.reload` |

## Permissions

| Permission | Description | Default |
|---|---|---|
| `litetab.reload` | Allows `/litetab reload` | OP |
| `litetab.group.<name>` | Places a player in the configured group `<name>` | Not declared |

`litetab.group.*` permissions are deliberately not declared in `plugin.yml`. Grant the concrete nodes you need with a permission plugin such as LuckPerms:

```text
lp group admin permission set litetab.group.admin true
```

A group is selected only when its node is **explicitly granted** to the player (`isPermissionSet` and `hasPermission` must both be true). This means server operators do not automatically match every group. Players with no matching group use the `default` group.

## Configuration (`plugins/LiteTab/config.yml`)

```yaml
# Refresh interval in ticks (20 = 1 second). Header/footer animation advances one frame per refresh.
update-interval-ticks: 20

header-footer:
  enabled: true
  # Each frame is a list of lines. With several frames, they cycle as an animation.
  header:
    - - "<gradient:#5ee7df:#b490ca><bold>LiteTab Server</bold></gradient>"
      - "<gray>Online: <white>%online%</white>/<white>%max%</white>"
    - - "<gradient:#b490ca:#5ee7df><bold>LiteTab Server</bold></gradient>"
      - "<gray>Online: <white>%online%</white>/<white>%max%</white>"
  footer:
    - - "<gray>Ping: <white>%ping%ms</white>  TPS: <white>%tps%</white>"

prefixes:
  enabled: true
  # A player belongs to the group with the lowest priority among the groups whose
  # permission litetab.group.<name> is explicitly granted. Fallback: default.
  # Lower priority = higher in the tab list.
  groups:
    admin:
      priority: 10
      prefix: "<red><bold>ADMIN</bold></red> "
      suffix: ""
      name-color: red
    default:
      priority: 1000
      prefix: "<gray>"
      suffix: ""
      name-color: gray
```

| Key | Default | Description |
|---|---|---|
| `update-interval-ticks` | `20` | How often LiteTab refreshes, in ticks (20 ticks = 1 second). Must be a whole number of at least 1; otherwise `20` is used with a warning. |
| `header-footer.enabled` | `true` | Send the header and footer. `false` turns off both without affecting prefixes. |
| `header-footer.header` | Two frames (see above) | Header frames. |
| `header-footer.footer` | One frame (see above) | Footer frames. |
| `prefixes.enabled` | `true` | Use groups for prefix, suffix, name colour and sorting. With `false`, LiteTab creates no scoreboard teams. |
| `prefixes.groups.<name>.priority` | `1000` | Sort order. Lower values appear higher in the tab list. |
| `prefixes.groups.<name>.prefix` | `""` | Text shown before the player name. |
| `prefixes.groups.<name>.suffix` | `""` | Text shown after the player name. |
| `prefixes.groups.<name>.name-color` | `white` | Colour of the player name. |

The defaults in the last four rows apply when a key is left out of a group.

### Header and footer

`header-footer.header` and `header-footer.footer` are lists of frames. Each frame is a list of lines, joined with newlines when sent. A plain string is also accepted as a one-line frame. With more than one frame, LiteTab advances one frame per refresh, so `update-interval-ticks` also controls the animation speed.

### Prefixes and sorting

Groups live under `prefixes.groups.<name>`:

- `priority`: lower values sort higher in the tab list. Values from 0 to 9999 are recommended because the team name pads the priority to four digits. If a player matches several groups with the same priority, the group whose name comes first alphabetically is used.
- `prefix` and `suffix`: MiniMessage or legacy-coded text shown before and after the player name in the tab list and above the player's head.
- `name-color`: a `NamedTextColor` name such as `red`, `gold`, `aqua`, or `gray`. Hex colours are not accepted here; an invalid value falls back to `white` with a warning at load.

The `default` group name is not case-sensitive. If no `default` group is configured, LiteTab uses an empty built-in default group with priority `1000`.

### Colours and text

All configured strings accept MiniMessage tags such as `<gradient:...>` and legacy codes:

- `&0`-`&9`, `&a`-`&f`: colours
- `&k`-`&o`: formatting
- `&r`: reset
- `&#RRGGBB`: hex colour
- `§` can be used instead of `&`

## Placeholders

Built-in placeholders are replaced before the text is parsed:

| Placeholder | Value |
|---|---|
| `%player%` | Player name |
| `%displayname%` | Display name as plain text |
| `%online%` | Number of online players |
| `%max%` | Maximum number of players |
| `%ping%` | Player ping in milliseconds |
| `%world%` | Player's current world name |
| `%tps%` | Server TPS[0], one decimal, capped at 20.0 |
| `%group%` | Resolved group name |

If PlaceholderAPI is installed and enabled, LiteTab runs `PlaceholderAPI.setPlaceholders(player, text)` after replacing its own placeholders. Legacy codes returned by PlaceholderAPI are converted as well.

## Limitations

- Prefix and suffix sorting uses the **main scoreboard**. If another plugin gives players their own scoreboard (for example a per-player sidebar plugin), those players may not see team prefixes or the custom sorting. Header and footer are sent directly to each player and generally keep working.
- Team names are built as `lt` + four-digit priority + `_` + player name. Priorities outside 0-9999 still work but may not sort as expected.
- Only `NamedTextColor` names are accepted for `name-color`; use MiniMessage hex colours inside `prefix` if you need a custom colour.

## Build from source

```bash
mvn -B clean verify
```

The plugin jar is written to `target/litetab-1.0.0.jar`. Unit tests run without a Minecraft server. Java 21 is required.

## License

MIT. See [LICENSE](LICENSE).
