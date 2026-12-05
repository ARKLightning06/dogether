package use_case.search_sticker;
/** Thrown when a sticker source can't be reached or returns something unreadable. */
public class StickerSearchException extends Exception {
    public StickerSearchException(String message) {
        super(message);
    }
}
