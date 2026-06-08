package com.slayerprompt;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class SlayerSetupPromptPluginTest
{
    @Test
    public void configGroupIsStable()
    {
        assertEquals("slayersetupprompt", SlayerSetupPromptConfig.GROUP);
    }

    public static void main(String[] args) throws Exception
    {
        ExternalPluginManager.loadBuiltin(SlayerSetupPromptPlugin.class);
        RuneLite.main(args);
    }
}
