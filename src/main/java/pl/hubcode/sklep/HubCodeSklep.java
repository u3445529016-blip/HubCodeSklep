package pl.hubcode.sklep;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public class HubCodeSklep extends JavaPlugin implements Listener, CommandExecutor {

    private Economy econ;
    private final Map<String, Map<Integer, ShopEntry>> categories = new LinkedHashMap<>();
    private final Map<Integer, ShopEntry> sellItems = new LinkedHashMap<>();

    private record ShopEntry(Material mat, String name, double buyPrice, double sellPrice) {}

    @Override
    public void onEnable() {
        saveDefaultConfig();
        if (!setupEconomy()) {
            getLogger().severe("Brak pluginu Vault lub EssentialsX! Wylaczam HubCodeSklep.");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }
        setupItems();
        if (getCommand("sklep") != null) getCommand("sklep").setExecutor(this);
        if (getCommand("skup") != null) getCommand("skup").setExecutor(this);
        Bukkit.getPluginManager().registerEvents(this, this);
    }

    private boolean setupEconomy() {
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) return false;
        RegisteredServiceProvider<Economy> rsp = Bukkit.getServicesManager().getRegistration(Economy.class);
        if (rsp == null) return false;
        econ = rsp.getProvider();
        return econ != null;
    }

    private String color(String s) { return ChatColor.translateAlternateColorCodes('&', s); }
    private String prefix() { return color(getConfig().getString("prefix", "&8» &b&lʜᴜʙ&f&lᴄᴏᴅᴇ &8| &7")); }

    private void setupItems() {
        Map<Integer, ShopEntry> blocks = new LinkedHashMap<>();
        blocks.put(10, new ShopEntry(Material.OBSIDIAN, "&b&lᴏʙꜱʏᴅɪᴀɴ", 120, 20));
        blocks.put(11, new ShopEntry(Material.COBBLESTONE, "&f&lʙʀᴜᴋ", 8, 1));
        blocks.put(12, new ShopEntry(Material.OAK_LOG, "&f&lᴅᴇʙᴏᴡᴇ ᴅʀᴇᴡɴᴏ", 15, 3));
        blocks.put(13, new ShopEntry(Material.GLASS, "&f&lꜱᴢᴋʟᴏ", 12, 2));
        blocks.put(14, new ShopEntry(Material.QUARTZ_BLOCK, "&f&lʙʟᴏᴋ ᴋᴡᴀʀᴄᴜ", 40, 8));
        blocks.put(15, new ShopEntry(Material.END_STONE, "&f&lᴋᴀᴍɪᴇɴ ᴋʀᴇꜱᴜ", 35, 5));
        blocks.put(16, new ShopEntry(Material.CRYING_OBSIDIAN, "&b&lᴘʟᴀᴄᴢᴀᴄʏ ᴏʙꜱʏᴅɪᴀɴ", 250, 40));
        categories.put("bloki", blocks);

        Map<Integer, ShopEntry> ores = new LinkedHashMap<>();
        ores.put(10, new ShopEntry(Material.DIAMOND, "&b&lᴅɪᴀᴍᴇɴᴛ", 200, 60));
        ores.put(11, new ShopEntry(Material.EMERALD, "&a&lꜱᴢᴍᴀʀᴀɢᴅ", 150, 45));
        ores.put(12, new ShopEntry(Material.GOLD_INGOT, "&e&lꜱᴢᴛᴀʙᴋᴀ ᴢʟᴏᴛᴀ", 70, 20));
        ores.put(13, new ShopEntry(Material.IRON_INGOT, "&f&lꜱᴢᴛᴀʙᴋᴀ ᴢᴇʟᴀᴢᴀ", 45, 12));
        ores.put(14, new ShopEntry(Material.NETHERITE_INGOT, "&5&lꜱᴢᴛᴀʙᴋᴀ ɴᴇᴛʜᴇʀʏᴛᴜ", 2500, 750));
        ores.put(15, new ShopEntry(Material.COAL, "&7&lᴡᴇɢɪᴇʟ", 15, 4));
        ores.put(16, new ShopEntry(Material.REDSTONE, "&c&lʀᴇᴅꜱᴛᴏɴᴇ", 20, 5));
        categories.put("surowce", ores);

        Map<Integer, ShopEntry> pvp = new LinkedHashMap<>();
        pvp.put(10, new ShopEntry(Material.GOLDEN_APPLE, "&e&lᴢʟᴏᴛᴇ ᴊᴀʙʟᴋᴏ", 350, 80));
        pvp.put(11, new ShopEntry(Material.ENCHANTED_GOLDEN_APPLE, "&6&lᴋᴏx ᴊᴀʙʟᴋᴏ", 3500, 800));
        pvp.put(12, new ShopEntry(Material.ENDER_PEARL, "&3&lᴘᴇʀʟᴀ ᴋʀᴇꜱᴜ", 180, 40));
        pvp.put(13, new ShopEntry(Material.TOTEM_OF_UNDYING, "&e&lᴛᴏᴛᴇᴍ ɴɪᴇꜱᴍɪᴇʀᴛᴇʟɴᴏꜱᴄɪ", 4500, 1000));
        pvp.put(14, new ShopEntry(Material.EXPERIENCE_BOTTLE, "&a&lʙᴜᴛᴇʟᴋᴀ ᴇxᴘ", 90, 15));
        pvp.put(15, new ShopEntry(Material.TNT, "&c&lᴛɴᴛ", 160, 30));
        pvp.put(16, new ShopEntry(Material.ARROW, "&f&lꜱᴛʀᴢᴀʟᴀ", 10, 2));
        categories.put("pvp", pvp);

        sellItems.put(10, new ShopEntry(Material.COBBLESTONE, "&f&lʙʀᴜᴋ", 0, 1));
        sellItems.put(11, new ShopEntry(Material.COAL, "&7&lᴡᴇɢɪᴇʟ", 0, 4));
        sellItems.put(12, new ShopEntry(Material.IRON_INGOT, "&f&lꜱᴢᴛᴀʙᴋᴀ ᴢᴇʟᴀᴢᴀ", 0, 12));
        sellItems.put(13, new ShopEntry(Material.GOLD_INGOT, "&e&lꜱᴢᴛᴀʙᴋᴀ ᴢʟᴏᴛᴀ", 0, 20));
        sellItems.put(14, new ShopEntry(Material.EMERALD, "&a&lꜱᴢᴍᴀʀᴀɢᴅ", 0, 45));
        sellItems.put(15, new ShopEntry(Material.DIAMOND, "&b&lᴅɪᴀᴍᴇɴᴛ", 0, 60));
        sellItems.put(16, new ShopEntry(Material.NETHERITE_INGOT, "&5&lꜱᴢᴛᴀʙᴋᴀ ɴᴇᴛʜᴇʀʏᴛᴜ", 0, 750));
    }
    private ItemStack makeItem(Material mat, String name, String... loreLines) {
        ItemStack is = new ItemStack(mat);
        ItemMeta im = is.getItemMeta();
        im.setDisplayName(color(name));
        List<String> lore = new ArrayList<>();
        for (String l : loreLines) lore.add(color(l));
        im.setLore(lore);
        is.setItemMeta(im);
        return is;
    }

    public void openMainShop(Player p) {
        Inventory inv = Bukkit.createInventory(null, 27, color("&8» &b&lꜱᴋʟᴇᴘ ꜱᴇʀᴡᴇʀᴏᴡʏ &8| &b&lʜᴜʙ&f&lᴄᴏᴅᴇ"));
        ItemStack glass = makeItem(Material.BLUE_STAINED_GLASS_PANE, "&8 ");
        for (int i = 0; i < 27; i++) inv.setItem(i, glass);

        inv.setItem(10, makeItem(Material.OBSIDIAN, "&b&l🧱 ʙʟᴏᴋɪ ʙᴜᴅᴏᴡʟᴀɴᴇ", "&8» &7ᴋʟɪᴋɴɪᴊ, ᴀʙʏ ᴏᴛᴡᴏʀᴢʏᴄ!"));
        inv.setItem(12, makeItem(Material.DIAMOND, "&b&l💎 ʀᴜᴅʏ ɪ ꜱᴜʀᴏᴡᴄᴇ", "&8» &7ᴋʟɪᴋɴɪᴊ, ᴀʙʏ ᴏᴛᴡᴏʀᴢʏᴄ!"));
        inv.setItem(14, makeItem(Material.GOLDEN_APPLE, "&b&l⚔ ᴘᴠᴘ ɪ ᴡᴀʟᴋᴀ", "&8» &7ᴋʟɪᴋɴɪᴊ, ᴀʙʏ ᴏᴛᴡᴏʀᴢʏᴄ!"));
        inv.setItem(16, makeItem(Material.EMERALD, "&a&l💰 ꜱᴋᴜᴘ ɪᴛᴇᴍᴏᴡ", "&8» &7ᴋʟɪᴋɴɪᴊ, ᴀʙʏ ꜱᴘʀᴢᴇᴅᴀᴄ ɪᴛᴇᴍʏ!"));
        inv.setItem(22, makeItem(Material.SUNFLOWER, "&e&l💳 ᴛᴡᴏᴊ ᴘᴏʀᴛꜰᴇʟ", "&8» &7ꜱᴛᴀɴ ᴋᴏɴᴛᴀ: &a&l" + String.format("%.2f$", econ.getBalance(p))));
        p.openInventory(inv);
    }

    public void openCategory(Player p, String cat) {
        Inventory inv = Bukkit.createInventory(null, 36, color("&8» &3&lᴋᴀᴛᴇɢᴏʀɪᴀ: &f" + cat.toUpperCase()));
        ItemStack glass = makeItem(Material.BLUE_STAINED_GLASS_PANE, "&8 ");
        for (int i = 0; i < 36; i++) inv.setItem(i, glass);

        Map<Integer, ShopEntry> map = categories.get(cat);
        if (map != null) {
            for (var entry : map.entrySet()) {
                ShopEntry se = entry.getValue();
                inv.setItem(entry.getKey(), makeItem(se.mat(), se.name(),
                        "&8&m------------------------",
                        "&8» &7ᴋᴜᴘɴᴏ (1 ꜱᴢᴛ.): &a" + se.buyPrice() + "$",
                        "&8» &7ᴋᴜᴘɴᴏ (64 ꜱᴢᴛ.): &a" + (se.buyPrice() * 64) + "$",
                        "",
                        "&8» &aʟᴘᴍ &8- &7ᴋᴜᴘ 1 ꜱᴢᴛ.",
                        "&8» &bᴘᴘᴍ &8- &7ᴋᴜᴘ 64 ꜱᴢᴛ.",
                        "&8&m------------------------"));
            }
        }
        inv.setItem(31, makeItem(Material.ARROW, "&c&l⬅ ᴘᴏᴡʀᴏᴛ ᴅᴏ ꜱᴋʟᴇᴘᴜ"));
        p.openInventory(inv);
    }

    public void openSellGUI(Player p) {
        Inventory inv = Bukkit.createInventory(null, 36, color("&8» &a&lꜱᴋᴜᴘ ɪᴛᴇᴍᴏᴡ &8| &b&lʜᴜʙ&f&lᴄᴏᴅᴇ"));
        ItemStack glass = makeItem(Material.LIGHT_BLUE_STAINED_GLASS_PANE, "&8 ");
        for (int i = 0; i < 36; i++) inv.setItem(i, glass);

        for (var entry : sellItems.entrySet()) {
            ShopEntry se = entry.getValue();
            inv.setItem(entry.getKey(), makeItem(se.mat(), se.name(),
                    "&8&m------------------------",
                    "&8» &7ᴄᴇɴᴀ ꜱᴋᴜᴘᴜ (1 ꜱᴢᴛ.): &e" + se.sellPrice() + "$",
                    "",
                    "&8» &aʟᴘᴍ &8- &7ꜱᴘʀᴢᴇᴅᴀᴊ 1 ꜱᴢᴛ.",
                    "&8» &bᴘᴘᴍ &8- &7ꜱᴘʀᴢᴇᴅᴀᴊ ᴡꜱᴢʏꜱᴛᴋɪᴇ ᴢ ᴇǫ",
                    "&8&m------------------------"));
        }
        inv.setItem(30, makeItem(Material.ARROW, "&c&l⬅ ᴘᴏᴡʀᴏᴛ ᴅᴏ ꜱᴋʟᴇᴘᴜ"));
        inv.setItem(32, makeItem(Material.EMERALD_BLOCK, "&a&l💰 ꜱᴘʀᴢᴇᴅᴀᴊ ᴡꜱᴢʏꜱᴛᴋᴏ ᴢ ᴇᴋᴡɪᴘᴜɴᴋᴜ", "&8» &7ᴋʟɪᴋɴɪᴊ, ᴀʙʏ ꜱᴘʀᴢᴇᴅᴀᴄ ᴄᴀʟʏ ᴅʀᴏᴘ!"));
        p.openInventory(inv);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player p)) return true;
        if (cmd.getName().equalsIgnoreCase("skup")) openSellGUI(p);
        else openMainShop(p);
        return true;
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p)) return;
        String title = ChatColor.stripColor(e.getView().getTitle());

        if (title.startsWith("» ꜱᴋʟᴇᴘ ꜱᴇʀᴡᴇʀᴏᴡʏ")) {
            e.setCancelled(true);
            if (e.getClickedInventory() == p.getInventory()) return;
            int s = e.getSlot();
            if (s == 10) openCategory(p, "bloki");
            else if (s == 12) openCategory(p, "surowce");
            else if (s == 14) openCategory(p, "pvp");
            else if (s == 16) openSellGUI(p);
        } else if (title.startsWith("» ᴋᴀᴛᴇɢᴏʀɪᴀ: ")) {
            e.setCancelled(true);
            if (e.getClickedInventory() == p.getInventory()) return;
            if (e.getSlot() == 31) { openMainShop(p); return; }

            String cat = title.replace("» ᴋᴀᴛᴇɢᴏʀɪᴀ: ", "").toLowerCase();
            Map<Integer, ShopEntry> map = categories.get(cat);
            if (map == null || !map.containsKey(e.getSlot())) return;

            ShopEntry se = map.get(e.getSlot());
            int amount = (e.getClick() == ClickType.RIGHT || e.getClick() == ClickType.SHIFT_RIGHT) ? 64 : 1;
            double cost = se.buyPrice() * amount;

            if (econ.getBalance(p) < cost) {
                p.sendMessage(prefix() + color("&cɴɪᴇ ᴍᴀꜱᴢ ᴡʏꜱᴛᴀʀᴄᴢᴀᴊᴀᴄᴏ ᴋᴀꜱʏ (&e" + cost + "$&c)!"));
                return;
            }
            econ.withdrawPlayer(p, cost);
            for (ItemStack drop : p.getInventory().addItem(new ItemStack(se.mat(), amount)).values()) {
                p.getWorld().dropItemNaturally(p.getLocation(), drop);
            }
            p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.8f, 1.3f);
            p.sendMessage(prefix() + color("&aᴋᴜᴘɪʟᴇꜱ &f" + amount + "x " + se.name() + " &aᴢᴀ &e" + cost + "$&a!"));
        } else if (title.startsWith("» ꜱᴋᴜᴘ ɪᴛᴇᴍᴏᴡ")) {
            e.setCancelled(true);
            if (e.getClickedInventory() == p.getInventory()) return;
            int s = e.getSlot();
            if (s == 30) { openMainShop(p); return; }

            if (s == 32) {
                double total = 0;
                for (ShopEntry se : sellItems.values()) {
                    for (int i = 0; i < p.getInventory().getSize(); i++) {
                        ItemStack item = p.getInventory().getItem(i);
                        if (item != null && item.getType() == se.mat() && !item.hasItemMeta()) {
                            total += item.getAmount() * se.sellPrice();
                            p.getInventory().setItem(i, null);
                        }
                    }
                }
                if (total <= 0) { p.sendMessage(prefix() + color("&cɴɪᴇ ᴍᴀꜱᴢ ᴡ ᴇᴋᴡɪᴘᴜɴᴋᴜ ᴢᴀᴅɴʏᴄʜ ɪᴛᴇᴍᴏᴡ ɴᴀ ꜱᴋᴜᴘ!")); return; }
                econ.depositPlayer(p, total);
                p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.9f, 1.2f);
                p.sendMessage(prefix() + color("&aꜱᴘʀᴢᴇᴅᴀʟᴇꜱ ᴡꜱᴢʏꜱᴛᴋɪᴇ ɪᴛᴇᴍʏ ᴢᴀ &e&l+" + total + "$&a!"));
                return;
            }

            if (!sellItems.containsKey(s)) return;
            ShopEntry se = sellItems.get(s);
            boolean sellAll = (e.getClick() == ClickType.RIGHT || e.getClick() == ClickType.SHIFT_RIGHT);
            int sold = 0;

            for (int i = 0; i < p.getInventory().getSize(); i++) {
                ItemStack item = p.getInventory().getItem(i);
                if (item != null && item.getType() == se.mat() && !item.hasItemMeta()) {
                    if (!sellAll) {
                        sold = 1;
                        if (item.getAmount() > 1) item.setAmount(item.getAmount() - 1);
                        else p.getInventory().setItem(i, null);
                        break;
                    } else {
                        sold += item.getAmount();
                        p.getInventory().setItem(i, null);
                    }
                }
            }
            if (sold <= 0) { p.sendMessage(prefix() + color("&cɴɪᴇ ᴍᴀꜱᴢ ᴛᴇɢᴏ ᴘʀᴢᴇᴅᴍɪᴏᴛᴜ ᴡ ᴇᴋᴡɪᴘᴜɴᴋᴜ!")); return; }
            double earned = sold * se.sellPrice();
            econ.depositPlayer(p, earned);
            p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.8f, 1.3f);
            p.sendMessage(prefix() + color("&aꜱᴘʀᴢᴇᴅᴀʟᴇꜱ &f" + sold + "x " + se.name() + " &aᴢᴀ &e&l+" + earned + "$&a!"));
        }
    }
}
