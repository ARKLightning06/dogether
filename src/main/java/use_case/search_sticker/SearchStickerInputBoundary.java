package use_case.search_sticker;
/** Input boundary for the search sticker use case. The controller calls this. */
public interface SearchStickerInputBoundary {
    void execute(SearchStickerInputData inputData);
}
