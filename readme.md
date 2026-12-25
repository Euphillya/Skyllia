<div align="center">

<img src="https://cdn.modrinth.com/data/fGbtispn/d3a18500b1a981a2207407035798e918437d0f94_96.webp" width="96" alt="">

# Skyllia

**The first Skyblock plugin built for Folia**

[![Release](https://img.shields.io/modrinth/v/skyllia?label=release&color=4a90c8)](https://modrinth.com/plugin/skyllia)
[![Folia and Paper](https://img.shields.io/badge/Folia%20%7C%20Paper-1.20.6+-e08a2e)](https://papermc.io/software/folia)
[![Java](https://img.shields.io/badge/Java-21+-e08a2e)](https://adoptium.net/)
[![Servers](https://img.shields.io/endpoint?url=https%3A%2F%2Ffaststats.dev%2Fapi%2Fshields%2Fskyllia%3Fmetric%3Dservers&style=flat)](https://faststats.dev/project/skyllia)
[![Downloads](https://img.shields.io/endpoint?url=https%3A%2F%2Ffaststats.dev%2Fapi%2Fshields%2Fskyllia%3Fmetric%3Ddownloads&style=flat)](https://faststats.dev/project/skyllia)
[![License](https://img.shields.io/badge/license-MIT-5a9e4b)](LICENSE)

[Documentation](https://skyllia.euphyllia.moe) | [Modrinth](https://modrinth.com/plugin/skyllia) | [Releases](https://github.com/Euphillya/Skyllia/releases) | [Discord](https://discord.gg/uUJQEB7XNN)

</div>

Skyllia gives every player or team their own island, on Folia and on Paper. Islands are created through a queue, stored in SQLite, MariaDB or PostgreSQL, and saved without blocking the server. Everything beyond the core (bank, challenges, ore generator and more) is an optional addon.

## Features

| Area | What you get |
|---|---|
| Islands | Your own schematics through WorldEdit, FAWE or the built-in system, a configurable distance between islands, warps, custom names, per-island biomes and game rules |
| Worlds | Overworld, Nether and End, each configurable, with portals between them |
| Members | Six roles with more than 50 permissions, invitations that expire, temporary trust and island bans. Addons can add their own permissions |
| Storage | SQLite out of the box, MariaDB or PostgreSQL for bigger servers, with a HikariCP connection pool |
| Developers | An API for islands, permissions, flags and your own subcommands |

### Roles

```mermaid
flowchart LR
    Visitor -->|"/is invite"| Member
    Member -->|"/is promote"| Moderator
    Moderator -->|"/is promote"| CoOwner["Co-owner"]
    CoOwner -->|"/is transfer"| Owner
    Visitor -.->|"/is ban"| Banned
```

`/is trust <player>` lets a guest build like a member until you remove them or the server restarts. What each role may do is set in `config/permissions-v2.toml` and, per island, with `/is permission`.

## Installation

1. Download Skyllia from [Modrinth](https://modrinth.com/plugin/skyllia) or the [releases](https://github.com/Euphillya/Skyllia/releases) and put the jar in `plugins/`.
2. Start the server once, then edit the files in `plugins/Skyllia/config/`.
3. Restart. Players can now run `/is create`.

| Requirement | Version |
|---|---|
| Server | Folia or Paper 1.20.6 and newer, up to 26.4.1 |
| Java | 21 |
| RAM | 4 GB minimum, 8 GB or more recommended |
| Database | None needed. MariaDB 10.5+ or PostgreSQL 12+ for large servers, PostgreSQL preferred |

> [!NOTE]
> SQLite is fine for development and small servers with fewer than 100 active islands. Switch to MariaDB or PostgreSQL before you grow past that.

The two files most servers touch first:

```toml
# config.toml
[settings.island]
region-distance = 10  # 5120 blocks between islands, 1 region = 512x512
max-islands = 500_000

# database.toml
[sqlite]
enabled = true
```

## Commands

`/is` also works as `/skyllia` and `/ob`, `/isadmin` as `/skylliadmin`.

| Player command | What it does |
|---|---|
| `/is create [type]` | Create an island |
| `/is home` | Teleport to your island |
| `/is invite add <player>` | Invite a player |
| `/is visit <player>` | Visit another island |
| `/is setwarp <name>` | Add a warp to your island |
| `/is biome <biome>` | Change the biome |
| `/is flag list` | Show the game rules of your island |
| `/is expel <player>` | Send a visitor away |
| `/is delete confirm` | Delete your island |

| Admin command | What it does |
|---|---|
| `/isadmin reload` | Reload the config files |
| `/isadmin setsize <player> <size> confirm` | Change the size of an island |
| `/isadmin setmaxmembers <player> <number> confirm` | Change how many members an island can have |
| `/isadmin transfer <old owner> <new owner> confirm` | Give an island to another player |
| `/isadmin info <player>` | Show details about an island |

## Official addons

All of them are free and attached to every [release](https://github.com/Euphillya/Skyllia/releases).

| Addon | What it adds |
|---|---|
| SkylliaBank | Shared island bank with a transaction history, needs [Vault](https://www.spigotmc.org/resources/vault.34315/) |
| SkylliaChallenge | Challenges with rewards, repeatable after a day, a week or any other cooldown |
| SkylliaOre | Configurable ore generator |
| SkylliaIslandValue | Island value and level based on the blocks on it (beta) |
| SkylliaChest | One chest shared by the whole island (beta) |
| SkylliaChat | Island chat |
| SkylliaInsights | Block and entity limits per island through [Insights](https://modrinth.com/plugin/insights) |
| SkylliaAcidRain | Water and rain hurt |
| SkylliaBackup | ZIP backups of single islands, with rotation and optional upload |

Works with [WorldEdit](https://modrinth.com/plugin/worldedit) (recommended) or [FastAsyncWorldEdit](https://modrinth.com/plugin/fastasyncworldedit), [PlaceholderAPI](https://modrinth.com/plugin/placeholderapi), [LuckPerms](https://modrinth.com/plugin/luckperms), [QuickShop-Hikari](https://modrinth.com/plugin/quickshop-hikari), EssentialsX and CMI.

## For developers

Replace `VERSION` with the newest build in the [repository](https://repo.euphyllia.moe/repository/maven-public/fr/euphyllia/skyllia/api/maven-metadata.xml), for example `3.0-173`.

```kotlin
repositories {
    maven("https://repo.euphyllia.moe/repository/maven-public/")
}

dependencies {
    compileOnly("fr.euphyllia.skyllia:api:VERSION")
}
```

<details>
<summary>Maven</summary>

```xml
<repository>
    <id>euphyllia-repo</id>
    <url>https://repo.euphyllia.moe/repository/maven-public/</url>
</repository>

<dependency>
    <groupId>fr.euphyllia.skyllia</groupId>
    <artifactId>api</artifactId>
    <version>VERSION</version>
    <scope>provided</scope>
</dependency>
```

</details>

```java
import fr.euphyllia.skyllia.api.SkylliaAPI;
import fr.euphyllia.skyllia.api.skyblock.Island;

public class MyPlugin extends JavaPlugin implements Listener {

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        Island island = SkylliaAPI.getIslandByPlayerId(player.getUniqueId());
        if (island != null) {
            player.sendMessage("Your island: " + island.getId());
        }
    }
}
```

The [addons](addons) in this repository are full examples.

## Servers and players

[![Servers and players](https://faststats.dev/embed/default:6978bcc2-1574-41ea-b5ae-242398b401c7:servers-and-players?w=800&h=300)](https://faststats.dev/project/skyllia/skyllia-plugin)

## Contributing

Report bugs in the [issues](https://github.com/Euphillya/Skyllia/issues), share ideas on [Discord](https://discord.gg/uUJQEB7XNN), and read [CONTRIBUTING.md](CONTRIBUTING.md) before a pull request. Community addons are welcome too.

<div align="center">
<sub>MIT, see <a href="LICENSE">LICENSE</a></sub>
</div>
