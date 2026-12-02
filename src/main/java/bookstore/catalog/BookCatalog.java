package bookstore.catalog;

import org.salespointframework.catalog.Catalog;
import org.springframework.data.util.Streamable;

public interface BookCatalog extends Catalog<Book> {

	/** Sách theo thể loại. */
	Streamable<Book> findByCategory(String category);

	/** Tìm kiếm theo từ khóa trong tên sách hoặc tên tác giả (không phân biệt hoa thường). */
	Streamable<Book> findByNameContainingIgnoreCaseOrAuthorContainingIgnoreCase(String name, String author);
}
