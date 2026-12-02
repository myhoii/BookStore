package bookstore.catalog;

import static org.salespointframework.core.Currencies.*;

import org.javamoney.moneta.Money;
import org.salespointframework.core.DataInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(20)
class CatalogDataInitializer implements DataInitializer {

	private static final Logger LOG = LoggerFactory.getLogger(CatalogDataInitializer.class);

	private final BookCatalog catalog;

	CatalogDataInitializer(BookCatalog catalog) {
		this.catalog = catalog;
	}

	@Override
	public void initialize() {

		if (catalog.findAll().iterator().hasNext()) {
			return;
		}

		LOG.info("Creating default book catalog.");

		catalog.save(new Book("Clean Code", "9780132350884", "Robert C. Martin", "Lập trình",
				"Nghệ thuật viết mã sạch và dễ bảo trì.", Money.of(29.99, EURO)));
		catalog.save(new Book("Design Patterns", "9780201633610", "Erich Gamma", "Lập trình",
				"23 mẫu thiết kế hướng đối tượng kinh điển.", Money.of(39.99, EURO)));
		catalog.save(new Book("Refactoring", "9780134757599", "Martin Fowler", "Lập trình",
				"Cải thiện thiết kế của mã nguồn hiện có.", Money.of(34.50, EURO)));
		catalog.save(new Book("Domain-Driven Design", "9780321125217", "Eric Evans", "Kiến trúc phần mềm",
				"Xử lý sự phức tạp trong lõi nghiệp vụ.", Money.of(44.00, EURO)));
		catalog.save(new Book("Clean Architecture", "9780134494166", "Robert C. Martin", "Kiến trúc phần mềm",
				"Hướng dẫn thiết kế kiến trúc phần mềm bền vững.", Money.of(27.90, EURO)));
		catalog.save(new Book("Dế Mèn phiêu lưu ký", "9786041000011", "Tô Hoài", "Văn học",
				"Tác phẩm văn học thiếu nhi kinh điển Việt Nam.", Money.of(5.99, EURO)));
		catalog.save(new Book("Nhà giả kim", "9786041000028", "Paulo Coelho", "Văn học",
				"Hành trình đi tìm vận mệnh của chàng chăn cừu Santiago.", Money.of(7.49, EURO)));
		catalog.save(new Book("Sapiens: Lược sử loài người", "9786041000035", "Yuval Noah Harari", "Khoa học",
				"Lịch sử loài người từ thời nguyên thủy đến nay.", Money.of(12.99, EURO)));
		catalog.save(new Book("Đắc nhân tâm", "9786041000042", "Dale Carnegie", "Kỹ năng sống",
				"Nghệ thuật giao tiếp và ứng xử.", Money.of(6.99, EURO)));
		catalog.save(new Book("Tuổi trẻ đáng giá bao nhiêu", "9786041000059", "Rosie Nguyễn", "Kỹ năng sống",
				"Chia sẻ về trải nghiệm và định hướng của người trẻ.", Money.of(5.49, EURO)));

		LOG.info("Default book catalog created.");
	}
}
