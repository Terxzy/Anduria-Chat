package me.anduria.chat;

import me.anduria.chat.announcements.AnnouncementManager;
import me.anduria.chat.badwords.BadWordListener;
import me.anduria.chat.badwords.BadWordManager;
import me.anduria.chat.chat.ChatFormatter;
import me.anduria.chat.chat.ChatFormatManager;
import me.anduria.chat.chat.ChatListener;
import me.anduria.chat.chatgames.ChatGameManager;
import me.anduria.chat.chatgames.commands.ChatGameCommand;
import me.anduria.chat.chatgames.commands.ChatGameTabCompleter;
import me.anduria.chat.chatgames.listeners.ChatGameListener;
import me.anduria.chat.commands.CommandRegistrar;
import me.anduria.chat.commands.CustomCommandManager;
import me.anduria.chat.commands.ReloadCommand;
import me.anduria.chat.config.ConfigCreator;
import me.anduria.chat.config.ConfigManager;
import me.anduria.chat.messages.MessageManager;
import me.anduria.chat.utils.PlaceholderUtil;
import net.milkbowl.vault.chat.Chat;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Main class — Anduria-Chat.
 *
 * Listener priority order (AsyncChatEvent):
 *   LOW    — BadWordListener   (blocks bad words)
 *   NORMAL — ChatGameListener  (detects correct answers)
 *   HIGHEST— ChatListener      (formats chat, ignoreCancelled=true)
 */
public final class AnduriaChat extends JavaPlugin {

    private static AnduriaChat instance;

    // Config
    private ConfigManager            configManager;
    private MessageManager           messageManager;

    // Chat
    private ChatFormatManager        chatFormatManager;
    private ChatFormatter            chatFormatter;

    // Commands
    private CommandRegistrar         commandRegistrar;
    private CustomCommandManager     customCommandManager;

    // Systems
    private AnnouncementManager      announcementManager;
    private BadWordManager           badWordManager;
    private ChatGameManager          chatGameManager;

    // Integrations
    private Chat vaultChat;

    // =========================================================================
    // Lifecycle
    // =========================================================================

    @Override
    public void onEnable() {
        instance = this;

        new ConfigCreator(this).createDefaults();

        configManager = new ConfigManager(this);
        configManager.loadAll();

        setupVault();
        PlaceholderUtil.setup(this);

        messageManager    = new MessageManager(this);
        chatFormatManager = new ChatFormatManager(this);
        chatFormatter     = new ChatFormatter(this);

        commandRegistrar     = new CommandRegistrar(this);
        customCommandManager = new CustomCommandManager(this);

        badWordManager  = new BadWordManager(this);
        chatGameManager = new ChatGameManager(this);

        announcementManager = new AnnouncementManager(this);

        registerStaticCommands();

        var pm = getServer().getPluginManager();
        pm.registerEvents(new BadWordListener(this),  this);  // LOW    — bad words
        pm.registerEvents(new ChatGameListener(this), this);  // NORMAL — game answers
        pm.registerEvents(new ChatListener(this),     this);  // HIGHEST — format

        customCommandManager.loadAndRegister();
        announcementManager.startAll();

        getLogger().info("Anduria-Chat enabled.");
    }

    @Override
    public void onDisable() {
        if (announcementManager  != null) announcementManager.stopAll();
        if (chatGameManager      != null) chatGameManager.stopAll();
        if (customCommandManager != null) customCommandManager.unregisterAll();
        getLogger().info("Anduria-Chat disabled.");
    }

    // =========================================================================
    // Reload
    // =========================================================================

    public void reload() {
        announcementManager.stopAll();
        chatGameManager.stopAll();
        customCommandManager.unregisterAll();

        configManager.loadAll();

        messageManager.reload();
        chatFormatManager.reload();
        badWordManager.reload();
        chatGameManager.reload();

        customCommandManager.loadAndRegister();
        announcementManager.startAll();

        getLogger().info("Anduria-Chat reloaded.");
    }

    // =========================================================================
    // Helpers
    // =========================================================================

    private void registerStaticCommands() {
        ReloadCommand reloadCmd = new ReloadCommand(this);
        bind("anduriachat", reloadCmd, reloadCmd);
        bind("chatgame", new ChatGameCommand(this), new ChatGameTabCompleter(this));
    }

    private void bind(String name, CommandExecutor exec, TabCompleter tab) {
        PluginCommand cmd = getCommand(name);
        if (cmd == null) { getLogger().severe("Command not found in plugin.yml: " + name); return; }
        cmd.setExecutor(exec);
        cmd.setTabCompleter(tab);
    }

    private void setupVault() {
        if (!getServer().getPluginManager().isPluginEnabled("Vault")) {
            getLogger().info("[Integration] Vault not found.");
            return;
        }
        RegisteredServiceProvider<Chat> rsp =
                getServer().getServicesManager().getRegistration(Chat.class);
        if (rsp != null) {
            vaultChat = rsp.getProvider();
            getLogger().info("[Integration] Vault Chat enabled.");
        } else {
            getLogger().warning("[Integration] Vault found but no Chat provider.");
        }
    }

    // =========================================================================
    // Getters
    // =========================================================================

    public static AnduriaChat getInstance()           { return instance; }

    public ConfigManager        getConfigManager()        { return configManager; }
    public MessageManager       getMessageManager()       { return messageManager; }
    public ChatFormatManager    getChatFormatManager()    { return chatFormatManager; }
    public ChatFormatter        getChatFormatter()        { return chatFormatter; }
    public CommandRegistrar     getCommandRegistrar()     { return commandRegistrar; }
    public CustomCommandManager getCustomCommandManager() { return customCommandManager; }
    public AnnouncementManager  getAnnouncementManager()  { return announcementManager; }
    public BadWordManager       getBadWordManager()       { return badWordManager; }
    public ChatGameManager      getChatGameManager()      { return chatGameManager; }

    /** Null when Vault or a Chat service provider is absent. */
    public Chat getVaultChat() { return vaultChat; }
}
