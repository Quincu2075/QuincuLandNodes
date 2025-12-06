package me.quincu.quinculandnodes.node.gui.war;

import de.tr7zw.nbtapi.NBT;
import de.tr7zw.nbtapi.NBTItem;
import me.angeschossen.lands.api.land.Land;
import me.angeschossen.lands.api.land.enums.LandType;
import me.angeschossen.lands.api.memberholder.HolderType;
import me.quincu.quinculandnodes.QuincuLandNodes;
import me.quincu.quinculandnodes.menu.IB;
import me.quincu.quinculandnodes.menu.Menu;
import me.quincu.quinculandnodes.menu.MenuManager;
import me.quincu.quinculandnodes.node.Node;
import me.quincu.quinculandnodes.node.war.WarEntity;
import me.quincu.quinculandnodes.node.war.WarManager;
import me.quincu.quinculandnodes.util.StringUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.Consumer;

public class NodeDeclareWarMenu extends Menu {
    @Override
    public String name() {
        return "nodeDeclareWar";
    }

    public Inventory open(Player player, Node defender, WarEntity attacker){
        String defenderS = "none";
        String attackerS = "none";
        if (defender != null){
            defenderS = defender.getName().toLowerCase();
        }
        if (attacker != null){
            attackerS = attacker.toString();
        }
        String data = attackerS + ":" + defenderS;
        return open(player, data);
    }

    @Override
    public Inventory open(Player player, String data) {
        //data: WarEntityString:DefendingID
        WarEntity attacking = null;
        Node defending = null;

        if (data != null){
            if (!data.equalsIgnoreCase("none")){
                String[] d = data.split(":");
                String wE = d[0];
                String aT = d[1];

                if (!wE.equalsIgnoreCase("none")){
                    attacking = WarEntity.fromString(wE);
                }

                if (!aT.equalsIgnoreCase("none")){
                    defending = QuincuLandNodes.t.getNodeManager().getNode(aT);
                }
            }
        }

        Inventory inv = Bukkit.createInventory(player, 54, StringUtil.color("&4Declare Nodes War"));

        for (int i = 0; i < 54; i++){
            inv.setItem(i, getVoid());
        }

        inv.setItem(0, getReq1(player, defending != null));
        inv.setItem(27, getReq2(player, attacking != null));
        inv.setItem(45, getReq3());
        inv.setItem(49, getDeclarationItem(attacking, defending));

        ArrayList<Node> defendingNodes = getDefendingClaims(player);

        for (int i = 1; i < 18; i++){
            try {
                int index = i - 1;
                Node node = defendingNodes.get(index);

                if (defending != null && defending.getName().equalsIgnoreCase(node.getName())){
                    inv.setItem(i, getNodeDefending(node, true));
                }else {
                    inv.setItem(i, getNodeDefending(node, false));
                }
            }catch (IndexOutOfBoundsException e){
                break;
            }
        }

        for (int i = 1; i < 18; i++){
            try {
                int index = i - 1;
                Node node = defendingNodes.get(index);

                if (defending != null && defending.getName().equalsIgnoreCase(node.getName())){
                    inv.setItem(i, getNodeDefending(node, true));
                }else {
                    inv.setItem(i, getNodeDefending(node, false));
                }
            }catch (IndexOutOfBoundsException e){
                break;
            }
        }

        ArrayList<WarEntity> attackingEntities = getAttackingClaims(player);
        for (int i = 28; i < 36; i++){
            try {
                int index = i - 28;
                WarEntity entity = attackingEntities.get(index);

                if (attacking != null && attacking.toString().equalsIgnoreCase(entity.toString())){
                    inv.setItem(i, getEntityAttacking(entity, true));
                }else {
                    inv.setItem(i, getEntityAttacking(entity, false));
                }
            }catch (IndexOutOfBoundsException e){
                break;
            }
        }

        return inv;
    }

    private ItemStack getReq1(Player player, boolean fulfilled){

        String title = StringUtil.color("&fWho To Attack?");

        List<String> lore = new ArrayList<>();
        lore.add(StringUtil.color("&7"));
        lore.add(StringUtil.color("&fYou must select a &9Node"));
        lore.add(StringUtil.color("&fthat you wish to attack."));
        lore.add(StringUtil.color("&f"));

        String fulfilledString = "&a&lYES";
        if (!fulfilled){
            fulfilledString = "&c&lNO";
        }

        lore.add(StringUtil.color("&fRequirement 1: " + fulfilledString));

        ItemStack item = new IB(Material.SHIELD, title, lore, ItemFlag.HIDE_ATTRIBUTES).b(1);

        return item;
    }

