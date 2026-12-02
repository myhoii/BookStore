package bookstore.order;

import java.util.Optional;

import bookstore.catalog.Book;

import org.salespointframework.inventory.InventoryItem;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.Cart;
import org.salespointframework.order.CartItem;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.order.OrderStatus;
import org.salespointframework.payment.Cash;
import org.salespointframework.catalog.Product;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@PreAuthorize("isAuthenticated()")
@SessionAttributes("cart")
class OrderController {

	private static final int MAX_PER_ADD = 10;

	private final OrderManagement<Order> orderManagement;
	private final UniqueInventory<UniqueInventoryItem> inventory;

	OrderController(OrderManagement<Order> orderManagement, UniqueInventory<UniqueInventoryItem> inventory) {
		this.orderManagement = orderManagement;
		this.inventory = inventory;
	}

	@ModelAttribute("cart")
	Cart initializeCart() {
		return new Cart();
	}

	@GetMapping("/cart")
	String basket() {
		return "cart";
	}

	/** Thêm sách vào giỏ nếu tồn kho đủ (tính cả số lượng đã có trong giỏ). */
	@PostMapping("/cart")
	String addBook(@RequestParam("pid") Book book, @RequestParam("number") int number, @ModelAttribute Cart cart,
			RedirectAttributes redirect) {

		int amount = number <= 0 || number > MAX_PER_ADD ? 1 : number;
		var wanted = Quantity.of(amount).add(quantityInCart(cart, book));

		if (!hasStock(book, wanted)) {
			redirect.addFlashAttribute("error",
					"Không đủ hàng cho \"" + book.getName() + "\" (tồn kho hiện tại: " + stockOf(book) + ").");
			return "redirect:/book/" + book.getId();
		}

		cart.addOrUpdateItem(book, Quantity.of(amount));
		redirect.addFlashAttribute("info", "Đã thêm \"" + book.getName() + "\" vào giỏ hàng.");

		return "redirect:/books";
	}

	@PostMapping("/cart/clear")
	String clear(@ModelAttribute Cart cart) {
		cart.clear();
		return "redirect:/cart";
	}

	/** Đặt hàng: kiểm tra lại tồn kho → tạo Order → thanh toán (tiền mặt) → hoàn tất → xóa giỏ. */
	@PostMapping("/checkout")
	@PreAuthorize("hasRole('CUSTOMER')")
	String checkout(@ModelAttribute Cart cart, @LoggedIn Optional<UserAccount> userAccount,
			RedirectAttributes redirect) {

		if (cart.isEmpty()) {
			return "redirect:/cart";
		}

		for (CartItem item : cart) {
			if (!hasStock(item.getProduct(), item.getQuantity())) {
				redirect.addFlashAttribute("error", "Không đủ hàng cho \"" + item.getProductName()
						+ "\" (tồn kho hiện tại: " + stockOf(item.getProduct()) + "). Vui lòng giảm số lượng.");
				return "redirect:/cart";
			}
		}

		return userAccount.map(account -> {

			var order = new Order(account.getId(), Cash.CASH);

			cart.addItemsTo(order);
			orderManagement.payOrder(order);
			orderManagement.completeOrder(order);
			cart.clear();

			redirect.addFlashAttribute("info", "Đặt hàng thành công! Cảm ơn bạn.");
			return "redirect:/";
		}).orElse("redirect:/cart");
	}

	@GetMapping("/orders")
	@PreAuthorize("hasRole('BOSS')")
	String orders(Model model) {

		model.addAttribute("ordersCompleted", orderManagement.findBy(OrderStatus.COMPLETED));
		return "orders";
	}

	private Quantity stockOf(Product product) {
		return inventory.findByProductIdentifier(product.getId()) //
				.map(InventoryItem::getQuantity) //
				.orElse(Quantity.of(0));
	}

	private boolean hasStock(Product product, Quantity wanted) {
		return !stockOf(product).isLessThan(wanted);
	}

	private Quantity quantityInCart(Cart cart, Product product) {

		var total = Quantity.of(0);

		for (CartItem item : cart) {
			if (item.getProduct().getId().equals(product.getId())) {
				total = total.add(item.getQuantity());
			}
		}
		return total;
	}
}
