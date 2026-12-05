package use_case.search_sticker;

import entity.Sticker;
import java.util.List;
/** What the search sticker use case needs from a sticker source such as GIPHY or Pixabay. */
public interface SearchStickerDataAccessInterface {
    List<Sticker> searchStickers(String query) throws StickerSearchException;
}
