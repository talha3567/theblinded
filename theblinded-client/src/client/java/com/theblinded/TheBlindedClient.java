package com.theblinded;

import com.theblinded.config.GuiConfig;
import com.theblinded.config.JsonConfig;
import com.theblinded.config.LayoutManager;
import com.theblinded.config.ProfileManager;
import com.theblinded.config.UserPaths;
import com.theblinded.event.KeyEventListener;
import com.theblinded.gui.ClickGui;
import com.theblinded.gui.HudRenderer;
import com.theblinded.friends.FriendManager;
import com.theblinded.friends.FriendsConfig;
import com.theblinded.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;

public class TheBlindedClient implements ClientModInitializer {

    public static final String MOD_ID = "theblinded";
    public static final String NAME = "TheBlinded Client";
    public static final String VERSION = "1.0.0";
    public static final Logger LOGGER = LoggerFactory.getLogger(NAME);

    public static TheBlindedClient INSTANCE;
    public static MinecraftClient mc;

    private ModuleManager moduleManager;
    private ClickGui clickGui;
    private FriendManager friendManager;
    private GuiConfig guiConfig;
    private ProfileManager profileManager;
    private LayoutManager layoutManager;

    @Override
    public void onInitializeClient() {
        INSTANCE = this;
        mc = MinecraftClient.getInstance();

        LOGGER.info("Initializing {} v{}", NAME, VERSION);

        guiConfig = loadGuiConfig();
        friendManager = new FriendManager(FriendManager.defaultFile(mc));
        profileManager = new ProfileManager(ProfileManager.defaultProfilesDir(mc));
        layoutManager = new LayoutManager(UserPaths.layoutPath(mc));

        moduleManager = new ModuleManager();
        clickGui = new ClickGui(moduleManager);

        // Register HUD overlay
        HudRenderCallback.EVENT.register(new HudRenderer());

        // Register key event listener
        KeyEventListener.register();

        LOGGER.info("{} initialized with {} modules.", NAME, moduleManager.getModules().size());
        LOGGER.info("Press Right Shift to open the ClickGUI");
    }

    public ModuleManager getModuleManager() {
        return moduleManager;
    }

    public ClickGui getClickGui() {
        return clickGui;
    }

    public FriendManager getFriendManager() {
        return friendManager;
    }

    public GuiConfig getGuiConfig() {
        return guiConfig;
    }

    public ProfileManager getProfileManager() {
        return profileManager;
    }

    public LayoutManager getLayoutManager() {
        return layoutManager;
    }

    public void saveGuiConfig() {
        try {
            JsonConfig.save(guiConfigPath(), guiConfig);
        } catch (Exception ignored) {
        }
    }

    private GuiConfig loadGuiConfig() {
        GuiConfig cfg = JsonConfig.load(guiConfigPath(), GuiConfig.class, new GuiConfig());
        try {
            JsonConfig.save(guiConfigPath(), cfg);
        } catch (Exception ignored) {
        }
        return cfg;
    }

    private Path guiConfigPath() {
        return UserPaths.guiPath(mc);
    }

    public boolean saveProfile(String name) {
        if (profileManager == null) return false;
        String safe = ProfileManager.sanitize(name);
        if (safe.isEmpty()) return false;

        Path dir = profileManager.profileDir(safe);
        try {
            // gui
            JsonConfig.save(dir.resolve("gui.json"), guiConfig);
            // layout
            JsonConfig.save(dir.resolve("layout.json"), JsonConfig.load(UserPaths.layoutPath(mc), com.theblinded.config.LayoutConfig.class, new com.theblinded.config.LayoutConfig()));
            // friends
            FriendsConfig fc = new FriendsConfig();
            fc.friends = new ArrayList<>(friendManager.all());
            JsonConfig.save(dir.resolve("friends.json"), fc);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public boolean loadProfile(String name) {
        if (profileManager == null) return false;
        String safe = ProfileManager.sanitize(name);
        if (safe.isEmpty()) return false;

        Path dir = profileManager.profileDir(safe);
        if (!java.nio.file.Files.exists(dir)) return false;

        GuiConfig loadedGui = JsonConfig.load(dir.resolve("gui.json"), GuiConfig.class, null);
        if (loadedGui != null) {
            guiConfig = loadedGui;
            saveGuiConfig(); // keep main config in sync
        }

        FriendsConfig loadedFriends = JsonConfig.load(dir.resolve("friends.json"), FriendsConfig.class, null);
        if (loadedFriends != null) {
            friendManager.replaceAll(loadedFriends.friends);
        }

        var loadedLayout = JsonConfig.load(dir.resolve("layout.json"), com.theblinded.config.LayoutConfig.class, null);
        if (loadedLayout != null) {
            try {
                JsonConfig.save(UserPaths.layoutPath(mc), loadedLayout);
                layoutManager.load();
            } catch (Exception ignored) {
            }
        }

        return loadedGui != null || loadedFriends != null;
    }

    public boolean deleteProfile(String name) {
        if (profileManager == null) return false;
        return profileManager.deleteProfile(name);
    }

    public static TheBlindedClient getInstance() {
        return INSTANCE;
    }
}
