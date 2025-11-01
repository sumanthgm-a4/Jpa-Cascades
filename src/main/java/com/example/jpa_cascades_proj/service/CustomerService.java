package com.example.jpa_cascades_proj.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.example.jpa_cascades_proj.model.Address;
import com.example.jpa_cascades_proj.model.Customer;
import com.example.jpa_cascades_proj.repository.AddressRepo;
import com.example.jpa_cascades_proj.repository.CustomerRepo;

@Service
public class CustomerService {
    private final CustomerRepo customerRepo;
    private final AddressRepo addressRepo;

    public CustomerService(CustomerRepo customerRepo, AddressRepo addressRepo) {
        this.customerRepo = customerRepo;
        this.addressRepo = addressRepo;
    }

    // Create customer with addresses
    public Customer createCustomer(Customer customer) {
        if (customer.getAddresses() != null) {
            for (Address addr : customer.getAddresses()) {
                addr.setCustomer(customer);
            }
        }
        return customerRepo.save(customer);
    }

    // Get all
    public List<Customer> getAllCustomers() {
        return customerRepo.findAll();
    }

    // Get by id
    public Customer getCustomer(Long id) {
        return customerRepo.findById(id).orElseThrow();
    }

    // Add address to existing customer
    public Customer addAddress(Long id, Address address) {
        Customer customer = getCustomer(id);
        address.setCustomer(customer);
        addressRepo.save(address);
        return getCustomer(id);
    }

    // Delete customer
    public void deleteCustomer(Long id) {
        customerRepo.deleteById(id);
    }

    // Patch update customer fields (including addresses)
    public Customer updateCustomer(Long id, Map<String, Object> updates) {
        Customer customer = getCustomer(id);

        updates.forEach((key, value) -> {
            switch (key) {
                case "name" -> customer.setName((String) value);

                case "addresses" -> {
                    // expecting a List<Map<String,Object>>
                    List<Map<String, Object>> addrUpdates = (List<Map<String, Object>>) value;

                    for (Map<String, Object> addrMap : addrUpdates) {
                        Long addrId = addrMap.get("id") != null ? Long.valueOf(addrMap.get("id").toString()) : null;
                        Address address;

                        if (addrId != null) {
                            // Existing address update
                            address = addressRepo.findById(addrId)
                                    .orElseThrow(() -> new IllegalArgumentException("Address not found with id: " + addrId));
                        } else {
                            // New address
                            address = new Address();
                            address.setCustomer(customer);
                        }

                        if (addrMap.containsKey("city")) {
                            address.setCity((String) addrMap.get("city"));
                        }

                        if (addrMap.containsKey("state")) {
                            address.setState((String) addrMap.get("state"));
                        }

                        if (addrMap.containsKey("zipCode")) {
                            address.setZipCode((String) addrMap.get("zipCode"));
                        }

                        customer.getAddresses().add(address);
                    }
                }

                default -> throw new IllegalArgumentException("Invalid field: " + key);
            }
        });

        return customerRepo.save(customer);
    }

}