    private ItemStack getReq2(Player player, boolean fulfilled){

        String title = StringUtil.color("&fChoose my claim");

        List<String> lore = new ArrayList<>();
        lore.add(StringUtil.color("&7"));
        lore.add(StringUtil.color("&fYou must select a &2Land"));
        lore.add(StringUtil.color("&for &9Node &fthat you own"));
        lore.add(StringUtil.color("&fwith more chunks than the"));
        lore.add(StringUtil.color("&fenemy."));
        lore.add(StringUtil.color("&f"));
        lore.add(StringUtil.color("&6Owned&f: " + getAttackingClaims(player).size()));
        lore.add(StringUtil.color("&f"));

        String fulfilledString = "&a&lYES";
        if (!fulfilled){
            fulfilledString = "&c&lNO";
        }

        lore.add(StringUtil.color("&fRequirement 2: " + fulfilledString));

        ItemStack item = new IB(Material.IRON_SWORD, title, lore, ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ADDITIONAL_TOOLTIP).b(1);

        return item;
    }

    private ItemStack getReq3(){

        String title = StringUtil.color("&fVulnerability");

        List<String> lore = new ArrayList<>();
        lore.add(StringUtil.color("&7"));
        lore.add(StringUtil.color("&fYou can only start a"));
        lore.add(StringUtil.color("&fwar from &e3:30 PM EST&f"));
        lore.add(StringUtil.color("&fto &e5:30 PM EST &fon the"));
        lore.add(StringUtil.color("&fweekdays, or from"));
        lore.add(StringUtil.color("&e10:30 AM EST &fto"));
        lore.add(StringUtil.color("&f&e3:30 PM EST &fon the"));
        lore.add(StringUtil.color("&fweekends."));
        lore.add(StringUtil.color("&7"));
        lore.add(StringUtil.color("&e12:15 PM - 5:00 PM Today"));
        lore.add(StringUtil.color("&7"));

        WarManager wm = QuincuLandNodes.t.getNodeManager().getWarManager();

        String time = wm.getTimeRn().format(DateTimeFormatter.ofPattern("h:mm a"));

        String fulfilled = "&c&lNO";
        //QuincuLandNodes.t.getLogger().warning("start milli - " + wm.getStartVuln().toInstant().toEpochMilli());
        //QuincuLandNodes.t.getLogger().warning("rn milli - " + wm.getTimeRn().toInstant().toEpochMilli());
        //QuincuLandNodes.t.getLogger().warning("end milli - " + wm.getEndVuln().toInstant().toEpochMilli());
        //QuincuLandNodes.t.getLogger().warning("a - 1");
        if (wm.getTimeRn().toInstant().toEpochMilli() > wm.getStartVuln().toInstant().toEpochMilli()){
            //QuincuLandNodes.t.getLogger().warning("b - 1");
            if (wm.getTimeRn().toInstant().toEpochMilli() < wm.getEndVuln().toInstant().toEpochMilli()){
                //QuincuLandNodes.t.getLogger().warning("c - 1");
                fulfilled = "&a&lYES";
            }
        }
        if (wm.getTimeRn().toInstant().toEpochMilli() > wm.getStartVuln().toInstant().toEpochMilli() && wm.getTimeRn().toInstant().toEpochMilli() < wm.getEndVuln().toInstant().toEpochMilli()){
            //QuincuLandNodes.t.getLogger().warning("d - 1");
        }

        lore.add(StringUtil.color("&fTime: &e" + time));
        lore.add(StringUtil.color("&fRequirement 3: " + fulfilled));

        ItemStack item = new IB(Material.CLOCK, title, lore, ItemFlag.HIDE_ATTRIBUTES).b(1);

        return item;
    }

    private ItemStack getNodeDefending(Node node, boolean selected){

        String title = StringUtil.color("&9Node &2" + node.getName());

        if (selected){
            title = title + " " + StringUtil.color("&6(Selected)");
        }

        List<String> lore = new ArrayList<>();
        lore.add(StringUtil.color("&7"));
        lore.add(StringUtil.color("&aChunks&f: " + node.getChunks().size()));
        lore.add(StringUtil.color("&6Reward&f: " + node.getNodePayout().getMaterial().toString()));
        lore.add(StringUtil.color("&4Owner&f: " + node.getOwnerUsername()));

        Material material = Material.STONE_BUTTON;
        if (selected){
            material = Material.IRON_INGOT;
        }

        ItemStack it =  new IB(material, title, lore, ItemFlag.HIDE_ATTRIBUTES).b(1);
        NBTItem nbtItem = new NBTItem(it);
        nbtItem.setString("GuiAction", "selectDefender");
        nbtItem.setString("defender", node.getName().toLowerCase());
        return nbtItem.getItem();
    }

