import java.util.Scanner;

public class Main{
    public static void main(String[] args){
        Product[] products = new Product[5];

        products[0] = new Product();
        products[1] = new Product("Bread", "Bakery", 150);
        products[2] = new Product();
        products[3] = new Product("Kinder Bueno", "Sweets", 545);
        products[4] = new Product("Snickers", "Snacks", 389);

        products[0].setName("AlpenGold");
        products[0].setCategory("Snacks");
        products[0].setPrice(599);

        products[2].setName("Toast with Cheese");
        products[2].setCategory("Bakery or Cousine(idk)");
        products[2].setPrice(289);

        for(int i = 0; i < products.length; i++){
            System.out.println(products[i]);
        }
    }
}