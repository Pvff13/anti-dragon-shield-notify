# Anti-dragon Shield Notify

Shows an anti-dragon shield icon in the bottom-left of the game screen while a dragon is on screen and you aren't wearing a shield that blocks dragonfire. Optionally colours the whole screen too, flashing or solid.

## What counts as a dragon

Any NPC with an **Attack** option whose name contains "dragon" or one of the **Extra NPC names**, minus the **Excluded NPC names**. With the defaults this covers every chromatic, metal and brutal dragon, the King Black Dragon, lava/frost/revenant/rune/adamant dragons, Vorkath (once awake), Elvarg, Galvek and all wyverns. Baby dragons, dragonkin, implings and pets don't count.

A dragon counts as on screen when its model overlaps the game view.

## What counts as protected

Anti-dragon shield (including the Nightmare Zone one), dragonfire shield, dragonfire ward and ancient wyvern shield, charged or uncharged. Optionally, an active super antifire potion hides the alert as well.

## Settings

| Setting | Default | |
|---|---|---|
| Scale | 2.0 | Size of the icon |
| Hide with super antifire | off | No alert while a super antifire is active |
| Extra NPC names | Vorkath, Elvarg, Galvek, Wyvern | Name parts that also count as dragons |
| Excluded NPC names | Baby, Dragonkin, impling | Name parts that never count |
| Screen alert | off | Colour the whole screen as well as showing the icon |
| Alert style | Flash | Flash on and off, or solid colour |
| Flash speed | Normal | Slow / Normal / Fast |
| Alert colour | translucent red | Colour and transparency of the screen alert |

## Credits

Based on [Protect Item Notify](https://github.com/cubeee/protect-item-notify) by Mathew Chapman and cubeee (BSD 2-Clause). The screen alert follows the style of [Protect Item Alarm](https://github.com/adamstz/protect-item-alarm).
