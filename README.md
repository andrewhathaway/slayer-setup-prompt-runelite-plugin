# Slayer Setup Prompt

Slayer Setup Prompt is a RuneLite external plugin that builds a copyable AI prompt when you open your bank. The first version does not make recommendations inside RuneLite. It gathers the useful account state and formats it so you can paste it into an AI agent for a direct ironman slayer setup recommendation.

## Privacy

This plugin is local-only. It does not make network requests, upload account data, or send prompts to any external service.

The generated prompt may include sensitive account information such as bank contents, inventory, worn equipment, stats, quest completion, player name, and selected slayer task. That information is only placed on your system clipboard when you click **Copy prompt**. Review the prompt before pasting it into any external AI tool or website.

## What it captures

- Selected slayer task, with a best-effort default from recent slayer task chat messages.
- Current stats.
- Current inventory.
- Currently worn equipment.
- Complete bank item container after the bank is opened.
- Completed quests.
- A prompt asking for monster variant, combat style, worn gear, inventory, prayers, location, and short notes.

RuneLite does not expose every possible slayer-task source as a stable public API, so task detection is best effort. If the task is wrong or blank, select or type the task in the plugin panel before copying the prompt.

## Run

Prerequisites:

- Java 11.
- Gradle, or an IDE that can import and run Gradle projects.

From this directory:

```sh
gradle run
```

RuneLite will launch in developer mode with this plugin loaded. Log in, open your bank, open the "Slayer Setup Prompt" sidebar panel, select the current task if needed, then click **Copy prompt**.

On macOS with newer JDKs, the Gradle `run` task includes the `--add-exports` JVM flags RuneLite needs for Apple's fullscreen integration classes.

## Use with Jagex Launcher

The Jagex Launcher starts your normal RuneLite install, not this Gradle dev process. To use this local plugin with the Jagex Launcher, side-load the plugin jar and configure RuneLite to start in developer mode.

Build and install the side-loaded jar:

```sh
gradle installSideloaded
```

This copies the plugin to:

```text
~/.runelite/sideloaded-plugins/slayer-setup-prompt.jar
```

Configure the RuneLite launcher once:

```sh
/Applications/RuneLite.app/Contents/MacOS/RuneLite --configure
```

Set the client/program arguments to:

```text
--developer-mode --debug
```

Set the JVM arguments to:

```text
-ea --add-exports=java.desktop/com.apple.eawt=ALL-UNNAMED --add-exports=java.desktop/com.apple.eawt.event=ALL-UNNAMED --add-opens=java.base/java.lang.reflect=ALL-UNNAMED
```

Save the configuration, then open RuneLite from the Jagex Launcher. RuneLite should load side-loaded plugins from `~/.runelite/sideloaded-plugins` when developer mode is enabled.

After making code changes, rerun:

```sh
gradle installSideloaded
```

Then fully quit and relaunch RuneLite from the Jagex Launcher.

## Develop

Main files:

- `src/main/java/com/slayerprompt/SlayerSetupPromptPlugin.java` handles RuneLite lifecycle, bank-open refresh, basic slayer task chat parsing, and sidebar registration.
- `src/main/java/com/slayerprompt/SlayerSetupPromptPanel.java` contains the task selector, refresh button, prompt text area, and copy button.
- `src/main/java/com/slayerprompt/SlayerSetupPromptSnapshotBuilder.java` gathers stats, inventory, equipment, bank, completed quests, and formats the prompt.
- `runelite-plugin.properties` contains Plugin Hub metadata.

The project uses `latest.release` for RuneLite, matching the current external plugin template guidance.

## Test

Compile and run unit tests:

```sh
gradle test
```

Launch RuneLite for manual testing:

```sh
gradle run
```

Manual test checklist:

1. RuneLite launches in developer mode.
2. The "Slayer Setup Prompt" sidebar button appears.
3. Opening the bank refreshes the prompt.
4. The bank section includes bank item names and quantities.
5. The inventory and equipment sections match the account.
6. Selecting or typing a slayer task updates the copied prompt.
7. **Copy prompt** places the full prompt on the system clipboard.
