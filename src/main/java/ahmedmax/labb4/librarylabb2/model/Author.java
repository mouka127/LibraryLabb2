package ahmedmax.labb4.librarylabb2.model;

/**
 * Represents an author in the library system.
 * Immutable class storing author information.
 */
public class Author {
    private final int authorID;
    private final String name;
    private final int age;
    private final String nationality;

    /**
     * Constructs a new Author.
     * @param authorID unique author identifier
     * @param name author's name
     * @param age author's age
     * @param nationality author's nationality
     */
    public Author(int authorID, String name, int age, String nationality){
        this.authorID=authorID;
        this.name=name;
        this.age=age;
        this.nationality=nationality;
    }

    /** @return the author's unique ID */
    public int getAuthorID(){
        return authorID;
    }

    /** @return the author's name */
    public String getName(){
        return name;
    }

    /** @return the author's age */
    public int getAge() {
        return age;
    }

    /** @return the author's nationality */
    public String getNationality() {
        return nationality;
    }

    /**
     * @return string
     */
    @Override
    public String toString() {
        return name;
    }
}
