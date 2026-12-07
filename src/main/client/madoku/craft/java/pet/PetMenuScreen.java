package madoku.craft.java.pet;

import com.mojang.blaze3d.platform.InputConstants;
import madoku.craft.java.core.menu.MenuScreen;
import madoku.craft.java.core.menu.MenuSoundManager;
import madoku.craft.java.pet.PetPayloadAPIManager.UpgradePetPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Dedicated screen for pet equipment and upgrade inputs. */
public final class PetMenuScreen extends AbstractContainerScreen<PetMenu> {
	private static final Identifier CONTAINER_TEXTURE = texture("madoku-menu/pet-menu-container.png");
	private static final Identifier PET_SLOT_TEXTURE = texture("shared-ui/pet-slot.png");
	private static final Identifier UPGRADE_TEXTURE = texture("shared-ui/upgrade-button.png");
	private static final Identifier UPGRADE_HIGHLIGHTED_TEXTURE = texture("shared-ui/upgrade-button-highlighted.png");
	private static final Identifier UPGRADE_LOCKED_TEXTURE = texture("shared-ui/upgrade-button-locked.png");
	private static final Identifier EXIT_TEXTURE = texture("shared-ui/exit-button.png");
	private static final Identifier EXIT_HIGHLIGHTED_TEXTURE = texture("shared-ui/exit-button-highlighted.png");
	private static final int PANEL_WIDTH = 176;
	private static final int PANEL_HEIGHT = 224;
	private static final int PET_SLOT_LEFT = 12;
	private static final int PET_SLOT_TOP = 22;
	private static final int PET_SLOT_STEP = 20;
	private static final int UPGRADE_BUTTON_X = 76;
	private static final int UPGRADE_BUTTON_Y = 103;
	private static final int UPGRADE_BUTTON_WIDTH = 54;
	private static final int UPGRADE_BUTTON_HEIGHT = 14;
	private static final int EXIT_X = 157;
	private static final int EXIT_Y = 7;
	private static final int EXIT_SIZE = 12;
	private static final int HEADER_TEXT_COLOR = 0xFF404040;
	private static final float HEADER_TEXT_SCALE = 0.8F;

	public PetMenuScreen(PetMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
		this.imageWidth = PANEL_WIDTH;
		this.imageHeight = PANEL_HEIGHT;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void onClose() {
		super.onClose();
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		graphics.blit(RenderPipelines.GUI_TEXTURED, CONTAINER_TEXTURE, leftPos, topPos, 0.0F, 0.0F, 256, 256, 256, 256);

		for (int index = 0; index < PetEntitiesAPIManager.SLOT_COUNT; index++) {
			int slotIndex = PetMenu.PET_SLOT_START + index;
			if (slotIndex >= getMenu().slots.size() || getMenu().slots.get(slotIndex).hasItem()) continue;
			blitPetSlotIcon(graphics, PET_SLOT_LEFT, PET_SLOT_TOP + index * PET_SLOT_STEP);
		}

		if (!getMenu().slots.get(PetMenu.UPGRADE_SLOT_START).hasItem()) blitPetSlotIcon(graphics, 95, 26);
		PetMenu.UpgradeRequirements requirements = getMenu().getUpgradeRequirements();
		drawUpgradeRequirements(graphics, requirements);

		boolean upgradeHovered = requirements.canUpgrade() && contains(leftPos + UPGRADE_BUTTON_X, topPos + UPGRADE_BUTTON_Y, UPGRADE_BUTTON_WIDTH, UPGRADE_BUTTON_HEIGHT, mouseX, mouseY);
		Identifier upgradeTexture = !requirements.canUpgrade()
			? UPGRADE_LOCKED_TEXTURE
			: upgradeHovered ? UPGRADE_HIGHLIGHTED_TEXTURE : UPGRADE_TEXTURE;
		graphics.blit(
			RenderPipelines.GUI_TEXTURED,
			upgradeTexture,
			leftPos + UPGRADE_BUTTON_X,
			topPos + UPGRADE_BUTTON_Y,
			0.0F,
			0.0F,
			UPGRADE_BUTTON_WIDTH,
			UPGRADE_BUTTON_HEIGHT,
			UPGRADE_BUTTON_WIDTH,
			UPGRADE_BUTTON_HEIGHT
		);
		drawTextCenteredInButton(graphics, Component.translatable("menu.madoku-craft.pets.upgrade").getString());

		boolean exitHovered = contains(leftPos + EXIT_X, topPos + EXIT_Y, EXIT_SIZE, EXIT_SIZE, mouseX, mouseY);
		graphics.blit(
			RenderPipelines.GUI_TEXTURED,
			exitHovered ? EXIT_HIGHLIGHTED_TEXTURE : EXIT_TEXTURE,
			leftPos + EXIT_X,
			topPos + EXIT_Y,
			0.0F,
			0.0F,
			EXIT_SIZE,
			EXIT_SIZE,
			EXIT_SIZE,
			EXIT_SIZE
		);
		drawCenteredText(graphics, Component.translatable("menu.madoku-craft.pets.title").getString(), 20, 7);
		drawCenteredText(graphics, Component.translatable("menu.madoku-craft.pets.upgrade_title").getString(), 103, 7);
	}

	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
		// The background art supplies the inventory layout; only the custom headings are shown.
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		graphics.nextStratum();
		renderTooltip(graphics, mouseX, mouseY);
	}

