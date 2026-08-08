package ru.etc1337.client.modules.impl.visuals;

import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.joml.Vector4d;
import ru.etc1337.api.TempColor;
import ru.etc1337.api.events.impl.game.EventUpdate;
import ru.etc1337.api.events.impl.render.EventRender2D;
import ru.etc1337.api.render.font.FontRenderer;
import ru.etc1337.api.render.font.Fonts;
import ru.etc1337.api.render.rect.ShapeProperties;
import ru.etc1337.api.settings.impl.MultiModeSetting;
import ru.etc1337.api.util.render.ProjectionUtility;
import ru.etc1337.client.modules.Module;
import ru.etc1337.client.modules.api.ModuleCategory;
import ru.etc1337.client.modules.api.ModuleInfo;

import java.util.ArrayList;
import java.util.List;

@ModuleInfo(name = "Entity ESP", category = ModuleCategory.VISUALS)
public class EntityESP extends Module {
    public final MultiModeSetting modes = new MultiModeSetting("entityesp.modes", this, "entityesp.modes.players", "entityesp.modes.items");

    List<PlayerEntity> players = new ArrayList<>();
    List<ItemEntity> items = new ArrayList<>();

    @EventHandler
    public void onTick(EventUpdate e) {
        players.clear();
        items.clear();
        mc.world.getEntities().forEach(entity -> {
            if (entity instanceof ItemEntity itemEntity) {
                items.add(itemEntity);
            } else if (entity instanceof PlayerEntity player) {
                players.add(player);
            }
        });
    }

    @EventHandler
    public void onRender2D(EventRender2D e) {
        DrawContext context = e.getDrawContext();
        MatrixStack matrix = context.getMatrices();
        FontRenderer font = Fonts.SEMIBOLD.get(15);
        if (modes.get(0).isEnabled()) {
            for (PlayerEntity player : players) {
                if (player == null || mc.options.getPerspective().equals(Perspective.FIRST_PERSON) && player == mc.player) continue;

                Vector4d vec4d = ProjectionUtility.getVector4D(player);
                boolean friend = false;

                if (ProjectionUtility.outOfScreen(vec4d)) continue;

                drawText(matrix, friend, getTextPlayer(player), ProjectionUtility.centerX(vec4d), vec4d.y - 3, font);
            }
        }
        if (modes.get(1).isEnabled()) {
            for (ItemEntity item : items) {
                if (item == null) continue;

                Vector4d vec4d = ProjectionUtility.getVector4D(item);

                if (ProjectionUtility.outOfScreen(vec4d)) continue;

                ItemStack stack = item.getStack();
                int count = stack.getCount();
                Text display = stack.getName();
                if (count > 1) {
                    display = display.copy().append(String.format(" %sx", count));
                }
                drawText(matrix, false, display, ProjectionUtility.centerX(vec4d), vec4d.y - 3, font);
            }
        }
    }

    private MutableText getTextPlayer(PlayerEntity player) {
        float health = player.getHealth();
        MutableText text = Text.empty();
        text.append(player.getDisplayName()); // PREFIX
        text.append(String.format(" [%s%.1f%s%s]", getHealthColor(health, player.getMaxHealth()),  health, "hp", Formatting.RESET).replace(",",".")); // PREFIX

        return text;
    }

    public Formatting getHealthColor(float hp, float maxHp) {
        float health = (hp == 1000) ? 20 : hp;
        float healthPercentage = health / maxHp;

        if (healthPercentage <= 0.25f) {
            return Formatting.RED;
        } else if (healthPercentage <= 0.5f) {
            return Formatting.GOLD;
        } else if (healthPercentage <= 0.75f) {
            return Formatting.YELLOW;
        } else {
            return Formatting.GREEN;
        }
    }

    private void drawText(MatrixStack matrix, boolean friend, Text text, double startX, double startY, FontRenderer font) {
        int paddingX = 2;
        float paddingY = 0.75F;
        float height = font.getFont().getSize() / 1.5F;
        float width = font.getStringWidth(text);
        float posX = (float) (startX - width / 2);
        float posY = (float) startY - height;

        rectangle.render(ShapeProperties.create(matrix, posX - paddingX, posY - paddingY, width + paddingX * 2, height + paddingY * 2)
                .round(2).color(TempColor.getModuleBackground().getRGB()).build());
        font.drawText(matrix, text, posX, posY + 3);
    }
}
