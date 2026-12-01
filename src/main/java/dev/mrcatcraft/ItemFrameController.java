package dev.mrcatcraft;

import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.hanging.HangingBreakEvent;
import org.bukkit.event.hanging.HangingPlaceEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.projectiles.ProjectileSource;

import java.util.*;
import java.util.stream.Collectors;

public class ItemFrameController extends JavaPlugin implements Listener, TabCompleter {

    private static final String PERM_ADMIN = "itemframecontroller.admin";
    private static final String PERM_BYPASS = "itemframecontroller.bypass";

    private List<String> restrictedWorlds;

    private boolean preventRotation;
    private boolean preventPlacingItems;
    private boolean preventTakingItems;
    private boolean preventKnockingByPlayer;
    private boolean preventKnockingByEntity;
    private boolean preventPlacingFrames;
    private boolean preventExplosionBreak;
    private boolean preventPhysicsBreak;

    private String rotationMessage;
    private String placingItemsMessage;
    private String takingItemsMessage;
    private String knockingByPlayerMessage;
    private String placingFramesMessage;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadConfiguration();
        Bukkit.getPluginManager().registerEvents(this, this);

        if (getCommand("itemframecontroller") != null) {
            Objects.requireNonNull(getCommand("itemframecontroller")).setTabCompleter(this);
        }
    }

    private void loadConfiguration() {
        reloadConfig();
        FileConfiguration config = getConfig();

        restrictedWorlds = new ArrayList<>(config.getStringList("restricted-worlds"));

        preventRotation = config.getBoolean("prevent-rotation", true);
        preventPlacingItems = config.getBoolean("prevent-placing-items", true);
        preventTakingItems = config.getBoolean("prevent-taking-items", true);
        preventKnockingByPlayer = config.getBoolean("prevent-knocking-by-player", true);
        preventKnockingByEntity = config.getBoolean("prevent-knocking-by-entity", true);
        preventPlacingFrames = config.getBoolean("prevent-placing-frames", true);
        preventExplosionBreak = config.getBoolean("prevent-explosion-break", true);
        preventPhysicsBreak = config.getBoolean("prevent-physics-break", true);

        rotationMessage = colorize(config.getString("messages.rotation"));
        placingItemsMessage = colorize(config.getString("messages.placing-items"));
        takingItemsMessage = colorize(config.getString("messages.taking-items"));
        knockingByPlayerMessage = colorize(config.getString("messages.knocking-by-player"));
        placingFramesMessage = colorize(config.getString("messages.placing-frames"));
    }

    private String colorize(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    private void sendActionMessage(CommandSender target, String message) {
        if (target != null && message != null && !message.isEmpty()) {
            target.sendMessage(message);
        }
    }

    private boolean isRestrictedWorld(World world) {
        return world != null && restrictedWorlds.contains(world.getName());
    }

    private boolean canBypass(Player player) {
        if (player == null) {
            return false;
        }
        return player.getGameMode() == GameMode.CREATIVE || player.hasPermission(PERM_BYPASS);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
        Entity clicked = event.getRightClicked();
        if (!(clicked instanceof ItemFrame)) {
            return;
        }

        Player player = event.getPlayer();
        if (canBypass(player) || !isRestrictedWorld(clicked.getWorld())) {
            return;
        }

        ItemFrame frame = (ItemFrame) clicked;
        boolean hasItem = frame.getItem().getType() != Material.AIR;

        if (hasItem) {
            if (preventRotation) {
                event.setCancelled(true);
                sendActionMessage(player, rotationMessage);
            }
        } else {
            if (preventPlacingItems) {
                event.setCancelled(true);
                sendActionMessage(player, placingItemsMessage);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        Entity target = event.getEntity();
        if (!(target instanceof ItemFrame) || !isRestrictedWorld(target.getWorld())) {
            return;
        }

        ItemFrame frame = (ItemFrame) target;
        Entity damager = event.getDamager();
        Player responsiblePlayer = resolvePlayer(damager);

        if (responsiblePlayer != null) {
            if (canBypass(responsiblePlayer)) {
                return;
            }

            boolean hasItem = frame.getItem().getType() != Material.AIR;
            if (hasItem && preventTakingItems) {
                event.setCancelled(true);
                sendActionMessage(responsiblePlayer, takingItemsMessage);
                return;
            }

            if (preventKnockingByPlayer) {
                event.setCancelled(true);
                sendActionMessage(responsiblePlayer, knockingByPlayerMessage);
            }
        } else if (preventKnockingByEntity) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onHangingBreakByEntity(HangingBreakByEntityEvent event) {
        Entity hanging = event.getEntity();
        if (!(hanging instanceof ItemFrame) || !isRestrictedWorld(hanging.getWorld())) {
            return;
        }

        Entity remover = event.getRemover();
        Player responsiblePlayer = resolvePlayer(remover);

        if (responsiblePlayer != null) {
            if (canBypass(responsiblePlayer)) {
                return;
            }
            if (preventKnockingByPlayer) {
                event.setCancelled(true);
                sendActionMessage(responsiblePlayer, knockingByPlayerMessage);
            }
        } else if (preventKnockingByEntity) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onHangingBreak(HangingBreakEvent event) {
        if (!(event.getEntity() instanceof ItemFrame) || !isRestrictedWorld(event.getEntity().getWorld())) {
            return;
        }

        HangingBreakEvent.RemoveCause cause = event.getCause();
        if (cause == HangingBreakEvent.RemoveCause.EXPLOSION && preventExplosionBreak) {
            event.setCancelled(true);
        } else if ((cause == HangingBreakEvent.RemoveCause.PHYSICS || cause == HangingBreakEvent.RemoveCause.OBSTRUCTION)
                && preventPhysicsBreak) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onHangingPlace(HangingPlaceEvent event) {
        if (!(event.getEntity() instanceof ItemFrame)) {
            return;
        }

        Player player = event.getPlayer();
        if (canBypass(player) || !isRestrictedWorld(event.getEntity().getWorld())) {
            return;
        }

        if (preventPlacingFrames) {
            event.setCancelled(true);
            sendActionMessage(player, placingFramesMessage);
        }
    }

    private Player resolvePlayer(Entity entity) {
        if (entity instanceof Player) {
            return (Player) entity;
        }
        if (entity instanceof Projectile) {
            ProjectileSource shooter = ((Projectile) entity).getShooter();
            if (shooter instanceof Player) {
                return (Player) shooter;
            }
        }
        return null;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission(PERM_ADMIN)) {
            sendActionMessage(sender, colorize("&cУ вас нет прав для выполнения этой команды."));
            return true;
        }

        if (args.length == 0) {
            sendHelp(sender, label);
            return true;
        }

        String sub = args[0].toLowerCase();
        switch (sub) {
            case "reload":
                loadConfiguration();
                sendActionMessage(sender, colorize("&a[ItemFrameController] Конфигурация успешно перезагружена!"));
                return true;

            case "list":
                String worlds = restrictedWorlds.isEmpty() ? "&7(пусто)" : String.join("&7, &e", restrictedWorlds);
                sendActionMessage(sender, colorize("&6[ItemFrameController] Защищённые миры: &e" + worlds));
                return true;

            case "addworld":
                if (args.length < 2) {
                    sendActionMessage(sender, colorize("&cИспользование: /" + label + " addworld <мир>"));
                    return true;
                }
                String worldToAdd = args[1];
                if (restrictedWorlds.contains(worldToAdd)) {
                    sendActionMessage(sender, colorize("&eМир &6" + worldToAdd + " &eуже находится в списке."));
                    return true;
                }
                restrictedWorlds.add(worldToAdd);
                getConfig().set("restricted-worlds", restrictedWorlds);
                saveConfig();
                sendActionMessage(sender, colorize("&aМир &6" + worldToAdd + " &aдобавлен в список защищённых."));
                return true;

            case "removeworld":
                if (args.length < 2) {
                    sendActionMessage(sender, colorize("&cИспользование: /" + label + " removeworld <мир>"));
                    return true;
                }
                String worldToRemove = args[1];
                if (!restrictedWorlds.remove(worldToRemove)) {
                    sendActionMessage(sender, colorize("&cМир &6" + worldToRemove + " &cне найден в списке."));
                    return true;
                }
                getConfig().set("restricted-worlds", restrictedWorlds);
                saveConfig();
                sendActionMessage(sender, colorize("&aМир &6" + worldToRemove + " &aудалён из списка защищённых."));
                return true;

            default:
                sendHelp(sender, label);
                return true;
        }
    }

    private void sendHelp(CommandSender sender, String label) {
        sendActionMessage(sender, colorize("&6--- ItemFrameController v" + getDescription().getVersion() + " ---"));
        sendActionMessage(sender, colorize("&e/" + label + " reload &7- Перезагрузить конфиг"));
        sendActionMessage(sender, colorize("&e/" + label + " list &7- Список защищённых миров"));
        sendActionMessage(sender, colorize("&e/" + label + " addworld <мир> &7- Добавить мир в защиту"));
        sendActionMessage(sender, colorize("&e/" + label + " removeworld <мир> &7- Убрать мир из защиты"));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission(PERM_ADMIN)) {
            return Collections.emptyList();
        }

        if (args.length == 1) {
            return filterCompletions(Arrays.asList("reload", "list", "addworld", "removeworld"), args[0]);
        }

        if (args.length == 2) {
            if ("addworld".equalsIgnoreCase(args[0])) {
                List<String> availableWorlds = Bukkit.getWorlds().stream()
                        .map(World::getName)
                        .filter(name -> !restrictedWorlds.contains(name))
                        .collect(Collectors.toList());
                return filterCompletions(availableWorlds, args[1]);
            }
            if ("removeworld".equalsIgnoreCase(args[0])) {
                return filterCompletions(restrictedWorlds, args[1]);
            }
        }

        return Collections.emptyList();
    }

    private List<String> filterCompletions(List<String> options, String input) {
        String lowerInput = input.toLowerCase();
        return options.stream()
                .filter(option -> option.toLowerCase().startsWith(lowerInput))
                .collect(Collectors.toList());
    }
}