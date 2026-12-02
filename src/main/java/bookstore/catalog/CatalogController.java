package bookstore.catalog;

import java.util.List;

import org.salespointframework.inventory.InventoryItem;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Xem danh mục sách (có lọc theo thể loại / tìm kiếm) và xem chi tiết kèm tồn kho.
 */
@Controller
class CatalogController {

	private static final Quantity NONE = Quantity.of(0);
	static final int MAX_PER_ORDER = 10;

	private final BookCatalog catalog;
	private final UniqueInventory<UniqueInventoryItem> inventory;

	CatalogController(BookCatalog catalog, UniqueInventory<UniqueInventoryItem> inventory) {
		this.catalog = catalog;
		this.inventory = inventory;
	}

	@GetMapping("/books")
	String books(@RequestParam(required = false) String category, @RequestParam(required = false) String q,
			Model model) {

		Streamable<Book> books;

		if (q != null && !q.isBlank()) {
			books = catalog.findByNameContainingIgnoreCaseOrAuthorContainingIgnoreCase(q.trim(), q.trim());
		} else if (category != null && !category.isBlank()) {
			books = catalog.findByCategory(category);
		} else {
			books = catalog.findAll();
		}

		var cards = books.stream().map(book -> new BookCard(book, stockOf(book).isGreaterThan(NONE))).toList();

		List<String> categories = catalog.findAll().stream()
				.map(Book::getCategory).distinct().sorted().toList();

		model.addAttribute("cards", cards);
		model.addAttribute("categories", categories);
		model.addAttribute("selectedCategory", category);
		model.addAttribute("q", q);
		model.addAttribute("title", "catalog.title");

		return "catalog";
	}

	@GetMapping("/book/{book}")
	String detail(@PathVariable Book book, Model model) {

		var quantity = stockOf(book);

		model.addAttribute("book", book);
		model.addAttribute("quantity", quantity);
		model.addAttribute("orderable", quantity.isGreaterThan(NONE));
		model.addAttribute("maxPerOrder", Math.min(quantity.getAmount().intValue(), MAX_PER_ORDER));

		return "detail";
	}

	private Quantity stockOf(Book book) {
		return inventory.findByProductIdentifier(book.getId()) //
				.map(InventoryItem::getQuantity) //
				.orElse(NONE);
	}

	/** Dữ liệu hiển thị một thẻ sách trong danh mục. */
	record BookCard(Book book, boolean inStock) {}
}
