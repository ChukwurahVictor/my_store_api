package com.webster.store.customer;

import com.webster.store.common.dto.CursorPage;
import com.webster.store.common.dto.CursorUtils;
import com.webster.store.customer.dto.CreateCustomerRequest;
import com.webster.store.customer.dto.CustomerResponse;
import com.webster.store.common.exception.DuplicateResourceException;
import com.webster.store.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    @Override
    @Transactional
    public CustomerResponse create(CreateCustomerRequest request) {
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Customer with email '" + request.getEmail() + "' already exists");
        }

        Customer customer = new Customer();
        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());

        return CustomerResponse.from(customerRepository.save(customer));
    }

    @Override
    public CustomerResponse getById(UUID id) {
        return CustomerResponse.from(customerRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id)));
    }

    @Override
    public CursorPage<CustomerResponse> getAll(String cursor, int size) {
        List<Customer> customers;
        if (cursor != null) {
            CursorUtils.DecodedCursor decoded = CursorUtils.decode(cursor);
            customers = customerRepository.findByDeletedAtIsNullAfterCursor(decoded.createdAt(), decoded.id(), PageRequest.of(0, size + 1));
        } else {
            customers = customerRepository.findByDeletedAtIsNullPaged(PageRequest.of(0, size + 1));
        }
        boolean hasNext = customers.size() > size;
        List<Customer> pageItems = hasNext ? customers.subList(0, size) : customers;
        List<CustomerResponse> responses = pageItems.stream().map(CustomerResponse::from).toList();
        String nextCursor = hasNext ? CursorUtils.encode(pageItems.get(pageItems.size() - 1).getCreatedAt(), pageItems.get(pageItems.size() - 1).getId()) : null;
        return new CursorPage<>(responses, nextCursor, hasNext, responses.size());
    }
}
