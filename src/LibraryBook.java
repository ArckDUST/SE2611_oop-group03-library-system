public class LibraryBook {
    private int bookId;
    private String title;
    private int availableCopies;
    private int totalCopies;
    private static int idGenerator = 1;

    public LibraryBook() {
        bookId = idGenerator++;
        title = "Unknown";
        availableCopies = 0;
        totalCopies = 5;
    }

    public LibraryBook(String title, int availableCopies, int totalCopies) {
        this();
        assignTitle(title);
        if (totalCopies > 0) {
            this.totalCopies = totalCopies;
        }
        if (availableCopies >= 0 && availableCopies <= this.totalCopies) {
            this.availableCopies = availableCopies;
        }
    }

    public int getBookId() {
        return bookId;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public void setTitle(String title) {
        assignTitle(title);
    }

    private void assignTitle(String title) {
        if (title != null && !title.trim().isEmpty()) {
            this.title = title;
        }
    }

    //written by Anel
    public void setTotalCopies(int totalCopies) {
        int borrowed = this.totalCopies - availableCopies;
        if (totalCopies > 0 && totalCopies >= borrowed) {
            this.totalCopies = totalCopies;
            availableCopies = totalCopies - borrowed;
        }
    }

    private boolean isValidQuantity(int amount) {
        return amount > 0;
    }

    public boolean returnBooks(int amount) {
        if (!isValidQuantity(amount) || amount > totalCopies - availableCopies) {
            return false;
        }
        availableCopies += amount;
        return true;
    }

    //О командная работа
    //написали код
    //посмотрите обнову
    //правильно
    public boolean borrowBooks(int amount) {
        if (!isValidQuantity(amount) || amount > availableCopies) {
            return false;
        }
        availableCopies -= amount;
        return true;
    }

    @Override
    public String toString() {
        return "ID:" + bookId
                + ", Name:" + title
                + ", State:" + availableCopies
                + ", Limit:" + totalCopies;
    }
}