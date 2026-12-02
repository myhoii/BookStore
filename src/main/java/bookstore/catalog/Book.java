package bookstore.catalog;

import jakarta.persistence.Entity;

import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;

@Entity
public class Book extends Product {

	private String isbn, author, category, description;

	@SuppressWarnings({ "unused", "deprecation" })
	private Book() {}

	public Book(String name, String isbn, String author, String category, String description, Money price) {

		super(name, price);

		this.isbn = isbn;
		this.author = author;
		this.category = category;
		this.description = description;
	}

	public String getIsbn() {
		return isbn;
	}

	public String getAuthor() {
		return author;
	}

	public String getCategory() {
		return category;
	}

	public String getDescription() {
		return description;
	}
}
