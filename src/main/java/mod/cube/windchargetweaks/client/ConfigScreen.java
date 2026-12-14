package mod.cube.windchargetweaks.client;

import mod.cube.windchargetweaks.config.ModConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class ConfigScreen extends Screen {
    private final Screen parent;
    private final ModConfig config;

    private EditBox pearlHitboxBox;
    private EditBox windChargeHitboxBox;
    private EditBox windChargeDivergenceBox;
    private EditBox pearlDivergenceBox;
    private Button doneButton;

    public ConfigScreen(Screen parent, ModConfig config) {
        super(Component.literal("Wind Charge & Pearl Tweaks"));
        this.parent = parent;
        this.config = config;
    }

    @Override
    protected void init() {
        int labelX = this.width / 2 - 155;
        int fieldX = this.width / 2 + 55;
        int startY = 48;
        int rowSpacing = 28;

        this.pearlHitboxBox = createFloatBox(fieldX, startY, this.config.PearlHitboxMultiplier, true);
        this.windChargeHitboxBox = createFloatBox(fieldX, startY + rowSpacing, this.config.WindChargeHitboxMultiplier, true);
        this.windChargeDivergenceBox = createFloatBox(fieldX, startY + rowSpacing * 2, this.config.WindChargeDivergence, false);
        this.pearlDivergenceBox = createFloatBox(fieldX, startY + rowSpacing * 3, this.config.PearlDivergence, false);

        this.addRenderableWidget(this.pearlHitboxBox);
        this.addRenderableWidget(this.windChargeHitboxBox);
        this.addRenderableWidget(this.windChargeDivergenceBox);
        this.addRenderableWidget(this.pearlDivergenceBox);

        // Reset to Defaults button
        this.addRenderableWidget(Button.builder(Component.literal("Reset Defaults"), button -> {
            ModConfig defaults = new ModConfig();
            this.pearlHitboxBox.setValue(Float.toString(defaults.PearlHitboxMultiplier));
            this.windChargeHitboxBox.setValue(Float.toString(defaults.WindChargeHitboxMultiplier));
            this.windChargeDivergenceBox.setValue(Float.toString(defaults.WindChargeDivergence));
            this.pearlDivergenceBox.setValue(Float.toString(defaults.PearlDivergence));
            validateAll();
        }).bounds(this.width / 2 - 155, this.height - 28, 100, 20).build());

        // Done / Save button
        this.doneButton = this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> {
            if (saveAndClose()) {
                this.onClose();
            }
        }).bounds(this.width / 2 - 50, this.height - 28, 100, 20).build());

        // Cancel button
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> this.onClose())
                .bounds(this.width / 2 + 55, this.height - 28, 100, 20).build());

        validateAll();
    }

    private EditBox createFloatBox(int x, int y, float initialValue, boolean strictlyPositive) {
        EditBox box = new EditBox(this.font, x, y, 100, 20, Component.empty());
        box.setValue(Float.toString(initialValue));
        box.setResponder(text -> validateBox(box, strictlyPositive));
        return box;
    }

    private boolean validateBox(EditBox box, boolean strictlyPositive) {
        boolean valid = parseFloat(box.getValue(), strictlyPositive) != null;
        box.setTextColor(valid ? 0xFFE0E0E0 : 0xFFFF5555);
        if (this.doneButton != null) {
            validateAll();
        }
        return valid;
    }

    private void validateAll() {
        boolean allValid =
                parseFloat(this.pearlHitboxBox.getValue(), true) != null &&
                        parseFloat(this.windChargeHitboxBox.getValue(), true) != null &&
                        parseFloat(this.windChargeDivergenceBox.getValue(), false) != null &&
                        parseFloat(this.pearlDivergenceBox.getValue(), false) != null;
        this.doneButton.active = allValid;
    }

    private Float parseFloat(String text, boolean strictlyPositive) {
        try {
            float val = Float.parseFloat(text.trim());
            if (!Float.isFinite(val)) return null;
            if (strictlyPositive ? val <= 0.0f : val < 0.0f) return null;
            return val;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private boolean saveAndClose() {
        Float pearlHitbox = parseFloat(this.pearlHitboxBox.getValue(), true);
        Float windHitbox = parseFloat(this.windChargeHitboxBox.getValue(), true);
        Float windDiv = parseFloat(this.windChargeDivergenceBox.getValue(), false);
        Float pearlDiv = parseFloat(this.pearlDivergenceBox.getValue(), false);

        if (pearlHitbox == null || windHitbox == null || windDiv == null || pearlDiv == null) {
            return false;
        }

        this.config.PearlHitboxMultiplier = pearlHitbox;
        this.config.WindChargeHitboxMultiplier = windHitbox;
        this.config.WindChargeDivergence = windDiv;
        this.config.PearlDivergence = pearlDiv;
        this.config.sanitize();

        ModConfig.save(this.config);
        ModConfig.load();
        return true;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        graphics.centeredText(this.font, this.title, this.width / 2, 16, 0xFFFFFFFF);

        int labelX = this.width / 2 - 155;
        int startY = 54;
        int rowSpacing = 28;

        graphics.text(this.font, "Pearl Hitbox Multiplier", labelX, startY, 0xFFFFFFFF);
        graphics.text(this.font, "Wind Charge Hitbox Multiplier", labelX, startY + rowSpacing, 0xFFFFFFFF);
        graphics.text(this.font, "Wind Charge Divergence", labelX, startY + rowSpacing * 2, 0xFFFFFFFF);
        graphics.text(this.font, "Pearl Divergence", labelX, startY + rowSpacing * 3, 0xFFFFFFFF);

        if (this.minecraft != null && this.minecraft.level != null && !this.minecraft.isLocalServer()) {
            graphics.centeredText(
                    this.font,
                    Component.literal("Note: Connected to remote server — edits only change your local file."),
                    this.width / 2,
                    startY + rowSpacing * 4 + 8,
                    0xFFFFAA00
            );
        }
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreenAndShow(this.parent);
        }
    }
}
