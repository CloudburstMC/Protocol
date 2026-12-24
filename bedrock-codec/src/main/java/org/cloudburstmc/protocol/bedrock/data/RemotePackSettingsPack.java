package org.cloudburstmc.protocol.bedrock.data;

import lombok.Value;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Value
public class RemotePackSettingsPack {
    UUID packId;
    String packVersion;
    String contentId;
    String name;
    String description;
    boolean marketplaceItem;
    boolean platformLocked;
    boolean addon;
    List<Setting> settings;
    /** Values can be Float, Boolean, String or List of String. */
    Map<String, Object> values;
    List<Localization> localizationKeys;

    @Value
    public static class Localization {
        String locKey;
        Map<String, String> localizedValues;
    }

    public interface Setting {
        String getText();
    }

    @Value
    public static class Option {
        String name;
        String text;
    }

    @Value
    public static class Label implements Setting {
        String text;
    }

    @Value
    public static class Slider implements Setting {
        String name;
        String text;
        float min;
        float max;
        float step;
        float defaultValue;
    }

    @Value
    public static class Toggle implements Setting {
        String name;
        String text;
        boolean defaultValue;
    }

    @Value
    public static class Dropdown implements Setting {
        String name;
        String text;
        List<Option> options;
        String defaultValue;
    }

    @Value
    public static class MultiSelect implements Setting {
        String name;
        String text;
        List<Option> options;
        List<String> defaults;
        String selectionText;
    }
}
