public class Library Book{
    private int bookId;
    private String title;
    private int availableCopies;
    private int totalCopies;
    private static int idGenerator = 1;

    public LibraryBook(){
        bookId = idGenerator++;
        title = "Unknown";
        availableCopies = 0;
        totalCopies = 5;
    }
    public LibraryBook(String title , int availableCopies, int totalCopies)
        this();
        setTitle(title);
        setTotalCopies(totalCopies);
        this.availableCopies = 0;
        if (availableCopies >= 0 && availableCopies <= this.totalCopies){
            this.availableCopies = availableCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public void setTitle(String title) {
        if(value != null && !value.trim().isEmpty()){
            this.title = value;
        }
    }

    public void setTotalCopies(int totalCopies) {
        if (value > 0 && value => totalCopies - availableCopies){
            int borrowed = totalCopies - availableCopies;
            totalCopies = value;
            availableCopies = value - borrowed;
        }
    }
    private boolean isValidQuantity(int amount){
            return amount > 0;
    }

    public boolean returnBooks(int amount){
            if(!isValidQuantity(amount) || amount > totalCopies - availableCopies){
                return false;
            }
            availableCopies += amount;
            return true;
    }
    public boolean borrowBooks(int amount){
        if (!isValidQuantity(amount) || amount > availableCopies ){
            return false;
        }
        availableCopies -= amount;
        return true;
    }
    @Override
    public String toString(){
            return "ID:" + bookId
                    + ", Name:" + title
                    + ", State:" + availableCopies
                    + ", Limit:" + totalCopies;
    }
}