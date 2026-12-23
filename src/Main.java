import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        LibraryBook[] items = new LibraryBook[3];
        items[0] = new LibraryBook();
        items[0].setTitle("Sample A");
        items[1] = new LibraryBook("Sample B", 6 ,10);
        items[2] = new LibraryBook("Sample C", 6 ,10);

        /*
        Все хотят на Сво
        Все хотят я дам им Zov
        ДТретью строчку я не помню
        Едем нагибать хохлов
         */
        int vybor;

        do{
            System.out.println("1. Display all objects.");
            System.out.println("2. returnBooks.");
            System.out.println("3. borrowBooks.");
            System.out.println("4. Check availableCopies.");
            System.out.println("5. Change totalCopies.");
            System.out.println("0. Exit.");

            vybor = choiceInt(scanner, "What do you need?:");

            switch(vybor){
                case 0 -> System.out.println("Come back please :cry:");
                case 1 -> {
                    for(LibraryBook item : items){
                        System.out.println(item);
                    }
                }
                case 2, 3, 4, 5 -> complexOptions(scanner, items, vybor);
                default -> System.out.println("Invalid command, try again.");
            }
        } while(vybor != 0);



    }
    private static int choiceInt(Scanner scanner, String s) {
        System.out.print(s);

        while (!scanner.hasNextInt()) {
            scanner.next();
            System.out.print("Input an integer value: ");
        }

        return scanner.nextInt();
    }

    private static void complexOptions(Scanner scanner, LibraryBook[] items, int n) {
        int bookId = choiceInt(scanner, "Book ID: ");

        //selected - вместо указа постоянно на массив, я короче сделал так чтобы эта переменная хранила как бы
        //ссылку на массив который мы будем использовать
        //удобно с датабазами
        //Should I explain it in English?
        LibraryBook selected = null;
        for (LibraryBook item : items) {
            if (item.getBookId() == bookId) {
                selected = item;
                break;
            }
        }
        if (selected == null) {
            System.out.println("Object not found.");
            return;
        }

        switch (n) {
            case 2 -> {
                int amount = choiceInt(scanner, "Return how many? ");

                boolean canReturn = selected.returnBooks(amount);

                System.out.println(canReturn ? "Returned." : "Cannot return.");
            }

            case 3 -> {
                int amount = choiceInt(scanner, "Borrow how many? ");

                boolean canBorrow = selected.borrowBooks(amount);

                System.out.println(canBorrow ? "Borrowed." : "Cannot borrow.");
            }

            case 4 -> {
                System.out.println("Available: "
                        + selected.getAvailableCopies());
            }

            case 5 -> {
                int total = choiceInt(scanner, "New total: ");

                selected.setTotalCopies(total);

                System.out.println(selected);
            }
        }
    }

}