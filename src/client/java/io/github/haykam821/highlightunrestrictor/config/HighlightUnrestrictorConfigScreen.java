package io.github.haykam821.highlightunrestrictor.config;

import io.github.haykam821.highlightunrestrictor.HighlightUnrestrictorConfig;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class HighlightUnrestrictorConfigScreen extends Screen {
    private final Screen parent;

    public HighlightUnrestrictorConfigScreen(Screen parent) {
        super(Component.translatable("screen.highlightunrestrictor.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int buttonWidth = 220;
        int x = (this.width - buttonWidth) / 2;
        int y = this.height / 4;

        Button.Builder toggleBuilder = Button.builder(this.getToggleText(), button -> {
            HighlightUnrestrictorConfig config = HighlightUnrestrictorConfig.get();
            config.setIgnoreMatchingColors(!config.ignoresMatchingColors());
            HighlightUnrestrictorConfig.save();
            button.setMessage(this.getToggleText());
        });
        this.addRenderableWidget(toggleBuilder.bounds(x, y, buttonWidth, 20).build());

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> this.onClose())
                .bounds(x, y + 24, buttonWidth, 20)
                .build());
    }

    private Component getToggleText() {
        boolean enabled = HighlightUnrestrictorConfig.get().ignoresMatchingColors();
        return Component.translatable(
                "option.highlightunrestrictor.ignore_matching_colors",
                enabled ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF
        );
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }
}
