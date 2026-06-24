package com.example.demoEcomm.services;

import com.example.demoEcomm.entities.Customer;
import com.example.demoEcomm.repositories.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.common.errors.DuplicateResourceException;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    public Customer createCustomer(Customer customer) {

        if (customerRepository.existsByEmail(
                customer.getEmail())) {

            throw new DuplicateResourceException(
                    "Email already exists");
        }

        return customerRepository.save(customer);
    }

    public Customer getCustomerById(Long id) {

        return customerRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Customer not found"));
    }
}