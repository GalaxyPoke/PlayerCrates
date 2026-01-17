package su.nightexpress.excellentcrates.dialog;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.bridge.dialog.wrap.WrappedDialog;
import su.nightexpress.nightcore.locale.LangContainer;
import su.nightexpress.nightcore.ui.dialog.Dialogs;
import su.nightexpress.nightcore.util.Version;
import su.nightexpress.nightcore.util.text.night.wrapper.TagWrappers;

public abstract class Dialog<T> implements LangContainer {

    @NotNull
    public abstract WrappedDialog create(@NotNull Player player, @NotNull T source);

    public void show(@NotNull Player player, @NotNull T source, @Nullable Runnable callback) {
        // Dialog feature requires MC 1.21.7+
        if (!Version.isAtLeast(Version.MC_1_21_7)) {
            player.sendMessage("§e[ExcellentCrates] §c该功能需要 Minecraft 1.21.7 或更高版本。");
            player.sendMessage("§e[ExcellentCrates] §7请直接编辑配置文件: §fplugins/ExcellentCrates/crates/");
            player.sendMessage("§e[ExcellentCrates] §7编辑后使用 §f/crates reload §7重载配置。");
            if (callback != null) callback.run();
            return;
        }
        Dialogs.showDialog(player, this.create(player, source), callback);
    }

    @NotNull
    protected static String title(@NotNull String prefix, @NotNull String title) {
        return TagWrappers.YELLOW.and(TagWrappers.BOLD).wrap(prefix.toUpperCase()) + TagWrappers.DARK_GRAY.wrap( " » ") + TagWrappers.WHITE.wrap(title);
    }
}
