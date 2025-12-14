package io.github.haykam821.highlightunrestrictor;

import net.fabricmc.api.ClientModInitializer;

public class HighlightUnrestrictorClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HighlightUnrestrictorConfig.load();
    }
}
