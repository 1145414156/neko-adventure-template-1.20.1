package com.nekoadventure.impl.item.other;

import com.nekoadventure.api.tool.NekoAdventureConstants;
import com.nekoadventure.impl.client.ShiftKeyHelper;
import com.nekoadventure.impl.entity.missile.MissileEntity;
import com.nekoadventure.impl.item.ModItems;
import com.nekoadventure.impl.item.nekoItem.AbstractNekoItem;
import com.nekoadventure.impl.item.nekoItem.attackTypeItem.AbstractNekoAttackItem;
import com.nekoadventure.impl.item.nekoItem.attackTypeItem.AbstractNekoSpecificItem;
import com.nekoadventure.impl.item.nekoItem.functionTypeItem.functionItems.AbstractNekoFunctionItem;
import com.nekoadventure.impl.network.item.NekoPackageDataNetworking;
import com.nekoadventure.impl.other.itemApart.NekoPackageDataManager;
import com.nekoadventure.api.tool.mazeapart.MazeDataManager;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ClickType;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionType;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class NekoPackageItem extends Item {

    //0=调试模式，1=未完成地牢，2=完成地牢
    public static final String FINISHED_KEY = "getIsFinished";

    private static final UUID HEALTH_MODIFIER_UUID = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
    private static final UUID SPEED_MODIFIER_UUID = UUID.fromString("550e8400-e29b-41d4-a716-446655440001");
    private static final UUID STRENGTH_MODIFIER_UUID = UUID.fromString("550e8400-e29b-41d4-a716-446655440002");
    private static final UUID ATTACK_SPEED_MODIFIER_UUID = UUID.fromString("550e8400-e29b-41d4-a716-446655440003");

    public NekoPackageItem(Settings settings) {
        super(settings.maxCount(1).rarity(Rarity.EPIC));
    }

    @Override
    public boolean onStackClicked(ItemStack stack, Slot slot, ClickType clickType, PlayerEntity player) {
        if (getIsFinished(stack)==2) {
            return false;
        }
        if (clickType == ClickType.RIGHT && !player.isSneaking()) {
            ItemStack slotStack = slot.getStack();
            if (!slotStack.isEmpty()) {
                if (slotStack.getItem() instanceof AbstractNekoItem) {
                    {
                        addToBag(stack, slotStack);
                        slotStack.decrement(1);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, world, entity, slot, selected);
        //未通关的纸盒离开迷宫维度时，且迷宫内没有玩家的时候，非创造模式玩家将自动清除（通关后的纸盒保留，但功能被禁用）
        if (world instanceof ServerWorld serverWorld && getIsFinished(stack)==1
                && !isMazeDimension(serverWorld) && hasNoPlayerInMaze(serverWorld)
                && entity instanceof PlayerEntity player && !player.isCreative()) {
            stack.decrement(1);
            return;
        }
        //通关的纸盒进入维度，且玩家为生存模式会被自动清除
        if (world instanceof ServerWorld serverWorld&& getIsFinished(stack)==2&&
                entity instanceof PlayerEntity player && !player.isCreative()&& isMazeDimension(serverWorld)){
            stack.decrement(1);
        }
    }

    //这个方法是在服务端玩家tick中统一计算并应用纸盒数据
    public static void tickPlayer(PlayerEntity player) {
        if (player.getWorld().isClient()) {
            return;
        }
        EntityAttributeInstance damageAttr = player.getAttributeInstance(
                EntityAttributes.GENERIC_ATTACK_DAMAGE
        );
        EntityAttributeInstance speedAttr = player.getAttributeInstance(
                EntityAttributes.GENERIC_MOVEMENT_SPEED
        );
        EntityAttributeInstance healthAttr = player.getAttributeInstance(
                EntityAttributes.GENERIC_MAX_HEALTH
        );
        EntityAttributeInstance attackSpeedAttr = player.getAttributeInstance(
                EntityAttributes.GENERIC_ATTACK_SPEED
        );

        if (isCanUseNekoPackage(player)) {
            NekoPackageDataManager.PlayerNekoData data = NekoPackageDataManager.getOrCreate(player);

            if (data.recycleTime < 100) {
                data.recycleTime++;
            }
            if (data.recycle || data.recycleTime >= 100) {
                Arrays.fill(data.nekoData, 0.0);
                addNekoItemData(player);
                applyData(player, damageAttr, speedAttr, healthAttr, attackSpeedAttr);
            }
            applyFunction(getNekoPackage(player), player, 1);
            NekoPackageDataManager.decayTickData(player);
            applySpecificTick(getNekoPackage(player), player);
        } else {
            NekoPackageDataManager.PlayerNekoData data = NekoPackageDataManager.get(player);
            if (data != null) {
                Arrays.fill(data.nekoData, 0.0);
                clearPlayerAttributeInstance(damageAttr, speedAttr, healthAttr, attackSpeedAttr);
            }
        }
    }

    //这个方法是用来添加数值的
    private static void addNekoItemData(PlayerEntity player) {
        {
            NekoPackageDataManager.PlayerNekoData data = NekoPackageDataManager.getOrCreate(player);
            ArrayList items= getNekoItems(NekoPackageItem.getNekoPackage(player),true,0);
            for (Object item : items) {
                AbstractNekoItem nekoItem = (AbstractNekoItem) item;
                data.nekoData[0] += nekoItem.getHealth();
                data.nekoData[1] += nekoItem.getSpeed();
                data.nekoData[2] += nekoItem.getStrength();
                data.nekoData[3] += nekoItem.getAttackSpeed();
                data.nekoData[4] += nekoItem.getAttackRange();
                data.nekoData[5] += nekoItem.getAttackMultiplier();
                data.nekoData[6] += nekoItem.getAttackSpeedMultiplier();

            }
        }
    }
    //这个方法是用来应用数值到玩家身上
    private static void applyData(PlayerEntity player, EntityAttributeInstance damageAttr, EntityAttributeInstance speedAttr,
                           EntityAttributeInstance healthAttr, EntityAttributeInstance attackSpeedAttr) {
        NekoPackageDataManager.PlayerNekoData data = NekoPackageDataManager.getOrCreate(player);
        data.recycle = false;
        //重置计时，避免recycleTime达到100后每tick重复重算与发包
        data.recycleTime = 0;
        data.finalData[0]=data.nekoData[0]+data.otherData[0]+data.tickData[0];
        data.finalData[1]=data.nekoData[1]+data.otherData[1]+data.tickData[1];
        data.finalData[2]=data.nekoData[2]+data.otherData[2]+data.tickData[2];
        data.finalData[3]=data.nekoData[3]+data.otherData[3]+data.tickData[3];
        data.finalData[4]=data.nekoData[4]+data.otherData[4]+data.tickData[4];
        data.finalData[5]=data.nekoData[5]+data.otherData[5]+data.tickData[5];
        data.finalData[6]=data.nekoData[6]+data.otherData[6]+data.tickData[6];
        calculateData(data.finalData);
        clearPlayerAttributeInstance(damageAttr, speedAttr, healthAttr, attackSpeedAttr);
        // 生命值
        if (data.finalData[0] > 0) {
            EntityAttributeModifier healthModifier = new EntityAttributeModifier(
                    HEALTH_MODIFIER_UUID,
                    "Neko Package Health",
                    data.finalData[0],
                    EntityAttributeModifier.Operation.ADDITION
            );
            if (healthAttr != null) {
                healthAttr.addTemporaryModifier(healthModifier);
            }
        }
        // 速度值（*0.01）
        if (data.finalData[1] > 0) {
            EntityAttributeModifier speedModifier = new EntityAttributeModifier(
                    SPEED_MODIFIER_UUID,
                    "Neko Package Speed",
                   data.finalData[1]*0.01,
                    EntityAttributeModifier.Operation.ADDITION
            );
            if (speedAttr != null) {
                speedAttr.addTemporaryModifier(speedModifier);
            }
        }
        // 力量值
        EntityAttributeModifier strengthModifier = new EntityAttributeModifier(
                STRENGTH_MODIFIER_UUID,
                "Neko Package Strength",
                data.finalData[2],
                EntityAttributeModifier.Operation.ADDITION
        );
        if (damageAttr != null) {
            damageAttr.addTemporaryModifier(strengthModifier);
        }
        //攻速值（*0.2）
        EntityAttributeModifier attackSpeedModifier = new EntityAttributeModifier(
                ATTACK_SPEED_MODIFIER_UUID,
                "Neko Package AttackSpeed",
                data.finalData[3]*0.2,
                EntityAttributeModifier.Operation.ADDITION
        );
        if (attackSpeedAttr != null) {
            attackSpeedAttr.addTemporaryModifier(attackSpeedModifier);
        }
        if (player instanceof ServerPlayerEntity serverPlayer) {
            //发送当前楼层数据给client端
            int level = -1;
            if (serverPlayer.getWorld() instanceof ServerWorld serverWorld && isMazeDimension(serverWorld)) {
                MazeDataManager mazeDataManager = MazeDataManager.get(serverWorld);
                if (mazeDataManager != null) {
                    level = mazeDataManager.getLevelData();
                }
            }
            NekoPackageDataNetworking.sendToPlayer(serverPlayer, data.finalData, level);
        }
    }

    private static void calculateData(double[] data) {
        // [0]=health, [1]=speed, [2]=strength，[3]=attackSpeed,
        // [4]=attackRange,[5]=attackMultiplier,[6]=attackSpeedMultiplier

        //strength
        double strength = data[2];
        double attackMultiplier = data[5];
        if (attackMultiplier < 0 && strength < 0) {
            strength = -strength * attackMultiplier + strength;
        }
        else if (strength == 0) {
            strength = attackMultiplier;
        }
        else {
            strength = strength * attackMultiplier + strength;
        }
        data[2] = Math.max(strength, 0.1);

        // attackSpeed
        double attackSpeed = data[3];
        double attackSpeedMultiplier = data[6];

        if (attackSpeedMultiplier < 0 && attackSpeed < 0) {
            attackSpeed = -attackSpeed * attackSpeedMultiplier + attackSpeed;
        }
        else if (attackSpeed == 0) {
            attackSpeed += attackSpeedMultiplier;
        }
        else {
            attackSpeed = attackSpeed + attackSpeed * attackSpeedMultiplier;
        }
        data[3] = Math.min(NekoPackageDataManager.MAX_ATTACK_SPEED,Math.max(attackSpeed, -24));


        //attackRange
        data[4] = Math.max(Math.min(data[4], NekoPackageDataManager.MAX_ATTACK_RANGE), 4);

        //speed
        data[1]= Math.max(Math.min(data[1], NekoPackageDataManager.MAX_SPEED), 0);
    }

    private static void clearPlayerAttributeInstance(EntityAttributeInstance damageAttr, EntityAttributeInstance speedAttr, EntityAttributeInstance healthAttr, EntityAttributeInstance attackSpeedAttr) {
        if (damageAttr != null) {
            damageAttr.removeModifier(STRENGTH_MODIFIER_UUID);
        }
        if (speedAttr != null) {
            speedAttr.removeModifier(SPEED_MODIFIER_UUID);
        }
        if (healthAttr != null) {
            healthAttr.removeModifier(HEALTH_MODIFIER_UUID);
        }
        if (attackSpeedAttr != null) {
            attackSpeedAttr.removeModifier(ATTACK_SPEED_MODIFIER_UUID);
        }
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        super.appendTooltip(stack, world, tooltip, context);
        if (ShiftKeyHelper.isShiftDown()) {
            tooltip.add(Text.of("用鼠标提起该物品，同时对着一些奇怪的道具按下右键就能装载(参考1.21的收纳袋)"));
            tooltip.add(Text.of("记得将猫咪纸盒放在副手来应用数值"));
        }
        else {
            tooltip.add(Text.of("尝试将一些奇怪的道具塞入这里吧！"));
            tooltip.add(Text.of("按下shift键以了解更多"));
        }

    }

    /*=========================================================================================================
     * 这里是一条分界线，往上是这个物品本身需要的方法，往下是给其他物品使用的方法
     * 因为这个类是要给其他所有道具对应的方法所以就一股脑全部堆到这里了
     * 也不知道对不对，反正这么干我写代码也更方便，毕竟在这里改方法就行了
     ==========================================================================================================*/

    //这个方法是用来应用主攻击方式
    public static void applyMainAttackTypeItem(PlayerEntity player) {
        AbstractNekoAttackItem finalAttackMainItem = null;
        if (!isCanUseNekoPackage(player)) {return;}
        ItemStack stack = NekoPackageItem.getNekoPackage(player);
        NbtCompound nbt = stack.getOrCreateNbt();
        if (!nbt.contains("Items")) {
            nbt.put("Items", new NbtList());
        }
        NbtList items = nbt.getList("Items", NbtCompound.COMPOUND_TYPE);
        {

            for (int i = 0; i < items.size(); i++) {
                ItemStack itemStack = ItemStack.fromNbt(items.getCompound(i));
                if (itemStack.getItem() instanceof AbstractNekoAttackItem nekoAttackTypeItem) {
                    finalAttackMainItem= nekoAttackTypeItem;
                }
            }
            if (finalAttackMainItem != null) {
                finalAttackMainItem.changeMainAttackType(player,player.getYaw());
            }
        }
    }
    //按键触发的主要攻击入口
    public static void tryApplyMainAttackType(PlayerEntity player) {
        if (!isCanUseNekoPackage(player)) {return;}
        ItemStack stack = NekoPackageItem.getNekoPackage(player);
        if (!getNekoItems(stack, false, 3).isEmpty()) {
            applyMainAttackTypeItem(player);
        }
    }

    public static void applyOffAttackTypeItem(PlayerEntity player, MissileEntity missileEntity, float yaw) {
        AbstractNekoAttackItem finalAttackOffItem=null;
        AbstractNekoAttackItem finalAttackMainItem = null;
        if (!isCanUseNekoPackage(player)) {return;}
        ItemStack stack = NekoPackageItem.getNekoPackage(player);
        NbtCompound nbt = stack.getOrCreateNbt();
        if (!nbt.contains("Items")) {
            nbt.put("Items", new NbtList());
        }
        NbtList items = nbt.getList("Items", NbtCompound.COMPOUND_TYPE);
        {

            for (int i = 0; i < items.size(); i++) {
                ItemStack itemStack = ItemStack.fromNbt(items.getCompound(i));
                if (itemStack.getItem() instanceof AbstractNekoAttackItem nekoAttackTypeItem) {
                    finalAttackOffItem=finalAttackMainItem;
                    finalAttackMainItem= nekoAttackTypeItem;
                }
            }
            if (finalAttackOffItem != null) {
                finalAttackOffItem.changeOffAttackType(player,missileEntity,yaw);
            }

        }
    }

    public double getAttackRange(PlayerEntity player) {
        double[] finalData = NekoPackageDataManager.getFinalData(player);
        if (finalData == null || finalData[4] <= 0) {
            return 3;
        }
        return finalData[4];
    }
    public double getStrength(PlayerEntity player){
        double[] finalData = NekoPackageDataManager.getFinalData(player);
        if (finalData == null || finalData[2] <= 0) {
            return 1;
        }
        return finalData[2];
    }

    public double getAttackSpeed(PlayerEntity player){
        double[] finalData = NekoPackageDataManager.getFinalData(player);
        if (finalData == null || finalData[3] <= 0) {
            return 1;
        }
        return finalData[3];
    }

    public double[] getFinalData(PlayerEntity player){
        return NekoPackageDataManager.getFinalData(player);
    }

    public void addOtherData(PlayerEntity player, double[] otherData1) {
        NekoPackageDataManager.addOtherData(player, otherData1);
    }
    public void addTickData(PlayerEntity player,double[] tickData1) {
        NekoPackageDataManager.addTickData(player, tickData1);
    }

    //这个方法是用来提取物品的
    //这里的boolean是判断道具是否可重复
    //getType=0:拿全部道具,=1:拿特效类道具,=3:拿改变攻击类道具，=4:拿功能类道具
    public static ArrayList<AbstractNekoItem> getNekoItems(ItemStack stack, boolean isRepeatable, int getType) {
        if (stack.getItem()!=ModItems.NEKO_PACKAGE){return new ArrayList<>();}
        ArrayList<AbstractNekoItem> nekoItems = new ArrayList<>();
        NbtCompound nbt = stack.getOrCreateNbt();
        if (!nbt.contains("Items")) {nbt.put("Items", new NbtList());}
        NbtList items = nbt.getList("Items", NbtCompound.COMPOUND_TYPE);
        {
            for (int i = 0; i < items.size(); i++) {
                ItemStack itemStack = ItemStack.fromNbt(items.getCompound(i));
                if (getType==0) {
                    if (itemStack.getItem() instanceof AbstractNekoItem abstractNekoItem) {
                        nekoItems.add(abstractNekoItem);
                    }
                }
                else if (getType==1) {
                    if (itemStack.getItem() instanceof AbstractNekoSpecificItem abstractNekoItem) {
                        nekoItems.add(abstractNekoItem);
                    }
                }
                else if (getType==3) {
                    if (itemStack.getItem() instanceof AbstractNekoAttackItem abstractNekoItem) {
                        nekoItems.add(abstractNekoItem);
                    }
                }
                else if (getType==4) {
                    if (itemStack.getItem() instanceof AbstractNekoFunctionItem nekoFunctionItem) {
                        nekoItems.add(nekoFunctionItem);
                    }
                }
            }
        }
        if (isRepeatable) {
            return nekoItems;
        } else {
            return new ArrayList<>(new LinkedHashSet<>(nekoItems));
        }
    }
    //这个方法是用来获取nekoPackage是否含有指定的物品
    /**@return true=拥有，false=未拥有
     **/
    public boolean isHaveNekoItem(ItemStack stack, AbstractNekoItem scanNekoItem) {
        ArrayList<AbstractNekoItem> abstractNekoItems= getNekoItems(stack,false,0);
        return abstractNekoItems.contains(scanNekoItem);
    }

    //这个方法主要是用来调用纸盒里所有FunctionItem的方法，1代表tickFunction方法，2代表HurtFunctionItem方法
    //直接遍历纸盒内保存的物品堆（含各自nbt），道具修改自身nbt后写回纸盒
    /**@return true=可以执行免伤效果;false=不能执行免伤效果
     **/
    public static boolean applyFunction(ItemStack bag, PlayerEntity player, int choose){
        boolean z=false;
        if (bag.getItem()!=ModItems.NEKO_PACKAGE){return false;}
        NbtCompound nbt = bag.getOrCreateNbt();
        if (!nbt.contains("Items")) {nbt.put("Items", new NbtList());}
        NbtList items = nbt.getList("Items", NbtCompound.COMPOUND_TYPE);
        Set<Item> processed = new LinkedHashSet<>();
        boolean changed = false;
        for (int i = 0; i < items.size(); i++) {
            ItemStack itemStack = ItemStack.fromNbt(items.getCompound(i));
            if (!(itemStack.getItem() instanceof AbstractNekoFunctionItem nekoFunctionItem)) {continue;}
            if (!processed.add(nekoFunctionItem)) {continue;}
            NbtCompound before = copyItemNbt(itemStack);
            if (choose==1){
                nekoFunctionItem.applyTickFunction(player, itemStack);
            }
            else if (choose==2){
                if (nekoFunctionItem.applyDamagedFunction(player, itemStack)) {
                    z=true;
                }
            }
            if (writeBackItemStack(items, i, itemStack, before)) {
                changed = true;
            }
        }
        if (changed) {
            nbt.put("Items", items);
            bag.setNbt(nbt);
        }
        return z;
    }

    //用来触发纸盒里所有特效类道具的受伤效果（按道具唯一性倒序，与旧逻辑一致），修改后的nbt写回纸盒
    public static void applySpecificItems(ItemStack bag, PlayerEntity player, LivingEntity target) {
        if (bag.getItem()!=ModItems.NEKO_PACKAGE){return;}
        NbtCompound nbt = bag.getOrCreateNbt();
        if (!nbt.contains("Items")) {nbt.put("Items", new NbtList());}
        NbtList items = nbt.getList("Items", NbtCompound.COMPOUND_TYPE);
        List<Integer> indexes = new ArrayList<>();
        Set<Item> seen = new LinkedHashSet<>();
        for (int i = 0; i < items.size(); i++) {
            ItemStack itemStack = ItemStack.fromNbt(items.getCompound(i));
            if (itemStack.getItem() instanceof AbstractNekoSpecificItem && seen.add(itemStack.getItem())) {
                indexes.add(i);
            }
        }
        boolean changed = false;
        for (int k = indexes.size() - 1; k >= 0; k--) {
            int index = indexes.get(k);
            ItemStack itemStack = ItemStack.fromNbt(items.getCompound(index));
            if (!(itemStack.getItem() instanceof AbstractNekoSpecificItem specificItem)) {continue;}
            NbtCompound before = copyItemNbt(itemStack);
            specificItem.applySpecificItem(player, target, itemStack);
            if (writeBackItemStack(items, index, itemStack, before)) {
                changed = true;
            }
        }
        if (changed) {
            nbt.put("Items", items);
            bag.setNbt(nbt);
        }
    }

    //用来触发纸盒里所有特效类道具的每tick计算，修改后的nbt写回纸盒
    public static void applySpecificTick(ItemStack bag, PlayerEntity player) {
        if (bag.getItem()!=ModItems.NEKO_PACKAGE){return;}
        NbtCompound nbt = bag.getOrCreateNbt();
        if (!nbt.contains("Items")) {nbt.put("Items", new NbtList());}
        NbtList items = nbt.getList("Items", NbtCompound.COMPOUND_TYPE);
        Set<Item> processed = new LinkedHashSet<>();
        boolean changed = false;
        for (int i = 0; i < items.size(); i++) {
            ItemStack itemStack = ItemStack.fromNbt(items.getCompound(i));
            if (!(itemStack.getItem() instanceof AbstractNekoSpecificItem specificItem)) {continue;}
            if (!processed.add(specificItem)) {continue;}
            NbtCompound before = copyItemNbt(itemStack);
            specificItem.calculateOnTick(player, itemStack);
            if (writeBackItemStack(items, i, itemStack, before)) {
                changed = true;
            }
        }
        if (changed) {
            nbt.put("Items", items);
            bag.setNbt(nbt);
        }
    }

    private static NbtCompound copyItemNbt(ItemStack itemStack) {
        NbtCompound nbt = itemStack.getNbt();
        return nbt == null ? null : nbt.copy();
    }

    private static boolean writeBackItemStack(NbtList items, int index, ItemStack itemStack, NbtCompound before) {
        if (Objects.equals(before, itemStack.getNbt())) {
            return false;
        }
        NbtCompound itemNbt = new NbtCompound();
        itemStack.writeNbt(itemNbt);
        items.set(index, itemNbt);
        return true;
    }

    //添加物品
    public static void addToBag(ItemStack bag, ItemStack item) {
        NbtCompound nbt = bag.getOrCreateNbt();
        NbtList items = nbt.getList("Items", NbtCompound.COMPOUND_TYPE);
        NbtCompound itemNbt = new NbtCompound();

        item.writeNbt(itemNbt);
        items.add(itemNbt);
        nbt.put("Items", items);
        bag.setNbt(nbt);
    }

    @Override
    public ItemStack getDefaultStack() {
        ItemStack stack = super.getDefaultStack();
        stack.getOrCreateNbt().putInt(FINISHED_KEY, 1);
        return stack;
    }

    public void setFinished(ItemStack stack, int count) {
        stack.getOrCreateNbt().putInt(FINISHED_KEY, count);
    }

    public static int getIsFinished(ItemStack stack) {
        NbtCompound nbt = stack.getNbt();
        if (nbt==null){
            return 2;
        }
        return nbt.getInt(FINISHED_KEY);
    }

    private static boolean isMazeDimension(ServerWorld world) {
        TagKey<DimensionType> isMazeTag = TagKey.of(
                RegistryKeys.DIMENSION_TYPE,
                new Identifier(NekoAdventureConstants.MOD_ID, "is_maze")
        );
        return world.getDimensionEntry().isIn(isMazeTag);
    }

    //这个方法是用来判断所有的迷宫维度内是否已经没有玩家
    private static boolean hasNoPlayerInMaze(ServerWorld world) {
        MinecraftServer server = world.getServer();
        for (ServerWorld serverWorld : server.getWorlds()) {
            if (isMazeDimension(serverWorld) && !serverWorld.getPlayers().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    //这个方法是检测纸盒是否在对应位置的统一调度
    public static boolean isCanUseNekoPackage(PlayerEntity player){
        ItemStack nekoPackageStack =getNekoPackage(player);
        return nekoPackageStack.getItem() instanceof NekoPackageItem&&NekoPackageItem.getIsFinished(nekoPackageStack)!=2;
    }
    //这个方法是用来获取纸盒的统一调度
    public static ItemStack getNekoPackage(PlayerEntity player) {
        return player.getOffHandStack();
    }
}
