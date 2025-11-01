package com.example.jpa_cascades_proj.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.jpa_cascades_proj.model.Customer;

@Repository
public interface CustomerRepo extends JpaRepository<Customer, Long> {

}
