public class BackstagePassUpdater implements ItemUpdater {
    private static final int MAX_QUALITY = 50;
    @Override
    public void update(Item item) {
        if (item.quality < MAX_QUALITY) {
            item.quality += 1;
            if (item.sellIn < 11 && item.quality < MAX_QUALITY) item.quality += 1;
            if (item.sellIn < 6 && item.quality < MAX_QUALITY) item.quality += 1;
        }
        item.sellIn -= 1;
        if (item.sellIn < 0) item.quality = 0;
        enforceBounds(item);
    }
    private void enforceBounds(Item item) {
        if (item.quality > MAX_QUALITY) item.quality = MAX_QUALITY;
        if (item.quality < 0) item.quality = 0;
    }
}
