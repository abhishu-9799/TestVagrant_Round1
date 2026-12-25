import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

public class BillingTest {

	private static int passed;
	private static int failed;

	public static void main(String[] args) {
		sampleProductLines();
		discountBoundary();
		rounding();
		quantityEdges();
		priceMatchesBasePlusGst();
		basketEdges();
		maxGstSelection();
		printedBill();

		System.out.println(passed + " passed, " + failed + " failed");
		if (failed > 0) {
			System.exit(1);
		}
	}

	private static void sampleProductLines() {
		Product wallet = new Product("Leather wallet", 1100, 18, 1);
		money("wallet gst", wallet.getGstAmount(), "188.10");
		money("wallet price", wallet.getPrice(), "1233.10");

		Product umbrella = new Product("Umbrella", 900, 12, 4);
		money("umbrella gst", umbrella.getGstAmount(), "410.40");
		money("umbrella price", umbrella.getPrice(), "3830.40");

		Product cigarette = new Product("Cigarette", 200, 28, 3);
		money("cigarette gst", cigarette.getGstAmount(), "168.00");
		money("cigarette price", cigarette.getPrice(), "768.00");

		Product honey = new Product("Honey", 100, 0, 2);
		money("honey gst", honey.getGstAmount(), "0.00");
		money("honey price", honey.getPrice(), "200.00");

		eq("product name is kept", "Leather wallet", wallet.name);
	}

	private static void discountBoundary() {
		Product atThreshold = new Product("At 500", 500, 18, 1);
		money("exact 500 gets 5% off, gst", atThreshold.getGstAmount(), "85.50");
		money("exact 500 gets 5% off, price", atThreshold.getPrice(), "560.50");

		Product justUnder = new Product("Under 500", 499.99, 18, 1);
		money("499.99 has no discount, gst", justUnder.getGstAmount(), "90.00");
		money("499.99 has no discount, price", justUnder.getPrice(), "589.99");

		Product justOver = new Product("Over 500", 500.01, 18, 1);
		money("500.01 is discounted, gst", justOver.getGstAmount(), "85.50");
		money("500.01 is discounted, price", justOver.getPrice(), "560.51");

		Product lineOverButUnitUnder = new Product("Bulk under 500", 250, 0, 2);
		money("discount uses unit price, not line total", lineOverButUnitUnder.getPrice(), "500.00");

		Product twoWallets = new Product("Leather wallet", 1100, 18, 2);
		money("discounted unit times quantity, gst", twoWallets.getGstAmount(), "376.20");
		money("discounted unit times quantity, price", twoWallets.getPrice(), "2466.20");
	}

	private static void rounding() {
		Product awkward = new Product("Odd", 19.99, 18, 3);
		money("19.99 x 3 at 18% rounds gst half up", awkward.getGstAmount(), "10.79");
		money("19.99 x 3 at 18% rounds price half up", awkward.getPrice(), "70.76");

		Product halfUp = new Product("Half up", 33.35, 10, 1);
		money("3.335 gst rounds half up to 3.34", halfUp.getGstAmount(), "3.34");
		money("price uses the rounded gst", halfUp.getPrice(), "36.69");

		Product tiny = new Product("Tiny", 0.01, 1, 1);
		money("gst below half a paisa rounds to 0.00", tiny.getGstAmount(), "0.00");
		money("base is still charged", tiny.getPrice(), "0.01");

		Product discountFraction = new Product("Border", 999.99, 18, 1);
		money("discounted unit rounds to paise before gst", discountFraction.getGstAmount(), "171.00");
		money("discounted price stays on paise", discountFraction.getPrice(), "1120.99");

		money("whole-rupee gst stays exact", new Product("Plain", 100, 100, 1).getGstAmount(), "100.00");
		money("100% gst doubles the line", new Product("Plain", 100, 100, 1).getPrice(), "200.00");
	}

	private static void quantityEdges() {
		Product none = new Product("None", 1100, 18, 0);
		money("zero quantity gst", none.getGstAmount(), "0.00");
		money("zero quantity price", none.getPrice(), "0.00");

		Product many = new Product("Bulk", 10, 18, 1000);
		money("large quantity gst", many.getGstAmount(), "1800.00");
		money("large quantity price", many.getPrice(), "11800.00");
	}

