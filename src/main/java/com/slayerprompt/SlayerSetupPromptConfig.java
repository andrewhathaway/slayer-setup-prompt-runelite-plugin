package com.slayerprompt;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup(SlayerSetupPromptConfig.GROUP)
public interface SlayerSetupPromptConfig extends Config
{
    String GROUP = "slayersetupprompt";

    @ConfigItem(
        keyName = "lastTask",
        name = "Last slayer task",
        description = "Task used to pre-fill the prompt panel when RuneLite cannot detect the current task."
    )
    default String lastTask()
    {
        return "";
    }
}
