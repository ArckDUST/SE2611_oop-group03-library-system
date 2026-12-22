import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        LibraryBook[] items = new LibraryBook[3];
        items[0] = new LibraryBook();
        items[0].setTitle("Sample A");
        items[1] = new LibraryBook("Sample B", 6 ,10);
        items[2] = new LibraryBook("Sample C", 6 ,10);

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
                case 2, 3, 4, 5 -> System.out.println("Seichas napishu funkciyu");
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



}