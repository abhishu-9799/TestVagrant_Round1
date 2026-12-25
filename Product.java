import java.math.BigDecimal;
import java.math.RoundingMode;

public class Product {
	
	private static final BigDecimal HUNDRED = new BigDecimal("100");
	private static final BigDecimal DISCOUNT = new BigDecimal("0.95");
	private static final BigDecimal DISCOUNT_THRESHOLD = new BigDecimal("500");

	String name;
	BigDecimal unitPrice;
	BigDecimal gst;
	int quantity;
	
	public Product(String name, double unitPrice, double gst, int quantity) {
		this.name = name;
		this.unitPrice = BigDecimal.valueOf(unitPrice);
		this.gst = BigDecimal.valueOf(gst);
		this.quantity = quantity;
	}

	private BigDecimal chargeableUnitPrice() {
		BigDecimal price = unitPrice.setScale(2, RoundingMode.HALF_UP);
		if (price.compareTo(DISCOUNT_THRESHOLD) >= 0) {
			price = price.multiply(DISCOUNT).setScale(2, RoundingMode.HALF_UP); // Applied 5% discount
		}
		return price;
	}
	
	public BigDecimal getPrice() {
		BigDecimal line = chargeableUnitPrice().multiply(BigDecimal.valueOf(quantity));
		return line.add(getGstAmount()).setScale(2, RoundingMode.HALF_UP);
	}
	
	public BigDecimal getGstAmount() {
		BigDecimal line = chargeableUnitPrice().multiply(BigDecimal.valueOf(quantity));
		return line.multiply(gst).divide(HUNDRED, 2, RoundingMode.HALF_UP);
	}

}
