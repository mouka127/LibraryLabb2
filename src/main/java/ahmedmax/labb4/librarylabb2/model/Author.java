package ahmedmax.labb4.librarylabb2.model;

public class Author {
    private final int authorID;
    private final String name;
    private final int age;
    private final String nationality;

    public Author(int authorID, String name, int age, String nationality){
        this.authorID=authorID;
        this.name=name;
        this.age=age;
        this.nationality=nationality;
    }

    public int getAuthorID(){
        return authorID;
    }

    public String getName(){
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getNationality() {
        return nationality;
    }

    @Override
    public String toString() {
        return name;
    }
}