    private ItemStack getEntityAttacking(WarEntity warEntity, boolean selected){

        String title = StringUtil.color("&9Node &2" + warEntity.getName());
        if (warEntity.getType() == WarEntity.Type.LAND){
            title = StringUtil.color("&2Land " + warEntity.getName());
        }

        if (selected){
            title = title + " " + StringUtil.color("&6(Selected)");
        }

        List<String> lore = new ArrayList<>();
        lore.add(StringUtil.color("&7"));
        lore.add(StringUtil.color("&aChunks&f: " + warEntity.getChunks()));
        lore.add(StringUtil.color("&4Owner&f: " + Bukkit.getOfflinePlayer(warEntity.getOwner()).getName()));

        Material material = Material.STONE_BUTTON;
        if (selected){
            material = Material.GOLD_INGOT;
        }

        ItemStack it =  new IB(material, title, lore, ItemFlag.HIDE_ATTRIBUTES).b(1);
        NBTItem nbtItem = new NBTItem(it);
        nbtItem.setString("GuiAction", "selectAttacker");
        nbtItem.setString("attacker", warEntity.toString());
        return nbtItem.getItem();
    }

    private ItemStack getDeclarationItem(WarEntity attacking, Node defending){

        String title = StringUtil.color("&aSend Declaration");

        List<String> lore = new ArrayList<>();
        lore.add(StringUtil.color("&7"));
        lore.add(StringUtil.color("&fOnce all requirements are"));
        lore.add(StringUtil.color("&fmet, the war declaration"));
        lore.add(StringUtil.color("&fcan be sent with this!"));
        lore.add(StringUtil.color("&7"));


        WarManager wm = QuincuLandNodes.t.getNodeManager().getWarManager();
        String fulfilled3 = "&c&lNO";
        boolean timeBool = false;
        if (wm.getTimeRn().toInstant().toEpochMilli() > wm.getStartVuln().toInstant().toEpochMilli() && wm.getTimeRn().toInstant().toEpochMilli() < wm.getEndVuln().toInstant().toEpochMilli()){
            fulfilled3 = "&a&lYES";
            timeBool = true;
        }

        //FOR TESTING
        //fulfilled3 = "&a&lYES";
        //timeBool = true;

        String fulfilled1 = "&c&lNO";
        if (defending != null){
            fulfilled1 = "&a&lYES";
        }

        String fulfilled2 = "&c&lNO";
        if (attacking != null){
            if (defending == null){
                fulfilled2 = "&a&lYES";
            }else {
                if (attacking.getChunks() > defending.getChunks().size()) {
                    fulfilled2 = "&a&lYES";
                }
            }
        }

        lore.add(StringUtil.color("&fRequirement #1: " + fulfilled1));
        lore.add(StringUtil.color("&fRequirement #2: " + fulfilled2));
        lore.add(StringUtil.color("&fRequirement #3: " + fulfilled3));
        lore.add(StringUtil.color("&7"));

        lore.add(StringUtil.color("&9CLICK&f: Confirm Declaration"));

        ItemStack rawItem = new IB(Material.EMERALD, title, lore, ItemFlag.HIDE_ATTRIBUTES).b(1);

        NBTItem nbtItem = new NBTItem(rawItem);

        String attack = "none";
        if (attacking != null){
            attack = attacking.toString();
        }

        String defend = "none";
        if (defending != null){
            defend = defending.getName().toLowerCase();
        }

        nbtItem.setBoolean("timePassed", timeBool);
        nbtItem.setString("attacking", attack);
        nbtItem.setString("defending", defend);
        nbtItem.setString("GuiAction", "declareWar");

        return nbtItem.getItem();
    }

    private ItemStack getVoid(){
        return new IB(Material.GRAY_STAINED_GLASS_PANE, StringUtil.color("&7 "), new ArrayList<>(), ItemFlag.HIDE_ATTRIBUTES).b(1);
    }