	private static void priceMatchesBasePlusGst() {
		Product[] products = {
			new Product("Leather wallet", 1100, 18, 1),
			new Product("Umbrella", 900, 12, 4),
			new Product("Cigarette", 200, 28, 3),
			new Product("Honey", 100, 0, 2),
			new Product("At 500", 500, 18, 1),
			new Product("Under 500", 499.99, 18, 1),
			new Product("Odd", 19.99, 18, 3),
			new Product("Border", 999.99, 18, 1)
		};
		for (Product product : products) {
			BigDecimal base = product.getPrice().subtract(product.getGstAmount());
			BigDecimal rebuilt = base.add(product.getGstAmount()).setScale(2);
			money(product.name + " price is base plus gst", product.getPrice(), rebuilt.toPlainString());
		}
	}

	private static void basketEdges() {
		Basket empty = new Basket();
		isNull("empty basket has no max-gst product", empty.getProductWithMaxGst());
		money("empty basket total", empty.getTotalPrice(), "0.00");

		Basket one = new Basket();
		one.addProduct(new Product("Honey", 100, 0, 2));
		eq("single product is the max", "Honey", one.getProductWithMaxGst().name);
		money("single product total", one.getTotalPrice(), "200.00");

		Basket zeroGst = new Basket();
		zeroGst.addProduct(new Product("Honey", 100, 0, 2));
		zeroGst.addProduct(new Product("Rice", 40, 0, 1));
		eq("all-zero gst keeps the first product", "Honey", zeroGst.getProductWithMaxGst().name);
		money("all-zero gst still sums prices", zeroGst.getTotalPrice(), "240.00");

		Basket shop = Main.sampleBasket();
		eq("sample basket max gst", "Umbrella", shop.getProductWithMaxGst().name);
		money("sample basket total", shop.getTotalPrice(), "6031.50");
	}

	private static void maxGstSelection() {
		Basket ranked = new Basket();
		ranked.addProduct(new Product("Threshold", 500, 18, 1));
		ranked.addProduct(new Product("Lower price, higher gst", 400, 28, 1));
		eq("discounted gst does not beat a higher actual gst", "Lower price, higher gst", ranked.getProductWithMaxGst().name);
		money("threshold gst", ranked.products.get(0).getGstAmount(), "85.50");
		money("undiscounted higher gst", ranked.products.get(1).getGstAmount(), "112.00");

		Basket reversed = new Basket();
		reversed.addProduct(new Product("Lower price, higher gst", 400, 28, 1));
		reversed.addProduct(new Product("Threshold", 500, 18, 1));
		eq("max gst does not depend on add order", "Lower price, higher gst", reversed.getProductWithMaxGst().name);

		Basket tie = new Basket();
		tie.addProduct(new Product("First", 100, 10, 2));
		tie.addProduct(new Product("Second", 200, 10, 1));
		eq("equal gst keeps the earlier product", "First", tie.getProductWithMaxGst().name);
		money("tied gst amount", tie.getProductWithMaxGst().getGstAmount(), "20.00");

		Basket middle = new Basket();
		middle.addProduct(new Product("Low", 100, 5, 1));
		middle.addProduct(new Product("High", 100, 18, 1));
		middle.addProduct(new Product("Mid", 100, 12, 1));
		eq("max gst can sit in the middle", "High", middle.getProductWithMaxGst().name);
		money("three-product total", middle.getTotalPrice(), "335.00");
	}

	private static void printedBill() {
		String sample = capture(() -> Main.printBill(Main.sampleBasket()));
		eq("sample bill text",
			"The product for which we paid maximum GST Amount is : Umbrella\n"
				+ "The total amount to be paid to the shop-keeper is : 6031.50\n",
			sample);

		String empty = capture(() -> Main.printBill(new Basket()));
		eq("empty bill text",
			"The basket is empty.\n"
				+ "The total amount to be paid to the shop-keeper is : 0.00\n",
			empty);
	}

	private static String capture(Runnable action) {
		PrintStream original = System.out;
		ByteArrayOutputStream buffer = new ByteArrayOutputStream();
		System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
		try {
			action.run();
		} finally {
			System.setOut(original);
		}
		return buffer.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
	}

	private static void money(String name, BigDecimal actual, String expected) {
		BigDecimal expectedAmount = new BigDecimal(expected);
		if (actual != null && actual.scale() == 2 && actual.compareTo(expectedAmount) == 0) {
			passed++;
			return;
		}
		failed++;
		System.out.println("FAIL " + name + ": expected " + expected + " but was " + actual);
	}

	private static void eq(String name, String expected, String actual) {
		if (expected.equals(actual)) {
			passed++;
			return;
		}
		failed++;
		System.out.println("FAIL " + name + ": expected \"" + expected + "\" but was \"" + actual + "\"");
	}

	private static void isNull(String name, Object actual) {
		if (actual == null) {
			passed++;
			return;
		}
		failed++;
		System.out.println("FAIL " + name + ": expected null but was " + actual);
	}
}
