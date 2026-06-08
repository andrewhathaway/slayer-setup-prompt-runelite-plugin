package com.slayerprompt;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.InventoryID;
import net.runelite.api.Item;
import net.runelite.api.ItemComposition;
import net.runelite.api.ItemContainer;
import net.runelite.api.Quest;
import net.runelite.api.QuestState;
import net.runelite.api.Skill;
import net.runelite.client.game.ItemManager;

@Singleton
class SlayerSetupPromptSnapshotBuilder
{
    @Inject
    private Client client;

    @Inject
    private ItemManager itemManager;

    String buildPrompt(String task)
    {
        StringBuilder prompt = new StringBuilder(24_000);
        prompt.append("You are an expert Old School RuneScape ironman slayer setup planner.\n");
        prompt.append("Use only the account state below. Give simple, direct instructions.\n\n");
        prompt.append("Goal:\n");
        prompt.append("- Pick the best monster variant/location for this slayer task.\n");
        prompt.append("- Choose worn equipment and inventory from my owned items only.\n");
        prompt.append("- Choose combat style/spell/ammunition and prayers.\n");
        prompt.append("- Prefer ironman-friendly supplies and sustainable choices.\n");
        prompt.append("- If a monster is weak to a specific style or element, use that weakness when my gear/runes support it.\n");
        prompt.append("- Mention any missing unlocks/items that would change the recommendation.\n\n");

        prompt.append("Requested output format:\n");
        prompt.append("1. Task and target variant\n");
        prompt.append("2. Combat style and prayers\n");
        prompt.append("3. Worn equipment\n");
        prompt.append("4. Inventory\n");
        prompt.append("5. Location and method\n");
        prompt.append("6. Short notes\n\n");

        prompt.append("Account context:\n");
        prompt.append("- Account type: Ironman\n");
        prompt.append("- Slayer task: ").append(blankFallback(task, "Unknown / manually select it")).append('\n');
        prompt.append("- Snapshot time: ").append(Instant.now()).append('\n');
        prompt.append("- Player: ").append(blankFallback(client.getLocalPlayer() == null ? "" : client.getLocalPlayer().getName(), "Unknown")).append("\n\n");

        prompt.append("Stats:\n");
        prompt.append(formatStats()).append("\n\n");

        prompt.append("Currently worn equipment:\n");
        prompt.append(formatEquipment()).append("\n\n");

        prompt.append("Current inventory:\n");
        prompt.append(formatContainer(InventoryID.INVENTORY, false, Integer.MAX_VALUE)).append("\n\n");

        prompt.append("Bank contents:\n");
        prompt.append(formatContainer(InventoryID.BANK, true, Integer.MAX_VALUE)).append("\n\n");

        prompt.append("Completed quests:\n");
        prompt.append(formatCompletedQuests()).append('\n');

        return prompt.toString();
    }

    private String formatStats()
    {
        return Arrays.stream(Skill.values())
            .filter(skill -> skill != Skill.OVERALL)
            .map(skill -> "- " + humanize(skill.name()) + ": " + client.getRealSkillLevel(skill)
                + " base, " + client.getBoostedSkillLevel(skill) + " current")
            .collect(Collectors.joining("\n"));
    }

    private String formatEquipment()
    {
        ItemContainer equipment = client.getItemContainer(InventoryID.EQUIPMENT);
        if (equipment == null)
        {
            return "- Equipment container unavailable.";
        }

        Map<EquipmentInventorySlot, String> slots = new EnumMap<>(EquipmentInventorySlot.class);
        Item[] items = equipment.getItems();
        for (EquipmentInventorySlot slot : EquipmentInventorySlot.values())
        {
            int slotIndex = slot.getSlotIdx();
            if (slotIndex < 0 || slotIndex >= items.length)
            {
                continue;
            }

            Item item = items[slotIndex];
            if (item == null || item.getId() <= 0)
            {
                slots.put(slot, "empty");
                continue;
            }

            slots.put(slot, formatItem(item));
        }

        return slots.entrySet().stream()
            .sorted(Comparator.comparingInt(entry -> entry.getKey().getSlotIdx()))
            .map(entry -> "- " + humanize(entry.getKey().name()) + ": " + entry.getValue())
            .collect(Collectors.joining("\n"));
    }

    private String formatContainer(InventoryID inventoryId, boolean combineStacks, int maxLines)
    {
        ItemContainer container = client.getItemContainer(inventoryId);
        if (container == null)
        {
            return "- " + humanize(inventoryId.name()) + " unavailable. Open the bank and refresh if this should be populated.";
        }

        if (combineStacks)
        {
            Map<String, Long> quantities = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
            for (Item item : container.getItems())
            {
                if (item == null || item.getId() <= 0)
                {
                    continue;
                }

                String name = getItemName(item.getId());
                quantities.merge(name, (long) item.getQuantity(), Long::sum);
            }

            if (quantities.isEmpty())
            {
                return "- Empty or unavailable.";
            }

            List<String> lines = quantities.entrySet().stream()
                .map(entry -> "- " + entry.getKey() + " x" + entry.getValue())
                .limit(maxLines)
                .collect(Collectors.toList());

            int omitted = quantities.size() - lines.size();
            if (omitted > 0)
            {
                lines.add("- ... omitted " + omitted + " additional bank item lines to keep the prompt manageable.");
            }

            return String.join("\n", lines);
        }

        List<String> lines = new ArrayList<>();
        Item[] items = container.getItems();
        for (int i = 0; i < items.length; i++)
        {
            Item item = items[i];
            if (item == null || item.getId() <= 0)
            {
                continue;
            }

            lines.add("- Slot " + (i + 1) + ": " + formatItem(item));
        }

        return lines.isEmpty() ? "- Empty." : String.join("\n", lines);
    }

    private String formatCompletedQuests()
    {
        List<String> completed = new ArrayList<>();
        for (Quest quest : Quest.values())
        {
            try
            {
                if (quest.getState(client) == QuestState.FINISHED)
                {
                    completed.add(quest.getName());
                }
            }
            catch (RuntimeException ignored)
            {
                // Some quest state checks can depend on varbits that are unavailable during login transitions.
            }
        }

        completed.sort(String.CASE_INSENSITIVE_ORDER);
        return completed.isEmpty()
            ? "- No completed quests detected, or quest state is unavailable."
            : completed.stream().map(quest -> "- " + quest).collect(Collectors.joining("\n"));
    }

    private String formatItem(Item item)
    {
        return getItemName(item.getId()) + " x" + item.getQuantity();
    }

    private String getItemName(int itemId)
    {
        ItemComposition composition = itemManager.getItemComposition(itemId);
        String name = composition == null ? "" : composition.getName();
        if (name == null || name.trim().isEmpty() || "null".equalsIgnoreCase(name))
        {
            return "Item " + itemId;
        }

        return name;
    }

    private String humanize(String value)
    {
        String lower = value.toLowerCase().replace('_', ' ');
        StringBuilder builder = new StringBuilder(lower.length());
        boolean capitalizeNext = true;
        for (char character : lower.toCharArray())
        {
            if (Character.isWhitespace(character))
            {
                capitalizeNext = true;
                builder.append(character);
            }
            else if (capitalizeNext)
            {
                builder.append(Character.toUpperCase(character));
                capitalizeNext = false;
            }
            else
            {
                builder.append(character);
            }
        }

        return builder.toString();
    }

    private String blankFallback(String value, String fallback)
    {
        return value == null || value.trim().isEmpty() ? fallback : value.trim();
    }
}
