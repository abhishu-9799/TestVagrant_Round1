import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;

public class Basket {
	
	ArrayList<Product> products = new ArrayList<Product>();
	
	public void addProduct(Product product) {
		products.add(product);
	}
	
	public Product getProductWithMaxGst() {
		if (products.isEmpty()) {
			return null;
		}
		Product maxGstProduct = products.get(0);
		BigDecimal maxGst = maxGstProduct.getGstAmount();
		for (int i = 1; i < products.size(); i++) {
			Product product = products.get(i);
			BigDecimal gstAmount = product.getGstAmount();
			if (gstAmount.compareTo(maxGst) > 0) {
				maxGst = gstAmount;
				maxGstProduct = product;
			}
		}
		return maxGstProduct;
	}
	
	public BigDecimal getTotalPrice() {
		BigDecimal totalPrice = BigDecimal.ZERO;
		for (Product product : products) {
			totalPrice = totalPrice.add(product.getPrice());
		}
		return totalPrice.setScale(2, RoundingMode.HALF_UP);
	}

}
