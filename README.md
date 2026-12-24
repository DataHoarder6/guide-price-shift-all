# Guide Price Shift Add All

Adds the full stack of an item to your Guide Prices list with a single Shift-click.

## Usage

Open Guide Prices, hold Shift, and left-click an item in your inventory. The plugin
promotes the existing **Add-All** menu option for that item, so the click adds the
item's full stack.

Normal clicks, right-click menus, and removing items from the list are unchanged.
It also works when OSRS Shift-click-to-drop is enabled, because Add-All is promoted
above Drop instead.

The plugin has no configuration. It only reorders existing menu entries and changes
the promoted entry's menu action; it never sends a new server action.

## Building

Requires JDK 11.

```sh
./gradlew test
./gradlew build
./gradlew run
```

`./gradlew run` launches the RuneLite development client with the plugin loaded.
