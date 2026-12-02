package bookstore.customer;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;

import java.io.Serializable;
import java.util.UUID;

import org.jmolecules.ddd.types.Identifier;
import org.salespointframework.core.AbstractAggregateRoot;
import org.salespointframework.useraccount.UserAccount;

import bookstore.customer.Customer.CustomerIdentifier;

/**
 * Khách hàng: bổ sung địa chỉ giao hàng cho {@link UserAccount} của Salespoint.
 */
@Entity
public class Customer extends AbstractAggregateRoot<CustomerIdentifier> {

	private @EmbeddedId CustomerIdentifier id = new CustomerIdentifier();

	private String address;

	@OneToOne
	private UserAccount userAccount;

	@SuppressWarnings("unused")
	private Customer() {}

	public Customer(UserAccount userAccount, String address) {
		this.userAccount = userAccount;
		this.address = address;
	}

	@Override
	public CustomerIdentifier getId() {
		return id;
	}

	public String getAddress() {
		return address;
	}

	public UserAccount getUserAccount() {
		return userAccount;
	}

	@Embeddable
	public static final class CustomerIdentifier implements Identifier, Serializable {

		private static final long serialVersionUID = 7740660930809051851L;
		private final UUID identifier;

		CustomerIdentifier() {
			this(UUID.randomUUID());
		}

		CustomerIdentifier(UUID identifier) {
			this.identifier = identifier;
		}

		@Override
		public int hashCode() {
			return identifier == null ? 0 : identifier.hashCode();
		}

		@Override
		public boolean equals(Object obj) {

			if (obj == this) {
				return true;
			}

			return obj instanceof CustomerIdentifier that && this.identifier.equals(that.identifier);
		}
	}
}
