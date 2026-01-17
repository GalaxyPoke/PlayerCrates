package su.nightexpress.excellentcrates.editor.crate;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MenuType;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.excellentcrates.CratesPlugin;
import su.nightexpress.excellentcrates.api.crate.Reward;
import su.nightexpress.excellentcrates.config.Config;
import su.nightexpress.excellentcrates.config.Lang;
import su.nightexpress.excellentcrates.crate.impl.Crate;
import su.nightexpress.excellentcrates.crate.CrateDialogs;
import su.nightexpress.excellentcrates.dialog.DialogRegistry;
import su.nightexpress.excellentcrates.dialog.crate.CrateItemDialog;
import su.nightexpress.excellentcrates.util.CrateUtils;
import su.nightexpress.nightcore.core.config.CoreLang;
import su.nightexpress.nightcore.locale.LangContainer;
import su.nightexpress.nightcore.locale.LangEntry;
import su.nightexpress.nightcore.locale.entry.IconLocale;
import su.nightexpress.nightcore.ui.menu.MenuViewer;
import su.nightexpress.nightcore.ui.menu.click.ClickResult;
import su.nightexpress.nightcore.ui.menu.item.MenuItem;
import su.nightexpress.nightcore.ui.menu.type.LinkedMenu;
import su.nightexpress.nightcore.util.Players;
import su.nightexpress.nightcore.util.StringUtil;
import su.nightexpress.nightcore.util.bukkit.NightItem;
import su.nightexpress.nightcore.util.text.night.wrapper.TagWrappers;
import su.nightexpress.nightcore.util.time.TimeFormats;

import java.util.stream.IntStream;

import static su.nightexpress.excellentcrates.Placeholders.*;
import static su.nightexpress.nightcore.util.text.night.wrapper.TagWrappers.*;

public class CrateOptionsMenu extends LinkedMenu<CratesPlugin, Crate> implements LangContainer {

    private static final IconLocale LOCALE_DELETE = LangEntry.iconBuilder("Editor.Button.Crate.Delete").accentColor(RED).name("删除宝箱")
        .appendInfo("永久删除此宝箱").br()
        .appendClick("按 [" + TagWrappers.KEY.apply("key.drop") + "] 删除")
        .build();

    private static final IconLocale LOCALE_NAME = LangEntry.iconBuilder("Editor.Button.Crate.DisplayName").name("名称")
        .appendCurrent("当前", CRATE_NAME).br()
        .appendInfo("设置宝箱显示名称").br()
        .appendClick("点击修改")
        .build();

    private static final IconLocale LOCALE_DESCRIPTION = LangEntry.iconBuilder("Editor.Button.Crate.Description").name("描述")
        .rawLore(CRATE_DESCRIPTION, EMPTY_IF_ABOVE)
        .appendInfo("设置宝箱描述").br()
        .appendClick("点击编辑")
        .build();

    private static final IconLocale LOCALE_ITEM = LangEntry.iconBuilder("Editor.Button.Crate.Item").name("宝箱物品")
        .appendCurrent("状态", GENERIC_INSPECTION)
        .appendCurrent("可堆叠", GENERIC_STATE).br()
        .appendInfo("将物品拖到" + SOFT_YELLOW.wrap("此") + "按钮上", "替换宝箱物品").br()
        .appendClick("点击切换堆叠")
        .build();

    private static final IconLocale LOCALE_PREVIEW_SET = LangEntry.iconBuilder("Editor.Button.Crate.Preview.Set").name("预览界面")
        .appendCurrent("状态", GENERIC_INSPECTION)
        .appendCurrent("预览ID", GENERIC_VALUE).br()
        .appendInfo("设置宝箱预览界面").br()
        .appendClick("点击修改")
        .build();

    private static final IconLocale LOCALE_PREVIEW_UNSET = LangEntry.iconBuilder("Editor.Button.Crate.Preview.Unset").name("预览界面")
        .appendCurrent("状态", RED.wrap("已禁用")).br()
        .appendInfo("设置宝箱预览界面").br()
        .appendClick("点击修改")
        .build();

    private static final IconLocale LOCALE_OPENING_SET = LangEntry.iconBuilder("Editor.Button.Crate.Opening.Set").name("开启动画")
        .appendCurrent("状态", GENERIC_INSPECTION)
        .appendCurrent("动画ID", GENERIC_VALUE).br()
        .appendInfo("设置宝箱开启动画").br()
        .appendClick("点击修改")
        .build();

