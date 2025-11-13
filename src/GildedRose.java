public class GildedRose {
    private static final int MAX_QUALITY = 50;
    private static final int MIN_QUALITY = 0;

    Item[] items;

    public GildedRose(Item[] items) {
        this.items = items;
    }

    private ItemType resolveType(Item item) {
        String name = item.name;
        if (name.equals("Aged Brie")) return ItemType.AGED_BRIE;
        if (name.equals("Backstage passes to a TAFKAL80ETC concert")) return ItemType.BACKSTAGE_PASS;
        if (name.equals("Conjured Mana Cake")) return ItemType.CONJURED;
        if (name.equals("Eternal Artifact")) return ItemType.ETERNAL_ARTIFACT;
        if (name.equals("Sulfuras, Hand of Ragnaros")) return ItemType.SULFURAS;
        if (name.contains("Perishable")) return ItemType.PERISHABLE;
        return ItemType.DEFAULT;
    }

    public void updateQuality() {
        for (Item item : items) {
            ItemType type = resolveType(item);

            // Pre-expiry adjustments
            if (!(type == ItemType.AGED_BRIE || type == ItemType.BACKSTAGE_PASS || type == ItemType.CONJURED || type == ItemType.ETERNAL_ARTIFACT)) {
                if (item.quality > MIN_QUALITY && type != ItemType.SULFURAS) {
                    item.quality -= 1;
                    if (type == ItemType.PERISHABLE && item.quality > MIN_QUALITY) {
                        item.quality -= 1; // extra degrade for perishable
                    }
                }
            } else {
                if (item.quality < MAX_QUALITY) {
                    item.quality += 1; // base increase
                    if (type == ItemType.BACKSTAGE_PASS) {
                        if (item.sellIn < 11 && item.quality < MAX_QUALITY) {
                            item.quality += 1;
                        }
                        if (item.sellIn < 6 && item.quality < MAX_QUALITY) {
                            item.quality += 1;
                        }
                    } else if (type == ItemType.CONJURED) {
                        // As in original code (bug retained): increase instead of degrade pre-expiry
                        if (item.quality < MAX_QUALITY) {
                            item.quality += 1;
                        }
                    } else if (type == ItemType.ETERNAL_ARTIFACT) {
                        if (item.sellIn % 2 == 0 && item.quality < MAX_QUALITY) {
                            item.quality += 1;
                        }
                    }
                }
            }

            // sellIn update (Eternal & Sulfuras do not change)
            if (type != ItemType.SULFURAS && type != ItemType.ETERNAL_ARTIFACT) {
                item.sellIn -= 1;
            }

            // Post-expiry adjustments
            if (item.sellIn < 0) {
                if (type == ItemType.AGED_BRIE) {
                    if (item.quality < MAX_QUALITY) {
                        item.quality += 1;
                    }
                } else if (type == ItemType.BACKSTAGE_PASS) {
                    item.quality = 0; // clearer than subtracting itself
                } else if (type != ItemType.SULFURAS) {
                    if (item.quality > MIN_QUALITY) {
                        item.quality -= 1;
                        if (type == ItemType.CONJURED && item.quality > MIN_QUALITY) {
                            item.quality -= 1; // extra degrade after expiry
                        }
                        if (type == ItemType.PERISHABLE) {
                            // original logic degraded 2 more after base -1
                            if (item.quality > MIN_QUALITY) item.quality -= 2;
                        }
                    }
                }
                if (type == ItemType.ETERNAL_ARTIFACT && item.quality < MAX_QUALITY) {
                    item.quality += 1; // extra slow growth post-expiry
                }
            }

            // Enforce bounds (Sulfuras excluded from upper cap originally)
            if (item.quality > MAX_QUALITY && type != ItemType.SULFURAS) {
                item.quality = MAX_QUALITY;
            }
            if (item.quality < MIN_QUALITY) {
                item.quality = MIN_QUALITY;
            }
        }
    }
}