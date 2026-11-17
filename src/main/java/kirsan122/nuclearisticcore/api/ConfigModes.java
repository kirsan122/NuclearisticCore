package kirsan122.nuclearisticcore.api;

public enum ConfigModes {
    NONE("tooltip.nuclearisticcore.mode.none"),
    INPUT("tooltip.nuclearisticcore.mode.input"),
    OUTPUT("tooltip.nuclearisticcore.mode.output");

    public final String translationKey;

    ConfigModes(String translationKey) {
        this.translationKey = translationKey;
    }

    public enum ConfigType {
        ENERGY,
        ITEM,
        FLUID
    }
}



