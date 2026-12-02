package bookstore.inventory;

import java.util.Map;

import bookstore.catalog.BookCatalog;

import org.salespointframework.core.DataInitializer;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Tạo tồn kho mẫu. Mặc định mỗi sách có 10 cuốn; một vài sách được cố ý đặt ít/hết để thử kiểm tra tồn kho.
 */
@Component
@Order(30)
class InventoryInitializer implements DataInitializer {

	private static final Map<String, Integer> SPECIAL_STOCK = Map.of( //
			"Design Patterns", 2, //
			"Nhà giả kim", 0);

	private final UniqueInventory<UniqueInventoryItem> inventory;
	private final BookCatalog catalog;

	InventoryInitializer(UniqueInventory<UniqueInventoryItem> inventory, BookCatalog catalog) {
		this.inventory = inventory;
		this.catalog = catalog;
	}

	@Override
	public void initialize() {

		catalog.findAll().forEach(book -> {

			if (inventory.findByProduct(book).isEmpty()) {
				int amount = SPECIAL_STOCK.getOrDefault(book.getName(), 10);
				inventory.save(new UniqueInventoryItem(book, Quantity.of(amount)));
			}
		});
	}
}