    private static final IconLocale LOCALE_OPENING_UNSET = LangEntry.iconBuilder("Editor.Button.Crate.Opening.Unset").name("开启动画")
        .appendCurrent("状态", RED.wrap("已禁用")).br()
        .appendInfo("设置宝箱开启动画").br()
        .appendClick("点击修改")
        .build();

    private static final IconLocale LOCALE_LINKED_BLOCKS = LangEntry.iconBuilder("Editor.Button.Crate.LinkedBlocks")
        .name("绑定方块")
        .rawLore(DARK_GRAY.wrap("按 " + GOLD.wrap("[" + TagWrappers.KEY.apply("key.drop") + "]") + " 取消绑定")).br()
        .appendCurrent("已绑定", GENERIC_STATE).br()
        .appendInfo("使用绑定工具将宝箱", "绑定到方块上").br()
        .appendInfo("与绑定方块交互", "可预览和开启宝箱").br()
        .appendClick("点击获取绑定工具")
        .build();

    private static final IconLocale LOCALE_BLOCK_PUSHBACK = LangEntry.iconBuilder("Editor.Button.Crate.BlockPushback")
        .name("方块推回")
        .appendCurrent("状态", GENERIC_STATE).br()
        .appendInfo("当玩家不满足条件时", "将其推离宝箱").br()
        .appendClick("点击切换")
        .build();

    private static final IconLocale LOCALE_COST_OPTIONS = LangEntry.iconBuilder("Editor.Button.Crate.CostOptions").name("开启费用")
        .appendInfo("在这里设置开启宝箱所需的" + SOFT_YELLOW.wrap("费用"), "可以是" + SOFT_YELLOW.wrap("钥匙") + "、" + SOFT_YELLOW.wrap("货币") + "或两者都要").br()
        .appendInfo("可以添加多个费用选项", "让玩家选择如何开启宝箱").br()
        .appendClick("点击打开")
        .build();

    private static final IconLocale LOCALE_PERMISSION_REQUIREMENT = LangEntry.iconBuilder("Editor.Button.Crate.Permission").name("权限要求")
        .appendCurrent("状态", GENERIC_STATE)
        .appendCurrent("权限", GENERIC_VALUE).br()
        .appendInfo("控制是否需要权限", "才能开启宝箱").br()
        .appendClick("点击切换")
        .build();

    private static final IconLocale LOCALE_OPEN_LIMITS = LangEntry.iconBuilder("Editor.Button.Crate.OpeningCooldown").name("开启限制")
        .appendCurrent("状态", GENERIC_STATE)
        .appendCurrent("冷却", GENERIC_VALUE)
        .appendCurrent("限制数量", GENERIC_AMOUNT).br()
        .appendInfo("限制每个玩家在一定", "时间内可开启的宝箱数量").br()
        .appendClick("点击编辑")
        .build();

    private static final IconLocale LOCALE_EFFECT = LangEntry.iconBuilder("Editor.Button.Crate.Effect").name("宝箱特效")
        .appendCurrent("模式", GENERIC_TYPE)
        .appendCurrent("粒子", GENERIC_VALUE).br()
        .appendInfo("设置宝箱方块的特效").br()
        .appendClick("点击编辑")
        .build();

    public static final IconLocale LOCALE_HOLOGRAM = LangEntry.iconBuilder("Editor.Button.Crate.Hologram").name("宝箱全息图")
        .appendCurrent("状态", GENERIC_INSPECTION)
        .appendCurrent("开关", GENERIC_STATE)
        .appendCurrent("模板", GENERIC_VALUE).br()
        .appendInfo("绑定方块上方的", "自动管理全息图").br()
        .appendClick("点击编辑")
        .build();

    private static final IconLocale LOCALE_REWARDS = LangEntry.iconBuilder("Editor.Button.Crate.Rewards").name("奖励")
        .appendCurrent("状态", GENERIC_INSPECTION)
        .appendCurrent("奖励数", GENERIC_AMOUNT).br()
        .appendInfo("添加和管理宝箱奖励").br()
        .appendClick("点击打开")
        .build();

