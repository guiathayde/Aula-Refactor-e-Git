public class GildedRose {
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
            ItemUpdater updater = selectUpdater(resolveType(item));
            updater.update(item);
        }
    }

    private ItemUpdater selectUpdater(ItemType type) {
        switch (type) {
            case AGED_BRIE: return new AgedBrieUpdater();
            case BACKSTAGE_PASS: return new BackstagePassUpdater();
            case CONJURED: return new ConjuredUpdater();
            case ETERNAL_ARTIFACT: return new EternalArtifactUpdater();
            case SULFURAS: return new SulfurasUpdater();
            case PERISHABLE: return new PerishableUpdater();
            default: return new DefaultUpdater();
        }
    }
}