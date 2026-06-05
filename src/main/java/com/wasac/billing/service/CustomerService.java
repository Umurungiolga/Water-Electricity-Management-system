package com.wasac.billing.service;

import com.wasac.billing.common.exception.BadRequestException;
import com.wasac.billing.common.exception.ResourceNotFoundException;
import com.wasac.billing.domain.Customer;
import com.wasac.billing.domain.enums.Status;
import com.wasac.billing.dto.customer.CustomerRequest;
import com.wasac.billing.dto.customer.CustomerResponse;
import com.wasac.billing.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    @Transactional
    public CustomerResponse create(CustomerRequest request) {
        // Rule: prevent duplicate customer registration (National ID is unique).
        if (customerRepository.existsByNationalId(request.nationalId())) {
            throw new BadRequestException("A customer with National ID " + request.nationalId() + " already exists");
        }
        Customer customer = Customer.builder()
                .fullName(request.fullName())
                .nationalId(request.nationalId())
                .email(request.email())
                .phoneNumber(request.phoneNumber())
                .address(request.address())
                .status(request.status() == null ? Status.ACTIVE : request.status())
                .build();
        return CustomerResponse.from(customerRepository.save(customer));
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> findAll() {
        return customerRepository.findAll().stream().map(CustomerResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CustomerResponse findById(Long id) {
        return CustomerResponse.from(getEntity(id));
    }

    @Transactional(readOnly = true)
    public Customer getEntity(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
    }

    @Transactional
    public CustomerResponse update(Long id, CustomerRequest request) {
        Customer customer = getEntity(id);
        // If national ID is being changed, ensure it stays unique.
        if (!customer.getNationalId().equals(request.nationalId())
                && customerRepository.existsByNationalId(request.nationalId())) {
            throw new BadRequestException("Another customer already uses National ID " + request.nationalId());
        }
        customer.setFullName(request.fullName());
        customer.setNationalId(request.nationalId());
        customer.setEmail(request.email());
        customer.setPhoneNumber(request.phoneNumber());
        customer.setAddress(request.address());
        if (request.status() != null) {
            customer.setStatus(request.status());
        }
        return CustomerResponse.from(customerRepository.save(customer));
    }

    @Transactional
    public CustomerResponse setStatus(Long id, Status status) {
        Customer customer = getEntity(id);
        customer.setStatus(status);
        return CustomerResponse.from(customerRepository.save(customer));
    }
}
