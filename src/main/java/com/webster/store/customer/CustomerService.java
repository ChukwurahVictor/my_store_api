package com.webster.store.customer;

import com.webster.store.common.dto.CursorPage;
import com.webster.store.customer.dto.CreateCustomerRequest;
import com.webster.store.customer.dto.CustomerResponse;

import java.util.UUID;

public interface CustomerService {
    CustomerResponse create(CreateCustomerRequest request);
    CustomerResponse getById(UUID id);
    CursorPage<CustomerResponse> getAll(String cursor, int size);
}
