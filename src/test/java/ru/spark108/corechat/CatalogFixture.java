package ru.spark108.corechat;

import java.util.Map;

/** Build the same immutable catalogs as CoreChat without changing its live client state. */
public final class CatalogFixture {
    public static ChannelCatalog from(Map<String, String> labels) {
        return ChannelCatalog.from(labels);
    }
}
