public class Main {
    public static void main(String[] args) {
        LibraryBookp[] items = new LibraryBookp[3];
        items[0] = new LibraryBook();
        items[0].setTitle("Sample A");
        items[1] = new LibraryBook("Sample B", 6 ,10);
        items[2] = new LibraryBook("Sample C", 6 ,10);

        for(int j = 0; j < items.length; j++){
            System.out.println(items[j])
        }
    }
}