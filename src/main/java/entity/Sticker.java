package entity;
/** A sticker from GIPHY or Pixabay: its id, title and image address. */
public class Sticker {
    private final String id;
    private final String title;
    private final String imageUrl;

    public Sticker(String id, String title, String imageUrl) {
        this.id = id;
        this.title = title;
        this.imageUrl = imageUrl;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getImageUrl() {
        return imageUrl;
    }
}
