public class EternalArtifactUpdater implements ItemUpdater {
    private static final int MAX_QUALITY = 50;
    @Override
    public void update(Item item) {
        if (item.quality < MAX_QUALITY) {
            item.quality += 1;
            if (item.sellIn % 2 == 0 && item.quality < MAX_QUALITY) item.quality += 1;
        }
        // sellIn does not change
        if (item.sellIn < 0 && item.quality < MAX_QUALITY) item.quality += 1;
        enforceBounds(item);
    }
    private void enforceBounds(Item item) {
        if (item.quality > MAX_QUALITY) item.quality = MAX_QUALITY;
        if (item.quality < 0) item.quality = 0;
    }
}
