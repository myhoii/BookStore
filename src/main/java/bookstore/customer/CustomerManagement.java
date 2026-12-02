package bookstore.customer;

import org.salespointframework.useraccount.Password.UnencryptedPassword;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

@Service
@Transactional
public class CustomerManagement {

	public static final Role CUSTOMER_ROLE = Role.of("CUSTOMER");

	private final CustomerRepository customers;
	private final UserAccountManagement userAccounts;

	CustomerManagement(CustomerRepository customers, UserAccountManagement userAccounts) {
		this.customers = customers;
		this.userAccounts = userAccounts;
	}

	public Customer createCustomer(String name, String password, String address) {

		Assert.hasText(name, "Name must not be empty!");
		Assert.hasText(password, "Password must not be empty!");

		var account = userAccounts.create(name, UnencryptedPassword.of(password), CUSTOMER_ROLE);
		return customers.save(new Customer(account, address));
	}

	public Streamable<Customer> findAll() {
		return customers.findAll();
	}
}
