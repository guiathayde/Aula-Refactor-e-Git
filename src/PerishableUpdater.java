public class PerishableUpdater implements ItemUpdater {
    private static final int MAX_QUALITY = 50;
    @Override
    public void update(Item item) {
        if (item.quality > 0) {
            item.quality -= 1;
            if (item.quality > 0) item.quality -= 1; // extra degrade
        }
        item.sellIn -= 1;
        if (item.sellIn < 0 && item.quality > 0) {
            item.quality -= 1;
            if (item.quality > 0) item.quality = Math.max(0, item.quality - 2);
        }
        enforceBounds(item);
    }
    private void enforceBounds(Item item) {
        if (item.quality > MAX_QUALITY) item.quality = MAX_QUALITY;
        if (item.quality < 0) item.quality = 0;
    }
}
