package io.github.haykam821.highlightunrestrictor.compat;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import io.github.haykam821.highlightunrestrictor.config.HighlightUnrestrictorConfigScreen;

public class HighlightUnrestrictorModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return HighlightUnrestrictorConfigScreen::new;
    }
}
