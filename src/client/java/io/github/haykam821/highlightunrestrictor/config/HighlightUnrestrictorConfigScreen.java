package io.github.haykam821.highlightunrestrictor.config;

import io.github.haykam821.highlightunrestrictor.HighlightUnrestrictorConfig;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ButtonWidget.Builder;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;

public class HighlightUnrestrictorConfigScreen extends Screen {
    private final Screen parent;

    public HighlightUnrestrictorConfigScreen(Screen parent) {
        super(Text.translatable("screen.highlightunrestrictor.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int buttonWidth = 220;
        int x = (this.width - buttonWidth) / 2;
        int y = this.height / 4;

        Builder toggleBuilder = ButtonWidget.builder(this.getToggleText(), button -> {
            HighlightUnrestrictorConfig config = HighlightUnrestrictorConfig.get();
            config.setIgnoreMatchingColors(!config.ignoresMatchingColors());
            HighlightUnrestrictorConfig.save();
            button.setMessage(this.getToggleText());
        });
        this.addDrawableChild(toggleBuilder.dimensions(x, y, buttonWidth, 20).build());

        this.addDrawableChild(ButtonWidget.builder(ScreenTexts.DONE, button -> this.close())
                .dimensions(x, y + 24, buttonWidth, 20)
                .build());
    }

    private Text getToggleText() {
        boolean enabled = HighlightUnrestrictorConfig.get().ignoresMatchingColors();
        return Text.translatable(
                "option.highlightunrestrictor.ignore_matching_colors",
                enabled ? ScreenTexts.ON : ScreenTexts.OFF
        );
    }

    @Override
    public void close() {
        this.client.setScreen(this.parent);
    }
}
