package org.acivllas.morskoyboy.client;

import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.config.ModConfigManager;
import org.acivllas.morskoyboy.menu.TerminalMenu;
import org.acivllas.morskoyboy.network.*;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import org.acivllas.morskoyboy.data.InvestmentPlan;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.lwjgl.glfw.GLFW;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TerminalScreen extends AbstractContainerScreen<TerminalMenu> {
    private static final ResourceLocation ICON_NABORY = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/app_nabory.png");
    private static final ResourceLocation NABORY_BG = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/nabory_bg.png");

    public static int kitsDeliveryTicksRemaining = 0;
    public static int kitsDeliveryTotalDuration = 0;

    private static final ResourceLocation OS_BG = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/os_background.png");
    private static final ResourceLocation ICON_DEPOSIT = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/app_deposit.png");
    private static final ResourceLocation ICON_SHOP = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/app_shop.png");
    private static final ResourceLocation ICON_CASINO = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/app_casino.png");
    private static final ResourceLocation ICON_CREW = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/app_crew.png");

    private static final ResourceLocation ICON_CART = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/app_cart.png");
    private static final ResourceLocation ICON_CART_GREEN = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/app_cart_green.png");
    private static final ResourceLocation WINDOW_CONTROLS = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/window_controls.png");
    private static final ResourceLocation WINDOW_CONTROLS_HOVER = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/window_controls_hover.png");

    private static final ResourceLocation SHOP_HOME_BG = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/shop_home_bg.png");
    private static final ResourceLocation SHOP_CART_BG = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/shop_cart_bg.png");
    private static final ResourceLocation CASINO_BG = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/casino_bg.png");

    private static final ResourceLocation BANK_BG = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/bank_bg.png");
    private static final ResourceLocation BTN_DEPOSIT = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/btn_deposit.png");
    private static final ResourceLocation BTN_WITHDRAW = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/btn_withdraw.png");
    private static final ResourceLocation BTN_CONFIRM = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/btn_confirm.png");

    private static final ResourceLocation CAT_ICON_AIR = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/preview_plane.png");
    private static final ResourceLocation CAT_ICON_DEFENSE = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/preview_turret.png");
    private static final ResourceLocation CAT_ICON_SHIPS = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/preview_boat.png");
    private static final ResourceLocation NABOR_ICON_GUN = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/gun_preview.png");
    private static final ResourceLocation NABOR_ICON_AMMO = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/preview_ammo.png");
    private static final ResourceLocation NABOR_ICON_AMMO_TECH = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/ammo_tech.png");
    private static final ResourceLocation NABOR_ICON_OTHER = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/other_icon.png");

    private static final ResourceLocation CUSTOM_CURSOR = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/custom_cursor.png");

    private static final ResourceLocation BOOT_WIN_ICON = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/boot/win_icon.png");
    private static final ResourceLocation LOADING_FRAME_1 = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/boot/loading_1.png");
    private static final ResourceLocation LOADING_FRAME_2 = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/boot/loading_2.png");
    private static final ResourceLocation CREW_BG = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/crewman_bg.png");

    public static int cachedBalance = 0;
    public static List<ClientboundCrewListPacket.CrewMember> cachedCrewList = new ArrayList<>();

    public static int deliveryTicksRemaining = 0;
    public static int deliveryTotalDuration = 0;

    private long openTime;
    private static final long BOOT_DURATION = 3000;
    private int activeTab = -2;

    private boolean hasPlayedBootSound = false;
    private TerminalIdleSound idleSoundInstance;
    private CasinoSpinSound spinSoundInstance;

    private EditBox betInput;
    private static final int INVESTMENTS_TAB = 5;
    private static final ResourceLocation INVESTMENT_ICON = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/app_investments.png");
    private static final ResourceLocation INVESTMENT_BG = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/investments_bg.png");
    private EditBox bankInput;
    private int bankPage = 0;

    private final int[] rolledSlots = new int[]{4, 4, 4};
    private int serverWinAmount = 0;
    private boolean hasResultReceived = false;

    private int shopPage = 0;
    private String selectedCategory = "";
    private final List<ShopProduct> cartList = new ArrayList<>();
    private int scrollOffset = 0;

    public static class ShopProduct {
        public final String id;
        public final String name;
        public final int price;
        public final String category;
        public final ResourceLocation preview;

        public ShopProduct(String id, String name, int price, String category, String path) {
            this.id = id;
            this.name = name;
            this.price = price;
            this.category = category;
            this.preview = path.contains(":") ? new ResourceLocation(path) : new ResourceLocation(MorskoyBoy.MODID, path);
        }
    }

    private boolean roulette;
    private int betIndex = 0;
    private int wheelIndex;
    private static final ResourceLocation ROULETTE_WHEEL = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/roulette_wheel.png");
    private String casinoStatus = "";
    private boolean isSpinning = false;
    private long spinStartTime = 0;
    private static final long SPIN_DURATION = 2000;
    private final int[] currentReels = new int[]{4, 4, 4};
    private final Random random = new Random();

    private final List<ModConfigManager.KitDefinition> kitCartList = new ArrayList<>();
    private String selectedKitCategory = "weapons";

    public TerminalScreen(TerminalMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 256;
        this.imageHeight = 200;
        this.openTime = System.currentTimeMillis();
    }

    private String getPlayerTeamName() {
        if (this.minecraft != null && this.minecraft.player != null) {
            net.minecraft.world.scores.PlayerTeam team = this.minecraft.player.getScoreboard().getPlayersTeam(this.minecraft.player.getScoreboardName());
            if (team != null) {
                return team.getName().toLowerCase();
            }
        }
        return "";
    }

    private void renderKitsPage(GuiGraphics graphics, int mouseX, int mouseY) {
        int xStart = this.leftPos + 25;
        int yStart = this.topPos + 45;

        if (shopPage > 0) {
            graphics.fill(this.leftPos + 8, this.topPos + 22, this.leftPos + 24, this.topPos + 38, 0xFF333333);
            graphics.drawString(this.font, "<", this.leftPos + 12, this.topPos + 26, 0xFFFFFF);
        }

        ResourceLocation currentCartIcon = kitCartList.isEmpty() ? ICON_CART : ICON_CART_GREEN;
        RenderSystem.setShaderTexture(0, currentCartIcon);
        graphics.blit(currentCartIcon, this.leftPos + this.imageWidth - 36, this.topPos + this.imageHeight - 48, 0, 0, 24, 24, 24, 24);

        if (shopPage == 0) {
            drawCategoryCard(graphics, "Оружие", NABOR_ICON_GUN, 45, 55, mouseX, mouseY);
            drawCategoryCard(graphics, "Патроны", NABOR_ICON_AMMO, 135, 55, mouseX, mouseY);
            drawCategoryCard(graphics, "Снаряды", NABOR_ICON_AMMO_TECH, 45, 115, mouseX, mouseY);
            drawCategoryCard(graphics, "Прочее", NABOR_ICON_OTHER, 135, 115, mouseX, mouseY);
        }
        else if (shopPage == 1) {
            String playerTeam = getPlayerTeamName();
            List<ModConfigManager.KitDefinition> filtered = ModConfigManager.kitDefinitions.stream()
                    .filter(k -> k.category.equals(selectedKitCategory))
                    .filter(k -> k.team == null || k.team.equalsIgnoreCase("all") || k.team.equalsIgnoreCase(playerTeam))
                    .toList();

            for (int i = 0; i < Math.min(2, filtered.size() - scrollOffset); i++) {
                int idx = scrollOffset + i;
                if (idx >= filtered.size()) break;

                ModConfigManager.KitDefinition k = filtered.get(idx);
                int rowY = yStart + (i * 55);

                graphics.fill(xStart, rowY, xStart + 206, rowY + 50, 0xEE1A1A11);

                // Сдвигаем текстовые строки влево (xStart + 10 вместо xStart + 55)
                graphics.drawString(this.font, k.name, xStart + 10, rowY + 8, 0xFFFFFF);
                graphics.drawString(this.font, "Цена: $" + (k.price * 5) + " (5 шт)", xStart + 10, rowY + 22, 0x00FF00);

                int btnX = xStart + 110;
                int btnY = rowY + 20;
                graphics.fill(btnX, btnY, btnX + 90, btnY + 16, 0xFF005500);
                graphics.drawString(this.font, "+ В КОРЗИНУ", btnX + 12, btnY + 4, 0xFFFFFF);
            }
        }
        else if (shopPage == 2) {
            graphics.drawString(this.font, "Корзина наборов:", xStart, yStart - 10, 0xFFFFFF);
            if (kitCartList.isEmpty()) {
                graphics.drawString(this.font, "Корзина пуста", xStart + 40, yStart + 30, 0x555555);
            } else {
                for (int i = 0; i < Math.min(3, kitCartList.size() - scrollOffset); i++) {
                    int idx = scrollOffset + i;
                    if (idx >= kitCartList.size()) break;

                    ModConfigManager.KitDefinition k = kitCartList.get(idx);
                    int rowY = yStart + (i * 25);
                    graphics.fill(xStart, rowY, xStart + 206, rowY + 20, 0xAA222222);
                    graphics.drawString(this.font, k.name + " (x5) - $" + (k.price * 5), xStart + 5, rowY + 6, 0xFFFFFF);

                    graphics.fill(xStart + 160, rowY + 3, xStart + 202, rowY + 17, 0xFF550000);
                    graphics.drawString(this.font, "Убрать", xStart + 166, rowY + 6, 0xFFFFFF);
                }

                graphics.fill(this.leftPos + 43, this.topPos + 145, this.leftPos + 213, this.topPos + 165, 0xFFAA00AA);
                graphics.drawCenteredString(this.font, "ОФОРМИТЬ ДОСТАВКУ НАБОРОВ", this.leftPos + 128, this.topPos + 151, 0xFFFFFF);
            }
        }
    }

    public static class TerminalIdleSound extends AbstractTickableSoundInstance {
        private boolean isStopped = false;

        public TerminalIdleSound(SoundEvent soundEvent) {
            super(soundEvent, SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
            this.looping = true;
            this.delay = 0;
            this.volume = 0.25F;
            this.pitch = 1.0F;
            this.relative = true;
        }

        @Override
        public void tick() {}

        @Override
        public boolean isStopped() { return this.isStopped; }

        public void stopLoop() { this.isStopped = true; }
    }

    public static class CasinoSpinSound extends AbstractTickableSoundInstance {
        private boolean isStopped = false;

        public CasinoSpinSound(SoundEvent soundEvent) {
            super(soundEvent, SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
            this.looping = true;
            this.delay = 0;
            this.volume = 0.4F;
            this.pitch = 1.0F;
            this.relative = true;
        }

        @Override
        public void tick() {}

        @Override
        public boolean isStopped() { return this.isStopped; }

        public void stopLoop() { this.isStopped = true; }
    }

    public static void handleCasinoResult(int s1, int s2, int s3, int winAmount) {
        if (net.minecraft.client.Minecraft.getInstance().screen instanceof TerminalScreen screen && screen.isSpinning) {
            screen.rolledSlots[0] = s1;
            screen.rolledSlots[1] = s2;
            screen.rolledSlots[2] = s3;
            screen.serverWinAmount = winAmount;
            screen.hasResultReceived = true;
        }
    }

    @Override
    protected void init() {
        super.init();
        this.clearWidgets();

        if (this.idleSoundInstance == null && this.minecraft != null) {
            this.idleSoundInstance = new TerminalIdleSound(MorskoyBoy.TERMINAL_IDLE.get());
            this.minecraft.getSoundManager().play(this.idleSoundInstance);
        }

        if (activeTab == -2) {
            if (!hasPlayedBootSound && this.minecraft != null) {
                this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(MorskoyBoy.TERMINAL_BOOT.get(), 1.0F));
                hasPlayedBootSound = true;
            }
            return;
        }

        if (activeTab == 0) {
            if (bankPage == 1 || bankPage == 2) {
                this.bankInput = new EditBox(this.font, this.leftPos + 53, this.topPos + 85, 150, 20, Component.literal("Сумма"));
                this.bankInput.setValue("");
                this.bankInput.setFilter(s -> s.matches("\\d*"));
                this.addRenderableWidget(this.bankInput);
                this.setFocused(this.bankInput);
            }
        }
        else if (activeTab == INVESTMENTS_TAB) {
            EditBox amount = addRenderableWidget(new EditBox(font, leftPos + 28, topPos + 49, 200, 18, Component.literal("Сумма вклада")));
            amount.setMaxLength(10);
            amount.setFilter(s -> s.matches("[0-9]*"));
            int y = topPos + 78;
            for (InvestmentPlan plan : InvestmentPlan.values()) {
                String label = plan.title + " · " + plan.minutes + " мин · +" + plan.interest + "%";
                addRenderableWidget(Button.builder(Component.literal(label), button -> {
                    long value = amount.getValue().isEmpty() ? 0 : Long.parseLong(amount.getValue());
                    if (value <= 0 || value > cachedBalance || plan.payout((int) value) > Integer.MAX_VALUE) {
                        minecraft.player.displayClientMessage(Component.literal("Проверьте сумму и баланс команды"), true);
                        return;
                    }
                    MorskoyBoy.CHANNEL.sendToServer(new ServerboundTerminalActionPacket(plan.action, (int) value, menu.getPos()));
                    amount.setValue("");
                }).bounds(leftPos + 28, y, 200, 21).build());
                y += 28;
            }
        }
        else if (activeTab == 2) {
            addRenderableWidget(Button.builder(Component.literal("Слоты"), b -> switchCasino(false))
                    .bounds(this.leftPos + 43, this.topPos + 25, 82, 20).build()).active = !isSpinning && roulette;
            addRenderableWidget(Button.builder(Component.literal("Рулетка"), b -> switchCasino(true))
                    .bounds(this.leftPos + 131, this.topPos + 25, 82, 20).build()).active = !isSpinning && !roulette;
            if (roulette) {
                for (int i = 0; i < RouletteWheel.BET_COUNT; i++) {
                    final int index = i;
                    addRenderableWidget(Button.builder(Component.literal(String.valueOf(RouletteWheel.betNumber(index))), b -> {
                        betIndex = index;
                        init();
                    }).bounds(leftPos + 100 + 30 * index, topPos + 88, 29, 18).build()).active = !isSpinning && index != betIndex;
                }
            }
            String previousBet = betInput == null ? "500" : betInput.getValue();
            this.betInput = new EditBox(this.font, this.leftPos + 43, this.topPos + 115, 170, 20, Component.literal("Ставка"));
            this.betInput.setValue(previousBet);
            this.betInput.setFilter(s -> s.matches("\\d*"));
            this.betInput.setEditable(!isSpinning);
            this.addRenderableWidget(this.betInput);

            addRenderableWidget(Button.builder(Component.literal("Играть (до $" + ServerboundTerminalActionPacket.MAX_BET + ")"), b -> startSpinning())
                    .bounds(this.leftPos + 43, this.topPos + 140, 170, 20).build()).active = !isSpinning;
        }

        GLFW.glfwSetInputMode(this.minecraft.getWindow().getWindow(), GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_HIDDEN);
    }

    private void setTab(int tab) {
        this.activeTab = tab;
        this.shopPage = 0;
        this.scrollOffset = 0;
        this.bankPage = 0;
        this.init();
    }

    private void switchCasino(boolean roulette) {
        if (isSpinning) return;
        this.roulette = roulette;
        casinoStatus = "";
        init();
    }

    private void startSpinning() {
        if (isSpinning) return;
        int bet;
        try {
            bet = Integer.parseInt(betInput.getValue());
        } catch (NumberFormatException e) {
            casinoStatus = "Введите сумму ставки";
            return;
        }
        if (bet <= 0 || bet > ServerboundTerminalActionPacket.MAX_BET || bet > cachedBalance) {
            casinoStatus = bet > cachedBalance ? "Недостаточно средств" : "Проверьте сумму ставки";
            return;
        }

        casinoStatus = "";
        hasResultReceived = false;
        this.isSpinning = true;
        init();
        this.spinStartTime = System.currentTimeMillis();

        if (this.minecraft != null) {
            this.spinSoundInstance = new CasinoSpinSound(MorskoyBoy.CASINO_SPIN.get());
            this.minecraft.getSoundManager().play(this.spinSoundInstance);
        }

        MorskoyBoy.CHANNEL.sendToServer(new ServerboundTerminalActionPacket(roulette
                ? ServerboundTerminalActionPacket.FIRST_ROULETTE_NUMBER + betIndex : ServerboundTerminalActionPacket.PLAY_SLOTS, bet, this.menu.getPos()));
    }

    @Override
    public void removed() {
        super.removed();
        if (this.minecraft != null) {
            GLFW.glfwSetInputMode(this.minecraft.getWindow().getWindow(), GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_NORMAL);
        }

        if (this.idleSoundInstance != null) {
            this.idleSoundInstance.stopLoop();
            if (this.minecraft != null) {
                this.minecraft.getSoundManager().stop(this.idleSoundInstance);
            }
            this.idleSoundInstance = null;
        }

        if (this.spinSoundInstance != null) {
            this.spinSoundInstance.stopLoop();
            if (this.minecraft != null) {
                this.minecraft.getSoundManager().stop(this.spinSoundInstance);
            }
            this.spinSoundInstance = null;
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (activeTab == 1) {
            if (shopPage == 1) {
                if (delta > 0) {
                    scrollOffset = Math.max(0, scrollOffset - 1);
                } else if (delta < 0) {
                    scrollOffset = Math.min(Math.max(0, getFilteredProducts().size() - 2), scrollOffset + 1);
                }
                return true;
            } else if (shopPage == 2) {
                if (delta > 0) {
                    scrollOffset = Math.max(0, scrollOffset - 1);
                } else if (delta < 0) {
                    scrollOffset = Math.min(Math.max(0, cartList.size() - 3), scrollOffset + 1);
                }
                return true;
            }
        } else if (activeTab == 4) {
            String playerTeam = getPlayerTeamName();
            List<ModConfigManager.KitDefinition> filtered = ModConfigManager.kitDefinitions.stream()
                    .filter(k -> k.category.equals(selectedKitCategory))
                    .filter(k -> k.team == null || k.team.equalsIgnoreCase("all") || k.team.equalsIgnoreCase(playerTeam))
                    .toList();
            if (shopPage == 1) {
                if (delta > 0) {
                    scrollOffset = Math.max(0, scrollOffset - 1);
                } else if (delta < 0) {
                    scrollOffset = Math.min(Math.max(0, filtered.size() - 2), scrollOffset + 1);
                }
                return true;
            } else if (shopPage == 2) {
                if (delta > 0) {
                    scrollOffset = Math.max(0, scrollOffset - 1);
                } else if (delta < 0) {
                    scrollOffset = Math.min(Math.max(0, kitCartList.size() - 3), scrollOffset + 1);
                }
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    private List<ShopProduct> getFilteredProducts() {
        List<ShopProduct> list = new ArrayList<>();
        String playerTeam = getPlayerTeamName();
        for (ModConfigManager.MarketProduct p : ModConfigManager.marketProducts) {
            if (p.category.equals(selectedCategory)) {
                String productTeam = p.team != null ? p.team.toLowerCase() : "all";
                if (productTeam.equals("all") || productTeam.equals(playerTeam)) {
                    list.add(new ShopProduct(p.id, p.name, p.price, p.category, p.icon));
                }
            }
        }
        return list;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && activeTab >= -1) {
            if (this.minecraft != null) {
                this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(MorskoyBoy.TERMINAL_CLICK.get(), 1.0F));
            }
        }

        if (activeTab == -1 && button == 0) {
            if (isMouseOverIcon(34, 30, 32, 32, mouseX, mouseY)) {
                setTab(0);
                return true;
            }
            if (isMouseOverIcon(114, 30, 32, 32, mouseX, mouseY)) {
                setTab(1);
                return true;
            }
            if (isMouseOverIcon(194, 30, 32, 32, mouseX, mouseY)) {
                setTab(2);
                return true;
            }
            if (isMouseOverIcon(34, 90, 32, 32, mouseX, mouseY)) {
                setTab(3);
                return true;
            }
            if (isMouseOverIcon(194, 90, 32, 32, mouseX, mouseY)) {
                setTab(INVESTMENTS_TAB);
                return true;
            }
            if (isMouseOverIcon(114, 90, 32, 32, mouseX, mouseY)) {
                setTab(4);
                return true;
            }
        }

        if (activeTab >= 0 && button == 0) {
            if (mouseX >= this.leftPos + this.imageWidth - 16 && mouseX <= this.leftPos + this.imageWidth - 6 &&
                    mouseY >= this.topPos + 6 && mouseY <= this.topPos + 16) {
                if (!isSpinning) setTab(-1);
                return true;
            }
        }

        if (activeTab == 0 && button == 0) {
            if (bankPage > 0 && isMouseOverIcon(8, 22, 16, 16, mouseX, mouseY)) {
                bankPage = 0;
                this.init();
                return true;
            }

            if (bankPage == 0) {
                if (isMouseOverIcon(29, 60, 198, 36, mouseX, mouseY)) {
                    bankPage = 1;
                    this.init();
                    return true;
                }
                if (isMouseOverIcon(29, 110, 198, 36, mouseX, mouseY)) {
                    bankPage = 2;
                    this.init();
                    return true;
                }
            } else if (bankPage == 1 || bankPage == 2) {
                if (isMouseOverIcon(112, 110, 32, 32, mouseX, mouseY)) {
                    if (this.bankInput != null && !this.bankInput.getValue().isEmpty()) {
                        try {
                            int amount = Integer.parseInt(this.bankInput.getValue());
                            if (amount > 0) {
                                int action = bankPage == 1 ? 0 : 4;
                                MorskoyBoy.CHANNEL.sendToServer(new ServerboundTerminalActionPacket(action, amount, this.menu.getPos()));
                                bankPage = 0;
                                this.init();
                            }
                        } catch (NumberFormatException e) {
                        }
                    }
                    return true;
                }
            }
        }

        if (activeTab == 1 && button == 0) {
            if (isMouseOverIcon(this.imageWidth - 36, this.imageHeight - 48, 24, 24, mouseX, mouseY)) {
                shopPage = 2;
                scrollOffset = 0;
                return true;
            }

            if (shopPage > 0 && isMouseOverIcon(10, 24, 16, 16, mouseX, mouseY)) {
                shopPage = 0;
                scrollOffset = 0;
                return true;
            }

            if (shopPage == 0) {
                if (isMouseOverIcon(25, 80, 60, 60, mouseX, mouseY)) {
                    selectedCategory = "air";
                    shopPage = 1;
                    scrollOffset = 0;
                    return true;
                } else if (isMouseOverIcon(95, 80, 60, 60, mouseX, mouseY)) {
                    selectedCategory = "defense";
                    shopPage = 1;
                    scrollOffset = 0;
                    return true;
                } else if (isMouseOverIcon(165, 80, 60, 60, mouseX, mouseY)) {
                    selectedCategory = "ships";
                    shopPage = 1;
                    scrollOffset = 0;
                    return true;
                }
            }
            else if (shopPage == 1) {
                List<ShopProduct> currentList = getFilteredProducts();
                int yStart = this.topPos + 45;
                for (int i = 0; i < Math.min(2, currentList.size() - scrollOffset); i++) {
                    int idx = scrollOffset + i;
                    if (idx >= currentList.size()) break;

                    ShopProduct p = currentList.get(idx);
                    int btnY = yStart + (i * 55) + 20;

                    if (mouseX >= this.leftPos + 130 && mouseX <= this.leftPos + 225 && mouseY >= btnY && mouseY <= btnY + 16) {
                        cartList.add(p);
                        return true;
                    }
                }
            }
            else if (shopPage == 2) {
                int yStart = this.topPos + 45;
                for (int i = 0; i < Math.min(3, cartList.size() - scrollOffset); i++) {
                    int idx = scrollOffset + i;
                    if (idx >= cartList.size()) break;

                    int btnY = yStart + (i * 25);
                    if (mouseX >= this.leftPos + 185 && mouseX <= this.leftPos + 230 && mouseY >= btnY && mouseY <= btnY + 14) {
                        cartList.remove(idx);
                        scrollOffset = Math.max(0, Math.min(scrollOffset, cartList.size() - 3));
                        return true;
                    }
                }

                if (mouseX >= this.leftPos + 43 && mouseX <= this.leftPos + 213 && mouseY >= this.topPos + 145 && mouseY <= this.topPos + 165) {
                    if (!cartList.isEmpty() && deliveryTicksRemaining <= 0) {
                        List<String> ids = cartList.stream().map(p -> p.id).toList();
                        MorskoyBoy.CHANNEL.sendToServer(new ServerboundShopBuyPacket(ids));
                        cartList.clear();
                        shopPage = 0;
                    }
                }
            }
        }

        if (activeTab == 4 && button == 0) {
            if (isMouseOverIcon(this.imageWidth - 36, this.imageHeight - 48, 24, 24, mouseX, mouseY)) {
                shopPage = 2;
                scrollOffset = 0;
                return true;
            }

            if (shopPage > 0 && isMouseOverIcon(10, 24, 16, 16, mouseX, mouseY)) {
                shopPage = 0;
                scrollOffset = 0;
                return true;
            }

            if (shopPage == 0) {
                if (isMouseOverIcon(45, 55, 60, 60, mouseX, mouseY)) {
                    selectedKitCategory = "weapons";
                    shopPage = 1;
                    scrollOffset = 0;
                    return true;
                } else if (isMouseOverIcon(135, 55, 60, 60, mouseX, mouseY)) {
                    selectedKitCategory = "ammo";
                    shopPage = 1;
                    scrollOffset = 0;
                    return true;
                } else if (isMouseOverIcon(45, 115, 60, 60, mouseX, mouseY)) {
                    selectedKitCategory = "throwing";
                    shopPage = 1;
                    scrollOffset = 0;
                    return true;
                } else if (isMouseOverIcon(135, 115, 60, 60, mouseX, mouseY)) {
                    selectedKitCategory = "misc";
                    shopPage = 1;
                    scrollOffset = 0;
                    return true;
                }
            }
            else if (shopPage == 1) {
                String playerTeam = getPlayerTeamName();
                List<ModConfigManager.KitDefinition> filtered = ModConfigManager.kitDefinitions.stream()
                        .filter(k -> k.category.equals(selectedKitCategory))
                        .filter(k -> k.team == null || k.team.equalsIgnoreCase("all") || k.team.equalsIgnoreCase(playerTeam))
                        .toList();
                int yStart = this.topPos + 45;
                for (int i = 0; i < Math.min(2, filtered.size() - scrollOffset); i++) {
                    int idx = scrollOffset + i;
                    if (idx >= filtered.size()) break;

                    ModConfigManager.KitDefinition k = filtered.get(idx);
                    int btnY = yStart + (i * 55) + 20;

                    if (mouseX >= this.leftPos + 130 && mouseX <= this.leftPos + 225 && mouseY >= btnY && mouseY <= btnY + 16) {
                        kitCartList.add(k);
                        return true;
                    }
                }
            }
            else if (shopPage == 2) {
                int yStart = this.topPos + 45;
                for (int i = 0; i < Math.min(3, kitCartList.size() - scrollOffset); i++) {
                    int idx = scrollOffset + i;
                    if (idx >= kitCartList.size()) break;

                    int btnY = yStart + (i * 25);
                    if (mouseX >= this.leftPos + 185 && mouseX <= this.leftPos + 230 && mouseY >= btnY && mouseY <= btnY + 14) {
                        kitCartList.remove(idx);
                        scrollOffset = Math.max(0, Math.min(scrollOffset, kitCartList.size() - 3));
                        return true;
                    }
                }

                if (mouseX >= this.leftPos + 43 && mouseX <= this.leftPos + 213 && mouseY >= this.topPos + 145 && mouseY <= this.topPos + 165) {
                    if (!kitCartList.isEmpty() && kitsDeliveryTicksRemaining <= 0) {
                        List<String> ids = kitCartList.stream().map(k -> k.id).toList();
                        MorskoyBoy.CHANNEL.sendToServer(new ServerboundBuyKitsPacket(ids));
                        kitCartList.clear();
                        shopPage = 0;
                    }
                }
            }
        }

        if (activeTab == 3) {
            int yStart = this.topPos + 70;
            for (int i = 0; i < cachedCrewList.size(); i++) {
                int rowY = yStart + (i * 15);
                if (mouseX >= this.leftPos + 20 && mouseX <= this.leftPos + 230 && mouseY >= rowY && mouseY < rowY + 12) {
                    ClientboundCrewListPacket.CrewMember target = cachedCrewList.get(i);
                    if (!target.isCaptain) {
                        if (button == 0) {
                            String nextRole = "paratrooper";
                            if (target.role.equals("paratrooper")) nextRole = "sailor";
                            else if (target.role.equals("sailor")) nextRole = "pilot";

                            MorskoyBoy.CHANNEL.sendToServer(new ServerboundSetRolePacket(target.uuid, nextRole));
                        } else if (button == 1) {
                            MorskoyBoy.CHANNEL.sendToServer(new ServerboundPromoteCommanderPacket(target.uuid));
                        }
                        return true;
                    }
                }
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(graphics);

        long elapsed = System.currentTimeMillis() - openTime;
        if (activeTab == -2) {
            if (elapsed >= BOOT_DURATION) {
                this.activeTab = -1;
                this.init();
            } else {
                renderBootScreen(graphics, elapsed);
                return;
            }
        }

        if (activeTab == 2 && isSpinning) {
            long elapsedSpin = System.currentTimeMillis() - spinStartTime;
            if (elapsedSpin < SPIN_DURATION || !hasResultReceived) {
                if (roulette) {
                    wheelIndex = (int) ((elapsedSpin / 65) % RouletteWheel.POCKETS);
                } else if (elapsedSpin % 80 < 40) {
                    currentReels[0] = random.nextInt(5);
                    currentReels[1] = random.nextInt(5);
                    currentReels[2] = random.nextInt(5);
                }
            } else {
                isSpinning = false;
                if (serverWinAmount < 0) {
                    casinoStatus = "Ставка отклонена";
                } else {
                    if (roulette) {
                        wheelIndex = rolledSlots[1];
                    } else {
                        System.arraycopy(rolledSlots, 0, currentReels, 0, 3);
                    }
                    casinoStatus = serverWinAmount == 0 ? "Ставка проиграна" : "Выплата: $" + serverWinAmount;
                }
                init();

                if (this.spinSoundInstance != null) {
                    this.spinSoundInstance.stopLoop();
                    if (this.minecraft != null) {
                        this.minecraft.getSoundManager().stop(this.spinSoundInstance);
                    }
                    this.spinSoundInstance = null;
                }

                if (this.minecraft != null && serverWinAmount >= 0) {
                    if (serverWinAmount > 0) {
                        this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(MorskoyBoy.CASINO_WIN.get(), 1.0F));
                    } else {
                        this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(MorskoyBoy.CASINO_LOSE.get(), 1.0F));
                    }
                }
            }
        }

        super.render(graphics, mouseX, mouseY, partialTicks);
        this.renderTooltip(graphics, mouseX, mouseY);

        if (activeTab >= -1) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.setShaderTexture(0, CUSTOM_CURSOR);
            graphics.blit(CUSTOM_CURSOR, mouseX, mouseY, 0, 0, 16, 16, 16, 16);
            RenderSystem.disableBlend();
        }
    }

    private void renderBootScreen(GuiGraphics graphics, long elapsed) {
        int x = this.leftPos;
        int y = this.topPos;

        graphics.fill(x, y, x + this.imageWidth, y + this.imageHeight, 0xFF000000);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        int winSize = 48;
        int winX = x + (this.imageWidth - winSize) / 2;
        int winY = y + 50;
        RenderSystem.setShaderTexture(0, BOOT_WIN_ICON);
        graphics.blit(BOOT_WIN_ICON, winX, winY, 0, 0, winSize, winSize, winSize, winSize);

        boolean useFirstFrame = (elapsed / 400) % 2 == 0;
        ResourceLocation activeLoadingTexture = useFirstFrame ? LOADING_FRAME_1 : LOADING_FRAME_2;

        int loadSize = 32;
        int loadX = x + (this.imageWidth - loadSize) / 2;
        int loadY = y + 115;
        RenderSystem.setShaderTexture(0, activeLoadingTexture);
        graphics.blit(activeLoadingTexture, loadX, loadY, 0, 0, loadSize, loadSize, loadSize, loadSize);

        RenderSystem.disableBlend();
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        if (activeTab == INVESTMENTS_TAB) {
            ResourceLocation bg = minecraft.getResourceManager().getResource(INVESTMENT_BG).isPresent() ? INVESTMENT_BG : OS_BG;
            graphics.blit(bg, leftPos, topPos, 0, 0, imageWidth, imageHeight, imageWidth, imageHeight);
            graphics.drawCenteredString(font, "Инвестиции", leftPos + 128, topPos + 16, 0xFFFFFF);
            graphics.drawString(font, "Сумма вклада, $", leftPos + 28, topPos + 35, 0xFFFFFF);
        } else if (activeTab == 4) {
            RenderSystem.setShaderTexture(0, NABORY_BG);
            graphics.blit(NABORY_BG, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
        } else if (activeTab == 0) {
            RenderSystem.setShaderTexture(0, BANK_BG);
            graphics.blit(BANK_BG, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
        } else if (activeTab == 1) {
            if (shopPage == 2) {
                RenderSystem.setShaderTexture(0, SHOP_CART_BG);
                graphics.blit(SHOP_CART_BG, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
            } else {
                RenderSystem.setShaderTexture(0, SHOP_HOME_BG);
                graphics.blit(SHOP_HOME_BG, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
            }
        } else if (activeTab == 2) {
            RenderSystem.setShaderTexture(0, CASINO_BG);
            graphics.blit(CASINO_BG, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
        } else if (activeTab == 3) {
            RenderSystem.setShaderTexture(0, CREW_BG);
            graphics.blit(CREW_BG, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
        } else {
            RenderSystem.setShaderTexture(0, OS_BG);
            graphics.blit(OS_BG, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
        }

        int sideX = this.leftPos - 75;
        int sideY = this.topPos + 20;
        graphics.fill(sideX, sideY, sideX + 70, sideY + 110, 0xDD1E1E1E);

        graphics.drawString(this.font, "БЮДЖЕТ:", sideX + 5, sideY + 10, 0x00FF00);
        graphics.drawString(this.font, "$" + cachedBalance, sideX + 5, sideY + 25, 0xFFFFFF);

        graphics.drawString(this.font, "Т-ДОСТАВКА:", sideX + 5, sideY + 50, 0x00FFFF);
        graphics.fill(sideX + 5, sideY + 65, sideX + 65, sideY + 75, 0xFF222222);
        if (deliveryTicksRemaining > 0 && deliveryTotalDuration > 0) {
            float progress = 1.0F - ((float) deliveryTicksRemaining / (float) deliveryTotalDuration);
            int barWidth = (int) (progress * 58);
            graphics.fill(sideX + 6, sideY + 66, sideX + 6 + barWidth, sideY + 74, 0xFF00FF00);
        }

        graphics.drawString(this.font, "Н-ДОСТАВКА:", sideX + 5, sideY + 80, 0xFF55FF);
        graphics.fill(sideX + 5, sideY + 95, sideX + 65, sideY + 105, 0xFF222222);
        if (kitsDeliveryTicksRemaining > 0 && kitsDeliveryTotalDuration > 0) {
            float progress = 1.0F - ((float) kitsDeliveryTicksRemaining / (float) kitsDeliveryTotalDuration);
            int barWidth = (int) (progress * 58);
            graphics.fill(sideX + 6, sideY + 96, sideX + 6 + barWidth, sideY + 104, 0xFFFF00FF);
        }

        if (activeTab >= 0) {
            int controlsX = this.leftPos + this.imageWidth - 30;
            int controlsY = this.topPos + 6;

            boolean isHovered = mouseX >= controlsX && mouseX < controlsX + 24 &&
                    mouseY >= controlsY && mouseY < controlsY + 10;

            ResourceLocation textureToUse = isHovered ? WINDOW_CONTROLS_HOVER : WINDOW_CONTROLS;

            RenderSystem.setShaderTexture(0, textureToUse);
            graphics.blit(textureToUse, controlsX, controlsY, 0, 0, 24, 10, 24, 10);
        }

        if (activeTab == -1) {
            RenderSystem.enableBlend();
            graphics.blit(ICON_DEPOSIT, this.leftPos + 34, this.topPos + 30, 0, 0, 32, 32, 32, 32);
            graphics.blit(ICON_SHOP, this.leftPos + 114, this.topPos + 30, 0, 0, 32, 32, 32, 32);
            graphics.blit(ICON_CASINO, this.leftPos + 194, this.topPos + 30, 0, 0, 32, 32, 32, 32);
            graphics.blit(ICON_CREW, this.leftPos + 34, this.topPos + 90, 0, 0, 32, 32, 32, 32);
            ResourceLocation icon = minecraft.getResourceManager().getResource(INVESTMENT_ICON).isPresent() ? INVESTMENT_ICON : ICON_DEPOSIT;
            graphics.blit(icon, leftPos + 194, topPos + 90, 0, 0, 32, 32, 32, 32);
            graphics.blit(ICON_NABORY, this.leftPos + 114, this.topPos + 90, 0, 0, 32, 32, 32, 32);
        }

        if (activeTab == 0) {
            renderBankPage(graphics, mouseX, mouseY);
        }

        if (activeTab == 1) {
            renderShopPage(graphics, mouseX, mouseY);
        }

        if (activeTab == 2) {
            graphics.fill(leftPos + 5, topPos + 23, leftPos + 251, topPos + 49, 0xFF000000);
            graphics.drawCenteredString(font, casinoStatus, leftPos + 128, topPos + 165, 0xFFFFFF);
            if (roulette) renderRoulette(graphics);
        }
        if (activeTab == 2 && !roulette) {
            ItemStack slot1 = new ItemStack(getSlotItem(currentReels[0]));
            ItemStack slot2 = new ItemStack(getSlotItem(currentReels[1]));
            ItemStack slot3 = new ItemStack(getSlotItem(currentReels[2]));

            int itemY = this.topPos + 86;
            graphics.renderFakeItem(slot1, this.leftPos + 76, itemY);
            graphics.renderFakeItem(slot2, this.leftPos + 120, itemY);
            graphics.renderFakeItem(slot3, this.leftPos + 164, itemY);
        }

        if (activeTab == 3) {
            renderCrewList(graphics, mouseX, mouseY);
        }

        if (activeTab == 4) {
            renderKitsPage(graphics, mouseX, mouseY);
        }
    }

    private void renderRoulette(GuiGraphics graphics) {
        graphics.fill(leftPos + 5, topPos + 48, leftPos + 251, topPos + 162, 0xFF000000);
        int cx = leftPos + 60;
        int cy = topPos + 80;
        graphics.pose().pushPose();
        graphics.pose().translate(cx, cy, 0);
        graphics.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(-360.0F * wheelIndex / RouletteWheel.POCKETS));
        RenderSystem.enableBlend();
        graphics.blit(ROULETTE_WHEEL, -30, -30, 0, 0, 60, 60, 60, 60);
        graphics.pose().popPose();
        graphics.fill(cx - 1, cy - 31, cx + 2, cy - 26, 0xFFFFCC66);
        graphics.drawCenteredString(font, String.valueOf(RouletteWheel.number(wheelIndex)), cx, cy - 4, 0xFFFFFF);
        graphics.drawString(font, "Сектор: " + RouletteWheel.number(wheelIndex), leftPos + 102, topPos + 55, 0xFFFFFF);
        graphics.drawString(font, "Ставка: " + RouletteWheel.betNumber(betIndex) + "  ×" + (RouletteWheel.betNumber(betIndex) == 1 ? "1.5" : String.valueOf(RouletteWheel.betNumber(betIndex))), leftPos + 102, topPos + 72, 0xFFCC66);
    }

    private net.minecraft.world.item.Item getSlotItem(int id) {
        switch (id) {
            case 0: return Items.EMERALD;
            case 1: return Items.DIAMOND;
            case 2: return Items.GOLD_INGOT;
            case 3: return Items.IRON_INGOT;
            default: return Items.COAL;
        }
    }

    private void renderBankPage(GuiGraphics graphics, int mouseX, int mouseY) {
        int xStart = this.leftPos;
        int yStart = this.topPos;

        if (bankPage > 0) {
            graphics.fill(this.leftPos + 8, this.topPos + 22, this.leftPos + 24, this.topPos + 38, 0xFF333333);
            graphics.drawString(this.font, "<", this.leftPos + 12, this.topPos + 26, 0xFFFFFF);
        }

        if (bankPage == 0) {
            RenderSystem.setShaderTexture(0, BTN_DEPOSIT);
            graphics.blit(BTN_DEPOSIT, xStart + 29, yStart + 60, 0, 0, 198, 36, 198, 36);

            RenderSystem.setShaderTexture(0, BTN_WITHDRAW);
            graphics.blit(BTN_WITHDRAW, xStart + 29, yStart + 110, 0, 0, 198, 36, 198, 36);
        } else if (bankPage == 1 || bankPage == 2) {
            String title = bankPage == 1 ? "Ввод наличных" : "Вывод наличных";
            graphics.drawCenteredString(this.font, title, xStart + 128, yStart + 50, 0xFFFFFF);
            graphics.drawCenteredString(this.font, "Введите сумму:", xStart + 128, yStart + 70, 0x888888);

            RenderSystem.setShaderTexture(0, BTN_CONFIRM);
            graphics.blit(BTN_CONFIRM, xStart + 112, yStart + 110, 0, 0, 32, 32, 32, 32);
        }
    }

    private void renderShopPage(GuiGraphics graphics, int mouseX, int mouseY) {
        int xStart = this.leftPos + 25;
        int yStart = this.topPos + 45;

        if (shopPage > 0) {
            graphics.fill(this.leftPos + 8, this.topPos + 22, this.leftPos + 24, this.topPos + 38, 0xFF333333);
            graphics.drawString(this.font, "<", this.leftPos + 12, this.topPos + 26, 0xFFFFFF);
        }

        ResourceLocation currentCartIcon = cartList.isEmpty() ? ICON_CART : ICON_CART_GREEN;
        RenderSystem.setShaderTexture(0, currentCartIcon);
        graphics.blit(currentCartIcon, this.leftPos + this.imageWidth - 36, this.topPos + this.imageHeight - 48, 0, 0, 24, 24, 24, 24);

        if (shopPage == 0) {
            drawCategoryCard(graphics, "Воздух", CAT_ICON_AIR, 25, 80, mouseX, mouseY);
            drawCategoryCard(graphics, "Оборона", CAT_ICON_DEFENSE, 95, 80, mouseX, mouseY);
            drawCategoryCard(graphics, "Корабли", CAT_ICON_SHIPS, 165, 80, mouseX, mouseY);
        }
        else if (shopPage == 1) {
            List<ShopProduct> currentList = getFilteredProducts();
            for (int i = 0; i < Math.min(2, currentList.size() - scrollOffset); i++) {
                int idx = scrollOffset + i;
                if (idx >= currentList.size()) break;

                ShopProduct p = currentList.get(idx);
                int rowY = yStart + (i * 55);

                graphics.fill(xStart, rowY, xStart + 206, rowY + 50, 0xEE1A1A11);

                RenderSystem.setShaderTexture(0, p.preview);
                graphics.blit(p.preview, xStart + 5, rowY + 5, 0, 0, 40, 40, 40, 40);

                graphics.drawString(this.font, p.name, xStart + 55, rowY + 8, 0xFFFFFF);
                graphics.drawString(this.font, "Цена: $" + p.price, xStart + 55, rowY + 22, 0x00FF00);

                int btnX = xStart + 110;
                int btnY = rowY + 20;
                graphics.fill(btnX, btnY, btnX + 90, btnY + 16, 0xFF005500);
                graphics.drawString(this.font, "+ В КОРЗИНУ", btnX + 12, btnY + 4, 0xFFFFFF);
            }
        }
        else if (shopPage == 2) {
            graphics.drawString(this.font, "Ваша корзина:", xStart, yStart - 10, 0xFFFFFF);
            if (cartList.isEmpty()) {
                graphics.drawString(this.font, "Корзина пуста", xStart + 40, yStart + 30, 0x555555);
            } else {
                for (int i = 0; i < Math.min(3, cartList.size() - scrollOffset); i++) {
                    int idx = scrollOffset + i;
                    if (idx >= cartList.size()) break;

                    ShopProduct p = cartList.get(idx);
                    int rowY = yStart + (i * 25);
                    graphics.fill(xStart, rowY, xStart + 206, rowY + 20, 0xAA222222);
                    graphics.drawString(this.font, p.name + " - $" + p.price, xStart + 5, rowY + 6, 0xFFFFFF);

                    graphics.fill(xStart + 160, rowY + 3, xStart + 202, rowY + 17, 0xFF550000);
                    graphics.drawString(this.font, "Убрать", xStart + 166, rowY + 6, 0xFFFFFF);
                }

                graphics.fill(this.leftPos + 43, this.topPos + 145, this.leftPos + 213, this.topPos + 165, 0xFF00AA00);
                graphics.drawCenteredString(this.font, "ОФОРМИТЬ ДОСТАВКУ", this.leftPos + 128, this.topPos + 151, 0xFFFFFF);
            }
        }
    }

    private void drawCategoryCard(GuiGraphics graphics, String title, ResourceLocation icon, int x, int y, int mouseX, int mouseY) {
        int absX = this.leftPos + x;
        int absY = this.topPos + y;
        boolean hovered = mouseX >= absX && mouseX <= absX + 60 && mouseY >= absY && mouseY <= absY + 60;

        graphics.fill(absX, absY, absX + 60, absY + 60, hovered ? 0xFF2D2D35 : 0xFF1D1D22);

        RenderSystem.setShaderTexture(0, icon);
        graphics.blit(icon, absX + 10, absY + 5, 0, 0, 40, 40, 40, 40);

        graphics.drawCenteredString(this.font, title, absX + 30, absY + 48, hovered ? 0x00FF00 : 0xFFFFFF);
    }

    private void renderCrewList(GuiGraphics graphics, int mouseX, int mouseY) {
        int xStart = this.leftPos + 20;
        int yStart = this.topPos + 70;

        graphics.fill(xStart - 5, yStart - 10, xStart + 215, yStart + 110, 0xAA111111);

        boolean isUserCaptain = false;
        if (this.minecraft.player != null) {
            String myUuid = this.minecraft.player.getUUID().toString();
            for (ClientboundCrewListPacket.CrewMember m : cachedCrewList) {
                if (m.uuid.equals(myUuid) && m.isCaptain) {
                    isUserCaptain = true;
                    break;
                }
            }
        }

        for (int i = 0; i < cachedCrewList.size(); i++) {
            ClientboundCrewListPacket.CrewMember member = cachedCrewList.get(i);
            int rowY = yStart + (i * 15);

            String captainPrefix = member.isCaptain ? "§a[Капитан] " : "";
            String cmdPrefix = member.isCommander ? "§6[Командир] " : "";
            String rolePrefix = "§f[" + member.role.toUpperCase() + "] ";

            String fullName = captainPrefix + cmdPrefix + rolePrefix + member.name;
            int color = member.isCaptain ? 0x55FF55 : (member.isCommander ? 0xFFAA00 : 0xAAAAAA);

            boolean hovered = mouseX >= xStart && mouseX <= xStart + 210 && mouseY >= rowY && mouseY < rowY + 12;
            if (isUserCaptain && hovered && !member.isCaptain) {
                graphics.fill(xStart - 2, rowY - 2, xStart + 212, rowY + 10, 0x22FFFFFF);
            }

            graphics.drawString(this.font, fullName, xStart, rowY, color);
        }

        if (isUserCaptain) {
            graphics.drawString(this.font, "§7* ЛКМ — сменить роль | ПКМ — сделать командиром", xStart, yStart + 95, 0x888888);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        if (activeTab == -2) return;

        if (activeTab == -1) {
            graphics.drawString(this.font, "Банк", 38, 67, 0xFFFFFF);
            graphics.drawString(this.font, "Маркет", 112, 67, 0xFFFFFF);
            graphics.drawString(this.font, "Казино", 192, 67, 0xFFFFFF);
            graphics.drawString(this.font, "Экипаж", 33, 127, 0xFFFFFF);
            graphics.drawCenteredString(font, "Инвестиции", 210, 127, 0xFFFFFF);
            graphics.drawString(this.font, "Наборы", 112, 127, 0xFFFFFF);
            return;
        }
    }

    private boolean isMouseOverIcon(int x, int y, int width, int height, double mouseX, double mouseY) {
        return mouseX >= (this.leftPos + x) && mouseX < (this.leftPos + x + width) &&
                mouseY >= (this.topPos + y) && mouseY < (this.topPos + y + height);
    }
}