    private static final IconLocale LOCALE_MILESTONES = LangEntry.iconBuilder("Editor.Button.Crate.Milestones").name("里程碑")
        .appendCurrent("里程碑数", GENERIC_AMOUNT).br()
        .appendInfo("为宝箱创建自定义", "里程碑奖励").br()
        .appendClick("点击打开")
        .build();

    private static final IconLocale LOCALE_POST_OPEN_COMMANDS = LangEntry.iconBuilder("Editor.Button.Crate.Post-Open-Commands").name("开启后命令")
        .appendCurrent("状态", GENERIC_INSPECTION)
        .appendCurrent("命令数", GENERIC_AMOUNT).br()
        .appendInfo("开启宝箱后", "执行列表中的命令").br()
        .appendClick("点击编辑")
        .build();

    private final DialogRegistry dialogs;

    public CrateOptionsMenu(@NotNull CratesPlugin plugin, @NotNull DialogRegistry dialogs) {
        super(plugin, MenuType.GENERIC_9X6, Lang.EDITOR_TITLE_CRATE_SETTINGS.text());
        this.dialogs = dialogs;
        this.plugin.injectLang(this);

        this.addItem(MenuItem.buildReturn(this, 49, (viewer, event) -> {
            this.runNextTick(() -> this.plugin.getEditorManager().openCrateList(viewer.getPlayer()));
        }));

        this.addItem(MenuItem.background(Material.BLACK_STAINED_GLASS_PANE, IntStream.range(45, 54).toArray()));
        this.addItem(MenuItem.background(Material.GLASS_PANE, IntStream.range(19, 26).toArray()));
    }

