package ahmedmax.labb4.librarylabb2.model;

public enum SearchMode {
    Title("Titel"),
    Author("Författare"),
    ISBN("ISBN"),
    Genre("Genre"),
    Rating("Betyg");

    private final String displayName;

    SearchMode(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}