    @Override
    public boolean isMenu(InventoryView view, Player player) {
        return view.getTitle().equalsIgnoreCase(StringUtil.color("&4Declare Nodes War"));
    }

    public WarEntity getAttacker(Inventory openedInv){
        ItemStack mainItem = openedInv.getItem(49);
        NBTItem nbtItem = new NBTItem(mainItem);
        String string = nbtItem.getString("attacking");
        if (string.equalsIgnoreCase("none")) return null;
        return WarEntity.fromString(string);
    }

    public Node getDefender(Inventory openedInv){
        ItemStack mainItem = openedInv.getItem(49);
        NBTItem nbtItem = new NBTItem(mainItem);
        String string = nbtItem.getString("defending");
        if (string.equalsIgnoreCase("none")) return null;
        return QuincuLandNodes.t.getNodeManager().getNode(string);
    }

    @Override
    public HashMap<String, Consumer<Player>> getActions(ClickType clickType, ItemStack clicked) {
        HashMap<String, Consumer<Player>> actions = new HashMap<>();

        NBTItem nbtItem = new NBTItem(clicked);

        actions.put("selectAttacker", new Consumer<Player>() {
            @Override
            public void accept(Player player) {
                Node defender = getDefender(player.getOpenInventory().getTopInventory());
                WarEntity attackingEntity = WarEntity.fromString(nbtItem.getString("attacker"));
                Inventory newInv = open(player, defender, attackingEntity);
                for (int i = 0; i < 54; i++){
                    player.getOpenInventory().getTopInventory().setItem(i, newInv.getItem(i));
                }
            }
        });

        actions.put("selectDefender", new Consumer<Player>() {
            @Override
            public void accept(Player player) {
                Node defendingEntity = QuincuLandNodes.t.getNodeManager().getNode(nbtItem.getString("defender"));
                WarEntity attacker = getAttacker(player.getOpenInventory().getTopInventory());
                Inventory newInv = open(player, defendingEntity, attacker);
                for (int i = 0; i < 54; i++){
                    player.getOpenInventory().getTopInventory().setItem(i, newInv.getItem(i));
                }
            }
        });

        actions.put("declareWar", new Consumer<Player>() {
            @Override
            public void accept(Player player) {
                boolean timeBool = nbtItem.getBoolean("timePassed");
                if (!timeBool){
                    player.sendMessage(ChatColor.RED + "You cannot declare war outside the vuln windows!");
                    return;
                }

                String data = nbtItem.getString("attacking") + ":" + nbtItem.getString("defending");
                player.closeInventory();
                player.openInventory(MenuManager.get("nodeWarConfirm").open(player, data));
            }
        });

        return actions;
    }

    @Override
    public Consumer<Player> onClose() {
        return null;
    }

    public ArrayList<WarEntity> getAttackingClaims(Player player){
        ArrayList<WarEntity> warEntities = new ArrayList<>();

        for (Node n : QuincuLandNodes.t.getNodeManager().getNodes()){
            if (n.getOwner().equals(player.getUniqueId())) {
                if (n.getWar() == null) {
                    warEntities.add(new WarEntity(WarEntity.Type.NODE, null, n));
                }
            }
        }

        for (Land l : QuincuLandNodes.t.getLands().getLandPlayer(player.getUniqueId()).getLands()){
            if (QuincuLandNodes.t.getConfig().getBoolean("onlyCamps")){
                if (l.getLandType() != LandType.CAMP) continue;
            }
            //if (QuincuLandNodes.t.getConfig().getInt("minChunks") > 0){
            //    int reqChunks = QuincuLandNodes.t.getConfig().getInt("minChunks");
            //    if (l.getContainer(Bukkit.getWorld("world")).getChunks().size() < reqChunks){
            //        continue; // not enough chunks
            //    }
            //}
            if (l.getOwnerUID().equals(player.getUniqueId())) {
                if (!QuincuLandNodes.t.getNodeManager().getWarManager().isLandAtWar(l)) {
                    warEntities.add(new WarEntity(WarEntity.Type.LAND, l, null));
                }
            }
        }

        return warEntities;
    }

    public ArrayList<Node> getDefendingClaims(Player player){
        ArrayList<Node> defending = new ArrayList<>();


        for (Node n : QuincuLandNodes.t.getNodeManager().getNodes()){
            if (!n.getOwner().equals(player.getUniqueId())) {
                if (n.getWar() == null) {
                    defending.add(n);
                }
            }
        }

        return defending;
    }


}
