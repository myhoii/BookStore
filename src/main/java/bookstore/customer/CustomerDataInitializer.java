package bookstore.customer;

import org.salespointframework.core.DataInitializer;
import org.salespointframework.useraccount.Password.UnencryptedPassword;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(10)
class CustomerDataInitializer implements DataInitializer {

	private static final Logger LOG = LoggerFactory.getLogger(CustomerDataInitializer.class);

	private final UserAccountManagement userAccounts;
	private final CustomerManagement customers;

	CustomerDataInitializer(UserAccountManagement userAccounts, CustomerManagement customers) {
		this.userAccounts = userAccounts;
		this.customers = customers;
	}

	@Override
	public void initialize() {

		if (userAccounts.findByUsername("boss").isPresent()) {
			return;
		}

		LOG.info("Creating default users and customers.");

		userAccounts.create("boss", UnencryptedPassword.of("123"), Role.of("BOSS"));
		customers.createCustomer("an", "123", "12 Nguyễn Huệ, Quy Nhơn");
		customers.createCustomer("binh", "123", "45 Lê Lợi, Bồng Sơn");
	}
}
