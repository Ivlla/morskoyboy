package org.acivllas.morskoyboy;

import org.acivllas.morskoyboy.network.map.OilMapPacket;
import org.acivllas.morskoyboy.network.map.OilSettingsPacket;
import org.acivllas.morskoyboy.block.*;
import org.acivllas.morskoyboy.block.entity.*;
import org.acivllas.morskoyboy.client.TerminalScreen;
import org.acivllas.morskoyboy.client.model.*;
import org.acivllas.morskoyboy.client.renderer.*;
import org.acivllas.morskoyboy.menu.TerminalMenu;
import org.acivllas.morskoyboy.network.*;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.tags.FluidTags;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(MorskoyBoy.MODID)
public class MorskoyBoy {
    public static final String MODID = "morskoyboy";

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MODID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, MODID);
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, MODID);

    // ==========================================
    // ПРЕДМЕТЫ
    // ==========================================
    public static final RegistryObject<Item> WALKIE_TALKIE = ITEMS.register("walkie_talkie",
            () -> new org.acivllas.morskoyboy.item.RadioItem(new Item.Properties().stacksTo(1)));

    // ==========================================
    // ЗВУКИ
    // ==========================================
    public static final RegistryObject<SoundEvent> OIL_RIG_START = SOUND_EVENTS.register("oil_rig_start",
            () -> SoundEvent.createFixedRangeEvent(new ResourceLocation(MODID, "oil_rig_start"), 96.0F));
    public static final RegistryObject<SoundEvent> OIL_RIG_RUNNING = SOUND_EVENTS.register("oil_rig_running",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MODID, "oil_rig_running")));
    public static final RegistryObject<SoundEvent> TERMINAL_BOOT = SOUND_EVENTS.register("terminal_boot",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MODID, "terminal_boot")));
    public static final RegistryObject<SoundEvent> RADIO_START = SOUND_EVENTS.register("radio_start",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MODID, "radio_start")));
    public static final RegistryObject<SoundEvent> RADIO_STOP = SOUND_EVENTS.register("radio_stop",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MODID, "radio_stop")));
    public static final RegistryObject<SoundEvent> TERMINAL_CLICK = SOUND_EVENTS.register("terminal_click",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MODID, "terminal_click")));
    public static final RegistryObject<SoundEvent> TERMINAL_IDLE = SOUND_EVENTS.register("terminal_idle",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MODID, "terminal_idle")));
    public static final RegistryObject<SoundEvent> CASINO_SPIN = SOUND_EVENTS.register("casino_spin",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MODID, "casino_spin")));
    public static final RegistryObject<SoundEvent> CASINO_WIN = SOUND_EVENTS.register("casino_win",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MODID, "casino_win")));
    public static final RegistryObject<SoundEvent> CASINO_LOSE = SOUND_EVENTS.register("casino_lose",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MODID, "casino_lose")));
    public static final RegistryObject<SoundEvent> ALARM_SOUND = SOUND_EVENTS.register("alarm_sound",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MODID, "alarm_sound")));

    // ==========================================
    // БЛОКИ
    // ==========================================
    public static final RegistryObject<Block> ALARM_BLOCK = BLOCKS.register("alarm_block",
            () -> new AlarmBlock(BlockBehaviour.Properties.copy(Blocks.STONE).strength(1.5F, 6.0F).noOcclusion()));

    // Неразрушимый Нефтеприёмник
    public static final RegistryObject<Block> OIL_RECEIVER = BLOCKS.register("oil_receiver",
            () -> new OilReceiverBlock(BlockBehaviour.Properties.copy(Blocks.BEDROCK).strength(-1.0F, 3600000.0F).noOcclusion()));

    public static final RegistryObject<Block> OIL_BARREL = BLOCKS.register("oil_barrel",
            () -> new org.acivllas.morskoyboy.block.OilBarrelBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS).noOcclusion()));

    public static final RegistryObject<Item> OIL_BARREL_ITEM = ITEMS.register("oil_barrel",
            () -> new org.acivllas.morskoyboy.item.OilBarrelItem(OIL_BARREL.get(), new Item.Properties().stacksTo(1)));

    // Точка
    public static final RegistryObject<Block> TEAM_FLAG = BLOCKS.register("team_flag",
            () -> new org.acivllas.morskoyboy.block.TeamFlagBlock(BlockBehaviour.Properties.copy(Blocks.OBSIDIAN).strength(15.0F, 1200.0F).noOcclusion().requiresCorrectToolForDrops()));
    // Неразрушимый Стеллаж
    public static final RegistryObject<Block> SHELVE_BLOCK = BLOCKS.register("shelve_block",
            () -> new org.acivllas.morskoyboy.block.ShelveBlock(BlockBehaviour.Properties.copy(Blocks.BEDROCK).strength(-1.0F, 3600000.0F).noOcclusion()));

    // Неразрушимый Рудоприёмник
    public static final RegistryObject<Block> ORE_RECEIVER = BLOCKS.register("ore_receiver",
            () -> new OreReceiverBlock(BlockBehaviour.Properties.copy(Blocks.BEDROCK).strength(-1.0F, 3600000.0F).noOcclusion()));

    public static final RegistryObject<Block> START_TRIGGER_BLOCK = BLOCKS.register("morskoyboystarttriger",
            () -> new MorskoyBoyStartTriggerBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)));

    // Блок спавна после начала игры (morskoyboystatrt_true)
    public static final RegistryObject<Block> POST_START_SPAWN_BLOCK = BLOCKS.register("morskoyboystatrt_true",
            () -> new PostStartSpawnBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)));

    // Блок спавна до начала игры (лобби)
    public static final RegistryObject<Block> PRE_START_SPAWN_BLOCK = BLOCKS.register("pre_start_spawn_block",
            () -> new PreStartSpawnBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)));

    // Неразрушимый Терминал
    public static final RegistryObject<Block> TERMINAL_BLOCK = BLOCKS.register("terminal_block",
            () -> new TerminalBlock(BlockBehaviour.Properties.copy(Blocks.BEDROCK).strength(-1.0F, 3600000.0F).noOcclusion()));

    public static final RegistryObject<Block> OIL_ERUPTION_BLOCK = BLOCKS.register("oil_eruption_block",
            () -> new org.acivllas.morskoyboy.block.OilEruptionBlock(BlockBehaviour.Properties.copy(Blocks.STONE).strength(-1.0F, 3600000.0F)));

    public static final RegistryObject<Block> CENTRAL_RIG = BLOCKS.register("central_oil_rig",
            () -> new OilEruptionBlock(BlockBehaviour.Properties.copy(Blocks.STONE).strength(-1, 3600000)));

    // Боковая нефтяная вышка: отдельная точка захвата, работает независимо от центральной.
    public static final RegistryObject<Block> SIDE_OIL_RIG = BLOCKS.register("side_oil_rig",
            () -> new OilEruptionBlock(BlockBehaviour.Properties.copy(Blocks.STONE).strength(-1, 3600000)));
    private static RegistryObject<Block> repairBlock(String name, org.acivllas.morskoyboy.data.RigSystem system) {
        return BLOCKS.register(name, () -> new RepairStationBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)
                .strength(-1, 3600000), system));
    }
    public static final RegistryObject<Block> PANEL = repairBlock("rig_panel", org.acivllas.morskoyboy.data.RigSystem.PANEL);
    public static final RegistryObject<Block> ENGINE = repairBlock("rig_engine", org.acivllas.morskoyboy.data.RigSystem.ENGINE);
    public static final RegistryObject<Block> VALVE = repairBlock("rig_valve", org.acivllas.morskoyboy.data.RigSystem.VALVE);
    public static final RegistryObject<Block> FUSE_SOCKET = BLOCKS.register("fuse_socket",
            () -> new FuseSocketBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).strength(-1, 3600000).noOcclusion()));
    public static final RegistryObject<Block> OIL_COLLECTOR = BLOCKS.register("oil_collector",
            () -> new OilStationBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).strength(-1, 3600000).noOcclusion()));
    public static final RegistryObject<Block> OIL_SPEAKER = BLOCKS.register("oil_speaker",
            () -> new OilSpeakerBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).strength(-1, 3600000)));
    public static final RegistryObject<Item> RIG_FUSE = ITEMS.register("rig_fuse", () -> new Item(new Item.Properties().durability(org.acivllas.morskoyboy.data.OilFields.FUSE_TICKS)));

    public static final RegistryObject<Block> ADMIN_CONFIG_BLOCK = BLOCKS.register("admin_config_block",
            () -> new org.acivllas.morskoyboy.block.AdminConfigBlock(BlockBehaviour.Properties.copy(Blocks.COMMAND_BLOCK).strength(-1.0F, 3600000.0F)));

    public static final RegistryObject<Block> ENEMY_DETECTOR = BLOCKS.register("enemy_detector",
            () -> new EnemyDetectorBlock(BlockBehaviour.Properties.of().strength(2.0F)));

    public static final RegistryObject<BlockEntityType<EnemyDetectorBlockEntity>> ENEMY_DETECTOR_ENTITY =
            BLOCK_ENTITIES.register("enemy_detector", () -> BlockEntityType.Builder.of(
                    EnemyDetectorBlockEntity::new, ENEMY_DETECTOR.get()).build(null));

    public static final RegistryObject<Block> SUPPLY_DROP = BLOCKS.register("supply_drop", 
            () -> new org.acivllas.morskoyboy.block.SupplyDropBlock(BlockBehaviour.Properties.copy(Blocks.DIRT).strength(1.0F)));

    public static final RegistryObject<Block> DELIVERY_PAD = BLOCKS.register("delivery_pad",
            () -> new org.acivllas.morskoyboy.block.DeliveryPadBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)));

    // ==========================================
    // BLOCK ENTITIES
    // ==========================================
    public static final RegistryObject<BlockEntityType<AlarmBlockEntity>> ALARM_BLOCK_ENTITY = BLOCK_ENTITIES.register("alarm_block_entity",
            () -> BlockEntityType.Builder.of(AlarmBlockEntity::new, ALARM_BLOCK.get()).build(null));

    public static final RegistryObject<BlockEntityType<OilReceiverBlockEntity>> OIL_RECEIVER_ENTITY = BLOCK_ENTITIES.register("oil_receiver_entity",
            () -> BlockEntityType.Builder.of(OilReceiverBlockEntity::new, OIL_RECEIVER.get()).build(null));

    public static final RegistryObject<BlockEntityType<OilBarrelBlockEntity>> OIL_BARREL_ENTITY = BLOCK_ENTITIES.register("oil_barrel_entity",
            () -> BlockEntityType.Builder.of(OilBarrelBlockEntity::new, OIL_BARREL.get()).build(null));

    public static final RegistryObject<BlockEntityType<TeamFlagBlockEntity>> TEAM_FLAG_ENTITY = BLOCK_ENTITIES.register("team_flag_entity",
            () -> BlockEntityType.Builder.of(TeamFlagBlockEntity::new, TEAM_FLAG.get()).build(null));

    public static final RegistryObject<BlockEntityType<ShelveBlockEntity>> SHELVE_ENTITY = BLOCK_ENTITIES.register("shelve_entity",
            () -> BlockEntityType.Builder.of(ShelveBlockEntity::new, SHELVE_BLOCK.get()).build(null));

    public static final RegistryObject<BlockEntityType<OreReceiverBlockEntity>> ORE_RECEIVER_ENTITY = BLOCK_ENTITIES.register("ore_receiver_entity",
            () -> BlockEntityType.Builder.of(OreReceiverBlockEntity::new, ORE_RECEIVER.get()).build(null));

    public static final RegistryObject<BlockEntityType<MorskoyBoyStartTriggerBlockEntity>> START_TRIGGER_BLOCK_ENTITY = BLOCK_ENTITIES.register("start_trigger_entity",
            () -> BlockEntityType.Builder.of(MorskoyBoyStartTriggerBlockEntity::new, START_TRIGGER_BLOCK.get()).build(null));

    public static final RegistryObject<BlockEntityType<PostStartSpawnBlockEntity>> POST_START_SPAWN_ENTITY = BLOCK_ENTITIES.register("post_start_spawn_entity",
            () -> BlockEntityType.Builder.of(PostStartSpawnBlockEntity::new, POST_START_SPAWN_BLOCK.get()).build(null));

    public static final RegistryObject<BlockEntityType<PreStartSpawnBlockEntity>> PRE_START_SPAWN_ENTITY = BLOCK_ENTITIES.register("pre_start_spawn_entity",
            () -> BlockEntityType.Builder.of(PreStartSpawnBlockEntity::new, PRE_START_SPAWN_BLOCK.get()).build(null));

    public static final RegistryObject<BlockEntityType<TerminalBlockEntity>> TERMINAL_BLOCK_ENTITY = BLOCK_ENTITIES.register("terminal_block_entity",
            () -> BlockEntityType.Builder.of(TerminalBlockEntity::new, TERMINAL_BLOCK.get()).build(null));

    public static final RegistryObject<BlockEntityType<OilStationEntity>> OIL_STATION_ENTITY = BLOCK_ENTITIES.register("oil_station",
            () -> BlockEntityType.Builder.of(OilStationEntity::new, PANEL.get(), ENGINE.get(), VALVE.get(), FUSE_SOCKET.get(), OIL_COLLECTOR.get(), OIL_SPEAKER.get()).build(null));

    public static final RegistryObject<BlockEntityType<OilEruptionBlockEntity>> OIL_ERUPTION_ENTITY = BLOCK_ENTITIES.register("oil_eruption_entity",
            () -> BlockEntityType.Builder.of(OilEruptionBlockEntity::new, OIL_ERUPTION_BLOCK.get(), CENTRAL_RIG.get(), SIDE_OIL_RIG.get()).build(null));

    public static final RegistryObject<BlockEntityType<org.acivllas.morskoyboy.block.entity.SupplyDropBlockEntity>> SUPPLY_DROP_ENTITY = BLOCK_ENTITIES.register("supply_drop_entity",
            () -> BlockEntityType.Builder.of(org.acivllas.morskoyboy.block.entity.SupplyDropBlockEntity::new, SUPPLY_DROP.get()).build(null));

    public static final RegistryObject<BlockEntityType<DeliveryPadBlockEntity>> DELIVERY_PAD_ENTITY = BLOCK_ENTITIES.register("delivery_pad_entity",
            () -> BlockEntityType.Builder.of(DeliveryPadBlockEntity::new, DELIVERY_PAD.get()).build(null));

    // ==========================================
    // МЕНЮ (GUI CONTAINER TYPES)
    // ==========================================
    public static final RegistryObject<MenuType<org.acivllas.morskoyboy.menu.ShelveMenu>> SHELVE_MENU = MENUS.register("shelve_menu",
            () -> IForgeMenuType.create((windowId, inv, data) -> new org.acivllas.morskoyboy.menu.ShelveMenu(windowId, inv, data.readBlockPos())));

    public static final RegistryObject<MenuType<org.acivllas.morskoyboy.menu.RigMenu>> RIG_MENU = MENUS.register("rig_menu",
            () -> IForgeMenuType.create(org.acivllas.morskoyboy.menu.RigMenu::new));

    public static final RegistryObject<MenuType<TerminalMenu>> TERMINAL_MENU = MENUS.register("terminal_menu",
            () -> IForgeMenuType.create((windowId, inv, data) -> new TerminalMenu(windowId, inv, data.readBlockPos())));

    public static final RegistryObject<MenuType<org.acivllas.morskoyboy.menu.AdminConfigMenu>> ADMIN_CONFIG_MENU = MENUS.register("admin_config_menu",
            () -> IForgeMenuType.create(org.acivllas.morskoyboy.menu.AdminConfigMenu::new));

    // ==========================================
    // СЕТЕВОЙ КАНАЛ
    // ==========================================
    private static final String PROTOCOL_VERSION = "10";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private void configureBucketDispenser(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            var original = DispenserBlock.DISPENSER_REGISTRY.get(Items.BUCKET);
            DispenserBlock.registerBehavior(Items.BUCKET, (source, stack) -> {
                var target = source.getPos().relative(source.getBlockState().getValue(DispenserBlock.FACING));
                if (source.getLevel().getFluidState(target).is(FluidTags.LAVA)) return stack;
                return original.dispense(source, stack);
            });
        });
    }

    public MorskoyBoy() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        modEventBus.addListener(this::configureBucketDispenser);
        net.minecraftforge.fml.ModLoadingContext.get().registerConfig(net.minecraftforge.fml.config.ModConfig.Type.SERVER,
                org.acivllas.morskoyboy.config.BlockDrops.SPEC, "morskoyboy-block-drops.toml");
        org.acivllas.morskoyboy.config.MiningLoot.TYPES.register(modEventBus);
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        MENUS.register(modEventBus);
        SOUND_EVENTS.register(modEventBus);

        org.acivllas.morskoyboy.config.ModConfigManager.register();
        org.acivllas.morskoyboy.config.WorldEventConfig.load();
        org.acivllas.morskoyboy.config.RoleConfig.load();

        // Автоматическая регистрация BlockItem для всех блоков (кроме OIL_BARREL, у которого кастомный OilBarrelItem)
        BLOCKS.getEntries().forEach(block -> {
            if (block != OIL_BARREL) {
                ITEMS.register(block.getId().getPath(), () -> new BlockItem(block.get(), new Item.Properties()));
            }
        });

        MinecraftForge.EVENT_BUS.register(this);

        // Регистрация сетевых пакетов
        CHANNEL.registerMessage(99, OilMapPacket.class, OilMapPacket::encode, OilMapPacket::decode, OilMapPacket::handle,
                java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(97, OilSettingsPacket.class, OilSettingsPacket::encode, OilSettingsPacket::decode, OilSettingsPacket::handle,
                java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(98, OilSettingsPacket.Open.class, OilSettingsPacket.Open::encode, OilSettingsPacket.Open::decode, OilSettingsPacket.Open::handle,
                java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
        int packetId = 100;
        CHANNEL.registerMessage(packetId++, ClientboundSyncConfigsPacket.class, ClientboundSyncConfigsPacket::encode, ClientboundSyncConfigsPacket::decode, ClientboundSyncConfigsPacket::handle);
        CHANNEL.registerMessage(packetId++, ServerboundBuyKitsPacket.class, ServerboundBuyKitsPacket::encode, ServerboundBuyKitsPacket::decode, ServerboundBuyKitsPacket::handle);
        CHANNEL.registerMessage(packetId++, ServerboundTakeKitPacket.class, ServerboundTakeKitPacket::encode, ServerboundTakeKitPacket::decode, ServerboundTakeKitPacket::handle);
        CHANNEL.registerMessage(packetId++, ClientboundSyncKitsDataPacket.class, ClientboundSyncKitsDataPacket::encode, ClientboundSyncKitsDataPacket::decode, ClientboundSyncKitsDataPacket::handle);
        CHANNEL.registerMessage(packetId++, ServerboundTerminalActionPacket.class, ServerboundTerminalActionPacket::encode, ServerboundTerminalActionPacket::decode, ServerboundTerminalActionPacket::handle);
        CHANNEL.registerMessage(packetId++, ClientboundTeamBalancePacket.class, ClientboundTeamBalancePacket::encode, ClientboundTeamBalancePacket::decode, ClientboundTeamBalancePacket::handle);
        CHANNEL.registerMessage(packetId++, ClientboundCrewListPacket.class, ClientboundCrewListPacket::encode, ClientboundCrewListPacket::decode, ClientboundCrewListPacket::handle);
        CHANNEL.registerMessage(packetId++, ServerboundPromoteCommanderPacket.class, ServerboundPromoteCommanderPacket::encode, ServerboundPromoteCommanderPacket::decode, ServerboundPromoteCommanderPacket::handle);
        CHANNEL.registerMessage(packetId++, ClientboundDeliveryStatusPacket.class, ClientboundDeliveryStatusPacket::encode, ClientboundDeliveryStatusPacket::decode, ClientboundDeliveryStatusPacket::handle);
        CHANNEL.registerMessage(packetId++, ServerboundShopBuyPacket.class, ServerboundShopBuyPacket::encode, ServerboundShopBuyPacket::decode, ServerboundShopBuyPacket::handle);
        CHANNEL.registerMessage(packetId++, ClientboundCasinoResultPacket.class, ClientboundCasinoResultPacket::encode, ClientboundCasinoResultPacket::decode, ClientboundCasinoResultPacket::handle);
        CHANNEL.registerMessage(packetId++, ServerboundSetRolePacket.class, ServerboundSetRolePacket::encode, ServerboundSetRolePacket::decode, ServerboundSetRolePacket::handle);
        CHANNEL.registerMessage(packetId++, ClientboundSyncFlagsPacket.class, ClientboundSyncFlagsPacket::encode, ClientboundSyncFlagsPacket::decode, ClientboundSyncFlagsPacket::handle);
        CHANNEL.registerMessage(packetId++, ClientboundOpenRoleSelectionPacket.class, ClientboundOpenRoleSelectionPacket::encode, ClientboundOpenRoleSelectionPacket::decode, ClientboundOpenRoleSelectionPacket::handle);
        CHANNEL.registerMessage(packetId++, ServerboundChooseRolePacket.class, ServerboundChooseRolePacket::encode, ServerboundChooseRolePacket::decode, ServerboundChooseRolePacket::handle);
        CHANNEL.registerMessage(packetId++, org.acivllas.morskoyboy.network.ServerboundSelectRadioChannelPacket.class, org.acivllas.morskoyboy.network.ServerboundSelectRadioChannelPacket::encode, org.acivllas.morskoyboy.network.ServerboundSelectRadioChannelPacket::decode, org.acivllas.morskoyboy.network.ServerboundSelectRadioChannelPacket::handle);
        CHANNEL.registerMessage(packetId++, ClientboundRadioChannelsPacket.class, ClientboundRadioChannelsPacket::encode, ClientboundRadioChannelsPacket::decode, ClientboundRadioChannelsPacket::handle, java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(packetId++, org.acivllas.morskoyboy.network.ClientboundSyncAdminDataPacket.class, org.acivllas.morskoyboy.network.ClientboundSyncAdminDataPacket::encode, org.acivllas.morskoyboy.network.ClientboundSyncAdminDataPacket::decode, org.acivllas.morskoyboy.network.ClientboundSyncAdminDataPacket::handle);
        CHANNEL.registerMessage(packetId++, org.acivllas.morskoyboy.network.ClientboundSetFlagsHudPacket.class, org.acivllas.morskoyboy.network.ClientboundSetFlagsHudPacket::encode, org.acivllas.morskoyboy.network.ClientboundSetFlagsHudPacket::decode, org.acivllas.morskoyboy.network.ClientboundSetFlagsHudPacket::handle);
        CHANNEL.registerMessage(packetId++, org.acivllas.morskoyboy.network.ServerboundAdminConfigPacket.class, org.acivllas.morskoyboy.network.ServerboundAdminConfigPacket::encode, org.acivllas.morskoyboy.network.ServerboundAdminConfigPacket::decode, org.acivllas.morskoyboy.network.ServerboundAdminConfigPacket::handle);

        CHANNEL.registerMessage(
                packetId++,
                org.acivllas.morskoyboy.network.map.ClientboundSyncMapPlayersPacket.class,
                org.acivllas.morskoyboy.network.map.ClientboundSyncMapPlayersPacket::encode,
                org.acivllas.morskoyboy.network.map.ClientboundSyncMapPlayersPacket::decode,
                org.acivllas.morskoyboy.network.map.ClientboundSyncMapPlayersPacket::handle
        );

        CHANNEL.registerMessage(
                packetId++,
                org.acivllas.morskoyboy.network.map.ClientboundSyncMapConfigPacket.class,
                org.acivllas.morskoyboy.network.map.ClientboundSyncMapConfigPacket::encode,
                org.acivllas.morskoyboy.network.map.ClientboundSyncMapConfigPacket::decode,
                org.acivllas.morskoyboy.network.map.ClientboundSyncMapConfigPacket::handle
        );
    }

    @SubscribeEvent
    public void onRegisterCommands(net.minecraftforge.event.RegisterCommandsEvent event) {
        org.acivllas.morskoyboy.command.SetCaptainCommand.register(event.getDispatcher());
        org.acivllas.morskoyboy.command.GivePadCommand.register(event.getDispatcher());
        org.acivllas.morskoyboy.command.MorskoyBoyStartCommand.register(event.getDispatcher());
        org.acivllas.morskoyboy.command.MapConfigCommand.register(event.getDispatcher());
        org.acivllas.morskoyboy.command.ShowFlagsHudCommand.register(event.getDispatcher());
    }

    @Mod.EventBusSubscriber(modid = MorskoyBoy.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static class ForgeEvents {
        @SubscribeEvent
        public static void onPlayerLoggedIn(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
            if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                MorskoyBoy.CHANNEL.send(
                        net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> serverPlayer),
                        new ClientboundSyncConfigsPacket(
                                org.acivllas.morskoyboy.config.ModConfigManager.marketProducts,
                                org.acivllas.morskoyboy.config.ModConfigManager.kitDefinitions
                        )
                );

                MorskoyBoy.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> serverPlayer),
                        new org.acivllas.morskoyboy.network.ClientboundSyncAdminDataPacket());

                MorskoyBoy.CHANNEL.send(
                        net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> serverPlayer),
                        new ClientboundSyncFlagsPacket(
                                org.acivllas.morskoyboy.data.GameFlagsData.get(serverPlayer.level()).getRedFlagsCount(),
                                org.acivllas.morskoyboy.data.GameFlagsData.get(serverPlayer.level()).getBlueFlagsCount(),
                                org.acivllas.morskoyboy.data.GameStateData.get(serverPlayer.level()).isGameStarted()
                        )
                );
            }
        }
    }

    @Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientRegistry {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> {
                MenuScreens.register(RIG_MENU.get(), org.acivllas.morskoyboy.client.RigScreen::new);
                MenuScreens.register(MorskoyBoy.TERMINAL_MENU.get(), TerminalScreen::new);
                MenuScreens.register(MorskoyBoy.ADMIN_CONFIG_MENU.get(), org.acivllas.morskoyboy.client.AdminConfigScreen::new);
                MenuScreens.register(MorskoyBoy.SHELVE_MENU.get(), org.acivllas.morskoyboy.client.ShelveScreen::new);

                ItemProperties.register(
                        MorskoyBoy.WALKIE_TALKIE.get(),
                        new ResourceLocation("using"),
                        (stack, level, entity, seed) ->
                                entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F
                );

                ItemProperties.register(
                        MorskoyBoy.WALKIE_TALKIE.get(),
                        new ResourceLocation("speaking"),
                        (stack, level, entity, seed) -> 0.0F
                );
            });
        }

        @SubscribeEvent
        public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(OilBarrelModel.LAYER_LOCATION, OilBarrelModel::createBodyLayer);
            event.registerLayerDefinition(ShelveModel.LAYER_LOCATION, ShelveModel::createBodyLayer);
            event.registerLayerDefinition(OreReceiverModel.LAYER_LOCATION, OreReceiverModel::createBodyLayer);
            event.registerLayerDefinition(OreReceiverActiveModel.LAYER_LOCATION, OreReceiverActiveModel::createBodyLayer);
            event.registerLayerDefinition(TeamFlagModel.LAYER_LOCATION, TeamFlagModel::createBodyLayer);
            event.registerLayerDefinition(TerminalModel.LAYER_LOCATION, TerminalModel::createBodyLayer);
        }

        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            //event.registerBlockEntityRenderer(MorskoyBoy.OIL_BARREL_ENTITY.get(), OilBarrelRenderer::new);
            event.registerBlockEntityRenderer(MorskoyBoy.SHELVE_ENTITY.get(), ShelveRenderer::new);
            event.registerBlockEntityRenderer(MorskoyBoy.ORE_RECEIVER_ENTITY.get(), OreReceiverRenderer::new);
            event.registerBlockEntityRenderer(MorskoyBoy.TEAM_FLAG_ENTITY.get(), TeamFlagRenderer::new);
            event.registerBlockEntityRenderer(MorskoyBoy.TERMINAL_BLOCK_ENTITY.get(), TerminalRenderer::new);
        }

        @SubscribeEvent
        public static void registerOverlays(net.minecraftforge.client.event.RegisterGuiOverlaysEvent event) {
            event.registerAbove(net.minecraftforge.client.gui.overlay.VanillaGuiOverlay.HOTBAR.id(), "flags_hud", org.acivllas.morskoyboy.client.FlagsHudOverlay.HUD);
        }
    }
}
