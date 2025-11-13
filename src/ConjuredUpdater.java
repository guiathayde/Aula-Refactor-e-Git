public class ConjuredUpdater implements ItemUpdater {
    private static final int MAX_QUALITY = 50;
    @Override
    public void update(Item item) {
        if (item.quality < MAX_QUALITY) item.quality = Math.min(MAX_QUALITY, item.quality + 2); // mimic previous +1 +1
        item.sellIn -= 1;
        if (item.sellIn < 0 && item.quality > 0) item.quality = Math.max(0, item.quality - 2);
        enforceBounds(item);
    }
    private void enforceBounds(Item item) {
        if (item.quality > MAX_QUALITY) item.quality = MAX_QUALITY;
        if (item.quality < 0) item.quality = 0;
    }
}