    @Override
    protected void onPrepare(@NotNull MenuViewer viewer, @NotNull InventoryView view) {
        Player player = viewer.getPlayer();
        Crate crate = this.getLink(player);
        Runnable flush = () -> this.flush(player);

        viewer.addItem(NightItem.fromType(Material.NAME_TAG)
            .localized(LOCALE_NAME)
            .replacement(replacer -> replacer.replace(crate.replacePlaceholders()))
            .toMenuItem().setSlots(10).setHandler((viewer1, event) -> {
                this.dialogs.show(player, CrateDialogs.CRATE_NAME, crate, flush);
            }).build()
        );

        viewer.addItem(NightItem.fromType(Material.WRITABLE_BOOK)
            .localized(LOCALE_DESCRIPTION)
            .replacement(replacer -> replacer.replace(crate.replacePlaceholders()))
            .toMenuItem().setSlots(11).setHandler((viewer1, event) -> {
                this.dialogs.show(player, CrateDialogs.CRATE_DESCRIPTION, crate, flush);
            }).build()
        );

        viewer.addItem(NightItem.fromItemStack(crate.getItemStack())
            .localized(LOCALE_ITEM)
            .replacement(replacer -> replacer
                .replace(GENERIC_INSPECTION, () -> Lang.inspection(Lang.INSPECTIONS_GENERIC_ITEM, crate.getItem().isValid()))
                .replace(GENERIC_STATE, () -> CoreLang.STATE_ENABLED_DISALBED.get(crate.isItemStackable()))
            )
            .toMenuItem().setSlots(12).setHandler((viewer1, event) -> {
                ItemStack cursor = event.getCursor();
                if (cursor == null || cursor.getType().isAir()) {
                    if (event.isLeftClick()) {
                        crate.setItemStackable(!crate.isItemStackable());
                        crate.markDirty();
                        this.runNextTick(flush);
                    }
                    return;
                }

                // Remove crate tags to avoid infinite recursion in ItemProvider.
                ItemStack clean = CrateUtils.removeCrateTags(new ItemStack(cursor));
                Players.addItem(player, cursor);
                event.getView().setCursor(null);
                this.dialogs.show(player, CrateDialogs.CRATE_ITEM, new CrateItemDialog.Data<>(crate, clean), flush);
            }).build()
        );

        viewer.addItem(NightItem.fromType(Material.PAINTING)
            .localized(crate.isPreviewEnabled() ? LOCALE_PREVIEW_SET : LOCALE_PREVIEW_UNSET)
            .replacement(replacer -> replacer
                .replace(GENERIC_INSPECTION, () -> Lang.inspection(Lang.INSPECTIONS_CRATE_PREVIEW, crate.isPreviewValid()))
                .replace(GENERIC_VALUE, crate::getPreviewId)
            )
            .toMenuItem().setSlots(13).setHandler((viewer1, event) -> {
                this.dialogs.show(player, CrateDialogs.CRATE_PREVIEW, crate, flush);
            }).build()
        );

        viewer.addItem(NightItem.fromType(Material.GLOW_ITEM_FRAME)
            .localized(crate.isOpeningEnabled() ? LOCALE_OPENING_SET : LOCALE_OPENING_UNSET)
            .replacement(replacer -> replacer
                .replace(GENERIC_INSPECTION, () -> Lang.inspection(Lang.INSPECTIONS_CRATE_OPENING, crate.isOpeningValid()))
                .replace(GENERIC_VALUE, crate::getOpeningId)
            )
            .toMenuItem().setSlots(14).setHandler((viewer1, event) -> {
                this.dialogs.show(player, CrateDialogs.CRATE_OPENING, crate, flush);
            }).build()
        );

        viewer.addItem(NightItem.fromType(Material.BEACON)
            .localized(LOCALE_LINKED_BLOCKS)
            .replacement(replacer -> replacer.replace(GENERIC_STATE, () -> CoreLang.STATE_YES_NO.get(!crate.getBlockPositions().isEmpty())))
            .toMenuItem().setSlots(15).setHandler((viewer1, event) -> {
                if (event.getClick() == ClickType.DROP) {
                    crate.removeHologram();
                    crate.clearBlockPositions();
                    crate.markDirty();
                    this.runNextTick(flush);
                    return;
                }

                this.plugin.getCrateManager().giveLinkTool(player, crate);
                this.runNextTick(player::closeInventory);
            }).build()
        );

        viewer.addItem(NightItem.fromType(Material.SLIME_BLOCK)
            .localized(LOCALE_BLOCK_PUSHBACK)
            .replacement(replacer -> replacer.replace(GENERIC_STATE, () -> CoreLang.STATE_ENABLED_DISALBED.get(crate.isPushbackEnabled())))
            .toMenuItem().setSlots(16).setHandler((viewer1, event) -> {
                crate.setPushbackEnabled(!crate.isPushbackEnabled());
                crate.markDirty();
                this.runNextTick(flush);
            }).build()
        );

        viewer.addItem(NightItem.fromType(Material.TRIAL_KEY)
            .localized(LOCALE_COST_OPTIONS)
            .toMenuItem().setSlots(28).setHandler((viewer1, event) -> {
                this.runNextTick(() -> plugin.getEditorManager().openCosts(viewer.getPlayer(), crate));
            }).build()
        );

        viewer.addItem(NightItem.fromType(crate.isPermissionRequired() ? Material.REDSTONE : Material.GUNPOWDER)
            .localized(LOCALE_PERMISSION_REQUIREMENT)
            .replacement(replacer -> replacer
                .replace(GENERIC_STATE, () -> CoreLang.STATE_ENABLED_DISALBED.get(crate.isPermissionRequired()))
                .replace(GENERIC_VALUE, crate::getPermission)
            )
            .toMenuItem().setSlots(29).setHandler((viewer1, event) -> {
                crate.setPermissionRequired(!crate.isPermissionRequired());
                crate.markDirty();
                this.runNextTick(flush);
            }).build()
        );

        viewer.addItem(NightItem.fromType(Material.CLOCK)
            .localized(LOCALE_OPEN_LIMITS)
            .replacement(replacer -> replacer
                .replace(GENERIC_STATE, () -> CoreLang.STATE_ENABLED_DISALBED.get(crate.isOpeningCooldownEnabled()))
                .replace(GENERIC_VALUE, () -> {
                    if (crate.getOpeningCooldownTime() < 0L) return CoreLang.OTHER_ONE_TIMED.text();

                    return TimeFormats.toLiteral(crate.getOpeningCooldownTime() * 1000L);
                })
                .replace(GENERIC_AMOUNT, () -> String.valueOf(crate.getOpeningLimitAmount()))
            )
            .toMenuItem().setSlots(30).setHandler((viewer1, event) -> {
                this.dialogs.show(player, CrateDialogs.CRATE_OPENING_LIMITS, crate, flush);
            }).build()
        );

        viewer.addItem(NightItem.fromType(Material.BLAZE_POWDER)
            .localized(LOCALE_EFFECT)
            .replacement(replacer -> replacer
                .replace(GENERIC_TYPE, () -> StringUtil.capitalizeUnderscored(crate.getEffectType()))
                .replace(GENERIC_VALUE, () -> Lang.PARTICLE.getLocalized(crate.getEffectParticle().getParticle())))
            .toMenuItem().setSlots(31).setHandler((viewer1, event) -> {
                this.dialogs.show(player, CrateDialogs.CRATE_EFFECT, crate, flush);
            }).build()
        );

        if (this.plugin.hasHolograms()) {
            viewer.addItem(NightItem.fromType(Material.ARMOR_STAND)
                .localized(LOCALE_HOLOGRAM)
                .replacement(replacer -> replacer
                    .replace(GENERIC_INSPECTION, () -> Lang.inspection(Lang.INSPECTIONS_CRATE_HOLOGRAM, crate.isHologramTemplateValid()))
                    .replace(GENERIC_STATE, () -> CoreLang.STATE_ENABLED_DISALBED.get(crate.isHologramEnabled()))
                    .replace(GENERIC_VALUE, crate::getHologramTemplateId)
                )
                .toMenuItem().setSlots(32).setHandler((viewer1, event) -> {
                    this.dialogs.show(player, CrateDialogs.CRATE_HOLOGRAM, crate, flush);
                }).build()
            );
        }

        viewer.addItem(NightItem.fromType(Material.VAULT)
            .localized(LOCALE_REWARDS)
            .replacement(replacer -> replacer
                .replace(GENERIC_INSPECTION, () -> Lang.inspection(Lang.INSPECTIONS_GENERIC_OVERVIEW, crate.getRewards().stream().noneMatch(Reward::hasProblems)))
                .replace(GENERIC_AMOUNT, () -> CoreLang.formatEntry(String.valueOf(crate.countRewards()), crate.countRewards() > 0))
            )
            .toMenuItem().setSlots(33).setHandler((viewer1, event) -> {
                this.runNextTick(() -> this.plugin.getEditorManager().openRewardList(viewer.getPlayer(), crate));
            }).build()
        );

        if (Config.isMilestonesEnabled()) {
            viewer.addItem(NightItem.fromType(Material.CAMPFIRE)
                .localized(LOCALE_MILESTONES)
                .replacement(replacer -> replacer
                    .replace(GENERIC_AMOUNT, () -> String.valueOf(crate.countMilestones()))
                )
                .toMenuItem().setSlots(34).setHandler((viewer1, event) -> {
                    // TODO crate.setMilestonesRepeatable(!crate.isMilestonesRepeatable());
                    this.runNextTick(() -> this.plugin.getEditorManager().openMilestones(viewer.getPlayer(), crate));
                }).build()
            );
        }

        viewer.addItem(NightItem.fromType(Material.BARRIER)
            .localized(LOCALE_DELETE)
            .toMenuItem().setSlots(53).setHandler((viewer1, event) -> {
                if (event.getClick() != ClickType.DROP) return;

                this.plugin.getCrateManager().delete(crate);
                this.runNextTick(() -> this.plugin.getEditorManager().openCrateList(player));
            }).build()
        );

        viewer.addItem(NightItem.fromType(Material.COMMAND_BLOCK)
            .localized(LOCALE_POST_OPEN_COMMANDS)
            .replacement(replacer -> replacer
                .replace(GENERIC_INSPECTION, () -> Lang.inspection(Lang.INSPECTIONS_GENERIC_COMMANDS, crate.getPostOpenCommands().stream().allMatch(CrateUtils::isValidCommand)))
                .replace(GENERIC_AMOUNT, () -> String.valueOf(crate.getPostOpenCommands().size()))
            )
            .toMenuItem().setSlots(40).setHandler((viewer1, event) -> {
                this.dialogs.show(player, CrateDialogs.CRATE_POST_OPEN_COMMANDS, crate, flush);
            }).build()
        );
    }

    @Override
    protected void onReady(@NotNull MenuViewer viewer, @NotNull Inventory inventory) {

    }

    @Override
    public void onClick(@NotNull MenuViewer viewer, @NotNull ClickResult result, @NotNull InventoryClickEvent event) {
        super.onClick(viewer, result, event);
        if (result.isInventory() && !event.isShiftClick()) {
            event.setCancelled(false);
        }
    }
}
