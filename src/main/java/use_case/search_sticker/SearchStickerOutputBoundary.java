package use_case.search_sticker;
/** Output boundary for the search sticker use case. The presenter implements this. */
public interface SearchStickerOutputBoundary {
    void prepareSuccessView(SearchStickerOutputData outputData);
    void prepareFailView(String errorMessage);
}
