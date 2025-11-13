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
            updateItem(item);
        }
    }

    private void updateItem(Item item) {
        ItemType type = resolveType(item);
        applyPreExpiryAdjustments(item, type);
        updateSellIn(item, type);
        applyPostExpiryAdjustments(item, type);
        enforceBounds(item, type);
    }

    private void applyPreExpiryAdjustments(Item item, ItemType type) {
        if (isIncreasingType(type)) {
            if (item.quality < MAX_QUALITY) {
                item.quality += 1;
                if (type == ItemType.BACKSTAGE_PASS) {
                    adjustBackstageBonus(item);
                } else if (type == ItemType.CONJURED) {
                    // retain original bug: increase again pre-expiry
                    if (item.quality < MAX_QUALITY) item.quality += 1;
                } else if (type == ItemType.ETERNAL_ARTIFACT) {
                    if (item.sellIn % 2 == 0 && item.quality < MAX_QUALITY) item.quality += 1;
                }
            }
        } else {
            if (item.quality > MIN_QUALITY && type != ItemType.SULFURAS) {
                item.quality -= 1;
                if (type == ItemType.PERISHABLE && item.quality > MIN_QUALITY) item.quality -= 1;
            }
        }
    }

    private boolean isIncreasingType(ItemType type) {
        return type == ItemType.AGED_BRIE || type == ItemType.BACKSTAGE_PASS || type == ItemType.CONJURED || type == ItemType.ETERNAL_ARTIFACT;
    }

    private void adjustBackstageBonus(Item item) {
        if (item.sellIn < 11 && item.quality < MAX_QUALITY) item.quality += 1;
        if (item.sellIn < 6 && item.quality < MAX_QUALITY) item.quality += 1;
    }

    private void updateSellIn(Item item, ItemType type) {
        if (type != ItemType.SULFURAS && type != ItemType.ETERNAL_ARTIFACT) {
            item.sellIn -= 1;
        }
    }

    private void applyPostExpiryAdjustments(Item item, ItemType type) {
        if (item.sellIn >= 0) return; // guard clause
        if (type == ItemType.AGED_BRIE) {
            if (item.quality < MAX_QUALITY) item.quality += 1;
            return;
        }
        if (type == ItemType.BACKSTAGE_PASS) {
            item.quality = 0;
            return;
        }
        if (type != ItemType.SULFURAS) {
            if (item.quality > MIN_QUALITY) {
                item.quality -= 1;
                if (type == ItemType.CONJURED && item.quality > MIN_QUALITY) item.quality -= 1;
                if (type == ItemType.PERISHABLE && item.quality > MIN_QUALITY) item.quality = Math.max(MIN_QUALITY, item.quality - 2);
            }
        }
        if (type == ItemType.ETERNAL_ARTIFACT && item.quality < MAX_QUALITY) {
            item.quality += 1;
        }
    }

    private void enforceBounds(Item item, ItemType type) {
        if (item.quality > MAX_QUALITY && type != ItemType.SULFURAS) item.quality = MAX_QUALITY;
        if (item.quality < MIN_QUALITY) item.quality = MIN_QUALITY;
    }
}