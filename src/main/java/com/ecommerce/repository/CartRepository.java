package com.ecommerce.repository;

import org.springframework.stereotype.Repository;

import com.ecommerce.entity.Cart;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;


@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {

	Optional<Cart> findByUserId(Long userId); }

