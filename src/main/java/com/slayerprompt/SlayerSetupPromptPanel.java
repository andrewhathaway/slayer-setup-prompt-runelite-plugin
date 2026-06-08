package com.slayerprompt;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import net.runelite.client.ui.PluginPanel;

class SlayerSetupPromptPanel extends PluginPanel
{
    private static final String[] COMMON_TASKS = {
        "",
        "Aberrant spectres",
        "Abyssal demons",
        "Adamant dragons",
        "Ankou",
        "Aviansies",
        "Basilisks",
        "Black demons",
        "Black dragons",
        "Bloodvelds",
        "Blue dragons",
        "Dagannoth",
        "Dust devils",
        "Elves",
        "Fire giants",
        "Gargoyles",
        "Greater demons",
        "Hellhounds",
        "Kalphites",
        "Kurask",
        "Lizardmen",
        "Mithril dragons",
        "Nechryael",
        "Smoke devils",
        "Suqah",
        "Trolls",
        "TzHaar",
        "Vampyres",
        "Wyrms",
        "Wyverns"
    };

    private final JComboBox<String> taskSelector = new JComboBox<>(COMMON_TASKS);
    private final JTextArea promptArea = new JTextArea();

    SlayerSetupPromptPanel(SlayerSetupPromptPlugin plugin, String initialTask)
    {
        super(false);
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        taskSelector.setEditable(true);
        taskSelector.setSelectedItem(initialTask == null ? "" : initialTask);
        taskSelector.addActionListener(event -> plugin.refreshPrompt());

        JButton refreshButton = new JButton("Refresh prompt");
        refreshButton.addActionListener(event -> plugin.refreshPrompt());

        JButton copyButton = new JButton("Copy prompt");
        copyButton.addActionListener(event -> copyPrompt());

        JPanel controls = new JPanel(new BorderLayout(0, 6));
        controls.add(new JLabel("Slayer task", SwingConstants.LEFT), BorderLayout.NORTH);
        controls.add(taskSelector, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new BorderLayout(6, 0));
        buttons.add(refreshButton, BorderLayout.CENTER);
        buttons.add(copyButton, BorderLayout.EAST);
        controls.add(buttons, BorderLayout.SOUTH);

        promptArea.setEditable(false);
        promptArea.setLineWrap(true);
        promptArea.setWrapStyleWord(true);
        promptArea.setTabSize(2);
        promptArea.setText("Open your bank, select a task, then refresh or copy the prompt.");

        JScrollPane promptScroll = new JScrollPane(promptArea);
        promptScroll.setPreferredSize(new Dimension(PANEL_WIDTH - 20, 420));

        add(controls, BorderLayout.NORTH);
        add(promptScroll, BorderLayout.CENTER);
    }

    String getSelectedTask()
    {
        Object selectedItem = taskSelector.getEditor().getItem();
        return selectedItem == null ? "" : selectedItem.toString();
    }

    void setSelectedTask(String task)
    {
        taskSelector.setSelectedItem(task);
    }

    void setPrompt(String prompt)
    {
        promptArea.setText(prompt);
        promptArea.setCaretPosition(0);
    }

    private void copyPrompt()
    {
        Toolkit.getDefaultToolkit()
            .getSystemClipboard()
            .setContents(new StringSelection(promptArea.getText()), null);
    }
}
