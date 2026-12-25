
public class Main {

	public static void main(String[] args) {
		printBill(sampleBasket());
	}

	static Basket sampleBasket() {
		Basket basket = new Basket();
		basket.addProduct(new Product("Leather wallet",1100,18,1));
		basket.addProduct(new Product("Umbrella",900,12,4));
		basket.addProduct(new Product("Cigarette",200,28,3));
		basket.addProduct(new Product("Honey",100,0,2));
		return basket;
	}

	static void printBill(Basket basket) {
		Product maxGstProduct = basket.getProductWithMaxGst();
		if (maxGstProduct == null) {
			System.out.println("The basket is empty.");
		} else {
			System.out.println("The product for which we paid maximum GST Amount is : " + maxGstProduct.name);
		}

		System.out.println("The total amount to be paid to the shop-keeper is : " + basket.getTotalPrice());
	}

}
