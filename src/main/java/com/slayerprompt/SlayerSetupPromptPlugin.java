package com.slayerprompt;

import com.google.inject.Provides;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import net.runelite.api.ChatMessageType;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.WidgetLoaded;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;

@PluginDescriptor(
    name = "Slayer Setup Prompt",
    description = "Builds a copyable AI prompt for ironman slayer setup planning",
    tags = {"slayer", "ironman", "bank", "gear", "prompt"}
)
public class SlayerSetupPromptPlugin extends Plugin
{
    private static final Pattern ASSIGNED_PATTERN = Pattern.compile(
        "(?i)(?:you(?:'|\\u2019)re assigned to kill|your new task is to kill|assigned to kill)\\s+(.+?)(?:\\.|$)"
    );

    private static final Pattern REMAINING_PATTERN = Pattern.compile(
        "(?i)(?:you(?:'|\\u2019)re still hunting|you still need to kill)\\s+(?:\\d+\\s+)?(.+?)(?:\\.|$)"
    );

    @Inject
    private ClientToolbar clientToolbar;

    @Inject
    private ClientThread clientThread;

    @Inject
    private ConfigManager configManager;

    @Inject
    private SlayerSetupPromptConfig config;

    @Inject
    private SlayerSetupPromptSnapshotBuilder snapshotBuilder;

    private SlayerSetupPromptPanel panel;
    private NavigationButton navButton;

    @Override
    protected void startUp()
    {
        panel = new SlayerSetupPromptPanel(this, config.lastTask());
        navButton = NavigationButton.builder()
            .tooltip("Slayer Setup Prompt")
            .icon(createIcon())
            .priority(5)
            .panel(panel)
            .build();

        clientToolbar.addNavigation(navButton);
        refreshPrompt();
    }

    @Override
    protected void shutDown()
    {
        clientToolbar.removeNavigation(navButton);
        panel = null;
        navButton = null;
    }

    void refreshPrompt()
    {
        if (panel == null)
        {
            return;
        }

        String task = getSelectedTaskThreadSafe().trim();
        clientThread.invokeLater(() ->
        {
            String prompt = snapshotBuilder.buildPrompt(task);
            SwingUtilities.invokeLater(() ->
            {
                if (panel != null)
                {
                    panel.setPrompt(prompt);
                }
            });
            saveTask(task);
        });
    }

    void updateTask(String task)
    {
        if (panel == null || task == null || task.trim().isEmpty())
        {
            return;
        }

        String cleanedTask = cleanTask(task);
        clientThread.invokeLater(() ->
        {
            String prompt = snapshotBuilder.buildPrompt(cleanedTask);
            SwingUtilities.invokeLater(() ->
            {
                if (panel != null)
                {
                    panel.setSelectedTask(cleanedTask);
                    panel.setPrompt(prompt);
                }
            });
            saveTask(cleanedTask);
        });
    }

    @Subscribe
    public void onWidgetLoaded(WidgetLoaded widgetLoaded)
    {
        if (widgetLoaded.getGroupId() == InterfaceID.BANKMAIN)
        {
            refreshPrompt();
        }
    }

    @Subscribe
    public void onChatMessage(ChatMessage chatMessage)
    {
        ChatMessageType type = chatMessage.getType();
        if (type != ChatMessageType.GAMEMESSAGE && type != ChatMessageType.SPAM)
        {
            return;
        }

        String message = chatMessage.getMessage().replaceAll("<[^>]+>", "");
        String detectedTask = findTaskInMessage(message);
        if (!detectedTask.isEmpty())
        {
            updateTask(detectedTask);
        }
    }

    @Provides
    SlayerSetupPromptConfig provideConfig(ConfigManager configManager)
    {
        return configManager.getConfig(SlayerSetupPromptConfig.class);
    }

    private String findTaskInMessage(String message)
    {
        Matcher assignedMatcher = ASSIGNED_PATTERN.matcher(message);
        if (assignedMatcher.find())
        {
            return assignedMatcher.group(1);
        }

        Matcher remainingMatcher = REMAINING_PATTERN.matcher(message);
        if (remainingMatcher.find())
        {
            return remainingMatcher.group(1);
        }

        return "";
    }

    private void saveTask(String task)
    {
        configManager.setConfiguration(SlayerSetupPromptConfig.GROUP, "lastTask", task);
    }

    private String getSelectedTaskThreadSafe()
    {
        if (panel == null)
        {
            return "";
        }

        if (SwingUtilities.isEventDispatchThread())
        {
            return panel.getSelectedTask();
        }

        final String[] selectedTask = {""};
        try
        {
            SwingUtilities.invokeAndWait(() ->
            {
                if (panel != null)
                {
                    selectedTask[0] = panel.getSelectedTask();
                }
            });
        }
        catch (Exception exception)
        {
            return "";
        }

        return selectedTask[0];
    }

    private String cleanTask(String task)
    {
        return task.replaceAll("\\s+", " ").trim();
    }

    private BufferedImage createIcon()
    {
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(36, 84, 143));
        graphics.fillRoundRect(1, 1, 14, 14, 4, 4);
        graphics.setColor(new Color(235, 235, 235));
        graphics.drawLine(5, 4, 11, 4);
        graphics.drawLine(5, 7, 11, 7);
        graphics.drawLine(5, 10, 9, 10);
        graphics.dispose();
        return image;
    }
}