	@Override
	protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
		for (Slot slot : getMenu().slots) {
			boolean active = slot.isActive();
			boolean hasItem = slot.hasItem();
			boolean hovered = contains(leftPos + slot.x, topPos + slot.y, 16, 16, mouseX, mouseY);
			if (!active || !hasItem) continue;
			if (hovered) {
				graphics.setTooltipForNextFrame(this.font, slot.getItem(), mouseX, mouseY);
				return;
			}
		}

		PetMenu.UpgradeRequirements requirements = getMenu().getUpgradeRequirements();
		int[] ingredientX = {69, 95, 121};
		for (int index = 0; index < requirements.ingredients().size() && index < ingredientX.length; index++) {
			boolean hovered = contains(leftPos + ingredientX[index], topPos + 74, 16, 16, mouseX, mouseY);
			ItemStack requiredItem = new ItemStack(requirements.ingredients().get(index).ingredient().item());
			if (!hovered) continue;
			graphics.setTooltipForNextFrame(this.font, requiredItem, mouseX, mouseY);
			return;
		}

		super.renderTooltip(graphics, mouseX, mouseY);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return super.mouseClicked(event, doubleClick);
		int mouseX = (int) event.x();
		int mouseY = (int) event.y();
		if (contains(leftPos + EXIT_X, topPos + EXIT_Y, EXIT_SIZE, EXIT_SIZE, mouseX, mouseY)) {
			MenuSoundManager.playButtonClick();
			super.onClose();
			Minecraft.getInstance().setScreenAndShow(new MenuScreen());
			return true;
		}
		if (contains(leftPos + UPGRADE_BUTTON_X, topPos + UPGRADE_BUTTON_Y, UPGRADE_BUTTON_WIDTH, UPGRADE_BUTTON_HEIGHT, mouseX, mouseY)) {
			if (getMenu().getUpgradeRequirements().canUpgrade()) {
				MenuSoundManager.playButtonClick();
				ClientPlayNetworking.send(new UpgradePetPayload());
			}
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	private void blitSlotIcon(GuiGraphics graphics, Identifier texture, int x, int y) {
		graphics.blit(RenderPipelines.GUI_TEXTURED, texture, leftPos + x, topPos + y, 0.0F, 0.0F, 16, 16, 16, 16);
	}

	private void blitPetSlotIcon(GuiGraphics graphics, int x, int y) {
		blitSlotIcon(graphics, PET_SLOT_TEXTURE, x, y);
	}

	private void drawUpgradeRequirements(GuiGraphics graphics, PetMenu.UpgradeRequirements requirements) {
		int petX = 69;
		int bottleX = 95;
		int essenceX = 121;
		int slotY = 74;
		if (!requirements.hasTarget()) {
			return;
		}

		int[] ingredientX = { petX, bottleX, essenceX };
		for (int index = 0; index < requirements.ingredients().size() && index < ingredientX.length; index++) {
			PetMenu.IngredientRequirement requirement = requirements.ingredients().get(index);
			drawRequirement(graphics, new ItemStack(requirement.ingredient().item()), requirement, ingredientX[index], slotY);
		}
	}

	private void drawRequirement(
		GuiGraphics graphics,
		ItemStack requiredItem,
		PetMenu.IngredientRequirement requirement,
		int slotX,
		int slotY
	) {
		graphics.renderItem(requiredItem, leftPos + slotX, topPos + slotY);
		String text = requirement.displayText();
		float scale = Math.min(0.7F, 14.0F / Math.max(1, this.font.width(text)));
		float textWidth = this.font.width(text) * scale;
		float textHeight = this.font.lineHeight * scale;
		int x = Math.round(leftPos + slotX + 8.0F - textWidth / 2.0F);
		int y = Math.round(topPos + slotY + 16.0F - textHeight);
		int color = requirement.isMet() ? 0xFF55FF55 : 0xFFFF5555;
		graphics.pose().pushMatrix();
		graphics.pose().scale(scale, scale);
		graphics.drawString(this.font, text, Math.round(x / scale), Math.round(y / scale), color, true);
		graphics.pose().popMatrix();
	}

	private void drawTextCenteredInButton(GuiGraphics graphics, String text) {
		float scale = HEADER_TEXT_SCALE;
		float textWidth = this.font.width(text) * scale;
		float textHeight = this.font.lineHeight * scale;
		int x = Math.round(leftPos + UPGRADE_BUTTON_X + UPGRADE_BUTTON_WIDTH / 2.0F - textWidth / 2.0F);
		int y = Math.round(topPos + UPGRADE_BUTTON_Y + UPGRADE_BUTTON_HEIGHT / 2.0F - textHeight / 2.0F) + 1;
		graphics.pose().pushMatrix();
		graphics.pose().scale(scale, scale);
		graphics.drawString(this.font, text, Math.round(x / scale), Math.round(y / scale), HEADER_TEXT_COLOR, false);
		graphics.pose().popMatrix();
	}

	private void drawCenteredText(GuiGraphics graphics, String text, int centerX, int y) {
		int textWidth = Math.round(this.font.width(text) * HEADER_TEXT_SCALE);
		int x = leftPos + centerX - textWidth / 2;
		graphics.pose().pushMatrix();
		graphics.pose().scale(HEADER_TEXT_SCALE, HEADER_TEXT_SCALE);
		graphics.drawString(this.font, text, Math.round(x / HEADER_TEXT_SCALE), Math.round((topPos + y) / HEADER_TEXT_SCALE), HEADER_TEXT_COLOR, false);
		graphics.pose().popMatrix();
	}

	private static boolean contains(int x, int y, int width, int height, int mouseX, int mouseY) {
		return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
	}

	private static Identifier texture(String path) {
		return Identifier.fromNamespaceAndPath("madoku-craft", "textures/" + path);
	}
}
